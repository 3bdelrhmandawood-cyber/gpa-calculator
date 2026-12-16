package gpa.core;

import java.util.List;

/**
 * المعدل = مجموع (نقاط التقدير × الساعات) ÷ مجموع الساعات.
 * المواد الناقصة أو الغلط مش بتدخل في الحساب، وبتتعد في skipped.
 */
public final class GpaCalculator {
    private double points;
    private double hours;
    private int skipped;

    public GpaCalculator(List<Course> courses, GradeScale scale) {
        for (Course c : courses) {
            if (c.isComplete(scale)) {
                points += c.qualityPoints(scale);
                hours += c.hours();
            } else {
                skipped++;
            }
        }
    }

    public double getPoints() { return points; }
    public double getHours() { return hours; }
    public int getSkipped() { return skipped; }
    public boolean hasResult() { return hours > 0; }

    /** المعدل الفصلي. */
    public double termGpa() {
        return hours > 0 ? points / hours : 0;
    }

    /** المعدل التراكمي بعد إضافة الفصل ده على المعدل السابق. */
    public double cumulativeGpa(double previousGpa, double previousHours) {
        double total = hours + previousHours;
        return total > 0 ? (points + previousGpa * previousHours) / total : 0;
    }
}
