package de.raphicraft.grenzzeichen.block.entity.client;

import de.raphicraft.grenzzeichen.block.entity.FuehrerstandBr146Entity;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Util;
import net.minecraft.util.math.RotationAxis;
import org.joml.Matrix4f;

import java.util.Locale;

final class Br146Displays {
    private static final int PANEL = 0xff292d30;
    private static final int BACKGROUND = 0xff202d44;
    private static final int WHITE = 0xffedf1ed;
    private static final int LINE = 0xffb7c3c6;
    private static final int BLUE = 0xff55b6e8;
    private static final int YELLOW = 0xffffe369;
    private static final int DARK = 0xff202a3b;
    private static final int GREEN = 0xff31b968;
    private static final int RED = 0xffe14250;
    private static final float DEPTH = 0.00002f;

    private Br146Displays() {}

    static void render(FuehrerstandBr146Entity cab, MatrixStack matrices, VertexConsumerProvider buffers) {
        cab.updateMotorGauges(Util.getMeasuringTimeMs());
        screen(matrices, -4, 15.75183, 2.11527, 8, 6.7,
                4, 15.75183, 2.11527, -17.5f, -40, 0);
        left(cab, matrices, buffers);
        matrices.pop();

        screen(matrices, 4, 15, 3, 11, 6.7,
                10.5, 18.25, 5, -17.5f, 0, 0);
        centre(cab, matrices, buffers);
        matrices.pop();

        screen(matrices, 15, 15.75183, 2.11527, 8, 6.7,
                15, 15.75183, 2.11527, -17.5f, 40, 0);
        ebula(matrices, buffers);
        matrices.pop();
    }

    /** In-game time of day in ticks, shifted so that tick 0 is 06:00; 1000 ticks are one in-game hour. */
    private static long clockTicks() {
        var world = MinecraftClient.getInstance().world;
        long dayTicks = world == null ? 4000 : Math.floorMod(world.getTimeOfDay(), 24000);
        return (dayTicks + 6000) % 24000;
    }

    private static String clockText(long clockTicks, boolean withSeconds) {
        int hours = (int) (clockTicks / 1000);
        int minutes = (int) (clockTicks % 1000 * 60 / 1000);
        if (!withSeconds)
            return String.format(Locale.ROOT, "%02d:%02d", hours, minutes);
        int seconds = (int) (clockTicks % 1000 * 3600 / 1000 % 60);
        return String.format(Locale.ROOT, "%02d:%02d:%02d", hours, minutes, seconds);
    }

