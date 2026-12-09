package de.raphicraft.grenzzeichen.gametest;

import com.simibubi.create.AllEntityTypes;
import com.simibubi.create.content.contraptions.StructureTransform;
import com.simibubi.create.content.trains.entity.CarriageContraption;
import com.simibubi.create.content.trains.entity.CarriageContraptionEntity;
import de.raphicraft.grenzzeichen.block.ModBlocks;
import de.raphicraft.grenzzeichen.block.entity.FuehrerstandBr146Entity;
import de.raphicraft.grenzzeichen.block.entity.FuehrerstandBr442Entity;
import de.raphicraft.grenzzeichen.block.settings.Br146Layout;
import de.raphicraft.grenzzeichen.block.settings.FUEHRERSTAND;
import de.raphicraft.grenzzeichen.block.settings.FuehrerstandBr146;
import de.raphicraft.grenzzeichen.compat.create.Br146TrainSeats;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.block.Blocks;
import net.minecraft.block.Block;
import net.minecraft.item.ItemStack;
import net.minecraft.command.argument.EntityAnchorArgumentType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.structure.StructureTemplate.StructureBlockInfo;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.Hand;
import net.minecraft.util.math.*;

public class Br146CabSeatTest implements FabricGameTest {
    @GameTest(templateName = EMPTY_STRUCTURE)
    public void mountedCabUsesNoExtraPositions(TestContext test) {
        testMountedChair(test, ModBlocks.FUEHRERSTAND_BR_146, ModBlocks.BR_146_DRIVER_SEAT);
    }

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void br442MountedChairUsesNativeSeat(TestContext test) {
        testMountedChair(test, ModBlocks.FUEHRERSTAND_BR_442, ModBlocks.BR_442_DRIVER_SEAT);
    }

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void br143MountedChairUsesNativeSeat(TestContext test) {
        testMountedChair(test, ModBlocks.FUEHRERSTAND_BR_143, ModBlocks.BR_143_DRIVER_SEAT);
    }

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void singleSeatCabsOnlyAcceptOneCenteredDriver(TestContext test) {
        for (var block : new Block[]{ModBlocks.FUEHRERSTAND_BR_403, ModBlocks.FUEHRERSTAND_BR_440,
                ModBlocks.FUEHRERSTAND_BR_442, ModBlocks.FUEHRERSTAND_BR_642, ModBlocks.FUEHRERSTAND_BR_766}) {
            for (var facing : Direction.Type.HORIZONTAL) {
                var state = block.getDefaultState().with(FUEHRERSTAND.FACING, facing);
                var pos = test.getAbsolutePos(new BlockPos(4, 2, 4));
                var cab = (FuehrerstandBr146Entity)((FuehrerstandBr146)block).createBlockEntity(pos, state);
                var offset = new Vec3i(3, 1, -2);
                cab.setModelOffset(offset.getX(), offset.getY(), offset.getZ());
                cab.attach(Br146Layout.DRIVER);
                cab.attach(Br146Layout.SECOND);
                var nbt = cab.createNbt();
                nbt.putInt(Br146Layout.SEATS, 3);
                cab.readNbt(nbt);
                test.assertTrue(cab.getAttachedSeats() == Br146Layout.DRIVER && Br146Layout.seatBlock(state, Br146Layout.SECOND) == null,
                        block + " must never acquire a second chair");
                var middle = Vec3d.ofBottomCenter(pos).add(Br146Layout.modelOffset(state, offset));
                var cushion = Br146Layout.seatCenter(pos, state, offset, Br146Layout.DRIVER);
                var side = Vec3d.of(facing.rotateYClockwise().getVector());
                test.assertTrue(cushion.subtract(middle).dotProduct(side) == 0, block + " must be centered at every rotation");
                var hit = Br146Layout.trace(pos, state, offset, cab.getAttachedSeats(), cushion.add(0, 3, 0), cushion);
                test.assertTrue(hit != null && hit.seat() == Br146Layout.DRIVER, block + " footwell must not intercept clicks on the cushion");
            }
        }
        test.complete();
    }

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void br143ChairsAlignWithSeparateDesks(TestContext test) {
        var pos = new BlockPos(2, 1, 3);
        var offset = new Vec3i(2, 3, -1);
        for (var facing : Direction.Type.HORIZONTAL) {
            var state = ModBlocks.FUEHRERSTAND_BR_143.getDefaultState().with(FUEHRERSTAND.FACING, facing);
            var front = Vec3d.of(facing.getVector());
            var side = Vec3d.of(facing.rotateYClockwise().getVector());
            var middle = Vec3d.ofBottomCenter(pos).add(Br146Layout.modelOffset(state, offset)).add(front.multiply(14 / 16.));
            for (var kind : new int[]{Br146Layout.DRIVER, Br146Layout.SECOND}) {
                var cushion = middle.add(side.multiply((kind == Br146Layout.DRIVER ? -7 : 18) / 16.));
                test.assertTrue(cushion.equals(Br146Layout.seatCenter(pos, state, offset, kind)), "Chair must match its workstation");
                var eye = cushion.add(0, .6, 0);
                var hit = Br146Layout.trace(pos, state, offset, 3, eye.add(front.multiply(2)), eye);
                test.assertTrue(hit != null && hit.seat() == kind, "The visible chair must select its own rider slot");
            }
            var eye = middle.add(0, .6, 0);
            test.assertTrue(Br146Layout.trace(pos, state, offset, 3, eye.add(front.multiply(2)), eye) == null,
                    "There must not be a chair or interaction in the aisle");
        }
        test.complete();
    }

