package gpa.web;

import static gpa.web.Dom.*;

import gpa.core.Course;
import gpa.core.GpaCalculator;
import gpa.core.Grade;
import gpa.core.GradeScale;
import gpa.core.Numbers;
import java.util.ArrayList;
import java.util.List;
import org.teavm.jso.JSObject;

/** واجهة الموقع: بتربط الأزرار والخانات بكلاسات الحساب في gpa.core. */
public final class Main {
    private static final String KEY = "gpa-calculator";

    /** عناصر صف المادة اللي بتتحدث مع كل تعديل. */
    private record Row(JSObject hours, JSObject result, JSObject letter, JSObject points) {}

    private final List<Row> rows = new ArrayList<>();
    private State state = State.decode(load(KEY));
    private State undo;

    public static void main(String[] args) {
        new Main().start();
    }

    private void start() {
        on(id("add"), "submit", this::addCourse);
        for (String f : List.of("name", "hours", "grade", "score")) {
            on(id(f), "input", () -> {
                invalid(id(f), false);
                message("ferr", "");
            });
        }
        on(id("mode"), "click", () -> {
            state.byScore = !state.byScore;
            message("ferr", "");
            showMode();
            save();
            focus(id(state.byScore ? "score" : "grade"));
        });
        on(id("calc"), "click", this::calculate);
        on(id("clear"), "click", this::clearAll);
        on(id("ub"), "click", this::restore);
        on(id("demo"), "click", this::loadExample);
        on(id("pg"), "input", () -> {
            state.previousGpa = value(id("pg"));
            update();
        });
        on(id("ph"), "input", () -> {
            state.previousHours = value(id("ph"));
            update();
        });
        on(id("s4"), "change", () -> chooseScale(false));
        on(id("s5"), "change", () -> chooseScale(true));
        on(id("reset"), "click", this::resetTable);
        showAll();
    }

    // ---------- الأوامر ----------

    private void addCourse() {
        String result = value(id(state.byScore ? "score" : "grade")).trim();
        Course c = new Course(value(id("name")).trim(), value(id("hours")).trim(), state.byScore, result);
        boolean noName = c.getName().isEmpty();
        boolean badHours = !c.hasValidHours();
        boolean badResult = c.grade(state.scale()) == null;
        JSObject resultField = id(state.byScore ? "score" : "grade");
        invalid(id("name"), noName);
        invalid(id("hours"), badHours);
        invalid(resultField, badResult);
        if (noName) {
            message("ferr", "اكتب اسم المادة.");
            focus(id("name"));
        } else if (badHours) {
            message("ferr", "اكتب عدد ساعات صحيح، أكبر من 0 وحتى 30.");
            focus(id("hours"));
        } else if (badResult) {
            message("ferr", state.byScore ? "اكتب درجة من 0 إلى 100." : "اختر التقدير.");
            focus(resultField);
        } else {
            message("ferr", "");
            hide(id("undo"), true);
            state.courses.add(c);
            for (String f : List.of("name", "hours", "grade", "score")) {
                setValue(id(f), "");
            }
            showCourses();
            focus(id("name"));
        }
    }

    private void calculate() {
        if (!new GpaCalculator(state.courses, state.scale()).hasResult()) {
            message("ferr", state.courses.isEmpty() ? "أضف مادة واحدة على الأقل الأول."
                : "مفيش مواد بياناتها كاملة. راجع الخانات الحمراء.");
            return;
        }
        message("ferr", "");
        update();
        showResult(id("ring"), id("res"));
    }

    private void deleteCourse(Course c) {
        remember("اتحذفت مادة \"" + c.getName() + "\".");
        state.courses.remove(c);
        showCourses();
        focus(id("ub"));
    }

    private void clearAll() {
        remember("اتمسحت كل البيانات.");
        state.courses.clear();
        state.previousGpa = "";
        state.previousHours = "";
        showAll();
        focus(id("ub"));
    }

    private void remember(String what) {
        undo = State.decode(state.encode());
        text(id("ut"), what);
        hide(id("undo"), false);
    }

    private void restore() {
        if (undo != null) {
            state.courses.clear();
            state.courses.addAll(undo.courses);
            state.previousGpa = undo.previousGpa;
            state.previousHours = undo.previousHours;
            undo = null;
        }
        hide(id("undo"), true);
        showAll();
        focus(id("name"));
    }

