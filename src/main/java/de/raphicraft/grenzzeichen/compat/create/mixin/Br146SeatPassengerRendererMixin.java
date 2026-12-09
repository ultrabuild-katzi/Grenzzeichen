package de.raphicraft.grenzzeichen.compat.create.mixin;

import com.simibubi.create.content.contraptions.AbstractContraptionEntity;
import com.simibubi.create.content.contraptions.Contraption;
import com.simibubi.create.content.contraptions.actors.seat.SeatEntity;
import de.raphicraft.grenzzeichen.block.settings.Br146Seat;
import de.raphicraft.grenzzeichen.block.entity.FuehrerstandBr146Entity;
import de.raphicraft.grenzzeichen.compat.create.Br146TrainSeats;
import de.raphicraft.grenzzeichen.compat.create.Br146WorldSeats;
import net.minecraft.block.BlockState;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.state.property.Properties;
import net.minecraft.structure.StructureTemplate.StructureBlockInfo;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntityRenderer.class)
public class Br146SeatPassengerRendererMixin {
    @Inject(method = "render(Lnet/minecraft/entity/LivingEntity;FFLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;I)V",
            at = @At("HEAD"))
    private void alignPassenger(LivingEntity passenger, float yaw, float tickDelta, MatrixStack matrices,
                                VertexConsumerProvider buffers, int light, CallbackInfo ci) {
        if (!(passenger instanceof PlayerEntity))
            return;

        Entity vehicle = passenger.getVehicle();
        Direction facing;
        Vec3d direction;
        if (vehicle instanceof SeatEntity seat) {
            BlockPos cabPos = ((Br146WorldSeats.Link) seat).grenzzeichen$cab();
            if (cabPos != null && seat.getWorld().getBlockEntity(cabPos) instanceof FuehrerstandBr146Entity cab) {
                facing = cab.getCachedState().get(Properties.HORIZONTAL_FACING).getOpposite();
            } else {
                BlockState state = seat.getWorld().getBlockState(seat.getBlockPos());
                if (!(state.getBlock() instanceof Br146Seat)) return;
                facing = state.get(Properties.HORIZONTAL_FACING);
            }
            direction = Vec3d.of(facing.getVector());
        } else if (vehicle instanceof AbstractContraptionEntity moving && moving.getContraption() != null) {
            Contraption contraption = moving.getContraption();
            BlockPos pos = contraption.getSeatOf(passenger.getUuid());
            if (pos == null)
                return;
            var attachment = Br146TrainSeats.of(contraption).at(pos);
            StructureBlockInfo info = contraption.getBlocks().get(attachment == null ? pos : attachment.cab());
            if (info == null || (attachment == null && !(info.state().getBlock() instanceof Br146Seat))) return;
            facing = info.state().get(Properties.HORIZONTAL_FACING);
            if (attachment != null) facing = facing.getOpposite();
            Vec3d origin = Vec3d.ofCenter(pos);
            direction = moving.toGlobalVector(origin.add(Vec3d.of(facing.getVector())), tickDelta)
                    .subtract(moving.toGlobalVector(origin, tickDelta));
        } else {
            return;
        }

        float bodyYaw = (float) Math.toDegrees(Math.atan2(-direction.x, direction.z));
        passenger.prevBodyYaw = bodyYaw;
        passenger.bodyYaw = bodyYaw;
    }
}
