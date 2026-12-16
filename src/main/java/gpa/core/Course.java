package gpa.core;

/** مادة واحدة. بتحتفظ بالنص زي ما اتكتب عشان المستخدم يقدر يصلّحه. */
public final class Course {
    public static final double MAX_HOURS = 30;

    private String name;
    private String hoursText;
    private final boolean byScore;
    /** حرف التقدير، أو الدرجة من 100 لو byScore. */
    private String result;

    public Course(String name, String hoursText, boolean byScore, String result) {
        this.name = name;
        this.hoursText = hoursText;
        this.byScore = byScore;
        this.result = result;
    }

    public String getName() { return name; }
    public String getHoursText() { return hoursText; }
    public boolean isByScore() { return byScore; }
    public String getResult() { return result; }
    public void setName(String name) { this.name = name; }
    public void setHoursText(String hoursText) { this.hoursText = hoursText; }
    public void setResult(String result) { this.result = result; }

    public double hours() { return Numbers.parse(hoursText); }

    public boolean hasValidHours() {
        return hours() > 0 && hours() <= MAX_HOURS;
    }

    public Grade grade(GradeScale scale) {
        return byScore ? scale.byScore(Numbers.parse(result)) : scale.byLetter(result);
    }

    public boolean isComplete(GradeScale scale) {
        return hasValidHours() && grade(scale) != null;
    }

    /** نقاط المادة = نقاط التقدير × عدد الساعات. */
    public double qualityPoints(GradeScale scale) {
        return grade(scale).getPoints() * hours();
    }
}
