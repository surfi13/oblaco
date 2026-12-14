package com.example.oblaco;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class ChatActivity extends AppCompatActivity {

    public static final String EXTRA_DIALOG_ID = "dialogId";

    private EditText MessageEditText;
    private Button SendButton;
    private LinearLayout MessagesContainer;
    private ScrollView MessagesScroll;

    private String dialogId;
    private ListenerRegistration messagesListener;
    private final SimpleDateFormat timeFormat =
            new SimpleDateFormat("HH:mm", Locale.getDefault());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chat);

        dialogId = getIntent().getStringExtra(EXTRA_DIALOG_ID);
        if (dialogId == null || dialogId.isEmpty()) {
            finish();
            return;
        }

        MessageEditText = findViewById(R.id.MessageEditText);
        SendButton = findViewById(R.id.SendButton);
        MessagesContainer = findViewById(R.id.MessagesContainer);
        MessagesScroll = findViewById(R.id.MessagesScroll);

        String draft = DraftManager.getDraft(this, dialogId);
        if (!draft.isEmpty()) {
            MessageEditText.setText(draft);
            MessageEditText.setSelection(draft.length());
        }

        MessageEditText.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) {}
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) {}
            @Override public void afterTextChanged(Editable s) {
                DraftManager.saveDraft(ChatActivity.this, dialogId, s.toString());
            }
        });

        SendButton.setOnClickListener(v -> sendMessage());

        subscribeToMessages();
    }

    private void subscribeToMessages() {
        messagesListener = FirebaseFirestore.getInstance()
                .collection("dialogs")
                .document(dialogId)
                .collection("messages")
                .orderBy("timestamp", Query.Direction.ASCENDING)
                .addSnapshotListener((snapshots, error) -> {
                    if (error != null || snapshots == null) return;

                    MessagesContainer.removeAllViews();

                    for (QueryDocumentSnapshot doc : snapshots) {
                        String senderId = doc.getString("senderId");
                        String senderName = doc.getString("senderName");
                        String text = doc.getString("text");
                        Date ts = doc.getDate("timestamp");

                        addMessageBubble(senderId, senderName, text, ts);
                    }

                    MessagesScroll.post(() ->
                            MessagesScroll.fullScroll(ScrollView.FOCUS_DOWN));
                });
    }

    private void addMessageBubble(String senderId, String senderName,
                                  String text, Date ts) {
        boolean isMine = UserStaticInfo.profileId != null
                && UserStaticInfo.profileId.equals(senderId);

        LinearLayout wrapper = new LinearLayout(this);
        wrapper.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams wrapperLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        wrapperLp.setMargins(8, 4, 8, 4);
        wrapper.setLayoutParams(wrapperLp);
        wrapper.setGravity(isMine ? Gravity.END : Gravity.START);

        TextView nameView = new TextView(this);
        nameView.setText(senderName == null ? senderId : senderName);
        nameView.setTextSize(11f);
        nameView.setGravity(isMine ? Gravity.END : Gravity.START);

        TextView messageView = new TextView(this);
        messageView.setText(text);
        messageView.setTextSize(16f);
        messageView.setPadding(24, 12, 24, 12);
        messageView.setBackgroundResource(
                isMine ? R.drawable.bubble_mine : R.drawable.bubble_other);
        LinearLayout.LayoutParams msgLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        messageView.setLayoutParams(msgLp);

        TextView timeView = new TextView(this);
        timeView.setText(ts != null ? timeFormat.format(ts) : "");
        timeView.setTextSize(10f);
        timeView.setGravity(isMine ? Gravity.END : Gravity.START);

        wrapper.addView(nameView);
        wrapper.addView(messageView);
        wrapper.addView(timeView);
        MessagesContainer.addView(wrapper);
    }

    private void sendMessage() {
        String text = MessageEditText.getText().toString().trim();
        if (text.isEmpty()) return;
        if (UserStaticInfo.profileId == null) {
            Toast.makeText(this, "Сначала войдите в аккаунт",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        String senderName = UserStaticInfo.profileId;
        FirebaseFirestore db = FirebaseFirestore.getInstance();

        db.collection(UserStaticInfo.COLLECTION_USERS)
                .document(UserStaticInfo.profileId)
                .get()
                .addOnSuccessListener(doc -> {
                    String name = doc.getString(UserStaticInfo.FIELD_NAME);
                    sendToFirestore(text, name != null ? name : senderName);
                })
                .addOnFailureListener(e -> sendToFirestore(text, senderName));
    }

    private void sendToFirestore(String text, String senderName) {
        Map<String, Object> msg = new HashMap<>();
        msg.put("text", text);
        msg.put("senderId", UserStaticInfo.profileId);
        msg.put("senderName", senderName);
        msg.put("timestamp", FieldValue.serverTimestamp());

        FirebaseFirestore.getInstance()
                .collection("dialogs")
                .document(dialogId)
                .collection("messages")
                .add(msg)
                .addOnSuccessListener(ref -> {
                    MessageEditText.setText("");
                    DraftManager.clearDraft(this, dialogId);
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Ошибка отправки",
                                Toast.LENGTH_SHORT).show());
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (MessageEditText != null) {
            DraftManager.saveDraft(this, dialogId,
                    MessageEditText.getText().toString());
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (messagesListener != null) {
            messagesListener.remove();
            messagesListener = null;
        }
    }
}