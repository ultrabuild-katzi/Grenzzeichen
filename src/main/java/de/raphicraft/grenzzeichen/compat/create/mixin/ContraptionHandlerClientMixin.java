package de.raphicraft.grenzzeichen.compat.create.mixin;

import com.simibubi.create.content.contraptions.AbstractContraptionEntity;
import com.simibubi.create.content.contraptions.ContraptionHandlerClient;
import de.raphicraft.grenzzeichen.block.settings.Br146Layout;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = ContraptionHandlerClient.class, remap = false)
public class ContraptionHandlerClientMixin {
    @Inject(method = "rayTraceContraption", at = @At("RETURN"), cancellable = true)
    private static void traceCab(Vec3d origin, Vec3d target, AbstractContraptionEntity entity,
                                 CallbackInfoReturnable<BlockHitResult> cir) {
        var player = MinecraftClient.getInstance().player;
        if (player == null) return;
        var held = player.getMainHandStack().isEmpty() ? player.getOffHandStack() : player.getMainHandStack();
        if (!Br146Layout.cabTool(held)) return; // Never intercept ordinary block placement.
        Vec3d start = entity.toLocalVector(origin, 1), end = entity.toLocalVector(target, 1);
        var contraption = entity.getContraption();
        BlockHitResult best = cir.getReturnValue();
        for (var info : contraption.getBlocks().values()) {
            if (!Br146Layout.isCab(info.state()) || contraption.isHiddenInPortal(info.pos())) continue;
            if (!Br146Layout.cabTool(info.state(), held)) continue;
            var hit = Br146Layout.trace(info.pos(), info.state(), Br146Layout.offset(info.nbt()),
                    info.nbt() == null ? 0 : info.nbt().getInt(Br146Layout.SEATS), start, end);
            if (hit != null && (best == null || start.squaredDistanceTo(hit.result().getPos()) < start.squaredDistanceTo(best.getPos())))
                best = hit.result();
        }
        if (best != cir.getReturnValue()) cir.setReturnValue(best);
    }
}
