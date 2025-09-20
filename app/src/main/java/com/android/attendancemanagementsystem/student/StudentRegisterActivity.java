package com.android.attendancemanagementsystem.student;

import android.Manifest;
import android.os.Bundle;
import android.util.Patterns;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;

import com.android.attendancemanagementsystem.R;
import com.android.attendancemanagementsystem.base.BaseActivity;
import com.android.attendancemanagementsystem.pojo.Student;
import com.android.attendancemanagementsystem.teacher.TeacherHomeActivity;

import java.util.ArrayList;

public class StudentRegisterActivity extends BaseActivity implements View.OnClickListener {
    EditText etName, etEmail, etPhone, etPassword, etConfirm;
    Button btRegister;
    ArrayList alNames;

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        onBackPressed();
        return super.onOptionsItemSelected(item);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student_register);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        etName = findViewById(R.id.etName);
        etEmail = findViewById(R.id.etEmail);
        etPhone = findViewById(R.id.etPhone);
        etPassword = findViewById(R.id.etPassword);
        etConfirm = findViewById(R.id.etConfirmPassword);
        btRegister = findViewById(R.id.btRegister);

        alNames = getIntent().getParcelableArrayListExtra("alStudentNames");

        getSupportActionBar().setTitle(TeacherHomeActivity.branchAndSemester);
        btRegister.setOnClickListener(this);
    }

    @Override
    public void onClick(View view) {
        checkNetworkAndCall(() -> {
            registerStudent();
        }, false);


    }

    void registerStudent() {
        etName.setError(null);
        etEmail.setError(null);
        etPhone.setError(null);
        etPassword.setError(null);
        etConfirm.setError(null);
        final String name = etName.getText().toString().trim();
        final String email = etEmail.getText().toString().trim();
        final String phone = etPhone.getText().toString().trim();
        final String password = etPassword.getText().toString().trim();
        String confirm = etConfirm.getText().toString().trim();

        if (name.isEmpty()) {
            etName.setError("Name Required");
            etName.requestFocus();
            return;
        }

        if (!name.matches("^[a-zA-Z ]+$")) {
            etName.setError("Invalid Name");
            etName.requestFocus();
            return;
        }

        if (alNames.contains(name)) {
            etName.setError("Name Already Exists");
            etName.requestFocus();
            return;
        }

        if (email.isEmpty()) {
            etEmail.setError("Email Required");
            etEmail.requestFocus();
            return;
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.setError("Invalid Email");
            etEmail.requestFocus();
            return;
        }

        if (phone.isEmpty()) {
            etPhone.setError("Phone Required");
            etPhone.requestFocus();
            return;
        }

        if (!Patterns.PHONE.matcher(phone).matches()) {
            etPhone.setError("Invalid Phone");
            etPhone.requestFocus();
            return;
        }

        if (password.isEmpty()) {
            etPassword.setError("Password Required");
            etPassword.requestFocus();
            return;
        }

        if (confirm.isEmpty()) {
            etConfirm.setError("Confirmation Required");
            etConfirm.requestFocus();
            return;
        }

        if (!password.equals(confirm)) {
            etConfirm.setError("Password Mismatch");
            etConfirm.requestFocus();
            return;
        }


        checkPermissionAndCall(Manifest.permission.SEND_SMS, false, () -> {
            showProgressDialog();
            TeacherHomeActivity.databaseReference.child(name).setValue(new Student(name, email, phone, password)).addOnCompleteListener(task -> {
                dismissProgressDialog();
                if (task.isSuccessful()) {
                    showToast(name + " Added Successfully");
                    sendSMS(StudentRegisterActivity.this, phone, "New Login Password is generated for Your Account by " + firebaseAuth.getCurrentUser().getEmail() + "\n\nName : " + name + "\nEmail : " + email + "\nPassword : " + password);
                    finish();
                    return;
                }
                dismissProgressDialog();
                showToast(task.getException().getMessage());
            });
        });
    }
}