    private static void screen(MatrixStack stack, double x, double y, double z, double width, double height,
                               double px, double py, double pz, float rx, float ry, float rz) {
        stack.push();
        stack.translate(-px / 16, py / 16, pz / 16);
        stack.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(rz));
        stack.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-ry));
        stack.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-rx));
        stack.translate(px / 16, -py / 16, -pz / 16);
        stack.translate(-x / 16, (y + height) / 16, (z - 0.5) / 16);
        stack.scale((float) (-width / (16 * 256)), (float) (-height / (16 * 192)), 1);
    }

    private static void frame(MatrixStack m, VertexConsumerProvider b, boolean right) {
        rect(m, b, 0, 0, 256, 192, PANEL);
        rect(m, b, 12, 27, 222, 164, BACKGROUND);
        outline(m, b, 12, 27, 222, 164, LINE);

        int[] widths = {17, 16, 16, 33, 17, 17, 17, 17, 17};
        String[] labels = {"*", "S", "i", "St", "V>0", "V=0", "*", "O", "UD"};
        int x = 14;
        for (int i = 0; i < widths.length; i++) {
            outline(m, b, x, 6, x + widths[i], 22, WHITE);
            text(m, b, labels[i], x + 2, 8, 0.55f, WHITE);
            x += widths[i] + 3;
        }
        text(m, b, "aus", 17, 15, 0.45f, WHITE);

        String[] side = right ? new String[]{"C", "<", ">", "^", "v", "E"}
                : new String[]{"C", "^", "v", "E", "o"};
        for (int i = 0; i < side.length; i++) {
            int y = 42 + i * 22;
            outline(m, b, 232, y, 248, y + 17, WHITE);
            text(m, b, side[i], 235, y + 3, 0.8f, WHITE);
        }

        for (int i = 0; i < 10; i++) {
            int bx = 12 + i * 21;
            outline(m, b, bx, 169, bx + 18, 188, WHITE);
            text(m, b, Integer.toString((i + 1) % 10), bx + 2, 171, 0.75f, WHITE);
        }
    }

    private static void left(FuehrerstandBr146Entity cab, MatrixStack m, VertexConsumerProvider b) {
        frame(m, b, false);
        text(m, b, "kV", 27, 34, 0.65f, WHITE);
        text(m, b, "A", 76, 34, 0.65f, WHITE);
        rect(m, b, 39, 43, 40, 118, WHITE);
        rect(m, b, 88, 43, 89, 118, WHITE);
        for (int i = 0; i <= 10; i++) {
            int y = 118 - i * 7;
            rect(m, b, i % 5 == 0 ? 35 : 37, y, 40, y + 0.6f, WHITE);
            if (i % 5 == 0)
                text(m, b, Integer.toString(10 + i), 24, y - 2, 0.55f, WHITE);
        }
        for (int i = 0; i <= 6; i++) {
            int y = 118 - i * 12;
            rect(m, b, 84, y, 89, y + 0.6f, WHITE);
            text(m, b, Integer.toString(i * 100), 69, y - 2, 0.5f, WHITE);
        }
        rect(m, b, 40, 83, 56, 118, BLUE);
        rect(m, b, 39, 120, 56, 128, BLUE);
        text(m, b, "HS AUS", 40, 121, 0.42f, WHITE);
        double motorCurrent = cab.getAmpere();
        if (motorCurrent > 0)
            rect(m, b, 89, (float) (118 - motorCurrent * 0.12), 105, 118, BLUE);

        outline(m, b, 167, 28, 220, 82, LINE);
        rect(m, b, 167, 36, 220, 36.6f, LINE);
        long clockTicks = clockTicks();
        text(m, b, clockText(clockTicks, false), 181, 30, 0.5f, WHITE);
        for (int i = 0; i < 60; i++) {
            double a = Math.PI * 2 * i / 60;
            double outer = 21;
            double inner = i % 5 == 0 ? 18 : 20;
            segment(m, b, 193.5 + Math.sin(a) * inner, 59 - Math.cos(a) * inner,
                    193.5 + Math.sin(a) * outer, 59 - Math.cos(a) * outer, 0.55f, WHITE);
        }
        double hourAngle = Math.PI * 2 * clockTicks / 12000.0;
        double minuteAngle = Math.PI * 2 * (clockTicks % 1000) / 1000.0;
        segment(m, b, 193.5, 59, 193.5 + 13 * Math.sin(hourAngle),
                59 - 13 * Math.cos(hourAngle), 1.3f, WHITE);
        segment(m, b, 193.5, 59, 193.5 + 19 * Math.sin(minuteAngle),
                59 - 19 * Math.cos(minuteAngle), 0.9f, WHITE);
        rect(m, b, 192, 58, 195, 61, WHITE);

        rect(m, b, 12, 137, 222, 137.6f, LINE);
        rect(m, b, 12, 151, 222, 151.6f, LINE);
        for (int x : new int[]{57, 74, 91, 172})
            rect(m, b, x, 137, x + 0.6f, 151, LINE);
        for (int i = 1; i < 10; i++)
            rect(m, b, 12 + i * 21, 151, 12 + i * 21 + 0.6f, 164, LINE);
        text(m, b, "Ein", 118, 153, 0.45f, WHITE);
        text(m, b, "Display", 113, 158, 0.45f, WHITE);
        text(m, b, "Z/Br", 140, 155, 0.5f, WHITE);
    }

    private static void centre(FuehrerstandBr146Entity cab, MatrixStack m, VertexConsumerProvider b) {
        frame(m, b, false);
        rect(m, b, 31, 27, 31.6f, 119, LINE);
        rect(m, b, 116, 27, 116.6f, 119, LINE);
        text(m, b, clockText(clockTicks(), true), 91, 29, 0.5f, WHITE);

        for (int i = 0; i < 8; i++) {
            int y = 105 - i * 8;
            rect(m, b, 25, y, 31, y + 0.5f, LINE);
        }
        text(m, b, "4000", 13, 47, 0.38f, WHITE);
        text(m, b, "2000", 13, 63, 0.38f, WHITE);
        text(m, b, "1000", 13, 79, 0.38f, WHITE);
        text(m, b, "0m", 15, 102, 0.42f, WHITE);
        speedometer(cab, m, b);
        forceGauge(cab, m, b);

        rect(m, b, 12, 119, 222, 119.6f, LINE);
        rect(m, b, 12, 134, 222, 134.6f, LINE);
        rect(m, b, 12, 145, 222, 145.6f, LINE);
        rect(m, b, 12, 155, 222, 155.6f, LINE);
        for (int i = 0; i <= 13; i++)
            rect(m, b, 31 + i * 13, 119, 31.5f + i * 13, 134, LINE);
        rect(m, b, 202, 119, 222, 134, YELLOW);
        text(m, b, "Sifa", 205, 123, 0.6f, DARK);
        rect(m, b, 202, 135, 222, 145, WHITE);
        if (doorLampLit(cab)) {
            circle(m, b, 212, 140, 4.3, 0.8f, GREEN);
            text(m, b, "T", 210.5f, 137.5f, 0.55f, DARK);
        }
        rect(m, b, 202, 145, 222, 155, WHITE);
        outline(m, b, 204, 146, 220, 154, RED);
        text(m, b, "DB", 206.5f, 146.5f, 0.8f, RED);
        text(m, b, "LZB", 13, 121, 0.45f, WHITE);
        for (int i = 1; i < 10; i++)
            rect(m, b, 12 + i * 21, 155, 12.5f + i * 21, 164, LINE);
        text(m, b, "Ein Display", 119, 156, 0.38f, WHITE);
        text(m, b, "Netz", 204, 157, 0.5f, WHITE);
    }

    /** The T is dark while a door is open and flashes twice a second while the doors close. */
    private static boolean doorLampLit(FuehrerstandBr146Entity cab) {
        return switch (cab.getDoorPhase()) {
            case OPEN -> false;
            case CLOSING -> Util.getMeasuringTimeMs() / 500 % 2 == 0;
            case CLOSED -> true;
        };
    }

    private static void speedometer(FuehrerstandBr146Entity cab, MatrixStack m, VertexConsumerProvider b) {
        double cx = 73, cy = 74, radius = 35;
        for (int i = 0; i <= 36; i++) {
            double angle = Math.toRadians(225 - 270 * i / 36.0);
            double inner = i % 4 == 0 ? 31 : 33;
            segment(m, b, cx + inner * Math.cos(angle), cy - inner * Math.sin(angle),
                    cx + radius * Math.cos(angle), cy - radius * Math.sin(angle), 0.8f, WHITE);
            if (i % 4 == 0) {
                String label = Integer.toString(i * 5);
                text(m, b, label, (float) (cx + 25 * Math.cos(angle) - label.length() * 1.5),
                        (float) (cy - 25 * Math.sin(angle) - 2), 0.48f, WHITE);
            }
        }
        double speed = cab.hasTrainData() ? Math.max(0, cab.getSpeedKmh()) : 0;
        double angle = Math.toRadians(225 - 270 * Math.min(speed / 180, 1));
        segment(m, b, cx, cy, cx + 29 * Math.cos(angle), cy - 29 * Math.sin(angle), 1.5f, WHITE);
        disc(m, b, cx, cy, 7, WHITE);
        String value = String.format(Locale.ROOT, "%.0f", speed);
        text(m, b, value, (float) cx - value.length() * 1.5f, (float) cy - 2, 0.55f, DARK);
        text(m, b, "km/h", 66, 94, 0.62f, WHITE);
    }

    private static void forceGauge(FuehrerstandBr146Entity cab, MatrixStack m, VertexConsumerProvider b) {
        double cx = 168, cy = 74;
        double progress = cab.getForceGaugeProgress();
        double zero = Math.PI / 2;
        double tip = Math.toRadians(90 - progress * 135);
        for (int i = 0; i < 28; i++) {
            double a = Math.toRadians(225 - i * 270.0 / 28);
            double next = Math.toRadians(225 - (i + 1) * 270.0 / 28);
            wedge(m, b, cx, cy, 28, 37, a, next, WHITE);
            double start = Math.max(next, Math.min(zero, tip));
            double end = Math.min(a, Math.max(zero, tip));
            if (end > start)
                wedge(m, b, cx, cy, 28, 37, start, end, progress < 0 ? YELLOW : BLUE);
            segment(m, b, cx + 28 * Math.cos(a), cy - 28 * Math.sin(a),
                    cx + 37 * Math.cos(a), cy - 37 * Math.sin(a), 0.45f, LINE);
        }
        for (int i = 0; i <= 14; i++) {
            double angle = Math.toRadians(225 - i * 270.0 / 14);
            int value = i <= 7 ? (7 - i) * 20 : (i - 7) * 10;
            String label = Integer.toString(value);
            text(m, b, label, (float) (cx + 23 * Math.cos(angle) - label.length() * 1.2),
                    (float) (cy - 23 * Math.sin(angle) - 2), 0.43f, WHITE);
        }
        text(m, b, "kN", 163, 72, 0.8f, WHITE);
        segment(m, b, 168, 102, 168, 115, 1.1f, WHITE);
        text(m, b, "Bremsen", 143, 111, 0.45f, WHITE);
        text(m, b, "Zugkraft", 170, 110, 0.45f, WHITE);
        text(m, b, "pro FM", 171, 114, 0.43f, WHITE);
    }

    private static void ebula(MatrixStack m, VertexConsumerProvider b) {
        frame(m, b, true);
        rect(m, b, 12, 37, 222, 37.6f, LINE);
        rect(m, b, 12, 43, 222, 43.6f, LINE);
        rect(m, b, 12, 145, 222, 145.6f, LINE);
        for (int x : new int[]{25, 48, 84, 88, 174, 198})
            rect(m, b, x, 43, x + 0.8f, 145, LINE);
        rect(m, b, 145, 27, 145.6f, 37, LINE);
        rect(m, b, 191, 27, 191.6f, 37, LINE);
        text(m, b, "Di, 08.12.2026", 148, 29, 0.45f, WHITE);
        text(m, b, clockText(clockTicks(), false), 194, 29, 0.5f, WHITE);
    }

    private static void outline(MatrixStack m, VertexConsumerProvider b,
                                float x1, float y1, float x2, float y2, int color) {
        rect(m, b, x1, y1, x2, y1 + 0.8f, color);
        rect(m, b, x1, y2 - 0.8f, x2, y2, color);
        rect(m, b, x1, y1, x1 + 0.8f, y2, color);
        rect(m, b, x2 - 0.8f, y1, x2, y2, color);
    }

    private static void rect(MatrixStack m, VertexConsumerProvider b,
                             float x1, float y1, float x2, float y2, int color) {
        quad(m, b, x1, y1, x1, y2, x2, y2, x2, y1, color);
    }

    private static void segment(MatrixStack m, VertexConsumerProvider b,
                                double x1, double y1, double x2, double y2, float width, int color) {
        double length = Math.hypot(x2 - x1, y2 - y1);
        if (length == 0)
            return;
        double dx = (y2 - y1) * width / (2 * length);
        double dy = (x1 - x2) * width / (2 * length);
        quad(m, b, x1 + dx, y1 + dy, x1 - dx, y1 - dy,
                x2 - dx, y2 - dy, x2 + dx, y2 + dy, color);
    }

    private static void wedge(MatrixStack m, VertexConsumerProvider b, double cx, double cy,
                              double inner, double outer, double a, double end, int color) {
        if (end < a) {
            double swap = a;
            a = end;
            end = swap;
        }
        quad(m, b, cx + inner * Math.cos(a), cy - inner * Math.sin(a),
                cx + outer * Math.cos(a), cy - outer * Math.sin(a),
                cx + outer * Math.cos(end), cy - outer * Math.sin(end),
                cx + inner * Math.cos(end), cy - inner * Math.sin(end), color);
    }

    private static void disc(MatrixStack m, VertexConsumerProvider b, double cx, double cy, double radius, int color) {
        for (int i = 0; i < 24; i++)
            wedge(m, b, cx, cy, 0, radius, i * Math.PI / 12, (i + 1) * Math.PI / 12, color);
    }

    private static void circle(MatrixStack m, VertexConsumerProvider b, double cx, double cy,
                               double radius, float width, int color) {
        for (int i = 0; i < 24; i++) {
            double a = i * Math.PI / 12;
            double next = (i + 1) * Math.PI / 12;
            segment(m, b, cx + radius * Math.cos(a), cy + radius * Math.sin(a),
                    cx + radius * Math.cos(next), cy + radius * Math.sin(next), width, color);
        }
    }

    private static void quad(MatrixStack m, VertexConsumerProvider b, double x1, double y1, double x2, double y2,
                             double x3, double y3, double x4, double y4, int color) {
        m.translate(0, 0, -DEPTH);
        Matrix4f matrix = m.peek().getPositionMatrix();
        VertexConsumer v = b.getBuffer(RenderLayer.getDebugQuads());
        int a = color >>> 24, r = color >> 16 & 255, g = color >> 8 & 255, blue = color & 255;
        v.vertex(matrix, (float) x1, (float) y1, 0).color(r, g, blue, a).next();
        v.vertex(matrix, (float) x2, (float) y2, 0).color(r, g, blue, a).next();
        v.vertex(matrix, (float) x3, (float) y3, 0).color(r, g, blue, a).next();
        v.vertex(matrix, (float) x4, (float) y4, 0).color(r, g, blue, a).next();
    }

    private static void text(MatrixStack m, VertexConsumerProvider b, String value,
                             float x, float y, float scale, int color) {
        m.translate(0, 0, -DEPTH);
        m.push();
        m.translate(x, y, 0);
        m.scale(scale, scale, 1);
        MinecraftClient.getInstance().textRenderer.draw(value, 0, 0, color, false,
                m.peek().getPositionMatrix(), b, TextRenderer.TextLayerType.NORMAL, 0, 0x00f000f0);
        m.pop();
    }
}
