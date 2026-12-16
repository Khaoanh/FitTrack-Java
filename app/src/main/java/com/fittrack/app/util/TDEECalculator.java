package com.fittrack.app.util;

/**
 * Tính BMR (Basal Metabolic Rate) theo công thức Mifflin-St Jeor,
 * TDEE (Total Daily Energy Expenditure), mục tiêu calo và phân bổ macro.
 * Đây là phần "kỹ thuật/nghiệp vụ" chính của module Dinh dưỡng.
 */
public final class TDEECalculator {

    private TDEECalculator() {
        // utility class
    }

    public static double calculateBMR(String gender, float weightKg, float heightCm, int age) {
        double base = 10 * weightKg + 6.25 * heightCm - 5 * age;
        return "Nam".equals(gender) ? base + 5 : base - 161;
    }

    public static double activityMultiplier(String level) {
        if (level == null) return 1.2;
        switch (level) {
            case "Ít vận động":
                return 1.2;
            case "Vận động nhẹ":
                return 1.375;
            case "Vận động vừa":
                return 1.55;
            case "Vận động nhiều":
                return 1.725;
            case "Vận động rất nhiều":
                return 1.9;
            default:
                return 1.2;
        }
    }

    public static double calculateTDEE(double bmr, String activityLevel) {
        return bmr * activityMultiplier(activityLevel);
    }

    public static double calculateCalorieGoal(double tdee, String goal) {
        if ("Giảm cân".equals(goal)) {
            return tdee - 500; // thâm hụt ~0.5kg mỡ/tuần
        } else if ("Tăng cân".equals(goal)) {
            return tdee + 300; // thặng dư nhẹ
        } else {
            return tdee; // Duy trì
        }
    }

    /**
     * Phân bổ macro mặc định: Protein 30% / Carb 40% / Fat 30% tổng calo.
     * Protein & Carb = 4 kcal/g, Fat = 9 kcal/g.
     */
    public static MacroResult calculateMacros(double calorieGoal) {
        double proteinG = (calorieGoal * 0.30) / 4;
        double carbG = (calorieGoal * 0.40) / 4;
        double fatG = (calorieGoal * 0.30) / 9;
        return new MacroResult(proteinG, carbG, fatG);
    }

    /** Kết quả phân bổ macro (thay cho Triple của Kotlin). */
    public static final class MacroResult {
        public final double proteinG;
        public final double carbG;
        public final double fatG;

        public MacroResult(double proteinG, double carbG, double fatG) {
            this.proteinG = proteinG;
            this.carbG = carbG;
            this.fatG = fatG;
        }
    }
}
