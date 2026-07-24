package com.example.hall_management_app;

import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.navigation.NavigationView;

public class DashboardActivity extends AppCompatActivity implements NavigationView.OnNavigationItemSelectedListener {

    private DrawerLayout drawerLayout;
    private boolean isAdmin = false;
    private BottomNavigationView bottomNav;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        isAdmin = getSharedPreferences("UserSession", MODE_PRIVATE).getBoolean("is_admin", false);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(isAdmin ? "NIRAPOD Admin" : "NIRAPOD");
        }

        drawerLayout = findViewById(R.id.drawer_layout);
        NavigationView navigationView = findViewById(R.id.navigation_view);
        navigationView.setNavigationItemSelectedListener(this);
        updateNavHeader(navigationView);

        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(this, drawerLayout, toolbar,
                R.string.navigation_drawer_open, R.string.navigation_drawer_close);
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        bottomNav = findViewById(R.id.bottom_navigation);
        
        // ডাইনামিক্যালি মেনু টেক্সট পরিবর্তন
        MenuItem applyItem = bottomNav.getMenu().findItem(R.id.bn_apply);
        if (isAdmin) {
            applyItem.setTitle("Students");
        } else {
            applyItem.setTitle("Apply");
        }
        
        if (savedInstanceState == null) {
            if (isAdmin) {
                loadFragment(new AdminApprovalFragment(), false);
                bottomNav.setSelectedItemId(R.id.bn_home);
            } else {
                loadFragment(new DashboardFragment(), false);
                bottomNav.setSelectedItemId(R.id.bn_home);
            }
        }

        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.bn_home) {
                if (isAdmin) loadFragment(new AdminApprovalFragment(), true);
                else loadFragment(new DashboardFragment(), true);
            } else if (id == R.id.bn_complaints) {
                if (isAdmin) loadFragment(new AdminComplaintsFragment(), true);
                else loadFragment(new ComplaintsFragment(), true);
            } else if (id == R.id.bn_apply) {
                if (isAdmin) loadFragment(new AdminStudentsFragment(), true);
                else loadFragment(new ApplyHallFragment(), true);
            } else if (id == R.id.bn_notices) {
                if (isAdmin) loadFragment(new AdminNoticesFragment(), true);
                else loadFragment(new NoticesFragment(), true);
            } else if (id == R.id.bn_profile) {
                loadFragment(new ProfileFragment(), true);
            }
            return true;
        });
    }

    private void loadFragment(Fragment fragment, boolean addToBackStack) {
        String tag = fragment.getClass().getSimpleName();
        androidx.fragment.app.FragmentTransaction transaction = getSupportFragmentManager().beginTransaction();
        transaction.replace(R.id.content_frame, fragment, tag);
        if (addToBackStack) {
            transaction.addToBackStack(tag);
        }
        transaction.commit();
    }

    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.nav_profile) {
            loadFragment(new ProfileFragment(), true);
        } else if (id == R.id.nav_lostfound) {
            loadFragment(new LostFoundFragment(), true);
        } else if (id == R.id.nav_polls) {
            loadFragment(new PollsFragment(), true);
        } else {
            // For other menu items like Profile, Fees, etc.
            Toast.makeText(this, item.getTitle() + " section coming soon", Toast.LENGTH_SHORT).show();
        }
        
        drawerLayout.closeDrawer(GravityCompat.START);
        return true;
    }

    @Override
    public void onBackPressed() {
        if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
            drawerLayout.closeDrawer(GravityCompat.START);
        } else {
            FragmentManager fm = getSupportFragmentManager();
            if (fm.getBackStackEntryCount() > 0) {
                fm.popBackStack();
                // Sync bottom nav after pop
                new android.os.Handler().postDelayed(this::syncBottomNavigationSelection, 100);
            } else {
                super.onBackPressed();
            }
        }
    }

    private void syncBottomNavigationSelection() {
        Fragment currentFragment = getSupportFragmentManager().findFragmentById(R.id.content_frame);
        if (currentFragment != null) {
            if (currentFragment instanceof DashboardFragment || currentFragment instanceof AdminApprovalFragment) {
                bottomNav.getMenu().findItem(R.id.bn_home).setChecked(true);
            } else if (currentFragment instanceof ComplaintsFragment || currentFragment instanceof AdminComplaintsFragment) {
                bottomNav.getMenu().findItem(R.id.bn_complaints).setChecked(true);
            } else if (currentFragment instanceof ApplyHallFragment || currentFragment instanceof AdminStudentsFragment) {
                bottomNav.getMenu().findItem(R.id.bn_apply).setChecked(true);
            } else if (currentFragment instanceof NoticesFragment || currentFragment instanceof AdminNoticesFragment) {
                bottomNav.getMenu().findItem(R.id.bn_notices).setChecked(true);
            } else if (currentFragment instanceof ProfileFragment) {
                bottomNav.getMenu().findItem(R.id.bn_profile).setChecked(true);
            }
        }
    }

    private void updateNavHeader(NavigationView navigationView) {
        View headerView = navigationView.getHeaderView(0);
        android.content.SharedPreferences sp = getSharedPreferences("UserSession", MODE_PRIVATE);

        TextView tvName = headerView.findViewById(R.id.navHeaderName);
        TextView tvSub = headerView.findViewById(R.id.navHeaderSub);
        TextView tvAvatar = headerView.findViewById(R.id.navHeaderAvatar);
        ImageView ivProfile = headerView.findViewById(R.id.navHeaderImage);
        TextView tvSeal = headerView.findViewById(R.id.navHeaderHallSeal);

        String photoBase64 = sp.getString("profile_image", "");
        if (!photoBase64.isEmpty()) {
            try {
                byte[] decodedString = android.util.Base64.decode(photoBase64, android.util.Base64.DEFAULT);
                android.graphics.Bitmap decodedByte = android.graphics.BitmapFactory.decodeByteArray(decodedString, 0, decodedString.length);
                ivProfile.setImageBitmap(decodedByte);
                ivProfile.setVisibility(View.VISIBLE);
                tvAvatar.setVisibility(View.GONE);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        String hallName = sp.getString("hall_name", "NHM");
        if (hallName != null && !hallName.equals("Hall Pending") && !hallName.equals("NHM")) {
            if (hallName.length() > 4) {
                tvSeal.setText(hallName.substring(0, 3).toUpperCase());
            } else {
                tvSeal.setText(hallName.toUpperCase());
            }
        }

        if (isAdmin) {
            tvName.setText("Hall Admin");
            tvSub.setText("Administrator Panel");
            tvAvatar.setText("AD");
        } else {
            String name = sp.getString("full_name", "Student");
            String room = sp.getString("room_no", "N/A");
            String dept = sp.getString("dept", "N/A");

            tvName.setText(name);
            tvSub.setText("Room " + room + " · " + dept);

            if (name != null && name.length() >= 2) {
                tvAvatar.setText(name.substring(0, 2).toUpperCase());
            }
        }
    }
}
