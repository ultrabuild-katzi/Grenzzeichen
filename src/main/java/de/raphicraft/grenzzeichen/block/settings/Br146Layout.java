package de.raphicraft.grenzzeichen.block.settings;

import com.simibubi.create.AllItems;
import de.raphicraft.grenzzeichen.block.ModBlocks;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.*;
import net.minecraft.util.shape.VoxelShape;
import org.jetbrains.annotations.Nullable;

public final class Br146Layout {
    public static final int DRIVER = 1, SECOND = 2;
    public static final String SEATS = "AttachedSeats";
    public static final double RIDING_HEIGHT = 7 / 16.;

    private Br146Layout() {}

    /** Cabs that share the BR 146 train controls, model offsets and click handling. */
    public static boolean isCab(BlockState state) {
        return state.getBlock() instanceof FuehrerstandBr146;
    }

    @Nullable
    public static Block seatBlock(BlockState state, int seat) {
        if (state.getBlock() instanceof RegionalCab cab)
            return seat == DRIVER ? cab.driverSeat : null;
        if (state.isOf(ModBlocks.FUEHRERSTAND_BR_442))
            return seat == DRIVER ? ModBlocks.BR_442_DRIVER_SEAT : null;
        if (state.isOf(ModBlocks.FUEHRERSTAND_BR_143))
            return seat == DRIVER ? ModBlocks.BR_143_DRIVER_SEAT : seat == SECOND ? ModBlocks.BR_143_SECOND_SEAT : null;
        if (state.isOf(ModBlocks.FUEHRERSTAND_BR_146))
            return seat == DRIVER ? ModBlocks.BR_146_DRIVER_SEAT : seat == SECOND ? ModBlocks.BR_146_SECOND_SEAT : null;
        return null;
    }

    public static int seatItem(BlockState state, ItemStack stack) {
        if (!(stack.getItem() instanceof BlockItem item)) return 0;
        for (int kind = DRIVER; kind <= SECOND; kind <<= 1)
            if (item.getBlock() == seatBlock(state, kind)) return kind;
        return 0;
    }

    public static int supportedSeats(BlockState state) {
        return (seatBlock(state, DRIVER) == null ? 0 : DRIVER)
                | (seatBlock(state, SECOND) == null ? 0 : SECOND);
    }

    public static boolean cabTool(ItemStack stack) {
        return stack.isEmpty() || AllItems.WRENCH.isIn(stack)
                || stack.getItem() instanceof BlockItem item && item.getBlock() instanceof Br146Seat;
    }

    public static boolean cabTool(BlockState state, ItemStack stack) {
        return stack.isEmpty() || AllItems.WRENCH.isIn(stack) || seatItem(state, stack) != 0;
    }

    public static Vec3i offset(@Nullable NbtCompound nbt) {
        return nbt == null ? Vec3i.ZERO : new Vec3i(nbt.getInt("ModelOffsetX"), nbt.getInt("ModelOffsetY"), nbt.getInt("ModelOffsetZ"));
    }

    public static double seatX(BlockState state, int seat) {
        if (state.getBlock() instanceof RegionalCab || state.isOf(ModBlocks.FUEHRERSTAND_BR_442)) return 0;
        // The 143 has an asymmetric desk: align with the speedometer and the separate left table.
        if (state.isOf(ModBlocks.FUEHRERSTAND_BR_143)) return (seat == DRIVER ? -7 : 18) / 16.;
        return (seat == DRIVER ? -10.25 : 10.25) / 16;
    }
    public static double seatZ(BlockState state) {
        if (state.getBlock() instanceof RegionalCab cab) return cab.series.seatZ;
        if (state.isOf(ModBlocks.FUEHRERSTAND_BR_442)) return -12 / 16.;
        if (state.isOf(ModBlocks.FUEHRERSTAND_BR_143)) return -14 / 16.;
        return -21 / 16.;
    }

