package de.raphicraft.grenzzeichen.block.entity.client;

import java.time.LocalDate;
import java.util.Locale;

/**
 * Paints the BR 442 (Talent 2) cab screens: Zugdiagnose, MFA, EBuLa and the GSM-R radio.
 * Free of Minecraft classes so the layouts can be previewed offline; {@link Br442Displays}
 * maps each canvas onto the screen glass of the model.
 */
final class Br442Screens {
    static final int WIDTH = 256;
    static final int HEIGHT = 210;
    static final int RADIO_HEIGHT = 115;

    private static final int BACKGROUND = 0xff1d273e;
    private static final int MFA_BACKGROUND = 0xff16223d;
    private static final int WHITE = 0xffececec;
    private static final int FRAME = 0xffbfc5cd;
    private static final int GAUGE = 0xffd1d2d3;
    private static final int HUB = 0xffd6d6d7;
    private static final int LIGHT = 0xffeeeeef;
    private static final int INK = 0xff26282a;
    private static final int SIFA = 0xfff3f780;
    private static final int GREEN = 0xff37ef50;
    private static final int RED = 0xffff575d;
    private static final int BLUE = 0xff4b65eb;
    private static final int MARKER = 0xff5e7df1;
    private static final int YELLOW = 0xffe5e95e;
    private static final int FAINT_YELLOW = 0xffd0d3a4;
    private static final int MAGENTA = 0xffff8ef1;
    private static final int HATCH = 0xff9b7f98;
    private static final int STATUS = 0xffedeec0;
    private static final int STATUS_INK = 0xff5f603a;
    private static final int KEY_BAR = 0xffd7d7d7;
    private static final int KEY = 0xffbfc0c0;
    private static final int KEY_LIGHT = 0xffe9e9e9;
    private static final int KEY_SHADOW = 0xff949597;
    private static final int KEY_INK = 0xff7b7c7f;
    private static final int LCD = 0xff2c2d2e;
    private static final int LCD_INK = 0xff7c847e;
    private static final int LCD_DIM = 0xff4a504c;
    private static final float LINE = 1.1f;
    private static final float THIN = 0.7f;
    private static final double TRACTION_KN = 200;
    private static final double BRAKE_KN = 150;
    private static final LocalDate FIRST_DAY = LocalDate.of(2026, 12, 9);
    private static final String[] WEEKDAYS = {"Mo", "Di", "Mi", "Do", "Fr", "Sa", "So"};
    private static final String[][] UNITS = {
            {"442 249-9", "442 749-8"}, {"442 266-3", "442 766-2"}, {"442 244-0", "442 744-9"}};

    interface Canvas {
        void quad(double x1, double y1, double x2, double y2, double x3, double y3, double x4, double y4, int color);

        /** Draws text with its top-left corner at x, y; the font is 8 units tall before scaling. */
        void text(String value, float x, float y, float scale, int color);

        /** Unscaled advance width, including the one-unit gap after the last glyph. */
        int textWidth(String value);
    }

    /**
     * @param force      actual force, -1 is full braking and +1 is full traction
     * @param setPoint   driver's set-point on the same scale
     * @param clockTicks midnight-based time of day; 1000 ticks are an hour
     * @param day        in-game days since the timetable's first day
     */
    record State(boolean trainData, double speedKmh, double force, double setPoint,
                 long clockTicks, long day, boolean doorLamp) {}

    private Br442Screens() {}

    static String clock(long ticks, boolean withSeconds) {
        int hours = (int) (ticks / 1000);
        int minutes = (int) (ticks % 1000 * 60 / 1000);
        if (!withSeconds)
            return String.format(Locale.ROOT, "%02d:%02d", hours, minutes);
        int seconds = (int) (ticks % 1000 * 3600 / 1000 % 60);
        return String.format(Locale.ROOT, "%02d:%02d:%02d", hours, minutes, seconds);
    }

    private static String date(State s, boolean weekday) {
        LocalDate date = FIRST_DAY.plusDays(s.day());
        String text = String.format(Locale.ROOT, "%02d.%02d.%02d",
                date.getDayOfMonth(), date.getMonthValue(), date.getYear() % 100);
        return weekday ? WEEKDAYS[date.getDayOfWeek().getValue() - 1] + ", " + text : text;
    }

