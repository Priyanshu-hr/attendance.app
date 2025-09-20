package com.android.attendancemanagementsystem.admin;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import com.android.attendancemanagementsystem.R;
import com.android.attendancemanagementsystem.base.BaseActivity;
import com.android.attendancemanagementsystem.pojo.Admin;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.ValueEventListener;

public class AdminLoginActivity extends BaseActivity implements View.OnClickListener {
    EditText etEmail, etPassword;
    Button btLogin;
    TextView tvForget;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_login);
        getSupportActionBar().setTitle("Admin Login");

        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btLogin = findViewById(R.id.btLogin);
        tvForget = findViewById(R.id.tvForget);
        btLogin.setOnClickListener(this);
        tvForget.setOnClickListener(this);
    }

    @Override
    public void onClick(View view) {
        checkNetworkAndCall(() -> {
            if (view == tvForget)
                forgetPassword();
            else if (view == btLogin)
                loginAdmin();
        }, false);
    }

    void forgetPassword() {
        etEmail.setError(null);
        String email = etEmail.getText().toString().trim();
        if (email.isEmpty()) {
            etEmail.setError("Email Required");
            etEmail.requestFocus();
            return;
        }

        showProgressDialog();
        firebaseAuth.sendPasswordResetEmail(email).addOnCompleteListener(task -> {
            dismissProgressDialog();
            if (task.isSuccessful()) {
                showToast("Reset Password Link has been sent to your email Id");
                return;
            }
            showToast(task.getException().getMessage());
        });
    }

    void loginAdmin() {
        etEmail.setError(null);
        etPassword.setError(null);
        final String email = etEmail.getText().toString().trim();
        final String password = etPassword.getText().toString().trim();

        if (email.isEmpty()) {
            etEmail.setError("Email Required");
            etEmail.requestFocus();
            return;
        }

        if (password.isEmpty()) {
            etPassword.setError("Password Required");
            etPassword.requestFocus();
            return;
        }


        showProgressDialog();

        drAdmins.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                String adminEmail = "";
                for (DataSnapshot dataSnapshot1 : dataSnapshot.getChildren()) {
                    Admin admin = dataSnapshot1.getValue(Admin.class);
                    adminEmail = admin.getEmail();
                }
                if (adminEmail.equals(email)) {
                    firebaseAuth.signInWithEmailAndPassword(email, password).addOnCompleteListener(AdminLoginActivity.this, task -> {
                        dismissProgressDialog();
                        if (task.isSuccessful()) {
                            moveIntent(AdminHomeActivity.class, true);
                            return;
                        }
                        showToast(task.getException().getMessage());
                    });
                    return;
                }
                dismissProgressDialog();
                showToast("You Are Not the Admin");
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {
                dismissProgressDialog();
                showToast(databaseError.getMessage());
            }
        });
    }
}
