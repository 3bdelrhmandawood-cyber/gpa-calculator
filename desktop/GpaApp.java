import java.awt.*;
import java.awt.event.*;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.concurrent.CompletableFuture;

// شاشة البرنامج: Frame بيستقبل ضغطات الأزرار بنفسه
public class GpaApp extends Frame implements ActionListener {
    // ---------- عناصر الشاشة (Components) ----------
    private TextField nameField = new TextField(20);
    private TextField hoursField = new TextField(5);
    private Choice gradeChoice = new Choice();
    private List subjectList = new List(10);
    private Button addButton = new Button("Add Subject");
    private Button deleteButton = new Button("Delete");
    private Button clearButton = new Button("Clear All");
    private Button calculateButton = new Button("Calculate GPA");
    private Label resultLabel = new Label("GPA: -", Label.CENTER);
    private Label messageLabel = new Label("Loading...", Label.CENTER);

    // ---------- البيانات ----------
    private ArrayList<Subject> subjects = new ArrayList<>();
    private HashSet<String> names = new HashSet<>(); // لمنع تكرار المادة
    private GpaCalculator calculator = new GpaCalculator();
    private SubjectFile file = new SubjectFile();
    private Thread saveThread;

    public static void main(String[] args) {
        new GpaApp().setVisible(true);
    }

    public GpaApp() {
        super("GPA Calculator");
        buildScreen();
        connectEvents();
        setButtonsEnabled(false); // لحد ما التحميل يخلص
        loadSubjects();
        setSize(460, 480);
        setLocationRelativeTo(null); // في نص الشاشة
    }

    // ---------- 1. بناء الشاشة ----------

    private void buildScreen() {
        for (String grade : GpaCalculator.GRADES) {
            gradeChoice.add(grade);
        }

        Panel inputPanel = new Panel(new GridLayout(3, 2, 8, 8));
        inputPanel.add(new Label("Subject name:"));
        inputPanel.add(nameField);
        inputPanel.add(new Label("Credit hours:"));
        inputPanel.add(hoursField);
        inputPanel.add(new Label("Grade:"));
        inputPanel.add(gradeChoice);

        Panel buttonPanel = new Panel(new FlowLayout());
        buttonPanel.add(addButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(clearButton);
        buttonPanel.add(calculateButton);

        resultLabel.setFont(new Font("SansSerif", Font.BOLD, 24));
        Panel bottomPanel = new Panel(new BorderLayout());
        bottomPanel.add(buttonPanel, BorderLayout.NORTH);
        bottomPanel.add(resultLabel, BorderLayout.CENTER);
        bottomPanel.add(messageLabel, BorderLayout.SOUTH);

        setLayout(new BorderLayout(10, 10));
        add(inputPanel, BorderLayout.NORTH);
        add(subjectList, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);
    }

    // ---------- 2. ربط الأزرار بالأحداث ----------

    private void connectEvents() {
        addButton.addActionListener(this);
        deleteButton.addActionListener(this);
        clearButton.addActionListener(this);
        calculateButton.addActionListener(this);

        // علامة X مابتقفلش نافذة AWT لوحدها
        addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent e) {
                waitForSave();
                System.exit(0);
            }
        });
    }

    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == addButton) {
            addSubject();
        } else if (e.getSource() == deleteButton) {
            deleteSubject();
        } else if (e.getSource() == clearButton) {
            clearAll();
        } else if (e.getSource() == calculateButton) {
            calculateGpa();
        }
    }

    // ---------- 3. أوامر البرنامج ----------

    private void addSubject() {
        String name = nameField.getText().replace("\t", " ").trim();
        if (name.isEmpty()) {
            messageLabel.setText("Enter the subject name.");
            return;
        }

        int hours;
        try {
            hours = Integer.parseInt(hoursField.getText().trim());
        } catch (NumberFormatException ex) {
            messageLabel.setText("Credit hours must be a whole number.");
            return;
        }
        if (hours < 1 || hours > 30) {
            messageLabel.setText("Credit hours must be from 1 to 30.");
            return;
        }

        // add بترجّع false لو الاسم موجود قبل كده
        if (!names.add(name.toLowerCase())) {
            messageLabel.setText("This subject is already in the list.");
            return;
        }

        subjects.add(new Subject(name, hours, gradeChoice.getSelectedItem()));
        nameField.setText("");
        hoursField.setText("");
        nameField.requestFocus();
        listChanged("Subject added.");
    }

    private void deleteSubject() {
        int index = subjectList.getSelectedIndex(); // -1 لو مفيش اختيار
        if (index == -1) {
            messageLabel.setText("Select a subject to delete.");
            return;
        }
        Subject removed = subjects.remove(index);
        names.remove(removed.getName().toLowerCase());
        listChanged("Subject deleted.");
    }

    private void clearAll() {
        subjects.clear();
        names.clear();
        listChanged("All subjects cleared.");
    }

    private void calculateGpa() {
        if (subjects.isEmpty()) {
            messageLabel.setText("Add at least one subject first.");
            return;
        }
        double gpa = calculator.calculate(subjects);
        resultLabel.setText(String.format("GPA: %.2f", gpa));
        messageLabel.setText("Calculated from " + subjects.size() + " subject(s).");
    }

    private void listChanged(String message) {
        showSubjects();
        resultLabel.setText("GPA: -"); // النتيجة القديمة مابقتش صحيحة
        messageLabel.setText(message);
        saveSubjects();
    }

    private void showSubjects() {
        subjectList.removeAll();
        for (Subject s : subjects) {
            subjectList.add(s.getName() + "  |  " + s.getHours() + " hours  |  " + s.getGrade());
        }
    }

    private void setButtonsEnabled(boolean enabled) {
        addButton.setEnabled(enabled);
        deleteButton.setEnabled(enabled);
        clearButton.setEnabled(enabled);
        calculateButton.setEnabled(enabled);
    }

    // ---------- 4. الملفات في الخلفية ----------

    // Asynchronous: الشاشة تفتح فوراً والملف بيتقرا في الخلفية
    private void loadSubjects() {
        CompletableFuture.supplyAsync(() -> file.load())
            .thenAccept(loaded -> EventQueue.invokeLater(() -> finishLoading(loaded)))
            .exceptionally(error -> {
                showMessageLater("Could not read subjects.txt");
                return null;
            });
    }

    private void finishLoading(ArrayList<Subject> loaded) {
        subjects = loaded;
        for (Subject s : subjects) {
            names.add(s.getName().toLowerCase());
        }
        showSubjects();
        setButtonsEnabled(true);
        messageLabel.setText("Ready.");
    }

    // Thread: الحفظ في الخلفية من غير ما الشاشة تقف
    private void saveSubjects() {
        waitForSave(); // عشان حفظين مايكتبوش في الملف مع بعض
        ArrayList<Subject> copy = new ArrayList<>(subjects);
        saveThread = new Thread(() -> {
            try {
                file.save(copy);
            } catch (IOException ex) {
                showMessageLater("Could not save subjects.txt");
            }
        });
        saveThread.start();
    }

    // join: استنى لحد ما الحفظ يخلص
    private void waitForSave() {
        if (saveThread == null) {
            return;
        }
        try {
            saveThread.join();
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
        }
    }

    // عناصر AWT تتعدل من thread الشاشة بس
    private void showMessageLater(String message) {
        EventQueue.invokeLater(() -> messageLabel.setText(message));
    }
}