    private static double speed(State s) {
        return s.trainData() ? Math.max(0, s.speedKmh()) : 0;
    }

    private static double force(State s) {
        return Math.max(-1, Math.min(1, s.force()));
    }

    // ---------------------------------------------------------------- Zugdiagnose (left)

    static void diagnosis(Canvas c, State s) {
        rect(c, 0, 0, WIDTH, HEIGHT, BACKGROUND);
        for (int unit = 0; unit < UNITS.length; unit++)
            unit(c, s, 1.5 + unit * 47.3, unit);

        vline(c, 187.5, 0, 28, LINE, FRAME);
        vline(c, 249.5, 0, 28, LINE, FRAME);
        hline(c, 187.5, 249.5, 28, LINE, FRAME);
        centered(c, date(s, true), 218.5, 5.5, 0.66f, WHITE);
        centered(c, clock(s.clockTicks(), true), 218.5, 19, 1.1f, WHITE);

        outline(c, 191.5, 62.5, 251.5, 75.5, THIN, FRAME);
        outline(c, 192.5, 100.5, 253, 114.5, THIN, FRAME);
        double force = force(s);
        long kiloNewton = Math.round(force * (force < 0 ? BRAKE_KN : TRACTION_KN));
        right(c, kiloNewton + " kN", 250.5, 107.5, 0.9f, WHITE);

        rect(c, 193.5, 131.2, 254.5, 140.4, BLUE);
        rect(c, 193.5, 140.4, 254.5, 149.8, YELLOW);
        right(c, "kWh", 252.5, 135.8, 0.6f, WHITE);
        right(c, "kWh", 252.5, 145.1, 0.6f, FAINT_YELLOW);

        hline(c, 3, 254.5, 178.5, LINE, WHITE);
        String[] keys = {"", "W", "ZUG", "Zug-\nBesy", "B", "V/A", "Status", "FIS", "S", ""};
        for (int i = 0; i <= keys.length; i++)
            vline(c, 3 + 25.15 * i, 178.5, HEIGHT, LINE, WHITE);
        for (int i = 0; i < keys.length; i++) {
            double x = 3 + 25.15 * (i + 0.5);
            String[] lines = keys[i].split("\n");
            if (lines.length == 2) {
                centered(c, lines[0], x, 189.5, 0.68f, WHITE);
                centered(c, lines[1], x, 198.5, 0.68f, WHITE);
            } else {
                centered(c, lines[0], x, 194.5, 0.72f, WHITE);
            }
        }
    }

    private static void unit(Canvas c, State s, double left, int unit) {
        double right = left + 46, mid = left + 23;
        outline(c, left, 4.4, right, 15.3, LINE, WHITE);
        centered(c, "Zug " + (unit + 1), mid, 9.9, 0.9f, WHITE);
        outline(c, left, 15.8, left + 22.8, 22.6, THIN, WHITE);
        outline(c, left + 23.2, 15.8, right, 22.6, THIN, WHITE);
        centered(c, UNITS[unit][0], left + 11.4, 19.2, 0.36f, WHITE);
        centered(c, UNITS[unit][1], left + 34.6, 19.2, 0.36f, WHITE);
        outline(c, left, 23.2, right, 30.6, THIN, WHITE);
        centered(c, "<< Text >>", mid, 27, 0.45f, WHITE);

        outline(c, left, 31.2, right, 123.5, LINE, WHITE);
        c.text("%", (float) left + 7.2f, 33f, 0.42f, WHITE);
        double bottom = 110.9, perCent = 0.693;
        vline(c, left + 18.4, bottom - 100 * perCent, bottom, 0.5f, WHITE);
        for (int value = 0; value <= 100; value += 5) {
            double y = bottom - value * perCent;
            hline(c, left + (value % 10 == 0 ? 14.6 : 16.4), left + 18.4, y, 0.6f, WHITE);
            if (value % 10 == 0)
                right(c, Integer.toString(value), left + 13.8, y, 0.4f, WHITE);
        }
        outline(c, left + 20, bottom - 100 * perCent - 0.6, left + 29.6, bottom + 0.4, 0.6f, WHITE);
        double force = force(s);
        double fill = Math.abs(force) * 100;
        if (fill >= 0.5)
            rect(c, left + 20.6, bottom - fill * perCent, left + 29, bottom - 0.2, force > 0 ? BLUE : YELLOW);
        double marker = bottom - Math.min(1, Math.abs(s.setPoint())) * 100 * perCent;
        triangle(c, left + 16.2, marker - 2.5, left + 21.8, marker, left + 16.2, marker + 2.5, MARKER);

        outline(c, left + 11.8, 114.6, left + 21.8, 122.4, THIN, WHITE);
        outline(c, left + 22.6, 114.6, left + 33.2, 122.4, THIN, WHITE);
        centered(c, "Mg", left + 16.8, 118.5, 0.55f, WHITE);
        centered(c, "Mg", left + 27.9, 118.5, 0.55f, WHITE);

        outline(c, left, 124.2, right, 134.6, LINE, WHITE);
        centered(c, "15.0 kV", mid, 129.6, 0.8f, WHITE);
        outline(c, left, 135, right, 153.3, LINE, WHITE);
        rect(c, left + 17.5, 139.3, left + 28.5, 150.8, MAGENTA);
        centered(c, "kN", mid, 145.2, 0.66f, INK);
        segment(c, left + 18.4, 149.8, left + 27.6, 140.3, 0.5f, HATCH);
    }

