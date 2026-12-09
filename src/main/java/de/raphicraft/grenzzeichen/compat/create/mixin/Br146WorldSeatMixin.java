package de.raphicraft.grenzzeichen.compat.create.mixin;

import com.simibubi.create.content.contraptions.actors.seat.SeatEntity;
import de.raphicraft.grenzzeichen.block.entity.FuehrerstandBr146Entity;
import de.raphicraft.grenzzeichen.compat.create.Br146WorldSeats;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.data.*;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import java.util.Optional;

@Mixin(SeatEntity.class)
public abstract class Br146WorldSeatMixin extends Entity implements Br146WorldSeats.Link {
    @Unique private static final TrackedData<Optional<BlockPos>> CAB = DataTracker.registerData(SeatEntity.class, TrackedDataHandlerRegistry.OPTIONAL_BLOCK_POS);
    @Unique private static final TrackedData<Byte> KIND = DataTracker.registerData(SeatEntity.class, TrackedDataHandlerRegistry.BYTE);

    protected Br146WorldSeatMixin(EntityType<?> type, World world) { super(type, world); }

    @Inject(method = "initDataTracker", at = @At("RETURN"))
    private void initCabLink(CallbackInfo ci) {
        dataTracker.startTracking(CAB, Optional.empty());
        dataTracker.startTracking(KIND, (byte) 0);
    }

    @Override public @Nullable BlockPos grenzzeichen$cab() { return dataTracker.get(CAB).orElse(null); }
    @Override public int grenzzeichen$kind() { return dataTracker.get(KIND); }
    @Override public void grenzzeichen$link(BlockPos cab, int kind) {
        dataTracker.set(CAB, Optional.of(cab.toImmutable()));
        dataTracker.set(KIND, (byte) kind);
    }

    @Inject(method = "tick", at = @At("HEAD"), cancellable = true)
    private void validateCabInsteadOfSeatBlock(CallbackInfo ci) {
        BlockPos pos = grenzzeichen$cab();
        if (pos == null) return;
        ci.cancel();
        if (getWorld().isClient) return;
        if (hasPassengers() && getWorld().getBlockEntity(pos) instanceof FuehrerstandBr146Entity cab
                && (cab.getAttachedSeats() & grenzzeichen$kind()) != 0) {
            Br146WorldSeats.position((SeatEntity)(Object)this, Br146WorldSeats.center(cab, grenzzeichen$kind()));
        } else discard();
    }

    @Inject(method = "writeCustomDataToNbt", at = @At("RETURN"))
    private void saveLink(NbtCompound tag, CallbackInfo ci) {
        if (grenzzeichen$cab() == null) return;
        tag.putLong("Br146Cab", grenzzeichen$cab().asLong());
        tag.putByte("Br146Seat", (byte) grenzzeichen$kind());
    }

    @Inject(method = "readCustomDataFromNbt", at = @At("RETURN"))
    private void loadLink(NbtCompound tag, CallbackInfo ci) {
        if (tag.contains("Br146Cab")) grenzzeichen$link(BlockPos.fromLong(tag.getLong("Br146Cab")), tag.getByte("Br146Seat"));
    }
}
