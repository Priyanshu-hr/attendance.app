package com.android.attendancemanagementsystem.student;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;

import androidx.annotation.NonNull;

import com.android.attendancemanagementsystem.R;
import com.android.attendancemanagementsystem.base.BaseActivity;
import com.android.attendancemanagementsystem.pojo.Student;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;

public class StudentLoginActivity extends BaseActivity implements View.OnClickListener {
    EditText etName, etPassword;
    Spinner spBranch, spSemester;
    Button btLogin;
    ArrayList alStudentNames, alStudentEmails, alStudentPasswords, alStudentPhones;
    String branchAndSemester;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student_login);

        getSupportActionBar().setTitle("Student Login");
        etName = findViewById(R.id.etName);
        etPassword = findViewById(R.id.etPassword);
        btLogin = findViewById(R.id.btLogin);
        btLogin.setOnClickListener(this);
        spBranch = findViewById(R.id.spBranch);
        spSemester = findViewById(R.id.spSemester);

        ArrayAdapter adapter = new ArrayAdapter(this, android.R.layout.simple_list_item_1, branches);
        spBranch.setAdapter(adapter);

        adapter = new ArrayAdapter(this, android.R.layout.simple_list_item_1, semesters);
        spSemester.setAdapter(adapter);
    }

    @Override
    public void onClick(View view) {
        checkNetworkAndCall(() -> {
            loginStudent();
        }, false);


    }

    private void loginStudent() {
        etName.setError(null);
        etPassword.setError(null);
        final String name = etName.getText().toString().trim();
        final String password = etPassword.getText().toString().trim();
        if (name.isEmpty()) {
            etName.setError("Name Required");
            etName.requestFocus();
            return;
        }


        showProgressDialog();

        alStudentNames = new ArrayList();
        alStudentEmails = new ArrayList();
        alStudentPasswords = new ArrayList();
        alStudentPhones = new ArrayList();

        branchAndSemester = branches[spBranch.getSelectedItemPosition()] + " " + semesters[spSemester.getSelectedItemPosition()];
        DatabaseReference databaseReference = firebaseDatabase.getReference(branchAndSemester);
        databaseReference.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                for (DataSnapshot ds : dataSnapshot.getChildren()) {
                    Student student = ds.getValue(Student.class);
                    alStudentNames.add(student.getName());
                    alStudentEmails.add(student.getEmail());
                    alStudentPhones.add(student.getPhone());
                    alStudentPasswords.add(student.getPassword());
                }

                dismissProgressDialog();

                if (indexOf(name, alStudentNames) == -1) {
                    etName.setError("Name Not Registered");
                    etName.requestFocus();
                    return;
                }

                if (password.isEmpty()) {
                    etPassword.setError("Password Required");
                    etPassword.requestFocus();
                    return;
                }

                if (!alStudentPasswords.get(indexOf(name, alStudentNames)).equals(password)) {
                    etPassword.setError("Incorrect Password Entered");
                    etPassword.requestFocus();
                    return;
                }
                SharedPreferences sp = getSharedPreferences("SharedPreferences", MODE_PRIVATE);
                SharedPreferences.Editor ed = sp.edit();
                ed.putString("branchAndSemester", branchAndSemester);
                ed.putString("email", alStudentEmails.get(alStudentPasswords.indexOf(password)).toString());
                ed.putString("password", password);
                ed.putString("phone", alStudentPhones.get(alStudentPasswords.indexOf(password)).toString());
                ed.putString("name", alStudentNames.get(alStudentPasswords.indexOf(password)).toString());
                ed.commit();
                moveIntent(StudentHomeActivity.class, true);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                showToast(databaseError.getMessage());
                finish();
            }
        });
    }

    int indexOf(String string, ArrayList arrayList) {
        for (int h = 0; h < arrayList.size(); h++) {
            if (arrayList.get(h).toString().equalsIgnoreCase(string))
                return h;
        }
        return -1;
    }
}