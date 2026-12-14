package com.example.oblaco;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.os.Vibrator;
import android.view.View;
import android.widget.EditText;
import android.widget.TabHost;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

import static com.example.oblaco.Transform.APP_PREFERENCES;
import static com.example.oblaco.Transform.SaveUser;
import static com.example.oblaco.Transform.StringNoNull;
import static com.example.oblaco.UserStaticInfo.LOGIN;
import static com.example.oblaco.UserStaticInfo.PASSWORD;

public class SignActivity extends AppCompatActivity {

    private EditText LoginTextView, PasswordTextView;
    private EditText NewLoginTextView, NewPasswordTextView, NewAgeTextView,
            NewNameTextView, NewStateTextView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sign);
        Init();
        CheckSignInInfo();
    }

    private void Init() {
        TabHost tabHost = findViewById(R.id.tabHost);
        tabHost.setup();

        TabHost.TabSpec tabSpec = tabHost.newTabSpec("tag1");
        tabSpec.setContent(R.id.tabSignIn);
        tabSpec.setIndicator("Вход");
        tabHost.addTab(tabSpec);

        tabSpec = tabHost.newTabSpec("tag2");
        tabSpec.setContent(R.id.tabSignUp);
        tabSpec.setIndicator("Регистрация");
        tabHost.addTab(tabSpec);

        tabHost.setCurrentTab(0);

        LoginTextView = findViewById(R.id.LoginTextView);
        PasswordTextView = findViewById(R.id.PasswordTextView);

        NewLoginTextView = findViewById(R.id.NewLoginTextView);
        NewPasswordTextView = findViewById(R.id.NewPasswordTextView);
        NewAgeTextView = findViewById(R.id.NewAgeTextView);
        NewNameTextView = findViewById(R.id.NewNameTextView);
        NewStateTextView = findViewById(R.id.NewStateTextView);
    }

    private void CheckSignInInfo() {
        android.content.SharedPreferences sp = getSharedPreferences(APP_PREFERENCES,
                Context.MODE_PRIVATE);
        String login = sp.getString(LOGIN, "");
        String password = sp.getString(PASSWORD, "");
        LoginTextView.setText(login);
        PasswordTextView.setText(password);
    }

    public void SignIn(View view) {
        SignIn();
    }

    public void SignIn() {
        if (StringNoNull(getLogin()) && StringNoNull(getPassword()))
            CheckSignIn();
        else
            CantSignIn();
    }

    private String getLogin() { return LoginTextView.getText().toString(); }
    private String getPassword() { return PasswordTextView.getText().toString(); }

    private void CheckSignIn() {
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        String login = getLogin();

        db.collection(UserStaticInfo.COLLECTION_USERS)
                .document(login)
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        String savedPassword = documentSnapshot.getString(
                                UserStaticInfo.FIELD_PASSWORD);
                        if (getPassword().equals(savedPassword)) {
                            goNext(login, login, getPassword());
                        } else {
                            CantSignIn();
                        }
                    } else {
                        CantSignIn();
                    }
                })
                .addOnFailureListener(e -> CantSignIn());
    }

    private void goNext(String profileId, String login, String password) {
        SaveUser(getSharedPreferences(APP_PREFERENCES, Context.MODE_PRIVATE),
                login, password);
        UserStaticInfo.profileId = profileId;

        Intent intent = new Intent(this, LoadedUserDataActivity.class);
        startActivity(intent);
        finish();
    }

    private void CantSignIn() {
        Vibrator v = (Vibrator) getSystemService(Context.VIBRATOR_SERVICE);
        if (v != null) v.vibrate(500);
        Toast.makeText(this,
                getResources().getString(R.string.CantSignInMessage),
                Toast.LENGTH_SHORT).show();
    }

    private String getNewLogin() { return NewLoginTextView.getText().toString(); }
    private String getNewPassword() { return NewPasswordTextView.getText().toString(); }
    private String getNewName() { return NewNameTextView.getText().toString(); }
    private String getNewState() { return NewStateTextView.getText().toString(); }
    private String getNewAge() { return NewAgeTextView.getText().toString(); }

    public void SignUp(View view) {
        if (StringNoNull(getNewLogin()) && StringNoNull(getNewPassword()) &&
                StringNoNull(getNewName()) && StringNoNull(getNewState())) {

            FirebaseFirestore db = FirebaseFirestore.getInstance();
            String login = getNewLogin();

            Map<String, Object> user = new HashMap<>();
            user.put(UserStaticInfo.FIELD_PASSWORD, getNewPassword());
            user.put(UserStaticInfo.FIELD_NAME, getNewName());
            user.put(UserStaticInfo.FIELD_STATE, getNewState());
            user.put(UserStaticInfo.FIELD_AGE,
                    Transform.parseIntOrDefault(getNewAge(), 0));

            db.collection(UserStaticInfo.COLLECTION_USERS)
                    .document(login)
                    .set(user)
                    .addOnSuccessListener(aVoid -> {
                        goNext(login, login, getNewPassword());
                    })
                    .addOnFailureListener(e -> {
                        Vibrator v = (Vibrator) getSystemService(Context.VIBRATOR_SERVICE);
                        if (v != null) v.vibrate(500);
                        Toast.makeText(this, "Ошибка регистрации",
                                Toast.LENGTH_SHORT).show();
                    });
        } else {
            Vibrator v = (Vibrator) getSystemService(Context.VIBRATOR_SERVICE);
            if (v != null) v.vibrate(500);
            Toast.makeText(this,
                    getResources().getString(R.string.NullParametersMessage),
                    Toast.LENGTH_SHORT).show();
        }
    }
}