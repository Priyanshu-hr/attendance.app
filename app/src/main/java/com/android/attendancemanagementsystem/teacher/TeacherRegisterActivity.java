package com.android.attendancemanagementsystem.teacher;

import android.os.Bundle;
import android.util.Patterns;
import android.view.MenuItem;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;

import androidx.annotation.NonNull;

import com.android.attendancemanagementsystem.R;
import com.android.attendancemanagementsystem.base.BaseActivity;
import com.android.attendancemanagementsystem.home.HomeActivity;
import com.android.attendancemanagementsystem.pojo.Teacher;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;

public class TeacherRegisterActivity extends BaseActivity implements View.OnClickListener {
    EditText etName, etEmail, etPhone, etPassword, etConfirm;
    Button btRegister;
    Spinner spBranch;

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        onBackPressed();
        return super.onOptionsItemSelected(item);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_teacher_register);
        getSupportActionBar().setTitle("Register New Teacher");
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        etName = findViewById(R.id.etName);
        etEmail = findViewById(R.id.etEmail);
        etPhone = findViewById(R.id.etPhone);
        etPassword = findViewById(R.id.etPassword);
        etConfirm = findViewById(R.id.etConfirmPassword);
        btRegister = findViewById(R.id.btRegister);
        spBranch = findViewById(R.id.spBranch);

        ArrayAdapter adapter = new ArrayAdapter(this, android.R.layout.simple_list_item_1, branches);
        spBranch.setAdapter(adapter);

        btRegister.setOnClickListener(this);
    }

    @Override
    public void onClick(View view) {
        checkNetworkAndCall(() -> registerTeacher(), false);
    }

    private void registerTeacher() {
        etName.setError(null);
        etEmail.setError(null);
        etPhone.setError(null);
        etPassword.setError(null);
        etConfirm.setError(null);

        final String name = etName.getText().toString().trim();
        final String email = etEmail.getText().toString().trim();
        final String phone = etPhone.getText().toString().trim();
        final int branch = spBranch.getSelectedItemPosition();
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

        firebaseAuth.createUserWithEmailAndPassword(email, password).addOnCompleteListener(new OnCompleteListener<AuthResult>() {
            @Override
            public void onComplete(@NonNull Task<AuthResult> task) {
                if (task.isSuccessful()) {
                    Teacher teacher = new Teacher(name, email, phone, password, branch, 0);
                    drTeachers.child(firebaseAuth.getCurrentUser().getUid()).setValue(teacher).addOnCompleteListener(task1 -> {
                        dismissProgressDialog();
                        if (task1.isSuccessful()) {
                            showToast("Registration Successfull\nWait for the approval from Admin");
                            moveIntent(HomeActivity.class, true);
                            return;
                        }
                        showToast(task1.getException().getMessage());
                    });
                    return;
                }
                dismissProgressDialog();
                showToast(task.getException().getMessage());
            }
        });
    }
}
