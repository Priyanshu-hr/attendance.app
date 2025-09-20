package com.android.attendancemanagementsystem.teacher;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.ActionBar;
import androidx.cardview.widget.CardView;
import androidx.fragment.app.FragmentTransaction;

import com.android.attendancemanagementsystem.R;
import com.android.attendancemanagementsystem.base.BaseActivity;
import com.android.attendancemanagementsystem.home.HomeActivity;
import com.google.firebase.database.DatabaseReference;

public class TeacherHomeActivity extends BaseActivity implements ActionBar.TabListener {
    public static DatabaseReference databaseReference;
    public static String branchAndSemester;
    ListView lvSemesters;
    ActionBar actionBar;
    boolean doubleBackToExitPressedOnce = false;

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.admin_menu, menu);
        return super.onCreateOptionsMenu(menu);
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.profile)
            moveIntent(TeacherProfileActivity.class, false);
        else if (item.getItemId() == R.id.logout) {
            checkNetworkAndCall(() -> {
                logout();
            }, false);

        }
        return super.onOptionsItemSelected(item);
    }

    private void logout() {
        firebaseAuth.signOut();
        moveIntent(HomeActivity.class, true);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_teacher_home);

        lvSemesters = findViewById(R.id.lvSemesters);

        SemesterAdapter semesterAdapter = new SemesterAdapter(this, R.layout.row_semesters, semesters);
        lvSemesters.setAdapter(semesterAdapter);

        actionBar = getSupportActionBar();
        actionBar.setTitle(firebaseAuth.getCurrentUser().getEmail());
        actionBar.setNavigationMode(ActionBar.NAVIGATION_MODE_TABS);

        for (int i = 0; i < branches.length; i++)
            actionBar.addTab(actionBar.newTab().setText(branches[i]).setTabListener(this));
    }

    @Override
    public void onTabSelected(ActionBar.Tab tab, FragmentTransaction fragmentTransaction) {
    }

    @Override
    public void onTabUnselected(ActionBar.Tab tab, FragmentTransaction fragmentTransaction) {
    }

    @Override
    public void onTabReselected(ActionBar.Tab tab, FragmentTransaction fragmentTransaction) {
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

    private class SemesterAdapter extends ArrayAdapter {
        public SemesterAdapter(@NonNull Context context, int resource, @NonNull Object[] objects) {
            super(context, resource, objects);
        }

        @NonNull
        @Override
        public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
            View v = getLayoutInflater().inflate(R.layout.row_semesters, null);
            TextView tvSemester = v.findViewById(R.id.tvSemester);
            tvSemester.setText(semesters[position]);
            CardView cardView = v.findViewById(R.id.cardView);
            cardView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    Intent in = new Intent(TeacherHomeActivity.this, StudentsListActivity.class);
                    branchAndSemester = branches[actionBar.getSelectedNavigationIndex()] + " " + semesters[position];
                    databaseReference = firebaseDatabase.getReference(branchAndSemester);
                    startActivity(in);
                }
            });
            return v;
        }
    }
}
