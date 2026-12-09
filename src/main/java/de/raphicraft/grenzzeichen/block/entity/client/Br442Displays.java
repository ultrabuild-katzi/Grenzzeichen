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

/** Draws the {@link Br442Screens} canvases onto the screen glass of the BR 442 cab model. */
final class Br442Displays {
    private static final float DEPTH = 0.00002f;
    /** Gap between the glass and the first canvas layer, in model pixels. */
    private static final double LIFT = 0.03;

    private Br442Displays() {}

    static void render(FuehrerstandBr146Entity cab, MatrixStack matrices, VertexConsumerProvider buffers) {
        long now = Util.getMeasuringTimeMs();
        cab.updateMotorGauges(now);
        Br442Screens.State state = state(cab, now);
        Canvas canvas = new Canvas(matrices, buffers);

        screen(matrices, -12.7638, 15.7704, 3.4727, 4.8384, 3.9744, Br442Screens.HEIGHT,
                -10.3646, 14.45, 3.7902, -14, -21);
        Br442Screens.diagnosis(canvas, state);
        matrices.pop();

        screen(matrices, -2.4096, 15.7704, 5.2825, 4.8192, 3.9744, Br442Screens.HEIGHT,
                0, 14.45, 5.6, -14, 0);
        Br442Screens.mfa(canvas, state);
        matrices.pop();

        screen(matrices, 8.9062, 15.7704, 3.4727, 4.8768, 3.9744, Br442Screens.HEIGHT,
                10.3646, 14.45, 3.7902, -14, 21);
        Br442Screens.ebula(canvas, state);
        matrices.pop();

        screen(matrices, -19.8299, 17.4242, -1.2296, 4.407, 1.9824, Br442Screens.RADIO_HEIGHT,
                -18.5264, 14.45, -0.9121, -14, -40);
        Br442Screens.radio(canvas, state);
        matrices.pop();
    }

    private static Br442Screens.State state(FuehrerstandBr146Entity cab, long now) {
        var world = MinecraftClient.getInstance().world;
        long time = world == null ? 4000 - 6000 : world.getTimeOfDay();
        long clockTicks = Math.floorMod(time + 6000, 24000);
        long day = Math.floorDiv(time + 6000, 24000);
        boolean trainData = cab.hasTrainData();
        double speed = trainData ? cab.getSpeedKmh() : 0;
        double setPoint = switch (cab.getTraction()) {
            case POWER -> 1;
            case BRAKE -> -1;
            case IDLE -> !trainData || Math.abs(speed) < 0.5 ? -0.3 : 0;
        };
        boolean doorLamp = switch (cab.getDoorPhase()) {
            case OPEN -> false;
            case CLOSING -> now / 500 % 2 == 0;
            case CLOSED -> true;
        };
        return new Br442Screens.State(trainData, speed, cab.getForceGaugeProgress(), setPoint,
                clockTicks, day, doorLamp);
    }

    /**
     * Pushes a transform that maps a canvas of 256 x {@code canvasHeight} units onto the front face of a
     * glass cube, mirroring how GeckoLib bakes the rotated panel the glass belongs to.
     */
    private static void screen(MatrixStack stack, double x, double y, double z, double width, double height,
                               int canvasHeight, double px, double py, double pz, float rx, float ry) {
        stack.push();
        stack.translate(-px / 16, py / 16, pz / 16);
        stack.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-ry));
        stack.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-rx));
        stack.translate(px / 16, -py / 16, -pz / 16);
        stack.translate(-x / 16, (y + height) / 16, (z - LIFT) / 16);
        stack.scale((float) (-width / (16 * Br442Screens.WIDTH)), (float) (-height / (16 * canvasHeight)), 1);
    }

    private record Canvas(MatrixStack matrices, VertexConsumerProvider buffers) implements Br442Screens.Canvas {
        @Override
        public void quad(double x1, double y1, double x2, double y2, double x3, double y3, double x4, double y4,
                         int color) {
            matrices.translate(0, 0, -DEPTH);
            Matrix4f matrix = matrices.peek().getPositionMatrix();
            VertexConsumer v = buffers.getBuffer(RenderLayer.getDebugQuads());
            int a = color >>> 24, r = color >> 16 & 255, g = color >> 8 & 255, b = color & 255;
            v.vertex(matrix, (float) x1, (float) y1, 0).color(r, g, b, a).next();
            v.vertex(matrix, (float) x2, (float) y2, 0).color(r, g, b, a).next();
            v.vertex(matrix, (float) x3, (float) y3, 0).color(r, g, b, a).next();
            v.vertex(matrix, (float) x4, (float) y4, 0).color(r, g, b, a).next();
        }

        @Override
        public void text(String value, float x, float y, float scale, int color) {
            matrices.translate(0, 0, -DEPTH);
            matrices.push();
            matrices.translate(x, y, 0);
            matrices.scale(scale, scale, 1);
            MinecraftClient.getInstance().textRenderer.draw(value, 0, 0, color, false,
                    matrices.peek().getPositionMatrix(), buffers, TextRenderer.TextLayerType.NORMAL, 0, 0x00f000f0);
            matrices.pop();
        }

        @Override
        public int textWidth(String value) {
            return MinecraftClient.getInstance().textRenderer.getWidth(value);
        }
    }
}
