package de.raphicraft.grenzzeichen.compat.create;

import com.simibubi.create.content.contraptions.Contraption;
import com.simibubi.create.content.contraptions.behaviour.MovementContext;
import com.simibubi.create.content.trains.entity.Carriage;
import com.simibubi.create.content.trains.entity.CarriageContraptionEntity;
import com.simibubi.create.content.trains.entity.Train;
import de.raphicraft.grenzzeichen.Grenzzeichen;
import de.raphicraft.grenzzeichen.block.ModBlocks;
import de.raphicraft.grenzzeichen.block.entity.DoorPhase;
import de.raphicraft.grenzzeichen.block.entity.Traction;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.block.DoorBlock;
import net.minecraft.entity.Entity;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.structure.StructureTemplate.StructureBlockInfo;
import net.minecraft.util.Identifier;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * Door and motor state of a train for the BR 146 displays. The server works it out and tells the clients tracking
 * the carriage. Doors: Better Train Switches says whether they count as open, closing or closed; without that mod
 * the state of the door blocks is used. Motors: taken from how Create actually changes the train's speed, so
 * reversing counts as traction, a held station stop as idle and rolling out without input as idle.
 */
public final class Br146TrainState {
    public static final Identifier UPDATE = Grenzzeichen.MOD_ID("br146_train_state");
    private static final int DOOR_CHECK_TICKS = 5;
    private static final int RESEND_TICKS = 40;
    private static final double SPEED_EPSILON = 1e-6;
    private static final String BTS_ROUTE_ASSIST = "de.ultrabuildmc.bettertrainswitches.route.RouteAssist";
    private static final String BTS_DOOR_PHASE = "de.ultrabuildmc.bettertrainswitches.route.DoorPhase";
    private static final Map<Entity, DoorPhase> CLIENT_DOORS = new WeakHashMap<>();
    private static final Map<Entity, Traction> CLIENT_TRACTION = new WeakHashMap<>();
    private static MethodHandle doorRule;
    private static boolean lookedUp;

    private Br146TrainState() {}

    private static final class Sync {
        long nextDoorCheck;
        DoorPhase doors = DoorPhase.CLOSED;
        double lastSpeed = Double.NaN;
        long sentAt;
        DoorPhase sentDoors;
        Traction sentTraction;
    }

    /** Server side: called every tick for each cab on a carriage. */
    static void tick(MovementContext context, CarriageContraptionEntity entity) {
        if (!context.state.isOf(ModBlocks.FUEHRERSTAND_BR_146) || entity.getCarriage() == null)
            return;
        Train train = entity.getCarriage().train;
        long now = context.world.getTime();
        Sync sync = context.temporaryData instanceof Sync existing ? existing : new Sync();
        context.temporaryData = sync;

        Traction traction = Double.isNaN(sync.lastSpeed) ? Traction.IDLE : traction(train, sync.lastSpeed);
        sync.lastSpeed = train.speed;
        if (now >= sync.nextDoorCheck) {
            sync.nextDoorCheck = now + DOOR_CHECK_TICKS;
            sync.doors = doorPhase(train, now);
        }
        if (sync.doors == sync.sentDoors && traction == sync.sentTraction && now - sync.sentAt < RESEND_TICKS)
            return;
        sync.sentDoors = sync.doors;
        sync.sentTraction = traction;
        sync.sentAt = now;
        PacketByteBuf buffer = PacketByteBufs.create();
        buffer.writeVarInt(entity.getId());
        buffer.writeEnumConstant(sync.doors);
        buffer.writeEnumConstant(traction);
        PlayerLookup.tracking(entity).forEach(player ->
                ServerPlayNetworking.send(player, UPDATE, new PacketByteBuf(buffer.copy())));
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

    /** Client side: the last door state the server reported for this carriage; closed until it does. */
    public static DoorPhase clientDoors(Entity train) {
        return CLIENT_DOORS.getOrDefault(train, DoorPhase.CLOSED);
    }

    /** Client side: the last motor state the server reported for this carriage; idle until it does. */
    public static Traction clientTraction(Entity train) {
        return CLIENT_TRACTION.getOrDefault(train, Traction.IDLE);
    }

    public static void setClientState(Entity train, DoorPhase doors, Traction traction) {
        CLIENT_DOORS.put(train, doors);
        CLIENT_TRACTION.put(train, traction);
    }
}
