package hei.school;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;

public final class GradeCalculator {

    private static final BigDecimal POINTS_SCALE = new BigDecimal("20");
    private static final BigDecimal DAILY_PENALTY = new BigDecimal("0.10");
    private static final BigDecimal MAX_PENALTY = new BigDecimal("0.50");
    private static final int GRADE_SCALE = 1;

    private GradeCalculator() {
    }

    public static int lateDays(LocalDate deadline, LocalDateTime submittedAt) {
        if (deadline == null || submittedAt == null) {
            return 0;
        }
        LocalDateTime endOfDeadlineDay = deadline.plusDays(1).atStartOfDay();
        Duration delay = Duration.between(endOfDeadlineDay, submittedAt);
        if (delay.isNegative() || delay.isZero()) {
            return 0;
        }
        long seconds = delay.getSeconds();
        if (delay.getNano() > 0) {
            seconds++;
        }
        return (int) ((seconds + 86_399) / 86_400);
    }

    public static BigDecimal penaltyRate(int lateDays) {
        if (lateDays <= 0) {
            return BigDecimal.ZERO;
        }
        BigDecimal rate = DAILY_PENALTY.multiply(BigDecimal.valueOf(lateDays));
        return rate.min(MAX_PENALTY);
    }

    public static BigDecimal gradeOutOf20(
            BigDecimal rawPoints, BigDecimal maxPoints, LocalDate deadline, LocalDateTime submittedAt) {
        BigDecimal kept = BigDecimal.ONE.subtract(penaltyRate(lateDays(deadline, submittedAt)));
        BigDecimal numerator = rawPoints.multiply(POINTS_SCALE).multiply(kept);
        BigDecimal grade = numerator.divide(maxPoints, GRADE_SCALE, RoundingMode.HALF_UP);
        return grade.max(BigDecimal.ZERO);
    }
}
