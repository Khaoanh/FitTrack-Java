package com.fittrack.app.ui.dashboard;

import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.fittrack.app.R;
import com.fittrack.app.data.local.model.DailyTotal;
import com.fittrack.app.data.local.model.HourlyTotal;
import com.fittrack.app.databinding.FragmentDashboardBinding;
import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.github.mikephil.charting.formatter.ValueFormatter;

import java.util.ArrayList;
import java.util.List;

public class DashboardFragment extends Fragment {

    private FragmentDashboardBinding binding;
    private DashboardViewModel viewModel;

    private double calorieGoal = 0.0;
    private double caloriesEaten = 0.0;
    private double caloriesBurned = 0.0;
    
    private double proteinGoal = 0.0;
    private double carbGoal = 0.0;
    private double fatGoal = 0.0;

    private double proteinEaten = 0.0;
    private double carbEaten = 0.0;
    private double fatEaten = 0.0;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                              @Nullable Bundle savedInstanceState) {
        binding = FragmentDashboardBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(this).get(DashboardViewModel.class);

        viewModel.getUserProfile().observe(getViewLifecycleOwner(), profile -> {
            if (profile == null) return;
            binding.tvGreeting.setText("Chào " + profile.name + " 👋");
            
            if (profile.avatarUri != null && !profile.avatarUri.isEmpty()) {
                binding.ivAvatarDashboard.setImageURI(Uri.parse(profile.avatarUri));
            }
            
            binding.tvTdeeValue.setText(Math.round(profile.tdee) + " kcal");
            calorieGoal = profile.calorieGoal;
            proteinGoal = profile.proteinGoalG;
            carbGoal = profile.carbGoalG;
            fatGoal = profile.fatGoalG;
            
            binding.tvCalorieGoal.setText("Mục tiêu: " + Math.round(profile.calorieGoal) + " kcal");
            updateMacroTexts();
            updateCalorieSummary();
        });

        viewModel.getTotalCaloriesToday().observe(getViewLifecycleOwner(), total -> {
            caloriesEaten = total != null ? total : 0.0;
            updateCalorieSummary();
            updatePieChart();
        });

        viewModel.getTotalBurnedToday().observe(getViewLifecycleOwner(), total -> {
            caloriesBurned = total != null ? total : 0.0;
            updateCalorieSummary();
        });

        viewModel.getTotalProteinToday().observe(getViewLifecycleOwner(), value -> {
            proteinEaten = value != null ? value : 0.0;
            updateMacroTexts();
            updatePieChart();
        });

        viewModel.getTotalCarbToday().observe(getViewLifecycleOwner(), value -> {
            carbEaten = value != null ? value : 0.0;
            updateMacroTexts();
            updatePieChart();
        });

        viewModel.getTotalFatToday().observe(getViewLifecycleOwner(), value -> {
            fatEaten = value != null ? value : 0.0;
            updateMacroTexts();
            updatePieChart();
        });

        viewModel.getHourlyWaterToday().observe(getViewLifecycleOwner(), this::updateWaterChart);
        viewModel.getBurnedCalories7Days().observe(getViewLifecycleOwner(), this::updateBurnedTrendChart);
    }

    private void updateMacroTexts() {
        binding.tvProteinValue.setText(Math.round(proteinEaten) + " / " + Math.round(proteinGoal) + "g");
        binding.tvCarbValue.setText(Math.round(carbEaten) + " / " + Math.round(carbGoal) + "g");
        binding.tvFatValue.setText(Math.round(fatEaten) + " / " + Math.round(fatGoal) + "g");
    }

    private void updateCalorieSummary() {
        binding.tvCaloriesEaten.setText(Math.round(caloriesEaten) + " kcal đã nạp");
        binding.tvCaloriesBurned.setText(Math.round(caloriesBurned) + " kcal đốt");
        
        long remain = Math.round(calorieGoal - caloriesEaten + caloriesBurned);
        binding.tvCaloriesRemaining.setText(remain >= 0 ? "Còn lại " + remain + " kcal" : "Vượt " + (-remain) + " kcal");
        binding.tvCaloriesRemaining.setTextColor(ContextCompat.getColor(requireContext(),
                remain >= 0 ? R.color.accent_green : R.color.accent_red));
        
        updateCalorieProgress();
    }

    private void updatePieChart() {
        if (binding == null) return;
        PieChart pieChart = binding.pieChartMacros;
        pieChart.getDescription().setEnabled(false);
        pieChart.setUsePercentValues(false);
        pieChart.setHoleRadius(75f);
        pieChart.setTransparentCircleRadius(80f);
        pieChart.setHoleColor(ContextCompat.getColor(requireContext(), R.color.bg_surface));
        pieChart.getLegend().setEnabled(false);

        List<PieEntry> entries = new ArrayList<>();
        entries.add(new PieEntry((float) proteinEaten));
        entries.add(new PieEntry((float) carbEaten));
        entries.add(new PieEntry((float) fatEaten));

        PieDataSet dataSet = new PieDataSet(entries, "");
        dataSet.setColors(
                ContextCompat.getColor(requireContext(), R.color.color_protein),
                ContextCompat.getColor(requireContext(), R.color.color_carb),
                ContextCompat.getColor(requireContext(), R.color.color_fat)
        );
        dataSet.setDrawValues(false);

        PieData data = new PieData(dataSet);
        pieChart.setData(data);
        pieChart.setCenterText(Math.round(caloriesEaten) + "\nkcal");
        pieChart.setCenterTextColor(ContextCompat.getColor(requireContext(), R.color.text_primary));
        pieChart.setCenterTextSize(14f);
        pieChart.invalidate();
    }

    private void updateWaterChart(List<HourlyTotal> hourlyTotals) {
        if (binding == null) return;
        BarChart barChart = binding.barChartWater;
        
        List<BarEntry> entries = new ArrayList<>();
        // Initialize 24 hours
        float[] hours = new float[24];
        for (HourlyTotal ht : hourlyTotals) {
            if (ht.hour >= 0 && ht.hour < 24) {
                hours[ht.hour] = (float) ht.total;
            }
        }
        
        for (int i = 0; i < 24; i++) {
            entries.add(new BarEntry(i, hours[i]));
        }

        BarDataSet dataSet = new BarDataSet(entries, "Nước (ml)");
        dataSet.setColor(ContextCompat.getColor(requireContext(), R.color.accent_cyan));
        dataSet.setDrawValues(false);

        BarData data = new BarData(dataSet);
        barChart.setData(data);
        barChart.getDescription().setEnabled(false);
        barChart.getLegend().setEnabled(false);
        barChart.getAxisRight().setEnabled(false);
        barChart.getXAxis().setPosition(XAxis.XAxisPosition.BOTTOM);
        barChart.getXAxis().setDrawGridLines(false);
        barChart.getXAxis().setTextColor(ContextCompat.getColor(requireContext(), R.color.text_secondary));
        barChart.getXAxis().setLabelCount(6);
        barChart.getAxisLeft().setTextColor(ContextCompat.getColor(requireContext(), R.color.text_secondary));
        barChart.getAxisLeft().setDrawGridLines(false);
        barChart.invalidate();
    }

    private void updateBurnedTrendChart(List<DailyTotal> trend) {
        if (binding == null) return;
        LineChart lineChart = binding.lineChartBurned;
        
        List<Entry> entries = new ArrayList<>();
        for (int i = 0; i < trend.size(); i++) {
            entries.add(new Entry(i, (float) trend.get(i).total));
        }

        LineDataSet dataSet = new LineDataSet(entries, "Đã đốt");
        dataSet.setColor(ContextCompat.getColor(requireContext(), R.color.accent_orange));
        dataSet.setCircleColor(ContextCompat.getColor(requireContext(), R.color.accent_orange));
        dataSet.setLineWidth(2.5f);
        dataSet.setCircleRadius(4f);
        dataSet.setDrawValues(false);
        dataSet.setMode(LineDataSet.Mode.CUBIC_BEZIER);
        dataSet.setDrawFilled(true);
        dataSet.setFillDrawable(ContextCompat.getDrawable(requireContext(), R.drawable.bg_card_gradient));

        LineData lineData = new LineData(dataSet);
        lineChart.setData(lineData);
        lineChart.getDescription().setEnabled(false);
        lineChart.getLegend().setEnabled(false);
        lineChart.getAxisRight().setEnabled(false);
        lineChart.getXAxis().setPosition(XAxis.XAxisPosition.BOTTOM);
        lineChart.getXAxis().setDrawGridLines(false);
        lineChart.getXAxis().setTextColor(ContextCompat.getColor(requireContext(), R.color.text_secondary));
        lineChart.getAxisLeft().setTextColor(ContextCompat.getColor(requireContext(), R.color.text_secondary));
        lineChart.getAxisLeft().setDrawGridLines(false);
        lineChart.invalidate();
    }

    private void updateCalorieProgress() {
        if (calorieGoal <= 0) return;
        int percent = (int) Math.round((caloriesEaten / (calorieGoal + caloriesBurned)) * 100);
        percent = Math.max(0, Math.min(100, percent));
        binding.progressCalories.setProgress(percent);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
