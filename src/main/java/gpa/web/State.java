package gpa.web;

import gpa.core.Course;
import gpa.core.Grade;
import gpa.core.GradeScale;
import java.util.ArrayList;
import java.util.List;

/** كل بيانات البرنامج، مع حفظها واسترجاعها كنص (سطر لكل عنصر). */
final class State {
    final List<Course> courses = new ArrayList<>();
    final GradeScale four = GradeScale.fourPoint();
    final GradeScale five = GradeScale.fivePoint();
    boolean useFive;
    boolean byScore;
    String previousGpa = "";
    String previousHours = "";

    GradeScale scale() {
        return useFive ? five : four;
    }

    private static String clean(String s) {
        return s.replace('\t', ' ').replace('\n', ' ').replace('\r', ' ');
    }

    String encode() {
        StringBuilder sb = new StringBuilder();
        sb.append("settings\t").append(useFive).append('\t').append(byScore).append('\t')
            .append(clean(previousGpa)).append('\t').append(clean(previousHours)).append('\n');
        for (GradeScale s : List.of(four, five)) {
            for (Grade g : s.getGrades()) {
                sb.append("grade\t").append(s.getMax()).append('\t').append(g.getLetter()).append('\t')
                    .append(g.getPoints()).append('\t').append(g.getMinScore()).append('\n');
            }
        }
        for (Course c : courses) {
            sb.append("course\t").append(clean(c.getName())).append('\t').append(clean(c.getHoursText())).append('\t')
                .append(c.isByScore()).append('\t').append(clean(c.getResult())).append('\n');
        }
        return sb.toString();
    }

    static State decode(String text) {
        State st = new State();
        for (String line : text.split("\n")) {
            String[] f = line.split("\t", -1);
            if (f.length != 5) {
                continue;
            }
            switch (f[0]) {
                case "settings" -> {
                    st.useFive = f[1].equals("true");
                    st.byScore = f[2].equals("true");
                    st.previousGpa = f[3];
                    st.previousHours = f[4];
                }
                case "grade" -> {
                    Grade g = (f[1].equals("5") ? st.five : st.four).byLetter(f[2]);
                    if (g != null) {
                        g.setPoints(Double.parseDouble(f[3]));
                        g.setMinScore(Double.parseDouble(f[4]));
                    }
                }
                case "course" -> st.courses.add(new Course(f[1], f[2], f[3].equals("true"), f[4]));
                default -> { }
            }
        }
        return st;
    }
}