    private void loadExample() {
        String[][] sample = {{"رياضيات 1", "3", "A"}, {"فيزياء عامة", "4", "B+"}, {"مقدمة في البرمجة", "3", "A+"},
            {"لغة إنجليزية", "2", "B"}, {"إحصاء", "3", "C+"}};
        for (String[] s : sample) {
            state.courses.add(new Course(s[0], s[1], false, s[2]));
        }
        hide(id("undo"), true);
        showCourses();
    }

    private void chooseScale(boolean five) {
        state.useFive = five;
        showAll();
    }

    private void resetTable() {
        for (Grade g : GradeScale.of(state.scale().getMax()).getGrades()) {
            Grade mine = state.scale().byLetter(g.getLetter());
            mine.setPoints(g.getPoints());
            mine.setMinScore(g.getMinScore());
        }
        showAll();
    }

    // ---------- العرض ----------

    private void showAll() {
        check(id(state.useFive ? "s5" : "s4"));
        setValue(id("pg"), state.previousGpa);
        setValue(id("ph"), state.previousHours);
        fillGrades(id("grade"), "");
        showMode();
        showTable();
        showCourses();
    }

    private void showMode() {
        hide(id("grade"), state.byScore);
        hide(id("score"), !state.byScore);
        text(id("gl"), state.byScore ? "الدرجة" : "التقدير");
        attr(id("gl"), "for", state.byScore ? "score" : "grade");
        text(id("mode"), state.byScore ? "اختر التقدير" : "أدخل الدرجة");
    }

    private void fillGrades(JSObject select, String chosen) {
        clear(select);
        if (state.scale().byLetter(chosen) == null) {
            option(select, "", "اختر");
        }
        for (Grade g : state.scale().getGrades()) {
            option(select, g.getLetter(), g.getLetter());
        }
        setValue(select, state.scale().byLetter(chosen) == null ? "" : chosen);
    }

    private static void option(JSObject select, String value, String label) {
        JSObject o = child(select, "option", "");
        attr(o, "value", value);
        text(o, label);
    }

    private static JSObject child(JSObject parent, String tag, String cssClass) {
        JSObject el = create(tag);
        if (!cssClass.isEmpty()) {
            attr(el, "class", cssClass);
        }
        append(parent, el);
        return el;
    }

    private static JSObject input(JSObject parent, String cssClass, String domId, String value, String label) {
        JSObject el = child(parent, "input", cssClass);
        attr(el, "id", domId);
        attr(el, "aria-label", label);
        setValue(el, value);
        return el;
    }

    private void showCourses() {
        JSObject list = id("list");
        clear(list);
        rows.clear();
        for (int i = 0; i < state.courses.size(); i++) {
            Course c = state.courses.get(i);
            JSObject li = child(list, "li", "row");

            JSObject name = input(li, "nm", "n" + i, c.getName(), "اسم المادة");
            attr(name, "maxlength", "80");
            on(name, "input", () -> {
                c.setName(value(name));
                save();
            });

            JSObject hours = input(li, "", "h" + i, c.getHoursText(), "ساعات " + c.getName());
            attr(hours, "inputmode", "decimal");
            on(hours, "input", () -> {
                c.setHoursText(value(hours));
                update();
            });

            JSObject result;
            JSObject letter = null;
            if (c.isByScore()) {
                JSObject box = child(li, "span", "sc");
                result = input(box, "", "g" + i, c.getResult(), "درجة " + c.getName() + " من 100");
                attr(result, "inputmode", "decimal");
                letter = child(box, "b", "");
            } else {
                result = child(li, "select", "");
                attr(result, "id", "g" + i);
                attr(result, "aria-label", "تقدير " + c.getName());
                fillGrades(result, c.getResult());
            }
            JSObject field = result;
            on(field, "input", () -> {
                c.setResult(value(field));
                update();
            });

            JSObject points = child(li, "span", "n");
            JSObject delete = child(li, "button", "x");
            attr(delete, "aria-label", "حذف " + c.getName());
            text(delete, "×");
            on(delete, "click", () -> deleteCourse(c));
            rows.add(new Row(hours, result, letter, points));
        }
        boolean empty = state.courses.isEmpty();
        hide(id("empty"), !empty);
        hide(id("clear"), empty);
        hide(id("hd"), empty);
        hide(list, empty);
        text(id("lt"), empty ? "المواد" : "المواد (" + state.courses.size() + ")");
        update();
    }

