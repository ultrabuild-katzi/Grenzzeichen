package de.raphicraft.grenzzeichen.block.entity.client;

import net.minecraft.util.Identifier;
import de.raphicraft.grenzzeichen.block.entity.FuehrerstandBr146Entity;
import de.raphicraft.grenzzeichen.block.entity.FuehrerstandBr442Entity;
import software.bernie.geckolib.core.animatable.GeoAnimatable;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.core.animatable.model.CoreGeoBone;

public class FuehrerstandModel<T extends GeoAnimatable> extends GeoModel<T> {

    @Override
    public Identifier getModelResource(GeoAnimatable animatable) {
        if (animatable instanceof FuehrerstandBr442Entity)
            return new Identifier("grenzzeichen", "geo/fuehrerstand_br_442.geo.json");
        if (animatable instanceof FuehrerstandBr146Entity)
            return new Identifier("grenzzeichen", "geo/fuehrerstand_br_146_2.geo.json");
        return new Identifier("grenzzeichen", "geo/fuehrerstand.geo.json");
    }

    @Override
    public Identifier getTextureResource(GeoAnimatable animatable) {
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
}
