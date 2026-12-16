package gpa.core;

/** قراءة الأرقام اللي بيكتبها المستخدم وتنسيق النتائج. */
public final class Numbers {
    private Numbers() {}

    /** بيقبل الأرقام العربية والإنجليزية، وبيرجّع NaN لو النص مش رقم موجب. */
    public static double parse(String text) {
        StringBuilder out = new StringBuilder();
        int dots = 0;
        int digits = 0;
        for (char c : text.trim().toCharArray()) {
            if (c >= '٠' && c <= '٩') {
                c = (char) ('0' + (c - '٠'));
            } else if (c >= '۰' && c <= '۹') {
                c = (char) ('0' + (c - '۰'));
            } else if (c == ',' || c == '٫' || c == '،') {
                c = '.';
            }
            if (c == '.') {
                dots++;
            } else if (c >= '0' && c <= '9') {
                digits++;
            } else {
                return Double.NaN;
            }
            out.append(c);
        }
        return digits == 0 || dots > 1 ? Double.NaN : Double.parseDouble(out.toString());
    }

    /** رقمين عشريين دايماً: 3.6 بتبقى 3.60 */
    public static String twoDecimals(double value) {
        long cents = Math.round((value + 1e-9) * 100);
        long rest = cents % 100;
        return cents / 100 + "." + (rest < 10 ? "0" : "") + rest;
    }

    /** أقصر شكل للرقم: 12.00 بتبقى 12 */
    public static String compact(double value) {
        String s = twoDecimals(value);
        if (s.endsWith(".00")) {
            return s.substring(0, s.length() - 3);
        }
        return s.endsWith("0") ? s.substring(0, s.length() - 1) : s;
    }
}
