package com.example.my_inventory_2;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;

public class LoginActivity extends AppCompatActivity {
    EditText emailEt, passEt;
    Button loginBtn, gotoSignup;
    ProgressBar pb;
    FirebaseAuth mAuth;

    @Override protected void onCreate(Bundle s) {
        super.onCreate(s);
        setContentView(R.layout.activity_login);
        mAuth = FirebaseAuth.getInstance();
        emailEt = findViewById(R.id.emailEt);
        passEt = findViewById(R.id.passwordEt);
        loginBtn = findViewById(R.id.loginBtn);
        gotoSignup = findViewById(R.id.goToSignupBtn);
        pb = findViewById(R.id.progressBar);

        loginBtn.setOnClickListener(v -> login());
        gotoSignup.setOnClickListener(v -> startActivity(new Intent(this, SignupActivity.class)));
    }

    void login() {
        String email = emailEt.getText().toString().trim();
        String pass = passEt.getText().toString().trim();
        if (email.isEmpty()) { emailEt.setError("Email"); return; }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) { emailEt.setError("Invalid"); return; }
        if (pass.length()<6) { passEt.setError("≥6 chars"); return; }
        pb.setVisibility(View.VISIBLE);
        mAuth.signInWithEmailAndPassword(email, pass).addOnCompleteListener(t-> {
            pb.setVisibility(View.GONE);
            if (t.isSuccessful()) startActivity(new Intent(this, DashboardActivity.class));
            else Toast.makeText(this,"Err: "+t.getException().getMessage(),Toast.LENGTH_LONG).show();
        });
    }
}
