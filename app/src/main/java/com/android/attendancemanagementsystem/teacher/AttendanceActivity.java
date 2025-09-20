package com.android.attendancemanagementsystem.teacher;

import android.content.Context;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuInflater;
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
import com.android.attendancemanagementsystem.pojo.Attendance;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.ValueEventListener;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;

import devs.mulham.horizontalcalendar.HorizontalCalendar;
import devs.mulham.horizontalcalendar.utils.HorizontalCalendarListener;

public class AttendanceActivity extends BaseActivity implements View.OnClickListener {
    ListView lvStudents;
    TextView btUpdateAttendance;
    ArrayList alStudentNames;
    DatabaseReference databaseReference;
    String selectedDate;
    ArrayList alAttendance;
    HorizontalCalendar horizontalCalendar;

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        new MenuInflater(this).inflate(R.menu.attendance_menu, menu);
        return super.onCreateOptionsMenu(menu);
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home)
            onBackPressed();
        if (item.getItemId() == R.id.today)
            horizontalCalendar.goToday(true);
        return super.onOptionsItemSelected(item);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_attendance);

        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setTitle(TeacherHomeActivity.branchAndSemester);

        lvStudents = findViewById(R.id.lvStudents);
        btUpdateAttendance = findViewById(R.id.btUpdateAttendance);
        btUpdateAttendance.setOnClickListener(this);
        btUpdateAttendance.setBackgroundColor(Color.GRAY);
        btUpdateAttendance.setClickable(false);

        alStudentNames = getIntent().getParcelableArrayListExtra("alStudentNames");

        blankAttendanceList();

        setDatePicker();

        selectedDate = new SimpleDateFormat("d-M-yyyy").format(new Date());
        databaseReference = firebaseDatabase.getReference(TeacherHomeActivity.branchAndSemester + " " + selectedDate);
        getAttendance(databaseReference);
    }

    void blankAttendanceList() {
        alAttendance = new ArrayList();
        for (int k = 0; k < alStudentNames.size(); k++)
            alAttendance.add("");
    }

    void getAttendance(final DatabaseReference databaseReference) {
        checkNetworkAndCall(() -> {
            showProgressDialog();
            databaseReference.addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                    if (!dataSnapshot.exists()) {
                        showToast("Attendance Not Taken");
                        alStudentNames = StudentsListActivity.alStudentNames;
                        blankAttendanceList();
                    } else {
                        showToast("Attendance Already Taken");
                        alStudentNames = new ArrayList();
                        alAttendance = new ArrayList();
                        for (DataSnapshot dataSnapshot1 : dataSnapshot.getChildren()) {
                            alStudentNames.add(dataSnapshot1.getKey());
                            Attendance attendance = dataSnapshot1.getValue(Attendance.class);
                            alAttendance.add(attendance.getAttendance());
                        }
                    }
                    CustomListAdapter customListAdapter = new CustomListAdapter(AttendanceActivity.this, R.layout.row_attendance, new String[alStudentNames.size()]);
                    lvStudents.setAdapter(customListAdapter);
                    dismissProgressDialog();
                }

                @Override
                public void onCancelled(@NonNull DatabaseError databaseError) {
                    showToast(databaseError.getMessage());
                    dismissProgressDialog();
                }
            });
        }, true);
    }

    private void setDatePicker() {
        /* starts before 1 month from now */
        Calendar startDate = Calendar.getInstance();
        startDate.set(startDate.get(Calendar.YEAR), Calendar.JANUARY, 1);

        horizontalCalendar = new HorizontalCalendar.Builder(this, R.id.datePicker)
                .range(startDate, Calendar.getInstance())
                .datesNumberOnScreen(5)
                .defaultSelectedDate(Calendar.getInstance())
                .build();
        horizontalCalendar.setElevation(10f);

        horizontalCalendar.setCalendarListener(new HorizontalCalendarListener() {
            @Override
            public void onDateSelected(Calendar date, int position) {
                showProgressDialog();
                btUpdateAttendance.setBackgroundColor(Color.GRAY);
                btUpdateAttendance.setClickable(false);
                selectedDate = date.get(Calendar.DAY_OF_MONTH) + "-" + (1 + date.get(Calendar.MONTH)) + "-" + date.get(Calendar.YEAR);
                databaseReference = firebaseDatabase.getReference(TeacherHomeActivity.branchAndSemester + " " + selectedDate);
                getAttendance(databaseReference);
            }
        });
    }

    @Override
    public void onClick(View view) {
        checkNetworkAndCall(() -> {
            showProgressDialog();
            for (int y = 0; y < alStudentNames.size(); y++) {
                Attendance attendance = new Attendance(alAttendance.get(y).toString());
                final int finalY = y;
                DatabaseReference drStudent = firebaseDatabase.getReference(alStudentNames.get(y).toString() + " " + TeacherHomeActivity.branchAndSemester);
                drStudent.child(selectedDate).setValue(attendance);
                databaseReference.child(alStudentNames.get(y).toString()).setValue(attendance).addOnCompleteListener(task -> {
                    if (finalY == alStudentNames.size() - 1) {
                        dismissProgressDialog();
                        btUpdateAttendance.setBackgroundColor(Color.GRAY);
                        btUpdateAttendance.setClickable(false);
                        showToast("Attendance Updated");
                    }
                });
            }
        }, false);


    }

    private class CustomListAdapter extends ArrayAdapter {

        public CustomListAdapter(@NonNull Context context, int resource, @NonNull Object[] objects) {
            super(context, resource, objects);
        }

        @Override
        public View getView(final int position, @Nullable View convertView, @NonNull ViewGroup parent) {
            View view = getLayoutInflater().inflate(R.layout.row_attendance, null);
            TextView tvStudentName = view.findViewById(R.id.tvStudentName);
            tvStudentName.setText(alStudentNames.get(position).toString());
            RadioGroup rgAttendance = view.findViewById(R.id.rgAttendance);

            if (alAttendance.get(position).equals("Present"))
                rgAttendance.check(R.id.rbPresnt);
            else if (alAttendance.get(position).equals("Absent"))
                rgAttendance.check(R.id.rbAbsent);

            rgAttendance.setOnCheckedChangeListener((radioGroup, i) -> {
                btUpdateAttendance.setBackgroundColor(getResources().getColor(R.color.colorPrimaryDark));
                btUpdateAttendance.setClickable(true);
                if (i == R.id.rbPresnt)
                    alAttendance.set(position, "Present");
                else if (i == R.id.rbAbsent)
                    alAttendance.set(position, "Absent");
            });
            return view;
        }
    }
}
