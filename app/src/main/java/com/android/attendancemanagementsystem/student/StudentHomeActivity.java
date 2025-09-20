package com.android.attendancemanagementsystem.student;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.RadioGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.android.attendancemanagementsystem.R;
import com.android.attendancemanagementsystem.base.BaseActivity;
import com.android.attendancemanagementsystem.home.HomeActivity;
import com.android.attendancemanagementsystem.pojo.Attendance;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.ValueEventListener;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;

public class StudentHomeActivity extends BaseActivity {

    ListView lvAttendance;
    HashMap<Long, String> hashMap;
    ArrayList<Long> alDates;
    ArrayList alAttendance;
    boolean doubleBackToExitPressedOnce = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student_home);
        lvAttendance = findViewById(R.id.lvAttendance);
        SharedPreferences sp = getSharedPreferences("SharedPreferences", MODE_PRIVATE);
        getSupportActionBar().setTitle("Attendance");
        DatabaseReference drStudent = firebaseDatabase.getReference(sp.getString("name", "") + " " + sp.getString("branchAndSemester", ""));
        checkNetworkAndCall(() -> {
            getAttendance(drStudent);
        }, true);
    }

    private void getAttendance(DatabaseReference drStudent) {
        showProgressDialog();
        drStudent.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                hashMap = new HashMap();
                for (DataSnapshot ds : dataSnapshot.getChildren()) {
                    try {
                        hashMap.put(new SimpleDateFormat("d-M-yyyy").parse(ds.getKey()).getTime(), ds.getValue(Attendance.class).getAttendance());
                    } catch (ParseException e) {
                        e.printStackTrace();
                    }
                }
                dismissProgressDialog();
                sort(hashMap);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                dismissProgressDialog();
                showToast(databaseError.getMessage());
                finish();
            }
        });

    }

    private void sort(HashMap<Long, String> hashMap) {
        ArrayList<Long> sortedKeys = new ArrayList(hashMap.keySet());

        Collections.sort(sortedKeys);
        alDates = new ArrayList();
        alAttendance = new ArrayList();
        for (Long x : sortedKeys) {
            alDates.add(x);
            alAttendance.add(hashMap.get(x));
        }
        CustomListAdapter customListAdapter = new CustomListAdapter(StudentHomeActivity.this, R.layout.row_attendance, new String[alDates.size()]);
        lvAttendance.setAdapter(customListAdapter);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.admin_menu, menu);
        return super.onCreateOptionsMenu(menu);
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.profile)
            moveIntent(StudentProfileActivity.class, false);
        else if (item.getItemId() == R.id.logout) {
            logout();
        }
        return super.onOptionsItemSelected(item);
    }

    void logout() {
        SharedPreferences sp = getSharedPreferences("SharedPreferences", MODE_PRIVATE);
        sp.edit().clear().apply();
        moveIntent(HomeActivity.class, true);
    }

    @Override
    public void onBackPressed() {
        if (doubleBackToExitPressedOnce) {
            super.onBackPressed();
            return;
        }
        doubleBackToExitPressedOnce = true;
        showSnackBar("Press Back Again to Exit");
        new Handler().postDelayed(() ->
                doubleBackToExitPressedOnce = false, 2000);
    }

    class CustomListAdapter extends ArrayAdapter {

        public CustomListAdapter(@NonNull Context context, int resource, @NonNull Object[] objects) {
            super(context, resource, objects);
        }

        @Override
        public View getView(final int position, @Nullable View convertView, @NonNull ViewGroup parent) {
            View view = getLayoutInflater().inflate(R.layout.row_attendance, null);
            TextView tvDate = view.findViewById(R.id.tvStudentName);
            tvDate.setText(new SimpleDateFormat("MMM dd, yyyy").format(new Date(Long.parseLong(alDates.get(position).toString()))));
            RadioGroup rgAttendance = view.findViewById(R.id.rgAttendance);

            if (alAttendance.get(position).equals("Present"))
                rgAttendance.check(R.id.rbPresnt);
            else if (alAttendance.get(position).equals("Absent"))
                rgAttendance.check(R.id.rbAbsent);
            int id = rgAttendance.getCheckedRadioButtonId();
            rgAttendance.setOnCheckedChangeListener((radioGroup, i) -> {
                showToast("Please contact your teacher to update attendance");
                rgAttendance.check(id);
            });
            return view;
        }
    }
}