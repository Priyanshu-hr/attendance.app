package com.android.attendancemanagementsystem.teacher;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import com.android.attendancemanagementsystem.R;
import com.android.attendancemanagementsystem.base.BaseActivity;
import com.android.attendancemanagementsystem.pojo.Teacher;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;

public class TeacherLoginActivity extends BaseActivity implements View.OnClickListener {
    EditText etEmail, etPassword;
    TextView tvRegister, tvForget;
    Button btLogin;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_teacher_login);
        getSupportActionBar().setTitle("Login Teacher");
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btLogin = findViewById(R.id.btLogin);
        tvRegister = findViewById(R.id.tvRegister);
        tvForget = findViewById(R.id.tvForget);

        btLogin.setOnClickListener(this);
        tvRegister.setOnClickListener(this);
        tvForget.setOnClickListener(this);
    }

    @Override
    public void onClick(View view) {
        if (view == tvRegister)
            moveIntent(TeacherRegisterActivity.class, false);

        if (view == tvForget) {
            checkNetworkAndCall(() -> {
                forgetPassword();
            }, false);
        } else if (view == btLogin) {
            checkNetworkAndCall(() -> {
                loginTeacher();
            }, false);
        }
    }

    private void forgetPassword() {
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

    private void loginTeacher() {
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

        drTeachers.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                ArrayList<String> alTeachers = new ArrayList();
                ArrayList<Integer> alIsApproved = new ArrayList();
                for (DataSnapshot dataSnapshot1 : dataSnapshot.getChildren()) {
                    Teacher teacher = dataSnapshot1.getValue(Teacher.class);
                    alTeachers.add(teacher.getEmail());
                    alIsApproved.add(teacher.getApproved());
                }
                if (!alTeachers.contains(email)) {
                    dismissProgressDialog();
                    showToast("You Are Not the Registered Teacher");
                    return;
                }
                if (alIsApproved.get(alTeachers.indexOf(email)) == 0) {
                    dismissProgressDialog();
                    showToast("You Are Not Approved Yet By Admin");
                    return;
                }
                firebaseAuth.signInWithEmailAndPassword(email, password).addOnCompleteListener(TeacherLoginActivity.this, task -> {
                    dismissProgressDialog();
                    if (task.isSuccessful()) {
                        moveIntent(TeacherHomeActivity.class, true);
                        return;
                    }
                    showToast(task.getException().getMessage());
                });
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {
                dismissProgressDialog();
                showToast(databaseError.getMessage());
            }
        });
    }
}