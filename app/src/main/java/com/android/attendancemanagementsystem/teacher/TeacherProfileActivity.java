package com.android.attendancemanagementsystem.teacher;

import android.os.Bundle;
import android.util.Patterns;
import android.view.MenuItem;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;

import com.android.attendancemanagementsystem.R;
import com.android.attendancemanagementsystem.base.BaseActivity;
import com.android.attendancemanagementsystem.pojo.Teacher;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.ValueEventListener;

public class TeacherProfileActivity extends BaseActivity implements View.OnClickListener {
    EditText etName, etEmail, etPhone, etPassword, etConfirm;
    Button btRegister;
    Spinner spBranch;
    String password1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_teacher_profile);

        getSupportActionBar().setTitle("Teacher Profile");
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        etName = findViewById(R.id.etName);
        etEmail = findViewById(R.id.etEmail);
        etPhone = findViewById(R.id.etPhone);
        etPassword = findViewById(R.id.etPassword);
        etConfirm = findViewById(R.id.etConfirmPassword);
        btRegister = findViewById(R.id.btRegister);
        btRegister.setText("Update Profile");
        spBranch = findViewById(R.id.spBranch);

        ArrayAdapter adapter = new ArrayAdapter(this, android.R.layout.simple_list_item_1, branches);
        spBranch.setAdapter(adapter);
        btRegister.setOnClickListener(this);
        checkNetworkAndCall(() -> {
            getTeacherProfile();
        }, true);
    }

    private void getTeacherProfile() {

        showProgressDialog();

        drTeachers.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                for (DataSnapshot dataSnapshot1 : dataSnapshot.getChildren()) {
                    if (dataSnapshot1.getKey().equals(firebaseAuth.getUid())) {
                        Teacher teacher = dataSnapshot1.getValue(Teacher.class);
                        getSupportActionBar().setTitle(teacher.getName());
                        etName.setText(teacher.getName());
                        etEmail.setText(teacher.getEmail());
                        etPhone.setText(teacher.getPhone());
                        spBranch.setSelection(teacher.getBranch());
                        password1 = teacher.getPassword();
                    }
                }
                dismissProgressDialog();
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {
                dismissProgressDialog();
                showToast(databaseError.getMessage());
                finish();
            }
        });
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home)
            onBackPressed();
        return super.onOptionsItemSelected(item);
    }

    @Override
    public void onClick(View view) {
        checkNetworkAndCall(() -> {
            updateTeacherProfile();
        }, false);
    }

    private void updateTeacherProfile() {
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

        if (!password.equals(confirm)) {
            etConfirm.setError("Password Mismatch");
            etConfirm.requestFocus();
            return;
        }
        if (!password.equals(""))
            password1 = password;


        showProgressDialog();

        drTeachers.child(firebaseAuth.getUid()).removeValue().addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                firebaseAuth.getCurrentUser().delete().addOnCompleteListener(task12 -> {
                    if (task12.isSuccessful()) {
                        firebaseAuth.createUserWithEmailAndPassword(email, password1).addOnCompleteListener(task1 -> {
                            if (task1.isSuccessful()) {
                                Teacher teacher = new Teacher(name, email, phone, password, branch, 1);
                                drTeachers.child(firebaseAuth.getCurrentUser().getUid()).setValue(teacher).addOnCompleteListener(task11 -> {
                                    dismissProgressDialog();
                                    if (task11.isSuccessful()) {
                                        showToast("Profile Updated Successfully");
                                        return;
                                    }
                                    dismissProgressDialog();
                                    showToast(task11.getException().getMessage());
                                });
                                return;
                            }
                            dismissProgressDialog();
                            showToast(task1.getException().getMessage());
                        });
                        return;
                    }
                    dismissProgressDialog();
                    showToast(task12.getException().getMessage());
                });
                return;
            }
            dismissProgressDialog();
            showToast(task.getException().getMessage());
        });

    }
}