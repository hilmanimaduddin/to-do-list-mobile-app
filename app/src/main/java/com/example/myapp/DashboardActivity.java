package com.example.myapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.fragment.app.Fragment;
import com.example.myapp.fragments.FragmentHome;
import com.example.myapp.fragments.FragmentProfile;
import com.example.myapp.fragments.FragmentSettings;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import java.util.ArrayList;
import java.util.List;

public class DashboardActivity extends AppCompatActivity {

    private Toolbar toolbar;
    private TextView toolbarTitle;
    private BottomNavigationView bottomNav;
    private String username;
    private String statusUser;

    private List<String> taskList;
    private List<Boolean> taskStatus;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        // Inisialisasi views
        toolbar = findViewById(R.id.toolbar);
        toolbarTitle = findViewById(R.id.toolbar_title);
        bottomNav = findViewById(R.id.bottomNav);

        // Setup toolbar
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayShowTitleEnabled(false);
        }

        // Ambil data user
        username = getIntent().getStringExtra("USERNAME");
        statusUser = getIntent().getStringExtra("STATUS");

        if (username == null) username = "Guest";
        if (statusUser == null) statusUser = "User";

        // Set judul toolbar
        toolbarTitle.setText(username + " (" + statusUser + ")");

        // Inisialisasi data tugas
        if (taskList == null) {
            taskList = new ArrayList<>();
            taskStatus = new ArrayList<>();

            taskList.add("Belajar Pemrograman Bergerak");
            taskStatus.add(false);
            taskList.add("Mengerjakan UTS");
            taskStatus.add(false);
            taskList.add("Olahraga pagi");
            taskStatus.add(false);
            taskList.add("Membaca buku 30 menit");
            taskStatus.add(false);
        }

        // Load default fragment
        if (savedInstanceState == null) {
            loadFragment(new FragmentHome(), "home");
            bottomNav.setSelectedItemId(R.id.nav_home);
        }

        // Bottom navigation listener (DIPERBAIKI)
        bottomNav.setOnNavigationItemSelectedListener(new BottomNavigationView.OnNavigationItemSelectedListener() {
            @Override
            public boolean onNavigationItemSelected(@NonNull MenuItem item) {
                int itemId = item.getItemId();

                if (itemId == R.id.nav_home) {
                    loadFragment(new FragmentHome(), "home");
                    toolbarTitle.setText(username + " (" + statusUser + ")");
                    return true;
                } else if (itemId == R.id.nav_profile) {
                    loadFragment(new FragmentProfile(), "profile");
                    toolbarTitle.setText("Profil Saya");
                    return true;
                } else if (itemId == R.id.nav_settings) {
                    // PERBAIKAN: SEMUA USER (Admin & User) BISA BUKA SETTINGS
                    // Pembatasan akses diatur di FragmentSettings.java
                    loadFragment(new FragmentSettings(), "settings");

                    // Set title berdasarkan role (opsional)
                    if (statusUser.equals("Admin")) {
                        toolbarTitle.setText("Pengaturan (Admin)");
                    } else {
                        toolbarTitle.setText("Pengaturan");
                    }
                    return true;
                }
                return false;
            }
        });
    }

    private void loadFragment(Fragment fragment, String tag) {
        getSupportFragmentManager().beginTransaction()
                .replace(R.id.fragmentContainer, fragment, tag)
                .commit();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_dashboard, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.action_logout) {
            new android.app.AlertDialog.Builder(this)
                    .setTitle("Logout")
                    .setMessage("Apakah Anda yakin ingin keluar?")
                    .setPositiveButton("Ya", (dialog, which) -> {
                        startActivity(new Intent(DashboardActivity.this, LoginActivity.class));
                        finish();
                    })
                    .setNegativeButton("Tidak", null)
                    .show();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    // Getter & Setter
    public List<String> getTaskList() { return taskList; }
    public List<Boolean> getTaskStatus() { return taskStatus; }

    public void addTask(String task) {
        taskList.add(task);
        taskStatus.add(false);
        refreshHomeFragment();
    }

    public void deleteTask(int position) {
        taskList.remove(position);
        taskStatus.remove(position);
        refreshHomeFragment();
    }

    public void toggleTaskStatus(int position) {
        taskStatus.set(position, !taskStatus.get(position));
        refreshHomeFragment();
    }

    public void clearAllTasks() {
        taskList.clear();
        taskStatus.clear();
        refreshHomeFragment();
    }

    public void resetSampleData() {
        taskList.clear();
        taskStatus.clear();
        taskList.add("Belajar Pemrograman Bergerak");
        taskStatus.add(false);
        taskList.add("Mengerjakan UTS");
        taskStatus.add(false);
        taskList.add("Olahraga pagi");
        taskStatus.add(false);
        taskList.add("Membaca buku 30 menit");
        taskStatus.add(false);
        refreshHomeFragment();
    }

    private void refreshHomeFragment() {
        FragmentHome homeFragment = (FragmentHome) getSupportFragmentManager().findFragmentByTag("home");
        if (homeFragment != null) {
            homeFragment.refreshData();
        }
    }
}