    private void showTable() {
        JSObject table = id("tab");
        clear(table);
        int max = state.scale().getMax();
        for (Grade g : state.scale().getGrades()) {
            JSObject row = child(table, "div", "g");
            text(child(row, "b", ""), g.getLetter());
            JSObject points = tableField(row, "نقاط", "p" + g.getLetter(), g.getPoints());
            on(points, "input", () -> {
                double v = Numbers.parse(value(points));
                invalid(points, !(v <= max));
                if (v <= max) {
                    g.setPoints(v);
                    update();
                }
            });
            JSObject score = tableField(row, "من درجة", "m" + g.getLetter(), g.getMinScore());
            on(score, "input", () -> {
                double v = Numbers.parse(value(score));
                invalid(score, !(v <= 100));
                if (v <= 100) {
                    g.setMinScore(v);
                    update();
                }
            });
        }
    }

    private static JSObject tableField(JSObject row, String label, String domId, double value) {
        JSObject box = child(row, "label", "");
        text(child(box, "span", ""), label);
        JSObject el = input(box, "", domId, Numbers.compact(value), label + " " + domId.substring(1));
        attr(el, "inputmode", "decimal");
        return el;
    }

    /** بيعيد الحساب ويحدّث الأرقام من غير ما يعيد رسم القائمة. */
    private void update() {
        GradeScale scale = state.scale();
        for (int i = 0; i < rows.size(); i++) {
            Course c = state.courses.get(i);
            Row r = rows.get(i);
            Grade g = c.grade(scale);
            invalid(r.hours(), !c.hasValidHours());
            invalid(r.result(), g == null);
            text(r.points(), c.isComplete(scale) ? Numbers.compact(c.qualityPoints(scale)) : "–");
            if (r.letter() != null) {
                text(r.letter(), g == null ? "" : g.getLetter());
            }
        }

        double prevGpa = Numbers.parse(state.previousGpa);
        double prevHours = Numbers.parse(state.previousHours);
        boolean hasGpa = !state.previousGpa.trim().isEmpty();
        boolean hasHours = !state.previousHours.trim().isEmpty();
        boolean badGpa = hasGpa && !(prevGpa <= scale.getMax());
        boolean badHours = hasHours && !(prevHours > 0 && prevHours <= 400);
        invalid(id("pg"), badGpa);
        invalid(id("ph"), badHours);
        message("perr", badGpa ? "المعدل السابق لازم يكون بين 0 و" + scale.getMax() + "."
            : badHours ? "الساعات المكتسبة لازم تكون رقم أكبر من 0 وحتى 400."
            : hasGpa != hasHours ? "اكتب المعدل السابق والساعات المكتسبة مع بعض." : "");

        GpaCalculator calc = new GpaCalculator(state.courses, scale);
        boolean cumulative = calc.hasResult() && hasGpa && hasHours && !badGpa && !badHours;
        double points = calc.getPoints() + (cumulative ? prevGpa * prevHours : 0);
        double hours = calc.getHours() + (cumulative ? prevHours : 0);
        double gpa = cumulative ? calc.cumulativeGpa(prevGpa, prevHours) : calc.termGpa();

        text(id("rt"), cumulative ? "المعدل التراكمي" : "المعدل الفصلي");
        text(id("gpa"), calc.hasResult() ? Numbers.twoDecimals(gpa) : "–");
        text(id("of"), "من " + scale.getMax());
        text(id("sub"), cumulative ? "معدل الفصل ده: " + Numbers.twoDecimals(calc.termGpa())
            : calc.hasResult() ? "" : "أضف موادك وهيظهر معدلك هنا");
        text(id("eq"), calc.hasResult()
            ? Numbers.compact(points) + " نقطة ÷ " + Numbers.compact(hours) + " ساعة" : "");
        message("warn", calc.getSkipped() == 0 ? ""
            : "مواد مش محسوبة: " + calc.getSkipped() + ". راجع الخانات المعلّمة بالأحمر.");
        save();
    }

    private static void message(String elementId, String what) {
        text(id(elementId), what);
        hide(id(elementId), what.isEmpty());
    }

    private void save() {
        store(KEY, state.encode());
    }
}