    // ---------------------------------------------------------------- MFA (centre)

    static void mfa(Canvas c, State s) {
        mfa(c, s, false);
    }

    static void mfa(Canvas c, State s, boolean kiloNewtonScale) {
        rect(c, 0, 0, WIDTH, HEIGHT, MFA_BACKGROUND);
        speedometer(c, s);
        forceGauge(c, s, kiloNewtonScale);

        border(c, HEIGHT, WHITE);
        vline(c, 22.6, 0, 183.2, LINE, WHITE);
        vline(c, 134.7, 0, 183.2, LINE, WHITE);
        hline(c, 0, 22.6, 23.6, LINE, WHITE);
        hline(c, 0, 22.6, 114.4, LINE, WHITE);
        hline(c, 0, WIDTH, 126, LINE, WHITE);
        for (int i = 1; i < 4; i++)
            hline(c, 0, 22.6, 126 + i * 14.3, LINE, WHITE);
        for (double x : new double[]{38, 54, 70, 86.2, 102.2, 118.4, 150.3, 166.3, 182.3, 198.5, 214.5})
            vline(c, x, 126, 145, LINE, WHITE);
        vline(c, 230.5, 126, 183.2, LINE, WHITE);
        for (double y : new double[]{145, 157.7, 170.4})
            hline(c, 22.6, 230.5, y, LINE, WHITE);
        hline(c, 0, WIDTH, 183.2, LINE, WHITE);
        for (int i = 1; i < 10; i++)
            vline(c, i * 25.6, 183.2, HEIGHT, LINE, WHITE);

        sifaCell(c, 231.1, 126.6, 1);
        doorCell(c, s.doorLamp(), 231.1, 145.5, 1);
        dbCell(c, 231.1, 164.4, 1);
    }

    static void sifaCell(Canvas c, double x, double y, float scale) {
        rect(c, x, y, x+24.1*scale, y+18*scale, SIFA);
        centered(c, "Sifa", x+11.7*scale, y+9.2*scale, .8f*scale, INK);
    }

    static void doorCell(Canvas c, boolean lit, double x, double y, float scale) {
        rect(c, x, y, x+24.1*scale, y+18.5*scale, LIGHT);
        if (lit) {
            circle(c, x+11.3*scale, y+9.7*scale, 6.5*scale, 1.4f*scale, GREEN);
            centered(c, "T", x+11.5*scale, y+9.7*scale, scale, INK);
        }
    }

    static void dbCell(Canvas c, double x, double y, float scale) {
        rect(c, x, y, x+24.1*scale, y+18.2*scale, LIGHT);
        outline(c, x+2.1*scale, y+2.4*scale, x+21.9*scale, y+17.6*scale, 1.4f*scale, RED);
        bold(c, "DB", x+12*scale, y+10.2*scale, 1.05f*scale, RED);
    }

