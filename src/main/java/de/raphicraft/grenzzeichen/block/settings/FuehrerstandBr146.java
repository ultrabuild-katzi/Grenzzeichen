package de.raphicraft.grenzzeichen.block.settings;

import com.simibubi.create.AllItems;
import com.simibubi.create.content.contraptions.ContraptionWorld;
import de.raphicraft.grenzzeichen.block.entity.FuehrerstandBr146Entity;
import de.raphicraft.grenzzeichen.compat.create.Br146WorldSeats;
import net.minecraft.block.*;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.item.ItemStack;
import net.minecraft.loot.context.LootContextParameterSet;
import net.minecraft.loot.context.LootContextParameters;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.*;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import java.util.List;

public class FuehrerstandBr146 extends FUEHRERSTAND {
    public FuehrerstandBr146(Settings settings) { super(settings); }

    @Override public BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
        return new FuehrerstandBr146Entity(pos, state);
    }

    @Override public BlockState getPlacementState(ItemPlacementContext ctx) {
        return getDefaultState().with(FACING, ctx.getHorizontalPlayerFacing().getOpposite());
    }

    @Override public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        // Moving cab geometry is tested explicitly in ContraptionHandlerClientMixin.
        if (world instanceof ContraptionWorld) return VoxelShapes.empty();
        if (context instanceof EntityShapeContext ctx && ctx.getEntity() instanceof PlayerEntity player
                && !Br146Layout.cabTool(state, player.getMainHandStack())) return VoxelShapes.fullCube();
        return Br146Layout.desk(state, world.getBlockEntity(pos) instanceof FuehrerstandBr146Entity cab
                ? cab.getModelOffset() : Vec3i.ZERO);
    }

    @Override public VoxelShape getCollisionShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        return VoxelShapes.fullCube();
    }

    @Override public List<ItemStack> getDroppedStacks(BlockState state, LootContextParameterSet.Builder loot) {
        List<ItemStack> drops = super.getDroppedStacks(state, loot);
        if (!drops.isEmpty() && loot.getOptional(LootContextParameters.BLOCK_ENTITY) instanceof FuehrerstandBr146Entity cab) {
            for (int seat = Br146Layout.DRIVER; seat <= Br146Layout.SECOND; seat <<= 1) {
                var block = Br146Layout.seatBlock(state, seat);
                if (block != null && (cab.getAttachedSeats() & seat) != 0) drops.add(new ItemStack(block));
            }
        }
        return drops;
    }

    @Override public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
        if (!(world.getBlockEntity(pos) instanceof FuehrerstandBr146Entity cab)) return ActionResult.PASS;
        return useCab(cab, player, hand, 0, hit.getSide());
    }

    public static ActionResult useCab(FuehrerstandBr146Entity cab, PlayerEntity player, Hand hand, int targetSeat, Direction face) {
        var stack = player.getStackInHand(hand);
        boolean client = player.getWorld().isClient;
        if (targetSeat != 0 && stack.isEmpty()) {
            if (!client && !player.isSneaking()) Br146WorldSeats.sit(player, cab, targetSeat);
            return ActionResult.SUCCESS;
        }
        int seat = Br146Layout.seatItem(cab.getCachedState(), stack);
        if (seat != 0) {
            if (!client && (cab.getAttachedSeats() & seat) == 0) {
                cab.attach(seat);
                if (!player.getAbilities().creativeMode) stack.decrement(1);
            }
            return ActionResult.SUCCESS;
        }
        if (AllItems.WRENCH.isIn(stack)) {
            if (!client) cab.moveModel(worldDirectionToLocal(cab.getCachedState(), face), player.isSneaking() ? 1 : 16);
            return ActionResult.SUCCESS;
        }
        return ActionResult.PASS;
    }

    public static Direction worldDirectionToLocal(BlockState state, Direction direction) {
        if (direction.getAxis().isVertical()) return direction;
        return switch (state.get(FACING)) {
            case EAST -> direction.rotateYCounterclockwise();
            case SOUTH -> direction.getOpposite();
            case WEST -> direction.rotateYClockwise();
            default -> direction;
        };
    }

    public static Vec3i offsetToWorld(BlockState state, int x, int z) {
        return switch (state.get(FACING)) {
            case EAST -> new Vec3i(-z, 0, x);
            case SOUTH -> new Vec3i(-x, 0, -z);
            case WEST -> new Vec3i(z, 0, -x);
            default -> new Vec3i(x, 0, z);
        };
    }
}
