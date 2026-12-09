package de.raphicraft.grenzzeichen.gametest;

import com.simibubi.create.content.trains.entity.Train;
import de.raphicraft.grenzzeichen.block.ModBlocks;
import de.raphicraft.grenzzeichen.block.entity.FuehrerstandBr146Entity;
import de.raphicraft.grenzzeichen.block.entity.FuehrerstandBr442Entity;
import de.raphicraft.grenzzeichen.block.entity.Traction;
import de.raphicraft.grenzzeichen.block.settings.Br146Layout;
import de.raphicraft.grenzzeichen.compat.create.Br146TrainState;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.math.BlockPos;

import java.util.ArrayList;
import java.util.UUID;

public class Br146TrainStateTest implements FabricGameTest {
    private static final double TOP = 1.2;

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void motorGaugesRampTogether(TestContext test) {
        var cab = new FuehrerstandBr146Entity(BlockPos.ORIGIN, ModBlocks.FUEHRERSTAND_BR_146.getDefaultState());
        cab.setTraction(Traction.POWER);
        expectGauges(test, cab, 0, 0, 0);
        expectGauges(test, cab, 125, 112.5, .25);
        expectGauges(test, cab, 250, 225, .5);
        expectGauges(test, cab, 500, 450, 1);
        expectGauges(test, cab, 750, 450, 1);
        cab.setTraction(Traction.IDLE);
        expectGauges(test, cab, 1000, 225, .5);
        expectGauges(test, cab, 1250, 0, 0);

        cab.setTraction(Traction.BRAKE);
        expectGauges(test, cab, 1350, 90, -.45);
        expectGauges(test, cab, 1450, 180, -.9);
        expectGauges(test, cab, 1472, 199.8, -.999);
        expectGauges(test, cab, 1473, 200, -1);
        expectGauges(test, cab, 1750, 200, -1);
        cab.setTraction(Traction.IDLE);
        expectGauges(test, cab, 1850, 110, -.55);
        expectGauges(test, cab, 2000, 0, 0);

        cab.setTraction(Traction.POWER);
        expectGauges(test, cab, 2500, 450, 1);
        cab.setTraction(Traction.BRAKE);
        expectGauges(test, cab, 2750, 225, .5);
        expectGauges(test, cab, 3000, 0, 0);
        expectGauges(test, cab, 3250, 200, -1);
        cab.setTraction(Traction.POWER);
        expectGauges(test, cab, 3350, 110, -.55);
        expectGauges(test, cab, 4000, 450, 1);

        var frequent = new FuehrerstandBr146Entity(BlockPos.ORIGIN, ModBlocks.FUEHRERSTAND_BR_146.getDefaultState());
        frequent.setTraction(Traction.POWER);
        frequent.updateMotorGauges(0);
        for (long time = 10; time <= 250; time += 10)
            frequent.updateMotorGauges(time);
        expectGauges(test, frequent, 250, 225, .5);
        test.complete();
    }

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void br442CabHasOneDriverSeat(TestContext test) {
        BlockPos pos = new BlockPos(1, 2, 1);
        var state = ModBlocks.FUEHRERSTAND_BR_442.getDefaultState();
        test.setBlockState(pos, state);
        test.assertTrue(test.getBlockEntity(pos) instanceof FuehrerstandBr442Entity,
                "Placing the BR 442 cab creates its own block entity");
        test.assertTrue(Br146Layout.isCab(state), "BR 442 is driven like the BR 146");
        test.assertTrue(Br146Layout.seatBlock(state, Br146Layout.DRIVER) == ModBlocks.BR_442_DRIVER_SEAT
                        && Br146Layout.seatBlock(state, Br146Layout.SECOND) == null,
                "BR 442 takes its own driver chair only");
        test.complete();
    }

    private static void expectGauges(TestContext test, FuehrerstandBr146Entity cab, long time,
                                     double amps, double forceProgress) {
        cab.updateMotorGauges(time);
        test.assertTrue(Math.abs(cab.getAmpere() - amps) < 1e-6,
                "Ammeter at " + time + " ms: expected " + amps + ", got " + cab.getAmpere());
        test.assertTrue(Math.abs(cab.getForceGaugeProgress() - forceProgress) < 1e-6,
                "kN ring at " + time + " ms: expected " + forceProgress + ", got " + cab.getForceGaugeProgress());
    }

    /** Speeds change the way Create's manual control changes them; the gauges must follow motion, not keys. */
    @GameTest(templateName = EMPTY_STRUCTURE)
    public void tractionFollowsTheTrainNotTheKeys(TestContext test) {
        Train train = new Train(UUID.randomUUID(), null, null, new ArrayList<>(), new ArrayList<>(), false);

        expect(test, train, 0, TOP, 1, Traction.POWER, "Throttle from standstill is traction");
        expect(test, train, 0, -TOP / 4, 1, Traction.POWER, "Accelerating in reverse is traction, not braking");
        expect(test, train, -TOP / 4, -TOP / 4, 1, Traction.POWER, "Holding reverse speed under throttle is traction");
        expect(test, train, -0.2, TOP, 2, Traction.BRAKE, "Forward input while rolling backwards brakes");
        expect(test, train, 0.5, -TOP / 4, 2, Traction.BRAKE, "Reverse input while rolling forwards brakes");
        expect(test, train, 0, 0, 1, Traction.IDLE, "A train held at a stop draws no current");

        train.speed = 0.5;
        train.targetSpeed = 0;
        double before = train.speed;
        train.speed -= train.acceleration();
        test.assertTrue(Br146TrainState.traction(train, before) == Traction.IDLE,
                "Rolling out without input is neither traction nor braking");
        test.complete();
    }

    private static void expect(TestContext test, Train train, double speed, double target, float accelerationMod,
                               Traction expected, String message) {
        train.speed = speed;
        train.targetSpeed = target;
        train.approachTargetSpeed(accelerationMod);
        Traction actual = Br146TrainState.traction(train, speed);
        test.assertTrue(actual == expected, message + " (got " + actual + ")");
    }
}
