package com.android.attendancemanagementsystem.teacher;

import android.Manifest;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;

import com.android.attendancemanagementsystem.R;
import com.android.attendancemanagementsystem.base.BaseActivity;
import com.android.attendancemanagementsystem.pojo.Student;
import com.android.attendancemanagementsystem.student.StudentProfileActivity;
import com.android.attendancemanagementsystem.student.StudentRegisterActivity;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.snackbar.Snackbar;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;

public class StudentsListActivity extends BaseActivity implements View.OnClickListener {

    public static ArrayList alStudentNames;
    ListView lvStudentsList;
    FloatingActionButton fabAddStudent;
    ArrayList alStudentEmails, alStudentPhones;
    ArrayList<Student> alStudents;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_students_list);

        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        lvStudentsList = findViewById(R.id.lvStudentsList);
        fabAddStudent = findViewById(R.id.fabAddStudent);

        getSupportActionBar().setTitle(TeacherHomeActivity.branchAndSemester);

        fabAddStudent.setOnClickListener(this);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        MenuInflater inflater = getMenuInflater();
        inflater.inflate(R.menu.teachers_menu, menu);
        return super.onCreateOptionsMenu(menu);
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home)
            onBackPressed();
        if (item.getItemId() == R.id.attendance) {
            if (alStudentNames.size() == 0) {
                showToast("No Student Registered");
            } else {
                Intent intent = new Intent(this, AttendanceActivity.class);
                intent.putExtra("alStudentNames", alStudentNames);
                startActivity(intent);
            }
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    protected void onResume() {
        super.onResume();
        getAllStudents();
    }

    private void getAllStudents() {
        checkNetworkAndCall(() -> {

            showProgressDialog();

            alStudentNames = new ArrayList();
            alStudentEmails = new ArrayList();
            alStudentPhones = new ArrayList();

            TeacherHomeActivity.databaseReference.addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                    alStudents = new ArrayList();
                    for (DataSnapshot ds : dataSnapshot.getChildren()) {
                        Student student = ds.getValue(Student.class);
                        alStudents.add(student);
                        alStudentNames.add(student.getName());
                        alStudentEmails.add(student.getEmail());
                        alStudentPhones.add(student.getPhone());
                    }
                    dismissProgressDialog();
                    CustomListAdapter customListAdapter1 = new CustomListAdapter(StudentsListActivity.this, 1, new String[alStudentNames.size()]);
                    lvStudentsList.setAdapter(customListAdapter1);
                }

                @Override
                public void onCancelled(@NonNull DatabaseError databaseError) {
                    showToast(databaseError.getMessage());
                    finish();
                }
            });
        }, true);

    }

    private void deleteStudent(int i) {

        showProgressDialog();

        TeacherHomeActivity.databaseReference.child(alStudentNames.get(i).toString()).removeValue().addOnCompleteListener(task -> {
            dismissProgressDialog();
            if (task.isSuccessful()) {
                getAllStudents();
                return;
            }
            showToast(task.getException().getLocalizedMessage());
        });
    }

    @Override
    protected void onPause() {
        super.onPause();

    }

    @Override
    public void onClick(View view) {
        Intent in = new Intent(this, StudentRegisterActivity.class);
        in.putExtra("alStudentNames", alStudentNames);
        startActivity(in);
    }

    private class CustomListAdapter extends ArrayAdapter {

        public CustomListAdapter(Context context, int resource, Object[] objects) {
            super(context, resource, objects);
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            View view = getLayoutInflater().inflate(R.layout.row_teachers_list, null);
            TextView tvName, tvEmail, tvBranch, tvPhone;
            LinearLayout llCall, llSms, llMail;
            CardView cdTeachers;
            cdTeachers = view.findViewById(R.id.cdTeachers);
            llCall = view.findViewById(R.id.llCall);
            llSms = view.findViewById(R.id.llSms);
            llMail = view.findViewById(R.id.llMail);
            tvName = view.findViewById(R.id.tvName);
            tvEmail = view.findViewById(R.id.tvEmail);
            tvPhone = view.findViewById(R.id.tvPhone);
            tvBranch = view.findViewById(R.id.tvBranch);
            tvBranch.getBackground().setTint(Color.RED);
            tvBranch.setText("Delete");

            tvName.setText(position + 1 + ". " + alStudentNames.get(position).toString());
            tvEmail.setText(alStudentEmails.get(position).toString());
            tvPhone.setText(alStudentPhones.get(position).toString());

            tvBranch.setOnClickListener(view13 -> Snackbar.make(findViewById(R.id.cLayout), "Do You want to delete " + alStudentNames.get(position), Snackbar.LENGTH_SHORT).setAction("Delete", view14 -> checkNetworkAndCall(() -> deleteStudent(position), false)).show());

            cdTeachers.setOnClickListener(view12 -> {
                SharedPreferences sp = getSharedPreferences("SharedPreferences", MODE_PRIVATE);
                SharedPreferences.Editor ed = sp.edit();
                ed.putString("branchAndSemester", TeacherHomeActivity.branchAndSemester);
                ed.putString("email", alStudents.get(position).getEmail());
                ed.putString("password", alStudents.get(position).getPassword());
                ed.putString("phone", alStudents.get(position).getPhone());
                ed.putString("name1", alStudents.get(position).getName());
                ed.apply();
                moveIntent(StudentProfileActivity.class, false);
            });

            llCall.setOnClickListener(view1 -> checkPermissionAndCall(Manifest.permission.CALL_PHONE, false, () -> {
                String number = tvPhone.getText().toString();
                Intent callIntent = new Intent(Intent.ACTION_CALL, Uri.parse("tel:" + number));
                startActivity(callIntent);
            }));

            llSms.setOnClickListener(view1 -> {
                String number = tvPhone.getText().toString();
                Intent callIntent = new Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:" + number));
                startActivity(callIntent);
            });

            llMail.setOnClickListener(view1 -> {
                String mailId = tvEmail.getText().toString();
                Intent callIntent = new Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:" + mailId));
                startActivity(callIntent);
            });

            return view;
        }
    }
}
