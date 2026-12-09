package de.raphicraft.grenzzeichen.compat.create;

import com.simibubi.create.content.contraptions.actors.seat.SeatEntity;
import de.raphicraft.grenzzeichen.block.entity.FuehrerstandBr146Entity;
import de.raphicraft.grenzzeichen.block.settings.Br146Layout;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

public final class Br146WorldSeats {
    public interface Link {
        @Nullable BlockPos grenzzeichen$cab();
        int grenzzeichen$kind();
        void grenzzeichen$link(BlockPos cab, int kind);
    }

    private Br146WorldSeats() {}

    public static Vec3d center(FuehrerstandBr146Entity cab, int kind) {
        return Br146Layout.seatCenter(cab.getPos(), cab.getCachedState(), cab.getModelOffset(), kind);
    }

    public static void position(SeatEntity seat, Vec3d center) {
        seat.setPosition(center.x, center.y + Br146Layout.RIDING_HEIGHT - seat.getMountedHeightOffset(), center.z);
    }

    @Nullable
    public static SeatEntity occupied(World world, BlockPos pos, int kind, Vec3d center) {
        var matches = world.getEntitiesByClass(SeatEntity.class, Box.of(center, 4, 4, 4), mount -> {
            Link link = (Link) mount;
            return mount.hasPassengers() && pos.equals(link.grenzzeichen$cab()) && kind == link.grenzzeichen$kind();
        });
        return matches.isEmpty() ? null : matches.get(0);
    }

    public static void sit(PlayerEntity player, FuehrerstandBr146Entity cab, int kind) {
        World world = player.getWorld();
        if (world.isClient || player.hasVehicle() || (cab.getAttachedSeats() & kind) == 0) return;
        Vec3d center = center(cab, kind);
        if (occupied(world, cab.getPos(), kind, center) != null) return;
        SeatEntity seat = new SeatEntity(world, cab.getPos());
        ((Link) seat).grenzzeichen$link(cab.getPos(), kind);
        position(seat, center);
        if (world.spawnEntity(seat) && !player.startRiding(seat, true)) seat.discard();
    }
}
