package com.healthtracker.api;

import com.healthtracker.bmi.BmiCalculator;
import com.healthtracker.bmi.BmiCategory;
import com.healthtracker.calories.ActivityLevel;
import com.healthtracker.calories.CalorieCalculator;
import com.healthtracker.calories.Gender;
import com.healthtracker.steps.StepCounter;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api")
public class HealthController {

    private static final String DISCLAIMER =
            "Увага: усі рекомендації є умовними. За потреби зверніться до фахівця.";

    @PostMapping("/bmi")
    public BmiResponse calculateBmi(@RequestBody BmiRequest request) {
        double bmi = BmiCalculator.calculate(request.weightKg(), request.heightCm());
        BmiCategory category = BmiCalculator.classify(bmi);
        return new BmiResponse(bmi, category, DISCLAIMER);
    }

    @PostMapping("/calories/daily-norm")
    public DailyNormResponse calculateDailyNorm(@RequestBody DailyNormRequest request) {
        int bmr = CalorieCalculator.calculateBmr(
                request.gender(), request.weightKg(), request.heightCm(), request.age());
        int dailyNorm = CalorieCalculator.calculateDailyNorm(
                request.gender(), request.weightKg(), request.heightCm(), request.age(), request.activity());
        return new DailyNormResponse(bmr, dailyNorm, DISCLAIMER);
    }

    @PostMapping("/calories/total")
    public CalorieTotalResponse calculateCaloriesTotal(@RequestBody CalorieTotalRequest request) {
        int total = CalorieCalculator.totalForDay(request.entries());
        Integer remaining = request.dailyNorm() == null
                ? null
                : CalorieCalculator.remaining(request.dailyNorm(), total);
        return new CalorieTotalResponse(total, remaining);
    }

    @PostMapping("/steps/summary")
    public StepsSummaryResponse summarizeSteps(@RequestBody StepsSummaryRequest request) {
        int total = StepCounter.totalForDay(request.entries());
        int goal = request.goal() == null ? StepCounter.DEFAULT_GOAL : request.goal();
        return new StepsSummaryResponse(
                total,
                goal,
                StepCounter.progressPercent(total, goal),
                StepCounter.isGoalReached(total, goal),
                StepCounter.stepsToGoal(total, goal));
    }

    public record BmiRequest(double weightKg, double heightCm) {}
    public record BmiResponse(double bmi, BmiCategory category, String disclaimer) {}

    public record DailyNormRequest(Gender gender, double weightKg, double heightCm, int age, ActivityLevel activity) {}
    public record DailyNormResponse(int bmr, int dailyNorm, String disclaimer) {}

    public record CalorieTotalRequest(List<Integer> entries, Integer dailyNorm) {}
    public record CalorieTotalResponse(int total, Integer remaining) {}

    public record StepsSummaryRequest(List<Integer> entries, Integer goal) {}
    public record StepsSummaryResponse(int total, int goal, int progressPercent, boolean goalReached, int stepsToGoal) {}
}
