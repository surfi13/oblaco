package com.example.oblaco;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class UsersListActivity extends AppCompatActivity {

    private ListView UsersListView;
    private final List<String> logins = new ArrayList<>();
    private final List<String> names = new ArrayList<>();
    private UsersAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_users_list);

        if (UserStaticInfo.profileId == null) {
            Toast.makeText(this, "Сначала войдите в аккаунт",
                    Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        UsersListView = findViewById(R.id.UsersListView);
        adapter = new UsersAdapter();
        UsersListView.setAdapter(adapter);

        loadUsers();
    }

    private void loadUsers() {
        FirebaseFirestore.getInstance()
                .collection(UserStaticInfo.COLLECTION_USERS)
                .get()
                .addOnSuccessListener(snapshots -> {
                    logins.clear();
                    names.clear();

                    for (QueryDocumentSnapshot doc : snapshots) {
                        String login = doc.getId();
                        if (login.equals(UserStaticInfo.profileId)) continue;

                        String name = doc.getString(UserStaticInfo.FIELD_NAME);
                        logins.add(login);
                        names.add(name != null ? name : login);
                    }

                    adapter.notifyDataSetChanged();
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Ошибка загрузки пользователей",
                                Toast.LENGTH_SHORT).show());
    }

    private class UsersAdapter extends BaseAdapter {

        @Override
        public int getCount() {
            return logins.size();
        }

        @Override
        public Object getItem(int position) {
            return logins.get(position);
        }

        @Override
        public long getItemId(int position) {
            return position;
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            if (convertView == null) {
                convertView = LayoutInflater.from(UsersListActivity.this)
                        .inflate(R.layout.item_user_login, parent, false);
            }

            TextView nameView = convertView.findViewById(R.id.NameTextView);
            TextView loginView = convertView.findViewById(R.id.LoginTextView);

            nameView.setText(names.get(position));
            loginView.setText(logins.get(position));

            convertView.setOnClickListener(v -> {
                String otherLogin = logins.get(position);
                String dialogId = DialogId.forPair(
                        UserStaticInfo.profileId, otherLogin);

                Intent intent = new Intent(UsersListActivity.this,
                        ChatActivity.class);
                intent.putExtra(ChatActivity.EXTRA_DIALOG_ID, dialogId);
                startActivity(intent);
            });

            return convertView;
        }
    }
}