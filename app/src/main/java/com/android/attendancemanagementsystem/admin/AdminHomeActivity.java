package com.android.attendancemanagementsystem.admin;

import android.Manifest;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBar;
import androidx.cardview.widget.CardView;
import androidx.fragment.app.FragmentTransaction;
import androidx.viewpager.widget.PagerAdapter;
import androidx.viewpager.widget.ViewPager;

import com.android.attendancemanagementsystem.R;
import com.android.attendancemanagementsystem.base.BaseActivity;
import com.android.attendancemanagementsystem.home.HomeActivity;
import com.android.attendancemanagementsystem.pojo.Teacher;
import com.google.android.material.snackbar.Snackbar;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;

public class AdminHomeActivity extends BaseActivity implements ActionBar.TabListener, ViewPager.OnPageChangeListener {
    ListView lvApproved, lvRequests;
    ViewPager vpTeachers;
    ArrayList alAppNames, alAppEmails, alAppBranch, alAppKeys, alReNames, alReEmails, alReBranch, alReKeys, alAppPhones, alRePhones;
    int appCount, reCount;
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
            moveIntent(AdminProfileActivity.class, false);
        else if (item.getItemId() == R.id.logout) {
            checkNetworkAndCall(this::logout, false);
        }
        return super.onOptionsItemSelected(item);
    }

    void logout() {
        firebaseAuth.signOut();
        moveIntent(HomeActivity.class, true);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_home);

        vpTeachers = findViewById(R.id.vpTeachers);
        lvApproved = findViewById(R.id.lvApproved);
        lvRequests = findViewById(R.id.lvRequests);
        vpTeachers.setOffscreenPageLimit(vpTeachers.getChildCount() - 1);

        ViewPagerAdapter viewPagerAdapter = new ViewPagerAdapter();
        vpTeachers.setAdapter(viewPagerAdapter);

        actionBar = getSupportActionBar();
        actionBar.setTitle("Teachers List");
        actionBar.setNavigationMode(ActionBar.NAVIGATION_MODE_TABS);
        actionBar.addTab(actionBar.newTab().setText("Approved").setTabListener(this));
        actionBar.addTab(actionBar.newTab().setText("Requests").setTabListener(this));
        vpTeachers.setOnPageChangeListener(this);
        showToast("Welcome " + firebaseAuth.getCurrentUser().getEmail());
        getTeachers();
    }

    private void getTeachers() {
        checkNetworkAndCall(() -> {
            showProgressDialog();
            alAppNames = new ArrayList();
            alAppEmails = new ArrayList();
            alAppBranch = new ArrayList();
            alAppPhones = new ArrayList();
            alRePhones = new ArrayList();
            alReNames = new ArrayList();
            alReEmails = new ArrayList();
            alReBranch = new ArrayList();
            alReKeys = new ArrayList();
            alAppKeys = new ArrayList();
            appCount = 0;
            reCount = 0;

            drTeachers.addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                    for (DataSnapshot dataSnapshot1 : dataSnapshot.getChildren()) {
                        Teacher teacher = dataSnapshot1.getValue(Teacher.class);
                        if (teacher.getApproved() == 1) {
                            alAppKeys.add(dataSnapshot1.getKey());
                            alAppNames.add(teacher.getName());
                            alAppEmails.add(teacher.getEmail());
                            alAppPhones.add(teacher.getPhone());
                            alAppBranch.add(teacher.getBranch());
                            appCount++;
                        } else {
                            alReKeys.add(dataSnapshot1.getKey());
                            alReNames.add(teacher.getName());
                            alReEmails.add(teacher.getEmail());
                            alRePhones.add(teacher.getPhone());
                            alReBranch.add(teacher.getBranch());
                            reCount++;
                        }
                    }
                    dismissProgressDialog();
                    setList();
                }

                @Override
                public void onCancelled(@NonNull DatabaseError databaseError) {
                    dismissProgressDialog();
                    showToast(databaseError.getMessage());
                    finish();
                }
            });
        }, true);


    }

    private void setList() {
        actionBar.getTabAt(0).setText("Approved " + " (" + appCount + ")");
        actionBar.getTabAt(1).setText("Requests " + " (" + reCount + ")");
        CustomListAdapter customListAdapter1, customListAdapter2;
        customListAdapter1 = new CustomListAdapter(AdminHomeActivity.this, 1, new String[alAppNames.size()]);
        customListAdapter2 = new CustomListAdapter(AdminHomeActivity.this, 2, new String[alReNames.size()]);
        lvApproved.setAdapter(customListAdapter1);
        lvRequests.setAdapter(customListAdapter2);
    }

    @Override
    public void onTabSelected(ActionBar.Tab tab, FragmentTransaction fragmentTransaction) {
        vpTeachers.setCurrentItem(tab.getPosition());
    }

    @Override
    public void onTabUnselected(ActionBar.Tab tab, FragmentTransaction fragmentTransaction) {

    }

    @Override
    public void onTabReselected(ActionBar.Tab tab, FragmentTransaction fragmentTransaction) {

    }

    @Override
    public void onPageScrolled(int i, float v, int i1) {
    }

    @Override
    public void onPageSelected(int i) {
        getSupportActionBar().setSelectedNavigationItem(i);
    }

    @Override
    public void onPageScrollStateChanged(int i) {

    }

    private void removeTeacher(int i) {
        checkNetworkAndCall(() -> {
            showProgressDialog();
            drTeachers.child(alAppKeys.get(i).toString()).child("approved").setValue(0).addOnCompleteListener(task -> {
                dismissProgressDialog();
                if (task.isSuccessful()) {
                    getTeachers();
                    return;
                }
                showToast(task.getException().getMessage());
            });
        }, false);
    }

    private void approve(int i) {
        checkNetworkAndCall(() -> {
            showProgressDialog();
            drTeachers.child(alReKeys.get(i).toString()).child("approved").setValue(1).addOnCompleteListener(task -> {
                dismissProgressDialog();
                if (task.isSuccessful()) {
                    vpTeachers.setCurrentItem(0);
                    getTeachers();
                    return;
                }
                showToast(task.getException().getMessage());
            });
        }, false);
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

    private class ViewPagerAdapter extends PagerAdapter {
        @NonNull
        @Override
        public Object instantiateItem(@NonNull ViewGroup container, int position) {
            int[] llIds = {R.id.llApproved, R.id.llRequests};
            return findViewById(llIds[position]);
        }

        @Override
        public int getCount() {
            return vpTeachers.getChildCount();
        }

        @Override
        public boolean isViewFromObject(@NonNull View view, @NonNull Object o) {
            return view == o;
        }
    }

    private class CustomListAdapter extends ArrayAdapter {
        int tabPosition;

        public CustomListAdapter(Context context, int resource, Object[] objects) {
            super(context, resource, objects);
            tabPosition = resource;
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            View view = getLayoutInflater().inflate(R.layout.row_teachers_list, null);
            TextView tvName, tvEmail, tvBranch, tvPhone;
            LinearLayout llCall, llSms, llMail;
            CardView cdTeachers;

            tvName = view.findViewById(R.id.tvName);
            tvEmail = view.findViewById(R.id.tvEmail);
            tvBranch = view.findViewById(R.id.tvBranch);
            tvPhone = view.findViewById(R.id.tvPhone);
            llCall = view.findViewById(R.id.llCall);
            llSms = view.findViewById(R.id.llSms);
            llMail = view.findViewById(R.id.llMail);
            cdTeachers = view.findViewById(R.id.cdTeachers);

            if (tabPosition == 1) {
                tvName.setText(position + 1 + ". " + alAppNames.get(position).toString());
                tvEmail.setText(alAppEmails.get(position).toString());
                tvBranch.setText(branches[Integer.parseInt(alAppBranch.get(position).toString())]);
                tvPhone.setText(alAppPhones.get(position).toString());
                cdTeachers.setOnClickListener(view12 -> Snackbar.make(findViewById(R.id.parentLayout), "Remove " + alAppNames.get(position) + " from Approved List.\n" + alAppEmails.get(position), Snackbar.LENGTH_LONG).setAction("Remove", vv -> removeTeacher(position)).show());
            } else if (tabPosition == 2) {
                tvName.setText(position + 1 + ". " + alReNames.get(position).toString());
                tvEmail.setText(alReEmails.get(position).toString());
                tvBranch.setText(branches[Integer.parseInt(alReBranch.get(position).toString())]);
                tvPhone.setText(alRePhones.get(position).toString());
                cdTeachers.setOnClickListener(view12 -> Snackbar.make(findViewById(R.id.parentLayout), "Approve " + alReNames.get(position) + "as a teacher.\n" + alReEmails.get(position), Snackbar.LENGTH_LONG).setAction("Approve", view1 -> approve(position)).show());
            }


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
