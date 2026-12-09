package de.raphicraft.grenzzeichen.block.entity;

import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.util.math.BlockPos;
import software.bernie.geckolib.animatable.GeoBlockEntity;
import software.bernie.geckolib.core.animatable.GeoAnimatable;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animatable.instance.SingletonAnimatableInstanceCache;
import software.bernie.geckolib.core.animation.Animation;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.core.object.PlayState;

public class FuehrerstandEntity extends BlockEntity implements GeoBlockEntity {
    private final AnimatableInstanceCache cache = new SingletonAnimatableInstanceCache(this);
    private boolean trainDataAvailable;
    private double speedKmh;
    private boolean backwards;

    public void setTrainData(double speedKmh, boolean backwards) {
        this.trainDataAvailable = true;
        this.speedKmh = speedKmh;
        this.backwards = backwards;
    }

    public void clearTrainData() {
        trainDataAvailable = false;
        speedKmh = 0;
        backwards = false;
    }

    public boolean hasTrainData() { return trainDataAvailable; }
    public double getSpeedKmh() { return speedKmh; }
    public boolean isBackwards() { return backwards; }

    public FuehrerstandEntity(BlockPos pos, BlockState state) {
        this(ModBlockEntities.FUEHRERSTAND_ENTITY, pos, state);
    }

    protected FuehrerstandEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllerRegistrar) {
        controllerRegistrar.add(new AnimationController<>(this, "controller", 0, this::predicate));
    }

    private <T extends GeoAnimatable> PlayState predicate(AnimationState<T> state) {
        state.getController().setAnimation(RawAnimation.begin().then("default", Animation.LoopType.LOOP));
        return PlayState.CONTINUE;
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }
}
