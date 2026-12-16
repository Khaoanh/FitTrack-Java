package com.fittrack.app.ui.progress;

import android.graphics.Color;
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
import com.fittrack.app.data.local.entity.WeightEntry;
import com.fittrack.app.databinding.FragmentProgressBinding;
import com.fittrack.app.util.DateUtils;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ProgressFragment extends Fragment {

    private FragmentProgressBinding binding;
    private ProgressViewModel viewModel;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                              @Nullable Bundle savedInstanceState) {
        binding = FragmentProgressBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(this).get(ProgressViewModel.class);

        setupChartStyle();

        viewModel.getWeightHistory().observe(getViewLifecycleOwner(), history -> {
            updateSummary(history);
            drawChart(history);
        });

        binding.fabAddWeight.setOnClickListener(v ->
                new AddWeightDialogFragment().show(getChildFragmentManager(), "AddWeightDialog"));
    }

    private void setupChartStyle() {
        int textColor = ContextCompat.getColor(requireContext(), R.color.text_secondary);
        binding.lineChart.getDescription().setEnabled(false);
        binding.lineChart.getLegend().setEnabled(false);
        binding.lineChart.setTouchEnabled(true);
        binding.lineChart.setPinchZoom(true);
        binding.lineChart.setNoDataText("Chưa có dữ liệu cân nặng");
        binding.lineChart.setNoDataTextColor(textColor);
        binding.lineChart.getAxisRight().setEnabled(false);
        binding.lineChart.getAxisLeft().setTextColor(textColor);
        binding.lineChart.getAxisLeft().setGridColor(Color.parseColor("#242424"));
        binding.lineChart.getXAxis().setPosition(XAxis.XAxisPosition.BOTTOM);
        binding.lineChart.getXAxis().setTextColor(textColor);
        binding.lineChart.getXAxis().setGridColor(Color.parseColor("#242424"));
        binding.lineChart.getXAxis().setGranularity(1f);
    }

    private void updateSummary(List<WeightEntry> history) {
        if (history.isEmpty()) {
            binding.tvCurrentWeight.setText("--");
            binding.tvWeightChange.setText("Chưa có dữ liệu");
            return;
        }
        float current = history.get(history.size() - 1).weightKg;
        float start = history.get(0).weightKg;
        float diff = current - start;
        binding.tvCurrentWeight.setText(current + " kg");
        String sign = diff > 0 ? "+" : "";
        binding.tvWeightChange.setText(String.format(Locale.getDefault(),
                "%s%.1f kg so với lần đầu ghi nhận", sign, diff));
    }

    private void drawChart(List<WeightEntry> history) {
        if (history.isEmpty()) {
            binding.lineChart.clear();
            return;
        }

        List<Entry> entries = new ArrayList<>();
        List<String> labels = new ArrayList<>();
        for (int i = 0; i < history.size(); i++) {
            WeightEntry entry = history.get(i);
            entries.add(new Entry(i, entry.weightKg));
            labels.add(DateUtils.toDisplayFormat(entry.date));
        }

        int accentOrange = ContextCompat.getColor(requireContext(), R.color.accent_orange);

        LineDataSet dataSet = new LineDataSet(entries, "Cân nặng (kg)");
        dataSet.setColor(accentOrange);
        dataSet.setCircleColor(accentOrange);
        dataSet.setCircleRadius(4f);
        dataSet.setLineWidth(2.5f);
        dataSet.setValueTextColor(Color.WHITE);
        dataSet.setValueTextSize(10f);
        dataSet.setDrawFilled(true);
        dataSet.setFillColor(accentOrange);
        dataSet.setFillAlpha(40);
        dataSet.setMode(LineDataSet.Mode.CUBIC_BEZIER);

        binding.lineChart.getXAxis().setValueFormatter(new IndexAxisValueFormatter(labels));
        binding.lineChart.setData(new LineData(dataSet));
        binding.lineChart.invalidate();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
