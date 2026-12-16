package com.fittrack.app.util;

import android.content.Context;

import com.fittrack.app.data.local.AppDatabase;
import com.fittrack.app.data.local.entity.FoodLog;
import com.fittrack.app.data.local.entity.WaterLog;
import com.fittrack.app.data.local.entity.WeightEntry;
import com.fittrack.app.data.local.entity.WorkoutLog;

import java.util.Random;

public class DatabaseSeeder {

    public static void seedIfNeeded(Context context) {
        AppDatabase db = AppDatabase.getInstance(context);
        if (db.foodLogDao().getCount() == 0) {
            seedData(db);
        }
    }

    private static void seedData(AppDatabase db) {
        Random random = new Random();
        String today = DateUtils.today();

        for (int i = 10; i >= 0; i--) {
            String date = DateUtils.offsetDate(today, -i);

            // Seed Food
            db.foodLogDao().insert(new FoodLog("Phở bò", 450, 25, 60, 15, "Sáng", date));
            db.foodLogDao().insert(new FoodLog("Cơm sườn", 600, 30, 80, 20, "Trưa", date));
            db.foodLogDao().insert(new FoodLog("Bún chả", 550, 20, 70, 25, "Tối", date));
            db.foodLogDao().insert(new FoodLog("Táo", 80, 0.5, 20, 0.2, "Snack", date));

            if (random.nextBoolean()) {
                db.foodLogDao().insert(new FoodLog("Sữa chua", 120, 5, 15, 3, "Snack", date));
            }

            // Seed Water (Today has hourly variation)
            if (i == 0) {
                db.waterLogDao().insert(new WaterLog(250, 8, date));
                db.waterLogDao().insert(new WaterLog(500, 10, date));
                db.waterLogDao().insert(new WaterLog(250, 13, date));
                db.waterLogDao().insert(new WaterLog(500, 16, date));
                db.waterLogDao().insert(new WaterLog(250, 20, date));
            } else {
                int waterGoal = 1500 + random.nextInt(1000);
                db.waterLogDao().insert(new WaterLog(waterGoal, 12, date));
            }

            // Seed Workout (every day with varying burned calories)
            double burnedBase = 300 + random.nextInt(300);
            db.workoutLogDao().insert(new WorkoutLog("Hít đất", 3, 15, 0, burnedBase * 0.4, date));
            db.workoutLogDao().insert(new WorkoutLog("Squat", 3, 20, 20, burnedBase * 0.6, date));

            // Seed Weight
            float baseWeight = 70.0f;
            float variation = (random.nextFloat() - 0.5f) * 1.5f; // +/- 0.75kg
            db.weightEntryDao().insert(new WeightEntry(baseWeight + variation - (i * 0.1f), date));
        }
    }
}
