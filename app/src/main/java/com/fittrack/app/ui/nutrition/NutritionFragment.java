package com.fittrack.app.ui.nutrition;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.fittrack.app.databinding.FragmentNutritionBinding;

public class NutritionFragment extends Fragment {

    private FragmentNutritionBinding binding;
    private NutritionViewModel viewModel;

    private FoodLogAdapter adapter;
    private CalendarAdapter calendarAdapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                              @Nullable Bundle savedInstanceState) {
        binding = FragmentNutritionBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(this).get(NutritionViewModel.class);

        // Food List
        adapter = new FoodLogAdapter(food -> viewModel.deleteFood(food));
        binding.rvFoodLogs.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvFoodLogs.setAdapter(adapter);

        // Weekly Calendar
        calendarAdapter = new CalendarAdapter(date -> viewModel.selectDate(date));
        binding.rvCalendar.setLayoutManager(new LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false));
        binding.rvCalendar.setAdapter(calendarAdapter);

        // Observers
        viewModel.getSelectedDate().observe(getViewLifecycleOwner(), date -> {
            updateCalendarSelection();
        });

        viewModel.getWeekDays().observe(getViewLifecycleOwner(), days -> {
            calendarAdapter.submitList(days, viewModel.getSelectedDate().getValue());
        });

        viewModel.getFoodLogs().observe(getViewLifecycleOwner(), list -> {
            adapter.submitList(list);
            binding.emptyState.llEmptyState.setVisibility(list.isEmpty() ? View.VISIBLE : View.GONE);
            binding.emptyState.tvEmptyTitle.setText("Ngày này chưa có bữa ăn");
        });

        viewModel.getTotalCalories().observe(getViewLifecycleOwner(), total ->
                binding.tvTotalCalories.setText("Tổng: " + Math.round(total != null ? total : 0.0) + " kcal"));

        viewModel.getTotalWater().observe(getViewLifecycleOwner(), total -> {
            int water = total != null ? total : 0;
            binding.tvWaterTotal.setText(water + " ml");
            binding.progressWater.setProgress(water);
        });

        // Water Actions
        binding.btnAddWater250.setOnClickListener(v -> viewModel.addWater(250));
        binding.btnAddWater500.setOnClickListener(v -> viewModel.addWater(500));
        binding.btnClearWater.setOnClickListener(v -> viewModel.clearWater());

        binding.fabAddFood.setOnClickListener(v ->
                new AddFoodDialogFragment().show(getChildFragmentManager(), "AddFoodDialog"));
    }

    private void updateCalendarSelection() {
        if (calendarAdapter != null) {
            calendarAdapter.submitList(viewModel.getWeekDays().getValue(), viewModel.getSelectedDate().getValue());
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
