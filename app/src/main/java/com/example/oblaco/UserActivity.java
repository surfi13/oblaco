package com.example.oblaco;

import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class UserActivity extends AppCompatActivity {

    EditText NameTextView, StateTextView, AgeTextView;

    User activeUser;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user);

        int position = getIntent().getIntExtra(UserStaticInfo.POSITION, 0);
        if (position >= 0 && position < UserStaticInfo.users.size())
            activeUser = UserStaticInfo.users.get(position);

        Init();
        if (activeUser != null)
            setUserInfo();
    }

    private void Init() {
        NameTextView = findViewById(R.id.NameTextView);
        StateTextView = findViewById(R.id.StateTextView);
        AgeTextView = findViewById(R.id.AgeTextView);
    }

    private void setUserInfo() {
        NameTextView.setText(activeUser.getName());
        StateTextView.setText(activeUser.getState());
        AgeTextView.setText(String.valueOf(activeUser.getAge()));
    }

    public void Back(View view) {
        onBackPressed();
    }

    public void Save(View view) {
        if (activeUser == null) {
            finish();
            return;
        }

        activeUser.setName(NameTextView.getText().toString());
        activeUser.setState(StateTextView.getText().toString());
        String ageStr = AgeTextView.getText().toString();
        activeUser.setAge(Transform.parseIntOrDefault(ageStr, activeUser.getAge()));

        MainActivity.UpdateListAndUserPanel(activeUser);

        if (UserStaticInfo.profileId != null) {
            Map<String, Object> updates = new HashMap<>();
            updates.put(UserStaticInfo.FIELD_NAME, activeUser.getName());
            updates.put(UserStaticInfo.FIELD_STATE, activeUser.getState());
            updates.put(UserStaticInfo.FIELD_AGE, activeUser.getAge());

            FirebaseFirestore.getInstance()
                    .collection(UserStaticInfo.COLLECTION_USERS)
                    .document(UserStaticInfo.profileId)
                    .update(updates)
                    .addOnFailureListener(e ->
                            Toast.makeText(this, "Ошибка сохранения",
                                    Toast.LENGTH_SHORT).show());
        }

        finish();
    }
}