    private static void speedometer(Canvas c, State s) {
        double cx = 73.5, cy = 62.5, radius = 49.5;
        arc(c, cx, cy, radius - 0.55, speedAngle(180), speedAngle(0), 1.1f, WHITE);
        for (int v = 0; v <= 180; v += 5) {
            double angle = speedAngle(v);
            boolean major = v % 10 == 0;
            radial(c, cx, cy, radius - (major ? 8 : 4.5), radius - 0.5, angle, major ? 1.4f : 1f, WHITE);
            if (v % 20 == 0)
                centered(c, Integer.toString(v), cx + (radius - 15) * Math.cos(angle),
                        cy - (radius - 15) * Math.sin(angle), 0.74f, WHITE);
        }
        double speed = speed(s);
        double angle = speedAngle(Math.min(speed, 183));
        radial(c, cx, cy, 0, 22, angle, 3.6f, HUB);
        radial(c, cx, cy, 15, 23, angle, 5.6f, HUB);
        radial(c, cx, cy, 22, 36.5, angle, 1.3f, HUB);
        disc(c, cx, cy, 9.2, HUB);
        right(c, String.format(Locale.ROOT, "%.0f", speed), cx + 7.8, cy, 0.9f, MFA_BACKGROUND);
        centered(c, "km/h", cx, 101.5, 0.82f, WHITE);
        right(c, clock(s.clockTicks(), true), 132.3, 8.5, 0.8f, WHITE);
    }

    private static double speedAngle(double kmh) {
        return Math.toRadians(225 - 270 * kmh / 180);
    }

    private static void forceGauge(Canvas c, State s, boolean kiloNewtonScale) {
        double cx = 195, cy = 58, inner = 36.8, outer = 49.3, span = 154;
        band(c, cx, cy, inner, outer, -span, span, GAUGE);
        double force = force(s);
        if (Math.abs(force) > 0.003)
            band(c, cx, cy, inner, outer, 0, span * force, force > 0 ? BLUE : YELLOW);
        for (int i = -9; i <= 9; i++) {
            double a = Math.toRadians(i * span / 10);
            segment(c, cx + inner * Math.sin(a), cy - inner * Math.cos(a),
                    cx + outer * Math.sin(a), cy - outer * Math.cos(a), 0.8f, MFA_BACKGROUND);
        }
        for (int i = -5; i <= 5; i++) {
            double a = Math.toRadians(i * span / 5);
            int value = Math.abs(i) * (kiloNewtonScale ? (i < 0 ? 30 : 15) : 20);
            centered(c, Integer.toString(value), cx + 31.5 * Math.sin(a), cy - 31.5 * Math.cos(a),
                    0.72f, WHITE);
        }
        centered(c, kiloNewtonScale ? "kN" : "%", cx, cy, 0.95f, WHITE);

        double a = Math.toRadians(span * Math.max(-1, Math.min(1, s.setPoint())));
        double sin = Math.sin(a), cos = Math.cos(a);
        double tip = outer + 0.6, base = outer + 6.2, half = 2.8;
        triangle(c, cx + tip * sin, cy - tip * cos,
                cx + base * sin + half * cos, cy - base * cos + half * sin,
                cx + base * sin - half * cos, cy - base * cos - half * sin, WHITE);

        rect(c, cx - 1.2, 96, cx + 1.2, 120, GAUGE);
        right(c, "Bremsen", cx - 3, 112.5, 0.54f, WHITE);
        left(c, "Zugkraft", cx + 3, 112.5, 0.54f, WHITE);
    }

    // ---------------------------------------------------------------- EBuLa (right)

