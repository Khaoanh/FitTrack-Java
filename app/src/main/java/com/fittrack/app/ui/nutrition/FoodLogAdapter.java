package com.fittrack.app.ui.nutrition;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.fittrack.app.R;
import com.fittrack.app.data.local.entity.FoodLog;
import com.fittrack.app.databinding.ItemFoodLogBinding;

import java.util.Collections;
import java.util.List;

public class FoodLogAdapter extends RecyclerView.Adapter<FoodLogAdapter.FoodLogViewHolder> {

    public interface OnDeleteClickListener {
        void onDeleteClick(FoodLog foodLog);
    }

    private final OnDeleteClickListener onDeleteClick;
    private List<FoodLog> items = Collections.emptyList();

    public FoodLogAdapter(OnDeleteClickListener onDeleteClick) {
        this.onDeleteClick = onDeleteClick;
    }

    public void submitList(List<FoodLog> newItems) {
        items = newItems;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public FoodLogViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemFoodLogBinding binding = ItemFoodLogBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new FoodLogViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull FoodLogViewHolder holder, int position) {
        holder.bind(items.get(position));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    class FoodLogViewHolder extends RecyclerView.ViewHolder {
        private final ItemFoodLogBinding binding;

        FoodLogViewHolder(ItemFoodLogBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(FoodLog item) {
            binding.tvFoodName.setText(item.name);
            binding.tvMealType.setText(item.mealType);
            binding.tvCalories.setText(Math.round(item.calories) + " kcal");
            binding.tvMacroDetail.setText(
                    "P: " + Math.round(item.proteinG) + "g  •  C: " + Math.round(item.carbG)
                            + "g  •  F: " + Math.round(item.fatG) + "g");

            int badgeColor;
            int mealIcon;
            switch (item.mealType) {
                case "Sáng":
                    badgeColor = R.color.meal_morning;
                    mealIcon = R.drawable.ic_meal_morning;
                    break;
                case "Trưa":
                    badgeColor = R.color.meal_lunch;
                    mealIcon = R.drawable.ic_meal_lunch;
                    break;
                case "Tối":
                    badgeColor = R.color.meal_dinner;
                    mealIcon = R.drawable.ic_meal_dinner;
                    break;
                default:
                    badgeColor = R.color.meal_snack;
                    mealIcon = R.drawable.ic_meal_snack;
                    break;
            }
            binding.viewBadgeBg.setBackgroundTintList(
                    ContextCompat.getColorStateList(binding.getRoot().getContext(), badgeColor));
            binding.ivMealIcon.setImageResource(mealIcon);

            binding.btnDelete.setOnClickListener(v -> onDeleteClick.onDeleteClick(item));
        }
    }
}