    private static void testMountedChair(TestContext test, Block cabBlock, Block chair) {
        var world = test.getWorld();
        var player = test.createMockSurvivalPlayer();
        BlockPos pos = BlockPos.ORIGIN;
        var state = cabBlock.getDefaultState().with(FUEHRERSTAND.FACING, Direction.NORTH);
        var structure = new CarriageContraption(Direction.NORTH);
        structure.bounds = new Box(pos);
        structure.anchor = pos;
        var cabEntity = ((FuehrerstandBr146)cabBlock).createBlockEntity(pos, state);
        structure.getBlocks().put(pos, new StructureBlockInfo(pos, state, cabEntity.createNbtWithIdentifyingData()));
        var train = CarriageContraptionEntity.create(world, structure);
        BlockPos anchor = test.getAbsolutePos(new BlockPos(4, 2, 4));
        train.setPosition(anchor.getX(), anchor.getY(), anchor.getZ());
        world.spawnEntity(train);
        Vec3d front = train.applyRotation(Vec3d.of(Direction.NORTH.getVector()), 1);
        Vec3d desk = train.toGlobalVector(Vec3d.ofCenter(pos), 1);
        aim(player, desk.add(front.multiply(3)), desk);
        player.setStackInHand(Hand.MAIN_HAND, new ItemStack(chair));
        train.handlePlayerInteraction(player, pos, Direction.NORTH, Hand.MAIN_HAND);
        var cab = structure.getBlocks().get(pos);
        test.assertTrue(cab.nbt().getInt(Br146Layout.SEATS) == Br146Layout.DRIVER, "Seat must be stored on the moving cab");
        test.assertTrue(structure.getBlocks().size() == 1 && structure.getSeats().size() == 1,
                "Must register a Create seat without inserting a seat block");
        Vec3d center = train.toGlobalVector(Br146Layout.seatCenter(pos, state, Vec3i.ZERO, Br146Layout.DRIVER), 1);
        aim(player, center.add(front.multiply(2)).add(0, .6, 0), center.add(0, .6, 0));
        player.setStackInHand(Hand.MAIN_HAND, ItemStack.EMPTY);
        train.handlePlayerInteraction(player, pos, Direction.NORTH, Hand.MAIN_HAND);
        test.assertTrue(player.getVehicle() == train && player.getRootVehicle() == train,
                "Train camera and driving checks must see the actual carriage, not an intermediary mount");
        var key = structure.getSeatOf(player.getUuid());
        test.assertTrue(Br146TrainSeats.of(structure).at(key).kind() == Br146Layout.DRIVER, "Create must map the rider to the driver chair");
        var other = test.createMockSurvivalPlayer();
        aim(other, center.add(front.multiply(2)).add(0, .6, 0), center.add(0, .6, 0));
        train.handlePlayerInteraction(other, pos, Direction.NORTH, Hand.MAIN_HAND);
        test.assertFalse(other.hasVehicle(), "Create's occupied seat must reject a second rider");
        int transferSeat = Br146Layout.DRIVER;
        var transferRider = player;
        var secondChair = Br146Layout.seatBlock(state, Br146Layout.SECOND);
        if (secondChair != null) {
            aim(other, desk.add(front.multiply(3)), desk);
            other.setStackInHand(Hand.MAIN_HAND, new ItemStack(secondChair));
            train.handlePlayerInteraction(other, pos, Direction.NORTH, Hand.MAIN_HAND);
            Vec3d second = train.toGlobalVector(Br146Layout.seatCenter(pos, state, Vec3i.ZERO, Br146Layout.SECOND), 1);
            aim(other, second.add(front.multiply(2)).add(0, .6, 0), second.add(0, .6, 0));
            other.setStackInHand(Hand.MAIN_HAND, ItemStack.EMPTY);
            train.handlePlayerInteraction(other, pos, Direction.NORTH, Hand.MAIN_HAND);
            test.assertTrue(other.getVehicle() == train && !key.equals(structure.getSeatOf(other.getUuid())),
                    "Both players must ride the carriage simultaneously in distinct seats");
            transferSeat = Br146Layout.SECOND;
            transferRider = other;
        }
        var copy = new CarriageContraption(Direction.NORTH);
        copy.readNBT(world, structure.writeNBT(true), true);
        test.assertTrue(key.equals(copy.getSeatOf(player.getUuid())) && Br146TrainSeats.of(copy).at(key).cab().equals(pos),
                "Tracking clients must recover the same native seat mapping");
        train.setPosition(train.getX() + .75, train.getY(), train.getZ());
        assertRiderHeight(test, player, center.y);
        test.assertTrue(Math.abs(player.getX() - (center.x + .75)) < 1e-6 && Math.abs(player.getZ() - center.z) < 1e-6,
                "The seat must follow the carriage at the visual cushion position");
        if (transferRider != player) {
            player.stopRiding();
            test.assertTrue(structure.getSeatOf(player.getUuid()) == null, "Dismount must release the native seat");
        }
        world.setBlockState(anchor, state);
        ((FuehrerstandBr146Entity)world.getBlockEntity(anchor)).attach(transferSeat);
        structure.addPassengersToWorld(world, new StructureTransform(anchor, 0, 0, 0), train.getPassengerList());
        test.assertTrue(transferRider.getVehicle() != null && transferRider.getVehicle().getType() == AllEntityTypes.SEAT.get(),
                "Disassembly must transfer the occupied attachment back to a stationary Create seat");
        var oldMount = transferRider.getVehicle();
        structure.anchor = anchor;
        structure.removeBlocksFromWorld(world, BlockPos.ORIGIN);
        structure.onEntityInitialize(world, train);
        test.assertTrue(transferRider.getVehicle() == train &&
                        Br146TrainSeats.of(structure).at(structure.getSeatOf(transferRider.getUuid())).kind() == transferSeat,
                "Assembly must transfer the same rider back to the same carriage seat");
        transferRider.stopRiding();
        oldMount.tick();
        train.discard();
        test.complete();
    }

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void br442ChairFitsTheCenterFootwell(TestContext test) {
        var player = test.createMockSurvivalPlayer();
        var world = test.getWorld();
        var pos = test.getAbsolutePos(new BlockPos(4, 2, 4));
        for (Direction facing : Direction.Type.HORIZONTAL) {
            var state = ModBlocks.FUEHRERSTAND_BR_442.getDefaultState().with(FUEHRERSTAND.FACING, facing);
            world.setBlockState(pos, state);
            var cab = (FuehrerstandBr442Entity)world.getBlockEntity(pos);
            var stack = new ItemStack(ModBlocks.BR_442_DRIVER_SEAT, 2);
            test.assertTrue(cab.getAttachedSeats() == 0 && Br146Layout.seatItem(state, new ItemStack(ModBlocks.BR_146_DRIVER_SEAT)) == 0
                            && Br146Layout.seatItem(ModBlocks.FUEHRERSTAND_BR_146.getDefaultState(), stack) == 0,
                    "Attachments must be optional and specific to the cab");
            player.setStackInHand(Hand.MAIN_HAND, stack);
            for (int i = 0; i < 2; i++) FuehrerstandBr146.useCab(cab, player, Hand.MAIN_HAND, 0, facing);
            var saved = new FuehrerstandBr442Entity(pos, state);
            saved.readNbt(cab.createNbt());
            test.assertTrue(stack.getCount() == 1 && saved.getAttachedSeats() == Br146Layout.DRIVER,
                    "Exactly one driver chair is consumed and persisted");
            var forward = Vec3d.of(facing.getVector());
            var center = Vec3d.ofBottomCenter(pos).add(forward.multiply(.75));
            var hit = Br146Layout.trace(pos, state, Vec3i.ZERO, saved.getAttachedSeats(),
                    center.add(forward.multiply(2)).add(0, .6, 0), center.add(0, .6, 0));
            test.assertTrue(hit != null && hit.seat() == Br146Layout.DRIVER, "Centered driver chair must be clickable");
            player.setStackInHand(Hand.MAIN_HAND, ItemStack.EMPTY);
            FuehrerstandBr146.useCab(cab, player, Hand.MAIN_HAND, hit.seat(), facing);
            var mount = player.getVehicle();
            test.assertTrue(mount != null && mount.getType() == AllEntityTypes.SEAT.get(), "Chair uses a native Create mount");
            cab.moveModel(Direction.NORTH, 1);
            mount.tick();
            var expected = center.add(forward.multiply(1 / 16.)).add(0, Br146Layout.RIDING_HEIGHT - mount.getMountedHeightOffset(), 0);
            test.assertTrue(mount.getPos().squaredDistanceTo(expected) < 1e-8, "Sitting position follows the centered, shifted chair");
            player.stopRiding();
            mount.tick();
            world.removeBlock(pos, false);
        }
        test.complete();
    }

