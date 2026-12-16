// مادة واحدة: الاسم، وعدد الساعات، والتقدير
public class Subject {
    private String name;
    private int hours;
    private String grade;

    public Subject(String name, int hours, String grade) {
        this.name = name;
        this.hours = hours;
        this.grade = grade;
    }

    public String getName() {
        return name;
    }

    public int getHours() {
        return hours;
    }

    public String getGrade() {
        return grade;
    }
}
