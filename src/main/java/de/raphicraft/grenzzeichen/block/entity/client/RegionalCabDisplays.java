package de.raphicraft.grenzzeichen.block.entity.client;

import de.raphicraft.grenzzeichen.block.entity.RegionalCabEntity;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Util;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.util.RenderUtils;

import java.util.function.BiConsumer;

final class RegionalCabDisplays {
    private record Screen(String bone, int height, BiConsumer<Br442Screens.Canvas, Br442Screens.State> painter) {
        Screen(String name, BiConsumer<Br442Screens.Canvas, Br442Screens.State> painter) {
            this("lcd_" + name, Br442Screens.HEIGHT, painter);
        }
    }
    private static final Screen RADIO = new Screen("lcd_radio", Br442Screens.RADIO_HEIGHT, RegionalCabScreens::gsm);
    private static final Screen SCHEDULE = new Screen("ebula", RegionalCabScreens::darkSchedule);
    private static final Screen[] ICE3 = {new Screen("zugdaten", (c, s) -> RegionalCabScreens.electrical(c, s, true)),
            new Screen("lcd_geschwindigkeit", 384, RegionalCabScreens::iceSpeed),
            new Screen("lcd_zugkraft", 384, RegionalCabScreens::iceForce),
            new Screen("bremszustand", RegionalCabScreens::iceBrake)};
    private static final Screen[] CORADIA = {RADIO, new Screen("grundbild", RegionalCabScreens::coradia), SCHEDULE};
    private static final Screen[] DESIRO = {RADIO, new Screen("tuerstatus", RegionalCabScreens::desiroDoors),
            new Screen("ebula", RegionalCabScreens::desiroSchedule)};
    private static final Screen[] DOSTO = {new Screen("elektrik", RegionalCabScreens::electrical),
            new Screen("mfa", (c,s) -> Br442Screens.mfa(c, s, true)), SCHEDULE};

    private RegionalCabDisplays() {}

    static void render(RegionalCabEntity cab, BakedGeoModel model, MatrixStack matrices, VertexConsumerProvider buffers) {
        long now = Util.getMeasuringTimeMs();
        cab.updateMotorGauges(now);
        var state = Br442Displays.state(cab, now);
        var canvas = new Br442Displays.Canvas(matrices, buffers);
        Screen[] screens = switch (cab.series()) {
            case BR_403 -> ICE3;
            case BR_440 -> CORADIA;
            case BR_642 -> DESIRO;
            case BR_766 -> DOSTO;
        };
        for (var screen : screens) {
            var glass = model.getBone(screen.bone).orElse(null);
            if (glass == null || glass.getCubes().isEmpty()) continue;
            var size = glass.getCubes().get(0).size();
            matrices.push();
            applyPose(matrices, glass);
            RenderUtils.translateToPivotPoint(matrices, glass);
            matrices.translate(0, 0, -.025/16.);
            matrices.scale((float)(-size.x/(16*Br442Screens.WIDTH)), (float)(-size.y/(16*screen.height)), 1);
            screen.painter.accept(canvas, state);
            matrices.pop();
        }
    }

    private static void applyPose(MatrixStack matrices, GeoBone bone) {
        if (bone.getParent() != null) applyPose(matrices, bone.getParent());
        RenderUtils.prepMatrixForBone(matrices, bone);
    }
}
