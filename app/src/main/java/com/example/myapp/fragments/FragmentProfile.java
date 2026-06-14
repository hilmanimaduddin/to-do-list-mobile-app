package com.example.myapp.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.fragment.app.Fragment;
import com.example.myapp.DashboardActivity;
import com.example.myapp.R;

public class FragmentProfile extends Fragment {

    // View components
    private TextView tvProfileName;
    private TextView tvProfileStatus;
    private TextView tvProfileUsername;
    private TextView tvProfileRole;
    private TextView tvTotalTasks;
    private TextView tvCompletedTasks;
    private TextView tvRemainingTasks;


    private DashboardActivity dashboardActivity;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_profile, container, false);

        // Inisialisasi views
        tvProfileName = view.findViewById(R.id.tvProfileName);
        tvProfileStatus = view.findViewById(R.id.tvProfileStatus);
        tvProfileUsername = view.findViewById(R.id.tvProfileUsername);
        tvProfileRole = view.findViewById(R.id.tvProfileRole);
        tvTotalTasks = view.findViewById(R.id.tvTotalTasks);
        tvCompletedTasks = view.findViewById(R.id.tvCompletedTasks);
        tvRemainingTasks = view.findViewById(R.id.tvRemainingTasks);

        dashboardActivity = (DashboardActivity) getActivity();

        // Ambil data user
        String username = dashboardActivity.getIntent().getStringExtra("USERNAME");
        String status = dashboardActivity.getIntent().getStringExtra("STATUS");

        // Set data ke view
        tvProfileName.setText(username);
        tvProfileUsername.setText(username);
        tvProfileRole.setText(status);

        // Set status dengan warna berbeda
        if (status.equals("Admin")) {
            tvProfileStatus.setText("👑 Administrator");
            tvProfileStatus.setBackgroundColor(0xFFE8EAF6);
            tvProfileStatus.setTextColor(0xFF6200EE);
        } else {
            tvProfileStatus.setText("👤 User Biasa");
            tvProfileStatus.setBackgroundColor(0xFFE8F5E9);
            tvProfileStatus.setTextColor(0xFF4CAF50);
        }

        // Tampilkan statistik
        updateStats();

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        // Update statistik setiap halaman profil ditampilkan
        updateStats();
    }

    private void updateStats() {
        // Ambil data dari DashboardActivity
        int total = dashboardActivity.getTaskList().size();
        int completed = 0;

        for (Boolean status : dashboardActivity.getTaskStatus()) {
            if (status) completed++;
        }

        int remaining = total - completed;

        // Set angka ke TextView
        tvTotalTasks.setText(String.valueOf(total));
        tvCompletedTasks.setText(String.valueOf(completed));
        tvRemainingTasks.setText(String.valueOf(remaining));

    }

    public void updateStatsFromHome() {
        if (getActivity() != null) {
            updateStats();
        }
    }
}