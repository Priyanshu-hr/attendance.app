package com.android.attendancemanagementsystem.student;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Patterns;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import com.android.attendancemanagementsystem.R;
import com.android.attendancemanagementsystem.base.BaseActivity;
import com.android.attendancemanagementsystem.pojo.Student;
import com.google.firebase.database.DatabaseReference;

public class StudentProfileActivity extends BaseActivity implements View.OnClickListener {
    TextView tvName;
    EditText etEmail, etPhone, etPassword, etConfirm;
    Button btUpdateStudent;
    DatabaseReference databaseReference;

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        onBackPressed();
        return super.onOptionsItemSelected(item);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student_profile);

        getSupportActionBar().setTitle("Student Profile");
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        tvName = findViewById(R.id.tvName);
        etEmail = findViewById(R.id.etEmail);
        etPhone = findViewById(R.id.etPhone);
        etPassword = findViewById(R.id.etPassword);
        etConfirm = findViewById(R.id.etConfirmPassword);
        btUpdateStudent = findViewById(R.id.btUpdatestudent);

        btUpdateStudent.setOnClickListener(this);

        getStudentProfile();
    }

    void getStudentProfile() {
        SharedPreferences sp = getSharedPreferences("SharedPreferences", MODE_PRIVATE);
        databaseReference = firebaseDatabase.getReference(sp.getString("branchAndSemester", ""));
        getSupportActionBar().setTitle(sp.getString("name1", ""));
        etPassword.setText(sp.getString("password", ""));
        etConfirm.setText(sp.getString("password", ""));
        etPhone.setText(sp.getString("phone", ""));
        etEmail.setText(sp.getString("email", ""));
    }

    @Override
    public void onClick(View view) {
        if (view == btUpdateStudent) {
            checkNetworkAndCall(() -> {
                updateStudent();
            }, false);


        }
    }

    void updateStudent() {
        etEmail.setError(null);
        etPhone.setError(null);
        etPassword.setError(null);
        final String name = getSupportActionBar().getTitle().toString().trim();
        final String email = etEmail.getText().toString().trim();
        final String phone = etPhone.getText().toString().trim();
        final String password = etPassword.getText().toString().trim();
        String confirm = etConfirm.getText().toString().trim();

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


        showProgressDialog();

        databaseReference.child(name).setValue(new Student(name, email, phone, password)).addOnCompleteListener(task -> {
            dismissProgressDialog();
            if (task.isSuccessful()) {
                SharedPreferences sp = getSharedPreferences("SharedPreferences", MODE_PRIVATE);
                SharedPreferences.Editor ed = sp.edit();
                ed.putString("email", email);
                ed.putString("password", password);
                ed.putString("phone", phone);
                ed.putString("name1", name);
                ed.apply();
                showToast("Updated");
                return;
            }
            showToast(task.getException().getMessage());
            finish();
        });
    }
}