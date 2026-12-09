package de.raphicraft.grenzzeichen.compat;


import com.simibubi.create.api.behaviour.interaction.MovingInteractionBehaviour;
import com.simibubi.create.api.behaviour.movement.MovementBehaviour;
import com.simibubi.create.content.contraptions.actors.trainControls.ControlsInteractionBehaviour;
import com.simibubi.create.content.contraptions.actors.seat.SeatInteractionBehaviour;
import de.raphicraft.grenzzeichen.block.ModBlocks;
import de.raphicraft.grenzzeichen.compat.create.FuehrerstandMovementBehaviour;
import de.raphicraft.grenzzeichen.compat.create.Br146TrainState;
import net.minecraft.block.Block;

public class CreateContentCompat {

    public static void register() {
        Br146TrainState.registerServer();
        registerCab(ModBlocks.FUEHRERSTAND);
        registerCab(ModBlocks.FUEHRERSTAND_BR_143);
        registerCab(ModBlocks.FUEHRERSTAND_BR_146);
        registerCab(ModBlocks.FUEHRERSTAND_BR_442);
        for (var cab : ModBlocks.SERIES_CABS) {
            registerCab(cab);
            MovingInteractionBehaviour.REGISTRY.register(cab.driverSeat, new SeatInteractionBehaviour());
        }
        MovingInteractionBehaviour.REGISTRY.register(ModBlocks.BR_146_DRIVER_SEAT, new SeatInteractionBehaviour());
        MovingInteractionBehaviour.REGISTRY.register(ModBlocks.BR_146_SECOND_SEAT, new SeatInteractionBehaviour());
        MovingInteractionBehaviour.REGISTRY.register(ModBlocks.BR_143_DRIVER_SEAT, new SeatInteractionBehaviour());
        MovingInteractionBehaviour.REGISTRY.register(ModBlocks.BR_143_SECOND_SEAT, new SeatInteractionBehaviour());
        MovingInteractionBehaviour.REGISTRY.register(ModBlocks.BR_442_DRIVER_SEAT, new SeatInteractionBehaviour());

    }

    /** All cab models use Create's normal driving inputs and the same server instrument readings. */
    private static void registerCab(Block block) {
        MovementBehaviour.REGISTRY.register(block, new FuehrerstandMovementBehaviour());
        MovingInteractionBehaviour.REGISTRY.register(block, new ControlsInteractionBehaviour());
    }
}
