package de.raphicraft.grenzzeichen.mixin;

import com.simibubi.create.foundation.utility.fabric.ReachUtil;
import de.raphicraft.grenzzeichen.block.entity.FuehrerstandBr146Entity;
import de.raphicraft.grenzzeichen.block.settings.Br146Layout;
import de.raphicraft.grenzzeichen.network.Br146OffsetNetworking;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.*;
import net.minecraft.world.chunk.ChunkStatus;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MinecraftClient.class)
public class Br146WorldUseMixin {
    @Shadow private int itemUseCooldown;

    @Inject(method = "doItemUse", at = @At("HEAD"), cancellable = true)
    private void useCabOutsideAnchorCell(CallbackInfo ci) {
        MinecraftClient mc = (MinecraftClient) (Object) this;
        var player = mc.player;
        if (player == null || mc.world == null || mc.interactionManager == null
                || player.isSpectator() || mc.interactionManager.isBreakingBlock()) return;
        Hand hand = player.getMainHandStack().isEmpty() && !player.getOffHandStack().isEmpty() ? Hand.OFF_HAND : Hand.MAIN_HAND;
        var held = player.getStackInHand(hand);
        if (!Br146Layout.cabTool(held)) return;
        Vec3d eye = player.getEyePos();
        double reach = ReachUtil.reach(player);
        Vec3d end = eye.add(player.getRotationVec(1).multiply(reach));
        double nearest = mc.crosshairTarget != null && mc.crosshairTarget.getType() != HitResult.Type.MISS
                ? eye.squaredDistanceTo(mc.crosshairTarget.getPos()) + .0001 : reach * reach;
        BlockPos target = null;
        // Only on use, and only already-loaded chunks: a moved cab's anchor can be 16 blocks away.
        int radius = (int)Math.ceil(reach) + 19;
        BlockPos origin = player.getBlockPos();
        for (int x = (origin.getX() - radius) >> 4; x <= (origin.getX() + radius) >> 4; x++) {
            for (int z = (origin.getZ() - radius) >> 4; z <= (origin.getZ() + radius) >> 4; z++) {
                var chunk = mc.world.getChunkManager().getChunk(x, z, ChunkStatus.FULL, false);
                if (chunk == null) continue;
                for (var be : chunk.getBlockEntities().values()) {
                    if (!(be instanceof FuehrerstandBr146Entity cab)) continue;
                    if (!Br146Layout.cabTool(cab.getCachedState(), held)) continue;
                    var hit = Br146Layout.trace(cab.getPos(), cab.getCachedState(), cab.getModelOffset(), cab.getAttachedSeats(), eye, end);
                    if (hit == null || (hit.seat() == 0 && held.isEmpty())) continue;
                    double distance = eye.squaredDistanceTo(hit.result().getPos());
                    if (distance > nearest) continue;
                    nearest = distance;
                    target = cab.getPos();
                }
            }
        }
        if (target == null) return;
        var buf = PacketByteBufs.create();
        buf.writeBlockPos(target);
        buf.writeEnumConstant(hand);
        ClientPlayNetworking.send(Br146OffsetNetworking.USE, buf);
        player.swingHand(hand);
        itemUseCooldown = 4;
        ci.cancel();
    }
}
