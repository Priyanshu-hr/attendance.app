package com.android.attendancemanagementsystem.home;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;

import androidx.cardview.widget.CardView;

import com.android.attendancemanagementsystem.R;
import com.android.attendancemanagementsystem.admin.AdminHomeActivity;
import com.android.attendancemanagementsystem.admin.AdminLoginActivity;
import com.android.attendancemanagementsystem.admin.AdminRegisterActivity;
import com.android.attendancemanagementsystem.base.BaseActivity;
import com.android.attendancemanagementsystem.info.InfoActivity;
import com.android.attendancemanagementsystem.pojo.Admin;
import com.android.attendancemanagementsystem.pojo.Teacher;
import com.android.attendancemanagementsystem.student.StudentHomeActivity;
import com.android.attendancemanagementsystem.student.StudentLoginActivity;
import com.android.attendancemanagementsystem.teacher.TeacherHomeActivity;
import com.android.attendancemanagementsystem.teacher.TeacherLoginActivity;
import com.android.attendancemanagementsystem.teacher.TeacherRegisterActivity;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;

public class HomeActivity extends BaseActivity implements View.OnClickListener {
    CardView btAdmin, btTeacher, btStudent;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);
        getSupportActionBar().setTitle("Welcome To Smart Attendance");
        btAdmin = findViewById(R.id.btAdmin);
        btTeacher = findViewById(R.id.btTeacher);
        btStudent = findViewById(R.id.btStudent);
        btAdmin.setOnClickListener(this);
        btTeacher.setOnClickListener(this);
        btStudent.setOnClickListener(this);
    }

    @Override
    public void onClick(View view) {
        if (view == btAdmin) {
            checkNetworkAndCall(() -> getAdminDetails(), false);

        } else if (view == btTeacher) {
            checkNetworkAndCall(() -> getTeacherDetails(), false);
        } else if (view == btStudent) {
            SharedPreferences sp = getSharedPreferences("SharedPreferences", MODE_PRIVATE);
            if (sp.getString("name", "").equals(""))
                moveIntent(StudentLoginActivity.class, true);
            else
                moveIntent(StudentHomeActivity.class, true);
        }
    }

    void getAdminDetails() {

        showProgressDialog();
        drAdmins.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                if (dataSnapshot.exists()) {
                    String adminEmail = "";
                    for (DataSnapshot dataSnapshot1 : dataSnapshot.getChildren()) {
                        Admin admin = dataSnapshot1.getValue(Admin.class);
                        adminEmail = admin.getEmail();
                    }
                    dismissProgressDialog();
                    if (firebaseAuth.getCurrentUser() == null)
                        moveIntent(AdminLoginActivity.class, true);
                    else if (firebaseAuth.getCurrentUser().getEmail().equals(adminEmail))
                        moveIntent(AdminHomeActivity.class, true);
                    else
                        moveIntent(AdminLoginActivity.class, true);
                    return;
                }
                dismissProgressDialog();
                moveIntent(AdminRegisterActivity.class, true);
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {
                dismissProgressDialog();
                showToast(databaseError.getMessage());
            }
        });
    }

    void getTeacherDetails() {

        showProgressDialog();
        drTeachers.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                if (dataSnapshot.exists()) {
                    ArrayList alTeachers = new ArrayList();
                    ArrayList<Integer> alIsApproved = new ArrayList();
                    for (DataSnapshot dataSnapshot1 : dataSnapshot.getChildren()) {
                        Teacher teacher = dataSnapshot1.getValue(Teacher.class);
                        alTeachers.add(teacher.getEmail());
                        alIsApproved.add(teacher.getApproved());
                    }
                    dismissProgressDialog();
                    if (firebaseAuth.getCurrentUser() == null)
                        moveIntent(TeacherLoginActivity.class, true);
                    else if (alTeachers.contains(firebaseAuth.getCurrentUser().getEmail()) && alIsApproved.get(alTeachers.indexOf(firebaseAuth.getCurrentUser().getEmail())) == 1)
                        moveIntent(TeacherHomeActivity.class, true);
                    else
                        moveIntent(TeacherLoginActivity.class, true);
                    return;
                }
                dismissProgressDialog();
                moveIntent(TeacherRegisterActivity.class, true);
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {
                dismissProgressDialog();
                showToast(databaseError.getMessage());
            }
        });
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        return super.onCreateOptionsMenu(menu);
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.info)
            moveIntent(InfoActivity.class, false);


        return super.onOptionsItemSelected(item);
    }
}
