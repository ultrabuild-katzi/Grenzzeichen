package de.raphicraft.grenzzeichen.network;

import com.simibubi.create.content.contraptions.AbstractContraptionEntity;
import com.simibubi.create.foundation.utility.fabric.ReachUtil;
import de.raphicraft.grenzzeichen.Grenzzeichen;
import de.raphicraft.grenzzeichen.block.entity.FuehrerstandBr146Entity;
import de.raphicraft.grenzzeichen.block.settings.Br146Layout;
import de.raphicraft.grenzzeichen.block.settings.FuehrerstandBr146;
import net.fabricmc.fabric.api.networking.v1.*;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;

public final class Br146OffsetNetworking {
    public static final Identifier UPDATE = Grenzzeichen.MOD_ID("br146_cab_update");
    public static final Identifier USE = Grenzzeichen.MOD_ID("br146_cab_use");

    private Br146OffsetNetworking() {}

    public static void registerServer() {
        ServerPlayNetworking.registerGlobalReceiver(USE, (server, player, handler, buffer, sender) -> {
            BlockPos pos = buffer.readBlockPos();
            Hand hand = buffer.readEnumConstant(Hand.class);
            server.execute(() -> {
                var world = player.getServerWorld();
                if (player.isSpectator() || !player.canModifyBlocks() || !world.canPlayerModifyAt(player, pos)
                        || !pos.isWithinDistance(player.getBlockPos(), ReachUtil.reach(player) + 32)
                        || !world.isChunkLoaded(pos) || !(world.getBlockEntity(pos) instanceof FuehrerstandBr146Entity cab)) return;
                Vec3d eye = player.getEyePos();
                Vec3d end = eye.add(player.getRotationVec(1).multiply(ReachUtil.reach(player)));
                var hit = Br146Layout.trace(pos, cab.getCachedState(), cab.getModelOffset(), cab.getAttachedSeats(), eye, end);
                if (hit == null) return;
                var obstruction = world.raycast(new RaycastContext(eye, end, RaycastContext.ShapeType.OUTLINE,
                        RaycastContext.FluidHandling.NONE, player));
                if (obstruction.getType() != HitResult.Type.MISS && !obstruction.getBlockPos().equals(pos)
                        && eye.squaredDistanceTo(obstruction.getPos()) + .0001 < eye.squaredDistanceTo(hit.result().getPos())) return;
                FuehrerstandBr146.useCab(cab, player, hand, hit.seat(), hit.result().getSide());
            });
        });
    }

    public static void sync(AbstractContraptionEntity train, BlockPos pos, NbtCompound nbt) {
        PlayerLookup.tracking(train).forEach(player -> {
            var buf = PacketByteBufs.create();
            buf.writeVarInt(train.getId());
            buf.writeBlockPos(pos);
            buf.writeInt(nbt.getInt("ModelOffsetX"));
            buf.writeInt(nbt.getInt("ModelOffsetY"));
            buf.writeInt(nbt.getInt("ModelOffsetZ"));
            buf.writeByte(nbt.getInt(Br146Layout.SEATS));
            ServerPlayNetworking.send(player, UPDATE, buf);
        });
    }
}
