import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;

// حفظ المواد في ملف وقراءتها. كل مادة في سطر: الاسم ثم الساعات ثم التقدير
public class SubjectFile {
    private Path path = Path.of("subjects.txt");

    public void save(ArrayList<Subject> subjects) throws IOException {
        ArrayList<String> lines = new ArrayList<>();
        for (Subject s : subjects) {
            lines.add(s.getName() + "\t" + s.getHours() + "\t" + s.getGrade());
        }
        Files.write(path, lines);
    }

    public ArrayList<Subject> load() {
        ArrayList<Subject> subjects = new ArrayList<>();
        if (!Files.exists(path)) {
            return subjects; // أول مرة نفتح البرنامج
        }
        try {
            for (String line : Files.readAllLines(path)) {
                String[] parts = line.split("\t");
                subjects.add(new Subject(parts[0], Integer.parseInt(parts[1]), parts[2]));
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        return subjects;
    }
}
