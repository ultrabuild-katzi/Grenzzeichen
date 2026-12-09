package de.raphicraft.grenzzeichen.block.entity;

import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntityType;
import de.raphicraft.grenzzeichen.block.settings.Br146Layout;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.BlockEntityUpdateS2CPacket;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3i;
import org.jetbrains.annotations.Nullable;

public class FuehrerstandBr146Entity extends FuehrerstandEntity {
    private static final double POWER_AMPS = 450;
    private static final double BRAKE_AMPS = 200;
    private static final long CURRENT_RAMP_MILLIS = 500;

    private boolean accelerating;
    private boolean braking;
    private boolean trainDataAvailable;
    private double speedKmh;
    private boolean backwards;
    private DoorPhase doorPhase = DoorPhase.CLOSED;
    private Traction traction = Traction.IDLE;
    private double ampere;
    private long ampereTime = -1;
    private int modelOffsetX;
    private int modelOffsetY;
    private int modelOffsetZ;
    private int attachedSeats;

    public int getAttachedSeats() { return attachedSeats; }

    public void attach(int seat) {
        attachedSeats |= seat;
        markDirty();
        if (world != null)
            world.updateListeners(pos, getCachedState(), getCachedState(), 3);
    }

    public FuehrerstandBr146Entity(BlockPos pos, BlockState state) {
        this(ModBlockEntities.FUEHRERSTAND_BR_146_ENTITY, pos, state);
    }

    protected FuehrerstandBr146Entity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public void setControlAnimation(boolean accelerating, boolean braking) {
        this.accelerating = accelerating;
        this.braking = braking;
    }

    public boolean isAccelerating() {
        return accelerating;
    }

    public boolean isBraking() {
        return braking;
    }

    public void setTrainData(double speedKmh, boolean backwards) {
        this.trainDataAvailable = true;
        this.speedKmh = speedKmh;
        this.backwards = backwards;
    }

    public boolean hasTrainData() {
        return trainDataAvailable;
    }

    public double getSpeedKmh() {
        return speedKmh;
    }

    public boolean isBackwards() {
        return backwards;
    }

    public DoorPhase getDoorPhase() {
        return doorPhase;
    }

    public void setDoorPhase(DoorPhase doorPhase) {
        this.doorPhase = doorPhase;
    }

    /** What the train's motors are doing, as reported by the server; idle when the cab is not on a train. */
    public Traction getTraction() {
        return traction;
    }

    public void setTraction(Traction traction) {
        this.traction = traction;
    }

    /** Both gauges share one ramp; signed current makes power/brake changes pass through zero. */
    public void updateMotorGauges(long nowMillis) {
        double target = switch (traction) {
            case POWER -> POWER_AMPS;
            case BRAKE -> -BRAKE_AMPS;
            case IDLE -> 0;
        };
        double step = ampereTime < 0 ? 0 : POWER_AMPS * Math.max(0, nowMillis - ampereTime) / CURRENT_RAMP_MILLIS;
        ampereTime = nowMillis;
        ampere = target > ampere ? Math.min(target, ampere + step) : Math.max(target, ampere - step);
    }

    public double getAmpere() {
        return Math.abs(ampere);
    }

    /** -1 is full braking, 0 is neutral, and +1 is full traction. */
    public double getForceGaugeProgress() {
        return ampere / (ampere < 0 ? BRAKE_AMPS : POWER_AMPS);
    }

    public Vec3i getModelOffset() {
        return new Vec3i(modelOffsetX, modelOffsetY, modelOffsetZ);
    }

    public void moveModel(Direction localDirection, int sixteenths) {
        switch (localDirection.getAxis()) {
            case X -> modelOffsetX = MathHelper.clamp(modelOffsetX + localDirection.getDirection().offset() * sixteenths, -256, 256);
            case Y -> modelOffsetY = MathHelper.clamp(modelOffsetY + localDirection.getDirection().offset() * sixteenths, -256, 256);
            case Z -> modelOffsetZ = MathHelper.clamp(modelOffsetZ + localDirection.getDirection().offset() * sixteenths, -256, 256);
        }
        markDirty();
        if (world != null && !world.isClient)
            world.updateListeners(pos, getCachedState(), getCachedState(), 3);
    }

    public void setModelOffset(int x, int y, int z) {
        modelOffsetX = MathHelper.clamp(x, -256, 256);
        modelOffsetY = MathHelper.clamp(y, -256, 256);
        modelOffsetZ = MathHelper.clamp(z, -256, 256);
        markDirty();
    }

    @Override
    protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt(Br146Layout.SEATS, attachedSeats);
        nbt.putInt("ModelOffsetX", modelOffsetX);
        nbt.putInt("ModelOffsetY", modelOffsetY);
        nbt.putInt("ModelOffsetZ", modelOffsetZ);
    }

    @Override
    public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        attachedSeats = nbt.getInt(Br146Layout.SEATS) & (Br146Layout.DRIVER | Br146Layout.SECOND);
        modelOffsetX = nbt.getInt("ModelOffsetX");
        modelOffsetY = nbt.getInt("ModelOffsetY");
        modelOffsetZ = nbt.getInt("ModelOffsetZ");
    }

    @Nullable
    @Override
    public Packet<ClientPlayPacketListener> toUpdatePacket() {
        return BlockEntityUpdateS2CPacket.create(this);
    }

    @Override
    public NbtCompound toInitialChunkDataNbt() {
        return createNbt();
    }
}
