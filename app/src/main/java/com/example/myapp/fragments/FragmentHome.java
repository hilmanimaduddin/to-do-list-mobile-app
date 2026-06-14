package com.example.myapp.fragments;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;
import androidx.fragment.app.Fragment;
import com.example.myapp.DashboardActivity;
import com.example.myapp.R;
import java.util.List;

public class FragmentHome extends Fragment {

    private ListView listViewTugas;
    private Button btnAddTask;
    private LinearLayout emptyState;
    private TaskAdapter adapter;
    private DashboardActivity dashboardActivity;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);

        listViewTugas = view.findViewById(R.id.listViewTugas);
        btnAddTask = view.findViewById(R.id.btnAddTask);
        emptyState = view.findViewById(R.id.emptyState);

        dashboardActivity = (DashboardActivity) getActivity();

        setupAdapter();

        btnAddTask.setOnClickListener(v -> showAddTaskDialog());

        return view;
    }

    private void setupAdapter() {
        adapter = new TaskAdapter();
        listViewTugas.setAdapter(adapter);
        updateEmptyState();
    }

    private void showAddTaskDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_add_todo, null);
        EditText etTask = dialogView.findViewById(R.id.etTask);

        builder.setTitle("Tambah Tugas Baru")
                .setView(dialogView)
                .setPositiveButton("Tambah", (dialog, which) -> {
                    String taskName = etTask.getText().toString().trim();
                    if (!taskName.isEmpty()) {
                        dashboardActivity.addTask(taskName);
                        adapter.notifyDataSetChanged();
                        updateEmptyState();
                        Toast.makeText(getContext(), "✅ Tugas ditambahkan", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(getContext(), "⚠️ Tugas tidak boleh kosong", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Batal", null)
                .show();
    }

    private void updateEmptyState() {
        if (dashboardActivity.getTaskList().isEmpty()) {
            listViewTugas.setVisibility(View.GONE);
            emptyState.setVisibility(View.VISIBLE);
        } else {
            listViewTugas.setVisibility(View.VISIBLE);
            emptyState.setVisibility(View.GONE);
        }
    }

    public void refreshData() {
        if (adapter != null) {
            adapter.notifyDataSetChanged();
            updateEmptyState();
        }
    }

    // Adapter untuk ListView
    private class TaskAdapter extends BaseAdapter {

        @Override
        public int getCount() {
            return dashboardActivity.getTaskList().size();
        }

        @Override
        public Object getItem(int position) {
            return dashboardActivity.getTaskList().get(position);
        }

        @Override
        public long getItemId(int position) {
            return position;
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            ViewHolder holder;
            if (convertView == null) {
                convertView = LayoutInflater.from(getContext()).inflate(R.layout.item_todo, parent, false);
                holder = new ViewHolder();
                holder.checkTask = convertView.findViewById(R.id.checkTask);
                holder.tvTask = convertView.findViewById(R.id.tvTask);
                holder.btnDelete = convertView.findViewById(R.id.btnDelete);
                convertView.setTag(holder);
            } else {
                holder = (ViewHolder) convertView.getTag();
            }

            List<String> taskList = dashboardActivity.getTaskList();
            List<Boolean> taskStatus = dashboardActivity.getTaskStatus();

            String task = taskList.get(position);
            boolean isCompleted = taskStatus.get(position);

            holder.tvTask.setText(task);
            holder.checkTask.setChecked(isCompleted);

            // Strikethrough jika tugas selesai
            if (isCompleted) {
                holder.tvTask.setPaintFlags(holder.tvTask.getPaintFlags() | android.graphics.Paint.STRIKE_THRU_TEXT_FLAG);
                holder.tvTask.setTextColor(0xFF888888);
            } else {
                holder.tvTask.setPaintFlags(holder.tvTask.getPaintFlags() & (~android.graphics.Paint.STRIKE_THRU_TEXT_FLAG));
                holder.tvTask.setTextColor(0xFF000000);
            }

            holder.checkTask.setOnCheckedChangeListener((buttonView, isChecked) -> {
                dashboardActivity.toggleTaskStatus(position);
                notifyDataSetChanged();
                // Update statistik di profile
                FragmentProfile profileFragment = (FragmentProfile) getActivity()
                        .getSupportFragmentManager().findFragmentByTag("profile");
                if (profileFragment != null) {
                    profileFragment.updateStatsFromHome();
                }
            });

            holder.btnDelete.setOnClickListener(v -> {
                dashboardActivity.deleteTask(position);
                notifyDataSetChanged();
                updateEmptyState();
                Toast.makeText(getContext(), "🗑️ Tugas dihapus", Toast.LENGTH_SHORT).show();
                // Update statistik di profile
                FragmentProfile profileFragment = (FragmentProfile) getActivity()
                        .getSupportFragmentManager().findFragmentByTag("profile");
                if (profileFragment != null) {
                    profileFragment.updateStatsFromHome();
                }
            });

            return convertView;
        }

        class ViewHolder {
            CheckBox checkTask;
            TextView tvTask;
            ImageButton btnDelete;
        }
    }
}