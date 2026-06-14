package com.example.myapp.fragments;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.fragment.app.Fragment;
import com.example.myapp.DashboardActivity;
import com.example.myapp.LoginActivity;
import com.example.myapp.R;

public class FragmentSettings extends Fragment {

    private LinearLayout adminSettingsCard;
    private TextView tvAccessWarning;
    private Button btnClearAllTasks;
    private Button btnResetSample;
    private Button btnLogout;

    private DashboardActivity dashboardActivity;
    private String statusUser;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_settings, container, false);

        // Inisialisasi views
        adminSettingsCard = view.findViewById(R.id.adminSettingsCard);
        tvAccessWarning = view.findViewById(R.id.tvAccessWarning);
        btnClearAllTasks = view.findViewById(R.id.btnClearAllTasks);
        btnResetSample = view.findViewById(R.id.btnResetSample);
        btnLogout = view.findViewById(R.id.btnLogout);

        dashboardActivity = (DashboardActivity) getActivity();
        statusUser = dashboardActivity.getIntent().getStringExtra("STATUS");

        // Cek apakah user adalah Admin
        if (statusUser != null && statusUser.equals("Admin")) {
            // Admin: tampilkan pengaturan admin, sembunyikan peringatan
            adminSettingsCard.setVisibility(View.VISIBLE);
            tvAccessWarning.setVisibility(View.GONE);

            // Setup tombol admin
            btnClearAllTasks.setOnClickListener(v -> confirmClearAllTasks());
            btnResetSample.setOnClickListener(v -> confirmResetSample());
        } else {
            // User biasa: sembunyikan pengaturan admin, tampilkan peringatan
            adminSettingsCard.setVisibility(View.GONE);
            tvAccessWarning.setVisibility(View.VISIBLE);
            tvAccessWarning.setText("⛔ Halaman ini hanya dapat diakses oleh ADMIN");
            tvAccessWarning.setTextColor(0xFFF44336);
        }

        // Tombol logout (selalu tersedia untuk semua user)
        btnLogout.setOnClickListener(v -> confirmLogout());

        return view;
    }

    private void confirmClearAllTasks() {
        new AlertDialog.Builder(getContext())
                .setTitle("Hapus Semua Tugas")
                .setMessage("Apakah Anda yakin ingin menghapus SEMUA tugas?")
                .setPositiveButton("Ya, Hapus", (dialog, which) -> {
                    dashboardActivity.clearAllTasks();
                    Toast.makeText(getContext(), "Semua tugas telah dihapus", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Batal", null)
                .show();
    }

    private void confirmResetSample() {
        new AlertDialog.Builder(getContext())
                .setTitle("Reset Data Contoh")
                .setMessage("Apakah Anda yakin ingin mereset ke data contoh? Data saat ini akan hilang.")
                .setPositiveButton("Ya, Reset", (dialog, which) -> {
                    dashboardActivity.resetSampleData();
                    Toast.makeText(getContext(), "Data telah direset ke contoh", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Batal", null)
                .show();
    }

    private void confirmLogout() {
        new AlertDialog.Builder(getContext())
                .setTitle("Logout")
                .setMessage("Apakah Anda yakin ingin keluar?")
                .setPositiveButton("Ya, Keluar", (dialog, which) -> {
                    startActivity(new Intent(getActivity(), LoginActivity.class));
                    getActivity().finish();
                })
                .setNegativeButton("Batal", null)
                .show();
    }
}