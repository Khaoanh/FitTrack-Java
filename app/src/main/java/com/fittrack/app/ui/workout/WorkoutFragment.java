package com.fittrack.app.ui.workout;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.fittrack.app.databinding.FragmentWorkoutBinding;

public class WorkoutFragment extends Fragment {

    private FragmentWorkoutBinding binding;
    private WorkoutViewModel viewModel;

    private WorkoutLogAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                              @Nullable Bundle savedInstanceState) {
        binding = FragmentWorkoutBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(this).get(WorkoutViewModel.class);

        adapter = new WorkoutLogAdapter(workout -> viewModel.deleteWorkout(workout));
        binding.rvWorkoutLogs.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvWorkoutLogs.setAdapter(adapter);

        viewModel.getWorkoutLogsToday().observe(getViewLifecycleOwner(), list -> {
            adapter.submitList(list);
            binding.emptyState.llEmptyState.setVisibility(list.isEmpty() ? View.VISIBLE : View.GONE);
            binding.emptyState.tvEmptyTitle.setText("Hôm nay chưa tập luyện");
            binding.emptyState.tvEmptySubtitle.setText("Chưa có bài tập nào được ghi lại. Đứng dậy và tập thôi!");
            binding.tvWorkoutSummary.setText(list.size() + " bài tập hôm nay");
        });

        binding.fabAddWorkout.setOnClickListener(v ->
                new AddWorkoutDialogFragment().show(getChildFragmentManager(), "AddWorkoutDialog"));
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
