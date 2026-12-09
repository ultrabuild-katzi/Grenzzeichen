package de.raphicraft.grenzzeichen.block.entity.client;

import net.minecraft.util.Identifier;
import de.raphicraft.grenzzeichen.block.entity.FuehrerstandBr143Entity;
import de.raphicraft.grenzzeichen.block.entity.FuehrerstandBr146Entity;
import de.raphicraft.grenzzeichen.block.entity.FuehrerstandBr442Entity;
import de.raphicraft.grenzzeichen.block.entity.RegionalCabEntity;
import software.bernie.geckolib.core.animatable.GeoAnimatable;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.core.animatable.model.CoreGeoBone;

public class FuehrerstandModel<T extends GeoAnimatable> extends GeoModel<T> {
    // Bits A..G: top, upper right, lower right, bottom, lower left, upper left, centre.
    private static final int[] SEGMENTS = {0x3f, 0x06, 0x5b, 0x4f, 0x66, 0x6d, 0x7d, 0x07, 0x7f, 0x6f};
    private static final String[][] STAGE_BONES = {
            {"stufe_zehn_a","stufe_zehn_b","stufe_zehn_c","stufe_zehn_d","stufe_zehn_e","stufe_zehn_f","stufe_zehn_g"},
            {"stufe_eins_a","stufe_eins_b","stufe_eins_c","stufe_eins_d","stufe_eins_e","stufe_eins_f","stufe_eins_g"}
    };

    private void stageDigit(int digit, String[] names) {
        for (int i = 0; i < names.length; i++) {
            var segment = getAnimationProcessor().getBone(names[i]);
            if (segment == null) continue;
            segment.setHidden((SEGMENTS[digit] & (1 << i)) == 0);
            // The unanimated model reads 00: its centre bars are recessed behind the glass.
            if (i == 6) segment.setPosZ(-.0871f);
        }
    }

    @Override
    public Identifier getModelResource(GeoAnimatable animatable) {
        if (animatable instanceof RegionalCabEntity cab) return cab.series().geometry;
        if (animatable instanceof FuehrerstandBr143Entity)
            return new Identifier("grenzzeichen", "geo/fuehrerstand_br_143.geo.json");
        if (animatable instanceof FuehrerstandBr442Entity)
            return new Identifier("grenzzeichen", "geo/fuehrerstand_br_442.geo.json");
        if (animatable instanceof FuehrerstandBr146Entity)
            return new Identifier("grenzzeichen", "geo/fuehrerstand_br_146_2.geo.json");
        return new Identifier("grenzzeichen", "geo/fuehrerstand.geo.json");
    }

    @Override
    public Identifier getTextureResource(GeoAnimatable animatable) {
        if (animatable instanceof RegionalCabEntity cab) return cab.series().texture;
        if (animatable instanceof FuehrerstandBr143Entity)
            return new Identifier("grenzzeichen", "textures/block/fuehrerstand_br_143.png");
        if (animatable instanceof FuehrerstandBr442Entity)
            return new Identifier("grenzzeichen", "textures/block/fuehrerstand_br_442.png");
        if (animatable instanceof FuehrerstandBr146Entity)
            return new Identifier("grenzzeichen", "textures/block/fuehrerstand_br_146_2.png");
        return new Identifier("grenzzeichen", "textures/block/fuehrerstand.png");
    }

    @Override
    public Identifier getAnimationResource(GeoAnimatable animatable) {
        return new Identifier("grenzzeichen", "animations/default2.json");
    }

    @Override
    public void setCustomAnimations(T animatable, long instanceId, AnimationState<T> animationState) {
        super.setCustomAnimations(animatable, instanceId, animationState);
        if (!(animatable instanceof FuehrerstandBr146Entity cab))
            return;
        if (cab instanceof RegionalCabEntity regional) {
            switch (regional.series()) {
                case BR_403 -> {
                    rotateLever("fahrschalter", cab.isAccelerating() ? 32 : 0);
                    rotateLever("bremshebel", cab.isBraking() ? -26 : 0);
                }
                case BR_440, BR_642 -> {
                    rotateLever("kombihebel", cab.isAccelerating() ? 25 : cab.isBraking() ? -25 : 0);
                    rotateLever("bremshebel", cab.isBraking() ? -22 : 0);
                    var needle = getAnimationProcessor().getBone("tachonadel");
                    int scale = regional.series() == de.raphicraft.grenzzeichen.block.settings.RegionalCab.Series.BR_440 ? 180 : 140;
                    if (needle != null) needle.setRotZ((float)Math.toRadians(270 * Math.min(cab.getSpeedKmh(), scale) / scale));
                }
                case BR_766 -> {
                    rotateLever("fahrschalter", cab.isAccelerating() ? 32 : 0);
                    rotateLever("bremshebel", cab.isBraking() ? -26 : 0);
                    rotateLever("dynamische_bremse", cab.isBraking() ? -26 : 0);
                }
            }
            return;
        }
        if (cab instanceof FuehrerstandBr143Entity br143) {
            stageDigit(br143.getFahrstufe() / 10, STAGE_BONES[0]);
            stageDigit(br143.getFahrstufe() % 10, STAGE_BONES[1]);
            var selector = getAnimationProcessor().getBone("geschwindigkeitswaehler");
            if (selector != null) selector.setRotX((float)Math.toRadians(8 * br143.selectorPosition()));
            var needle = getAnimationProcessor().getBone("tachonadel");
            if (needle != null) needle.setRotZ((float)Math.toRadians(1.475 * Math.min(br143.getSpeedKmh(), 160)));
            var brake = getAnimationProcessor().getBone("fuehrerbremsventil");
            if (brake != null) brake.setRotY((float)Math.toRadians(br143.isBraking() ? 90 : 0));
            return;
        }
        if (cab instanceof FuehrerstandBr442Entity) {
            // The Talent 2 has one combined lever: forward is traction, back is braking.
            CoreGeoBone lever = getAnimationProcessor().getBone("fahr_bremshebel");
            if (lever != null)
                lever.setRotX((float) Math.toRadians(cab.isAccelerating() ? 25 : cab.isBraking() ? -25 : 0));
            return;
        }

        CoreGeoBone throttle = getAnimationProcessor().getBone("brake_electric");
        CoreGeoBone dynamicBrake = getAnimationProcessor().getBone("afb_lever");
        CoreGeoBone electricBrake = getAnimationProcessor().getBone("throttle");
        if (throttle != null)
            throttle.setRotX(cab.isAccelerating() ? (float) Math.toRadians(25) : 0);
        float brakeRotation = cab.isBraking() ? (float) Math.toRadians(-25) : 0;
        if (dynamicBrake != null)
            dynamicBrake.setRotX(brakeRotation);
        if (electricBrake != null)
            electricBrake.setRotX(brakeRotation);
    }

    private void rotateLever(String name, float degrees) {
        var bone = getAnimationProcessor().getBone(name);
        if (bone != null) bone.setRotX((float)Math.toRadians(degrees));
    }
}
