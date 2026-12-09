package de.raphicraft.grenzzeichen.compat.create.mixin;

import com.simibubi.create.AllItems;
import com.simibubi.create.content.contraptions.AbstractContraptionEntity;
import com.simibubi.create.content.contraptions.Contraption;
import com.simibubi.create.foundation.utility.fabric.ReachUtil;
import de.raphicraft.grenzzeichen.block.ModBlocks;
import de.raphicraft.grenzzeichen.block.settings.Br146Layout;
import de.raphicraft.grenzzeichen.block.settings.FuehrerstandBr146;
import de.raphicraft.grenzzeichen.compat.create.Br146TrainSeats;
import de.raphicraft.grenzzeichen.network.Br146OffsetNetworking;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.structure.StructureTemplate.StructureBlockInfo;
import net.minecraft.util.Hand;
import net.minecraft.util.math.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = AbstractContraptionEntity.class, remap = false)
public abstract class Br146ContraptionOffsetMixin {
    @Shadow protected Contraption contraption;

    @Inject(method = "handlePlayerInteraction", at = @At("HEAD"), cancellable = true)
    private void useBr146(PlayerEntity player, BlockPos pos, Direction face, Hand hand, CallbackInfoReturnable<Boolean> cir) {
        var info = contraption.getBlocks().get(pos);
        if (hand == null || info == null || !info.state().isOf(ModBlocks.FUEHRERSTAND_BR_146)) return;
        var train = (AbstractContraptionEntity) (Object) this;
        int seats = info.nbt() == null ? 0 : info.nbt().getInt(Br146Layout.SEATS);
        Vec3i offset = Br146Layout.offset(info.nbt());
        var held = player.getStackInHand(hand);
        Vec3d eye = player.getEyePos();
        var hit = Br146Layout.trace(pos, info.state(), offset, seats, train.toLocalVector(eye, 1),
                train.toLocalVector(eye.add(player.getRotationVec(1).multiply(ReachUtil.reach(player) + .25)), 1));
        if (hit == null) { cir.setReturnValue(false); return; }
        if (held.isEmpty() && hit.seat() != 0 && !player.hasVehicle()) {
            if (!player.getWorld().isClient && !player.isSneaking()) {
                var bindings = Br146TrainSeats.of(contraption);
                BlockPos key = bindings.key(pos, hit.seat());
                train.addSittingPassenger(player, contraption.getSeats().indexOf(key));
            }
            cir.setReturnValue(true);
            return;
        }
        int seat = Br146Layout.seatItem(held);
        if (seat == 0 && !AllItems.WRENCH.isIn(held)) return; // Normal Create controls.
        if (!player.getWorld().isClient && player.canModifyBlocks()) {
            NbtCompound nbt = info.nbt() == null ? new NbtCompound() : info.nbt().copy();
            if (seat != 0) {
                if ((seats & seat) != 0) { cir.setReturnValue(true); return; }
                nbt.putInt(Br146Layout.SEATS, seats | seat);
                if (!player.getAbilities().creativeMode) held.decrement(1);
            } else {
                Direction local = FuehrerstandBr146.worldDirectionToLocal(info.state(), hit.result().getSide());
                int step = player.isSneaking() ? 1 : 16;
                nbt.putInt("ModelOffsetX", MathHelper.clamp(offset.getX() + local.getOffsetX() * step, -256, 256));
                nbt.putInt("ModelOffsetY", MathHelper.clamp(offset.getY() + local.getOffsetY() * step, -256, 256));
                nbt.putInt("ModelOffsetZ", MathHelper.clamp(offset.getZ() + local.getOffsetZ() * step, -256, 256));
            }
            var updated = new StructureBlockInfo(pos, info.state(), nbt);
            contraption.getBlocks().put(pos, updated);
            Br146TrainSeats.of(contraption).syncCab(contraption, updated);
            // Create serializes this separate snapshot when a new client starts tracking the train.
            ((ContraptionUpdateTagsAccessor) contraption).grenzzeichen$getUpdateTags().put(pos, nbt.copy());
            Br146OffsetNetworking.sync(train, pos, nbt);
        }
        cir.setReturnValue(true);
    }

    @Inject(method = "getPassengerPosition", at = @At("HEAD"), cancellable = true)
    private void cabPassengerPosition(Entity passenger, float partialTicks, CallbackInfoReturnable<Vec3d> cir) {
        if (contraption == null) return;
        var seat = Br146TrainSeats.of(contraption).at(contraption.getSeatOf(passenger.getUuid()));
        if (seat == null) return;
        var info = contraption.getBlocks().get(seat.cab());
        var train = (AbstractContraptionEntity)(Object)this;
        Vec3d local = seat.center(info).add(0, Br146Layout.RIDING_HEIGHT, 0);
        // Create's updatePassengerPosition subtracts 1/8 after transforming to world space.
        cir.setReturnValue(train.toGlobalVector(local, partialTicks).add(0, passenger.getHeightOffset() + 1 / 8., 0));
    }
}
