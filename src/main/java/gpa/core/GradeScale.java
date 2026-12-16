package gpa.core;

import java.util.ArrayList;
import java.util.List;

/** نظام النقاط: من 4 أو من 5. */
public final class GradeScale {
    private final int max;
    private final List<Grade> grades = new ArrayList<>();

    private GradeScale(int max) {
        this.max = max;
    }

    public static GradeScale of(int max) {
        return max == 5 ? fivePoint() : fourPoint();
    }

    public static GradeScale fourPoint() {
        return new GradeScale(4)
            .add("A+", 4.0, 97).add("A", 4.0, 93).add("A-", 3.7, 89)
            .add("B+", 3.3, 84).add("B", 3.0, 80).add("B-", 2.7, 76)
            .add("C+", 2.3, 73).add("C", 2.0, 70).add("C-", 1.7, 67)
            .add("D+", 1.3, 64).add("D", 1.0, 60).add("F", 0.0, 0);
    }

    public static GradeScale fivePoint() {
        return new GradeScale(5)
            .add("A+", 5.0, 95).add("A", 4.75, 90)
            .add("B+", 4.5, 85).add("B", 4.0, 80)
            .add("C+", 3.5, 75).add("C", 3.0, 70)
            .add("D+", 2.5, 65).add("D", 2.0, 60).add("F", 1.0, 0);
    }

    private GradeScale add(String letter, double points, double minScore) {
        grades.add(new Grade(letter, points, minScore));
        return this;
    }

    public int getMax() { return max; }
    public List<Grade> getGrades() { return grades; }

    /** التقدير بالحرف، أو null لو مش موجود في النظام ده. */
    public Grade byLetter(String letter) {
        for (Grade g : grades) {
            if (g.getLetter().equals(letter)) {
                return g;
            }
        }
        return null;
    }

    /** التقدير المقابل لدرجة من 100، أو null لو الدرجة غلط. */
    public Grade byScore(double score) {
        if (!(score >= 0 && score <= 100)) {
            return null;
        }
        Grade best = null;
        for (Grade g : grades) {
            if (score >= g.getMinScore() && (best == null || g.getMinScore() > best.getMinScore())) {
                best = g;
            }
        }
        return best;
    }
}
