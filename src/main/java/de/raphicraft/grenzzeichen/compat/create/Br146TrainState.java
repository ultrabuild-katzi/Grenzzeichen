package de.raphicraft.grenzzeichen.compat.create;

import com.simibubi.create.content.contraptions.Contraption;
import com.simibubi.create.content.contraptions.behaviour.MovementContext;
import com.simibubi.create.content.trains.entity.Carriage;
import com.simibubi.create.content.trains.entity.CarriageContraptionEntity;
import com.simibubi.create.content.trains.entity.Train;
import de.raphicraft.grenzzeichen.Grenzzeichen;
import de.raphicraft.grenzzeichen.block.entity.DoorPhase;
import de.raphicraft.grenzzeichen.block.entity.Traction;
import net.fabricmc.fabric.api.networking.v1.EntityTrackingEvents;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.block.DoorBlock;
import net.minecraft.server.network.ServerPlayerEntity;
import org.jetbrains.annotations.Nullable;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.structure.StructureTemplate.StructureBlockInfo;
import net.minecraft.util.Identifier;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * Speed, door and motor state for all cab instruments. The server works it out and tells the clients tracking
 * the carriage. Doors: Better Train Switches says whether they count as open, closing or closed; without that mod
 * the state of the door blocks is used. Motors: taken from how Create actually changes the train's speed, so
 * reversing counts as traction, a held station stop as idle and rolling out without input as idle.
 */
public final class Br146TrainState {
    public static final Identifier UPDATE = Grenzzeichen.MOD_ID("cab_train_reading");
    private static final int DOOR_CHECK_TICKS = 5;
    private static final int RESEND_TICKS = 40;
    private static final double SPEED_EPSILON = 1e-6;
    private static final String BTS_ROUTE_ASSIST = "de.ultrabuildmc.bettertrainswitches.route.RouteAssist";
    private static final String BTS_DOOR_PHASE = "de.ultrabuildmc.bettertrainswitches.route.DoorPhase";
    private static final Map<CarriageContraptionEntity, Sync> SERVER = new WeakHashMap<>();
    private static final Map<Train, CabDriveState> DRIVE = new WeakHashMap<>();
    private static final Map<CarriageContraptionEntity, CabTrainReading> CLIENT = new WeakHashMap<>();
    private static MethodHandle doorRule;
    private static boolean lookedUp;

    private Br146TrainState() {}

    private static final class Sync {
        long nextDoorCheck;
        DoorPhase doors = DoorPhase.CLOSED;
        long sampledAt = Long.MIN_VALUE;
        long sentAt;
        CabTrainReading sent;
    }

    public static void registerServer() {
        EntityTrackingEvents.START_TRACKING.register((entity, player) -> {
            if (entity instanceof CarriageContraptionEntity carriage) {
                Sync sync = SERVER.get(carriage);
                // This event fires before the spawn packet. Send on the next actor tick instead.
                if (sync != null) sync.sent = null;
            }
        });
    }

    /** Server side: called every tick for each cab on a carriage. */
    static void tick(MovementContext context, CarriageContraptionEntity entity) {
        if (entity.getCarriage() == null)
            return;
        Train train = entity.getCarriage().train;
        long now = context.world.getTime();
        Sync sync = SERVER.computeIfAbsent(entity, ignored -> new Sync());
        if (sync.sampledAt == now) return;
        sync.sampledAt = now;

        CabDriveState drive = DRIVE.computeIfAbsent(train, ignored -> new CabDriveState());
        drive.tick(train, now);
        if (now >= sync.nextDoorCheck) {
            sync.nextDoorCheck = now + DOOR_CHECK_TICKS;
            sync.doors = doorPhase(train, now);
        }
        var reading = CabTrainReading.sample(train, sync.doors, drive.traction(), drive.fahrstufe());
        if (reading.equals(sync.sent) && now - sync.sentAt < RESEND_TICKS)
            return;
        sync.sent = reading;
        sync.sentAt = now;
        PlayerLookup.tracking(entity).forEach(player -> send(player, entity, reading));
    }

    private static void send(ServerPlayerEntity player, CarriageContraptionEntity entity, CabTrainReading reading) {
        PacketByteBuf buffer = PacketByteBufs.create();
        buffer.writeVarInt(entity.getId());
        reading.write(buffer);
        ServerPlayNetworking.send(player, UPDATE, buffer);
    }

    /**
     * Traction while the train gains speed (in either direction) or holds it against a target it is driving at,
     * braking while it is actively slowed (opposite input, a lower target, or navigation stopping it), and idle
     * when it stands or merely rolls out.
     */
    public static Traction traction(Train train, double previousSpeed) {
        if (train.derailed)
            return Traction.IDLE;
        double speed = train.speed;
        double target = train.targetSpeed;
        double gained = Math.abs(speed) - Math.abs(previousSpeed);
        if (gained > SPEED_EPSILON)
            return Traction.POWER;
        if (Math.abs(speed) <= SPEED_EPSILON)
            return Traction.IDLE;
        boolean sameWay = Math.signum(target) == Math.signum(speed);
        if (gained < -SPEED_EPSILON) {
            boolean countered = target != 0 && (!sameWay || Math.abs(target) < Math.abs(speed));
            return countered || train.navigation.destination != null ? Traction.BRAKE : Traction.IDLE;
        }
        return sameWay && Math.abs(target) >= Math.abs(speed) - SPEED_EPSILON ? Traction.POWER : Traction.IDLE;
    }

    public static DoorPhase doorPhase(Train train, long now) {
        MethodHandle rule = doorRule();
        if (rule != null) {
            try {
                Object phase = rule.invoke(train, now);
                return DoorPhase.valueOf(((Enum<?>) phase).name());
            } catch (Throwable e) {
                Grenzzeichen.LOGGER.warn("Better Train Switches could not tell the door state, using the door blocks", e);
                doorRule = null;
            }
        }
        for (Carriage carriage : train.carriages) {
            CarriageContraptionEntity entity = carriage.anyAvailableEntity();
            if (entity != null && entity.getContraption() != null && anyDoorOpen(entity.getContraption()))
                return DoorPhase.OPEN;
        }
        return DoorPhase.CLOSED;
    }

    public static boolean anyDoorOpen(Contraption contraption) {
        for (StructureBlockInfo info : contraption.getBlocks().values())
            if (info.state().getBlock() instanceof DoorBlock && info.state().get(DoorBlock.OPEN))
                return true;
        return false;
    }

    private static MethodHandle doorRule() {
        if (!lookedUp) {
            lookedUp = true;
            if (FabricLoader.getInstance().isModLoaded("bettertrainswitches")) {
                try {
                    doorRule = MethodHandles.publicLookup().findStatic(Class.forName(BTS_ROUTE_ASSIST),
                            "doorPhase", MethodType.methodType(Class.forName(BTS_DOOR_PHASE), Train.class, long.class));
                } catch (ReflectiveOperationException e) {
                    Grenzzeichen.LOGGER.warn("Better Train Switches has no door state to read, using the door blocks", e);
                }
            }
        }
        return doorRule;
    }

    @Nullable
    public static CabTrainReading clientReading(CarriageContraptionEntity carriage) {
        return CLIENT.get(carriage);
    }

    public static void setClientState(CarriageContraptionEntity carriage, CabTrainReading reading) {
        CLIENT.put(carriage, reading);
    }
}