    private static void aim(PlayerEntity player, Vec3d eye, Vec3d target) {
        player.setPosition(eye.x, eye.y - player.getStandingEyeHeight(), eye.z);
        player.lookAt(EntityAnchorArgumentType.EntityAnchor.EYES, target);
    }

    private static void assertRiderHeight(TestContext test, PlayerEntity player, double chairBaseY) {
        player.getVehicle().updatePassengerPosition(player);
        double expectedY = chairBaseY + 7 / 16. + player.getHeightOffset();
        test.assertTrue(Math.abs(player.getY() - expectedY) < 1e-6,
                "Rider should use the tuned chair height, including the player's riding offset");
    }

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void seatsArePartOfTheCab(TestContext test) {
        var world = test.getWorld();
        var player = test.createMockSurvivalPlayer();
        BlockPos pos = test.getAbsolutePos(new BlockPos(4, 2, 4));
        for (Direction front : Direction.Type.HORIZONTAL) {
            var state = ModBlocks.FUEHRERSTAND_BR_146.getDefaultState().with(FUEHRERSTAND.FACING, front);
            world.setBlockState(pos, state);
            var cab = (FuehrerstandBr146Entity) world.getBlockEntity(pos);
            BlockPos occupied = BlockPos.ofFloored(Br146Layout.seatCenter(pos, state, Vec3i.ZERO, Br146Layout.DRIVER));
            BlockPos free = BlockPos.ofFloored(Br146Layout.seatCenter(pos, state, Vec3i.ZERO, Br146Layout.SECOND));
            world.setBlockState(occupied, Blocks.GLASS.getDefaultState());
            for (int seat : new int[]{Br146Layout.DRIVER, Br146Layout.SECOND}) {
                var stack = new ItemStack(seat == Br146Layout.DRIVER ? ModBlocks.BR_146_DRIVER_SEAT : ModBlocks.BR_146_SECOND_SEAT, 2);
                player.setStackInHand(Hand.MAIN_HAND, stack);
                FuehrerstandBr146.useCab(cab, player, Hand.MAIN_HAND, 0, front);
                FuehrerstandBr146.useCab(cab, player, Hand.MAIN_HAND, 0, front);
                test.assertTrue(stack.getCount() == 1, "Only the first attachment should consume an item");
            }
            test.assertTrue(world.getBlockState(occupied).isOf(Blocks.GLASS) && world.isAir(free),
                    "Attaching must not reserve, replace or place any chair blocks");
            var saved = new FuehrerstandBr146Entity(pos, state);
            saved.readNbt(cab.createNbt());
            test.assertTrue(saved.getAttachedSeats() == 3, "Both seats should survive a save");
            Vec3d center = Br146Layout.seatCenter(pos, state, Vec3i.ZERO, Br146Layout.SECOND);
            Vec3d forward = Vec3d.of(front.getVector());
            Vec3d side = Vec3d.of(front.rotateYClockwise().getVector());
            Vec3d relative = center.subtract(Vec3d.ofBottomCenter(pos));
            test.assertTrue(relative.dotProduct(forward) == 21 / 16. && relative.dotProduct(side) == 10.25 / 16.,
                    "Chair should be on the operator side, centered on its footwell");
            var hit = Br146Layout.trace(pos, state, Vec3i.ZERO, saved.getAttachedSeats(),
                    center.add(0, .6, 0).add(forward.multiply(2)), center.add(0, .6, 0));
            test.assertTrue(hit != null && hit.seat() == Br146Layout.SECOND, "Visible chair must be clickable");
            player.setStackInHand(Hand.MAIN_HAND, ItemStack.EMPTY);
            FuehrerstandBr146.useCab(cab, player, Hand.MAIN_HAND, hit.seat(), front);
            test.assertTrue(player.getVehicle() != null && player.getVehicle().getType() == AllEntityTypes.SEAT.get(),
                    "Stationary chair must mount the player on create:seat without placing a SeatBlock");
            var mount = player.getVehicle();
            cab.moveModel(Direction.NORTH, 1);
            mount.tick();
            test.assertTrue(mount.getPos().squaredDistanceTo(center.add(forward.multiply(1 / 16.))
                            .add(0, Br146Layout.RIDING_HEIGHT - mount.getMountedHeightOffset(), 0)) < 1e-8,
                    "A seated rider should follow a one-pixel cab adjustment");
            assertRiderHeight(test, player, center.y);
            player.stopRiding();
            mount.tick();
            test.assertTrue(mount.isRemoved(), "An empty seat must not leave a mount entity");
            world.removeBlock(pos, false);
            world.removeBlock(occupied, false);
        }
        test.complete();
    }
}
