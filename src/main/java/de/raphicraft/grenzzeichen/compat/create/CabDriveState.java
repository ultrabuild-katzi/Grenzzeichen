package de.raphicraft.grenzzeichen.compat.create;

import com.simibubi.create.content.trains.entity.Train;
import de.raphicraft.grenzzeichen.block.entity.FuehrerstandBr143Entity;
import de.raphicraft.grenzzeichen.block.entity.Traction;
import net.minecraft.util.math.MathHelper;

/** Once per server tick and train, irrespective of how many cabs or carriages observe it. */
public final class CabDriveState {
    private static final int TICKS_PER_STEP = 5; // Instrument emulation, not a Create physics parameter.
    private long sampledAt = Long.MIN_VALUE;
    private long nextStep;
    private double lastSpeed;
    private int fahrstufe;
    private Traction traction = Traction.IDLE;

    public void tick(Train train, long now) {
        if (sampledAt == now) return;
        if (sampledAt + 1 != now) {
            // First observation, or the train has been unloaded. Don't replay unobserved acceleration.
            lastSpeed = train.speed;
            fahrstufe = 0;
            nextStep = now;
        }
        sampledAt = now;
        traction = Br146TrainState.traction(train, lastSpeed);
        double gain = Math.abs(train.speed) - Math.abs(lastSpeed);
        lastSpeed = train.speed;
        if (train.derailed || Math.abs(train.speed) < 1e-6) {
            fahrstufe = 0;
            nextStep = now;
            return;
        }
        if (now < nextStep) return;
        int target = 0;
        if (traction == Traction.POWER) {
            // Approximate motor voltage: running speed plus additional demand while accelerating.
            // Create has no transformer taps or motor current, and coasting needs no powered tap.
            double running = MathHelper.clamp(Math.abs(train.speed) / train.maxSpeed(), 0, 1);
            double load = MathHelper.clamp(gain / train.acceleration(), 0, 1);
            target = (int)Math.ceil(FuehrerstandBr143Entity.MAX_FAHRSTUFE
                    * (running + (1 - running) * (.06 + .24 * load)));
        }
        if (target != fahrstufe) {
            fahrstufe += Integer.signum(target - fahrstufe);
            nextStep = now + TICKS_PER_STEP;
        }
    }

    public int fahrstufe() { return fahrstufe; }
    public Traction traction() { return traction; }
}
