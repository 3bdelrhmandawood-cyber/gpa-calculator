import java.util.ArrayList;
import java.util.HashMap;

// منطق الحساب بس، ومالوش علاقة بالشاشة
public class GpaCalculator {
    // الترتيب اللي هيظهر في القائمة المنسدلة (HashMap مابتحفظش الترتيب)
    public static final String[] GRADES =
        {"A+", "A", "A-", "B+", "B", "B-", "C+", "C", "C-", "D+", "D", "F"};

    // Key = التقدير، Value = النقاط
    private HashMap<String, Double> points = new HashMap<>();

    public GpaCalculator() {
        points.put("A+", 4.0);
        points.put("A", 4.0);
        points.put("A-", 3.7);
        points.put("B+", 3.3);
        points.put("B", 3.0);
        points.put("B-", 2.7);
        points.put("C+", 2.3);
        points.put("C", 2.0);
        points.put("C-", 1.7);
        points.put("D+", 1.3);
        points.put("D", 1.0);
        points.put("F", 0.0);
    }

    // المعدل = مجموع (النقاط × الساعات) ÷ مجموع الساعات
    public double calculate(ArrayList<Subject> subjects) {
        double totalPoints = 0;
        int totalHours = 0;
        for (Subject s : subjects) {
            totalPoints += points.get(s.getGrade()) * s.getHours();
            totalHours += s.getHours();
        }
        if (totalHours == 0) {
            return 0;
        }
        return totalPoints / totalHours;
    }
}
