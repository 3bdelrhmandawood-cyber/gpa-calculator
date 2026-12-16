package gpa.core;

/** تقدير واحد: الحرف، وعدد نقاطه، وأقل درجة من 100 بتجيبه. */
public final class Grade {
    private final String letter;
    private double points;
    private double minScore;

    public Grade(String letter, double points, double minScore) {
        this.letter = letter;
        this.points = points;
        this.minScore = minScore;
    }

    public String getLetter() { return letter; }
    public double getPoints() { return points; }
    public double getMinScore() { return minScore; }
    public void setPoints(double points) { this.points = points; }
    public void setMinScore(double minScore) { this.minScore = minScore; }
}