    static void ebula(Canvas c, State s) {
        rect(c, 0, 0, WIDTH, HEIGHT, BACKGROUND);
        border(c, 181.3, WHITE);
        vline(c, 39.5, 0, 13.3, LINE, WHITE);
        vline(c, 162.5, 0, 13.3, LINE, WHITE);
        vline(c, 217, 0, 13.3, LINE, WHITE);
        outline(c, 218.4, 1.4, 254.6, 12.2, 0.8f, WHITE);
        centered(c, "Fahrplan g\u00fcltig!", 101, 7.2, 0.8f, WHITE);
        centered(c, date(s, false), 190, 7.2, 0.8f, WHITE);
        centered(c, clock(s.clockTicks(), true), 236.5, 7.2, 0.78f, WHITE);

        hline(c, 0, WIDTH, 13.3, LINE, WHITE);
        hline(c, 0, WIDTH, 22, LINE, WHITE);
        vline(c, 56.2, 13.3, 22, LINE, WHITE);
        left(c, "ab km", 1.8, 17.9, 0.55f, WHITE);
        left(c, "N\u00e4chster Halt:", 202, 17.9, 0.46f, WHITE);
        for (double x : new double[]{17.6, 44, 87, 91.4, 200, 230})
            vline(c, x, x == 200 ? 13.3 : 22, 181.3, LINE, WHITE);

        rect(c, 0, 181.3, WIDTH, 194.5, STATUS);
        left(c, "RW /r", 81.5, 188, 0.57f, STATUS_INK);
        left(c, "600 A GSM-R+267 min", 99.5, 188, 0.57f, STATUS_INK);
        rect(c, 0, 194.5, WIDTH, HEIGHT, KEY_BAR);
        String[] keys = {"Zug", "FSD", "LaD", "LaT", "LW", "GW", "Zeit"};
        for (int i = 0; i < keys.length; i++)
            key(c, 5 + 25.3 * i, 20.8, keys[i]);
        key(c, 230.5, 21.3, "G");
    }

    private static void key(Canvas c, double x, double width, String label) {
        double top = 197, bottom = 207.8;
        rect(c, x, top, x + width, bottom, KEY);
        rect(c, x, top, x + width, top + 0.6, KEY_LIGHT);
        rect(c, x, top, x + 0.6, bottom, KEY_LIGHT);
        rect(c, x, bottom - 0.6, x + width, bottom, KEY_SHADOW);
        rect(c, x + width - 0.6, top, x + width, bottom, KEY_SHADOW);
        centered(c, label, x + width / 2, (top + bottom) / 2, 0.55f, KEY_INK);
    }

    // ---------------------------------------------------------------- GSM-R radio (far left)

    static void radio(Canvas c, State s) {
        rect(c, 0, 0, WIDTH, RADIO_HEIGHT, LCD);
        left(c, "GSM-R D", 8, 12, 1.25f, LCD_INK);
        for (int i = 0; i < 5; i++)
            rect(c, 66 + i * 6, 18 - 3 - i * 2.2, 70 + i * 6, 18, i < 4 ? LCD_INK : LCD_DIM);
        right(c, clock(s.clockTicks(), false), 248, 12, 1.25f, LCD_INK);
        hline(c, 6, 250, 26, 0.9f, LCD_DIM);
        centered(c, "Zugfunk bereit", 128, 48, 1.5f, LCD_INK);
        centered(c, "Zugnummer nicht registriert", 128, 70, 1f, LCD_INK);
        hline(c, 6, 250, 88, 0.9f, LCD_DIM);
        String[] keys = {"Ruf", "Zug-Nr", "Men\u00fc", "Notruf"};
        for (int i = 0; i < keys.length; i++)
            centered(c, keys[i], 32 + i * 64, 101, 1f, LCD_INK);
    }

    // ---------------------------------------------------------------- primitives

    private static void border(Canvas c, double bottom, int color) {
        rect(c, 0, 0, WIDTH, LINE, color);
        rect(c, 0, 0, LINE, bottom, color);
        rect(c, WIDTH - LINE, 0, WIDTH, bottom, color);
    }

    private static void hline(Canvas c, double x1, double x2, double y, float width, int color) {
        rect(c, x1, y - width / 2, x2, y + width / 2, color);
    }

    private static void vline(Canvas c, double x, double y1, double y2, float width, int color) {
        rect(c, x - width / 2, y1, x + width / 2, y2, color);
    }

    private static void outline(Canvas c, double x1, double y1, double x2, double y2, float width, int color) {
        rect(c, x1, y1, x2, y1 + width, color);
        rect(c, x1, y2 - width, x2, y2, color);
        rect(c, x1, y1 + width, x1 + width, y2 - width, color);
        rect(c, x2 - width, y1 + width, x2, y2 - width, color);
    }

    static void rect(Canvas c, double x1, double y1, double x2, double y2, int color) {
        c.quad(x1, y1, x1, y2, x2, y2, x2, y1, color);
    }

    private static void triangle(Canvas c, double x1, double y1, double x2, double y2, double x3, double y3, int color) {
        c.quad(x1, y1, x2, y2, x3, y3, x3, y3, color);
    }

