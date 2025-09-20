package com.android.attendancemanagementsystem.admin;

import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;

import com.android.attendancemanagementsystem.R;
import com.android.attendancemanagementsystem.base.BaseActivity;
import com.android.attendancemanagementsystem.pojo.Admin;

public class AdminRegisterActivity extends BaseActivity implements View.OnClickListener {
    EditText etName, etEmail, etPhone, etPassword, etConfirm;
    Button btRegister;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_register);
        getSupportActionBar().setTitle("New Admin Register");

        etName = findViewById(R.id.etName);
        etEmail = findViewById(R.id.etEmail);
        etPhone = findViewById(R.id.etPhone);
        etPassword = findViewById(R.id.etPassword);
        etConfirm = findViewById(R.id.etConfirmPassword);
        btRegister = findViewById(R.id.btRegister);

        btRegister.setOnClickListener(this);
    }

    @Override
    public void onClick(View view) {
        checkNetworkAndCall(() -> {
            registerAdmin();
        }, false);

    }

    private void registerAdmin() {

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

        if (email.isEmpty()) {
            etEmail.setError("Email Required");
            etEmail.requestFocus();
            return;
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.setError("Email Invalid");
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

        firebaseAuth.createUserWithEmailAndPassword(email, password).addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                Admin admin = new Admin(name, email, phone, password);
                drAdmins.child(firebaseAuth.getCurrentUser().getUid()).setValue(admin).addOnCompleteListener(task1 -> {
                    dismissProgressDialog();
                    if (task1.isSuccessful()) {
                        showToast("Registration Successful");
                        moveIntent(AdminHomeActivity.class, true);
                        return;
                    }
                    showToast(task1.getException().getMessage());
                });
                return;
            }
            dismissProgressDialog();
            showToast(task.getException().getMessage());
        });
    }
}