    public static Vec3d modelOffset(BlockState state, Vec3i offset) {
        Vec3i horizontal = FuehrerstandBr146.offsetToWorld(state, offset.getX(), offset.getZ());
        return new Vec3d(horizontal.getX(), offset.getY(), horizontal.getZ()).multiply(1 / 16.);
    }

    public static Vec3d seatCenter(BlockPos pos, BlockState state, Vec3i offset, int seat) {
        Direction front = state.get(FUEHRERSTAND.FACING);
        return Vec3d.ofBottomCenter(pos).add(modelOffset(state, offset))
                .add(Vec3d.of(front.rotateYClockwise().getVector()).multiply(seatX(state, seat)))
                .add(Vec3d.of(front.getVector()).multiply(-seatZ(state)));
    }

    public static VoxelShape desk(BlockState state, Vec3i offset) {
        Vec3d delta = modelOffset(state, offset);
        if (state.getBlock() instanceof RegionalCab)
            // The console wings wrap around the chair; the empty centre isn't a desk hit.
            return net.minecraft.util.shape.VoxelShapes.union(deskPart(state, -24, -8, -15, 11),
                    deskPart(state, -8, 8, -6, 11), deskPart(state, 8, 24, -15, 11)).offset(delta.x, delta.y, delta.z);
        if (state.isOf(ModBlocks.FUEHRERSTAND_BR_143))
            return deskPart(state, -24, 24, -10, 9).offset(delta.x, delta.y, delta.z);
        boolean alongZ = state.get(FUEHRERSTAND.FACING).getAxis() == Direction.Axis.Z;
        return Block.createCuboidShape(alongZ ? -16 : 0, 0, alongZ ? 0 : -16,
                alongZ ? 32 : 16, 16, alongZ ? 16 : 32).offset(delta.x, delta.y, delta.z);
    }

    private static VoxelShape deskPart(BlockState state, int x0, int x1, int z0, int z1) {
        Vec3i a = FuehrerstandBr146.offsetToWorld(state, x0, z0);
        Vec3i b = FuehrerstandBr146.offsetToWorld(state, x1, z1);
        return Block.createCuboidShape(8 + Math.min(a.getX(), b.getX()), 0, 8 + Math.min(a.getZ(), b.getZ()),
                8 + Math.max(a.getX(), b.getX()), 22, 8 + Math.max(a.getZ(), b.getZ()));
    }

    public record Hit(int seat, BlockHitResult result) {}

    @Nullable
    public static Hit trace(BlockPos pos, BlockState state, Vec3i offset, int seats, Vec3d start, Vec3d end) {
        BlockHitResult desk = desk(state, offset).raycast(start, end, pos);
        Hit best = desk == null ? null : new Hit(0, desk);
        Direction outward = state.get(FUEHRERSTAND.FACING);
        for (int seat = DRIVER; seat <= SECOND; seat <<= 1) {
            if ((seats & seat) == 0 || seatBlock(state, seat) == null) continue;
            Vec3d center = seatCenter(BlockPos.ORIGIN, state, offset, seat);
            Vec3d back = center.add(Vec3d.of(outward.getVector()).multiply(4.5 / 16.));
            boolean alongZ = outward.getAxis() == Direction.Axis.Z;
            VoxelShape shape = net.minecraft.util.shape.VoxelShapes.union(
                    Block.createCuboidShape(-6, 0, -6, 6, 12, 6).offset(center.x, 0, center.z),
                    Block.createCuboidShape(alongZ ? -6 : -2, 11, alongZ ? -2 : -6,
                            alongZ ? 6 : 2, seat == DRIVER ? 31 : 24, alongZ ? 2 : 6).offset(back.x, 0, back.z));
            BlockHitResult hit = shape.offset(0, center.y, 0).raycast(start, end, pos);
            if (hit != null && (best == null || start.squaredDistanceTo(hit.getPos()) < start.squaredDistanceTo(best.result.getPos())))
                best = new Hit(seat, hit);
        }
        return best;
    }
}