    static void segment(Canvas c, double x1, double y1, double x2, double y2, float width, int color) {
        double length = Math.hypot(x2 - x1, y2 - y1);
        if (length == 0)
            return;
        double dx = (y2 - y1) * width / (2 * length);
        double dy = (x1 - x2) * width / (2 * length);
        c.quad(x1 + dx, y1 + dy, x1 - dx, y1 - dy, x2 - dx, y2 - dy, x2 + dx, y2 + dy, color);
    }

    /** A radial stroke; the angle is counter-clockwise from the positive x axis. */
    private static void radial(Canvas c, double cx, double cy, double inner, double outer, double angle,
                               float width, int color) {
        double cos = Math.cos(angle), sin = Math.sin(angle);
        segment(c, cx + inner * cos, cy - inner * sin, cx + outer * cos, cy - outer * sin, width, color);
    }

    /** A ring section; angles are clockwise degrees from twelve o'clock. */
    private static void band(Canvas c, double cx, double cy, double inner, double outer,
                             double from, double to, int color) {
        double start = Math.min(from, to), end = Math.max(from, to);
        int steps = Math.max(1, (int) Math.ceil((end - start) / 3));
        for (int i = 0; i < steps; i++) {
            double a = Math.toRadians(start + (end - start) * i / steps);
            double b = Math.toRadians(start + (end - start) * (i + 1) / steps);
            c.quad(cx + inner * Math.sin(a), cy - inner * Math.cos(a),
                    cx + outer * Math.sin(a), cy - outer * Math.cos(a),
                    cx + outer * Math.sin(b), cy - outer * Math.cos(b),
                    cx + inner * Math.sin(b), cy - inner * Math.cos(b), color);
        }
    }

    /** A stroked arc; angles are counter-clockwise radians from the positive x axis. */
    private static void arc(Canvas c, double cx, double cy, double radius, double from, double to,
                            float width, int color) {
        int steps = Math.max(1, (int) Math.ceil(Math.toDegrees(to - from) / 4));
        double inner = radius - width / 2, outer = radius + width / 2;
        for (int i = 0; i < steps; i++) {
            double a = from + (to - from) * i / steps;
            double b = from + (to - from) * (i + 1) / steps;
            c.quad(cx + inner * Math.cos(a), cy - inner * Math.sin(a),
                    cx + outer * Math.cos(a), cy - outer * Math.sin(a),
                    cx + outer * Math.cos(b), cy - outer * Math.sin(b),
                    cx + inner * Math.cos(b), cy - inner * Math.sin(b), color);
        }
    }

    private static void disc(Canvas c, double cx, double cy, double radius, int color) {
        for (int i = 0; i < 24; i += 2) {
            double a = i * Math.PI / 12, b = (i + 1) * Math.PI / 12, d = (i + 2) * Math.PI / 12;
            c.quad(cx, cy, cx + radius * Math.cos(a), cy + radius * Math.sin(a),
                    cx + radius * Math.cos(b), cy + radius * Math.sin(b),
                    cx + radius * Math.cos(d), cy + radius * Math.sin(d), color);
        }
    }

    static void circle(Canvas c, double cx, double cy, double radius, float width, int color) {
        arc(c, cx, cy, radius, 0, 2 * Math.PI, width, color);
    }

    private static void left(Canvas c, String value, double x, double centreY, float scale, int color) {
        c.text(value, (float) x, (float) (centreY - 3.5 * scale), scale, color);
    }

    private static void right(Canvas c, String value, double x, double centreY, float scale, int color) {
        left(c, value, x - (c.textWidth(value) - 1) * scale, centreY, scale, color);
    }

    static void centered(Canvas c, String value, double centreX, double centreY, float scale, int color) {
        left(c, value, centreX - (c.textWidth(value) - 1) * scale / 2, centreY, scale, color);
    }

    /** Imitates Minecraft's bold style: every glyph is drawn twice, one font pixel apart, and advances one more. */
    private static void bold(Canvas c, String value, double centreX, double centreY, float scale, int color) {
        double x = centreX - (c.textWidth(value) + value.length() - 1) * scale / 2;
        for (int i = 0; i < value.length(); i++) {
            String glyph = value.substring(i, i + 1);
            left(c, glyph, x, centreY, scale, color);
            left(c, glyph, x + scale, centreY, scale, color);
            x += (c.textWidth(glyph) + 1) * scale;
        }
    }
}
