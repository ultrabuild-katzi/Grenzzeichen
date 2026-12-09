package de.raphicraft.grenzzeichen.compat;


import com.simibubi.create.AllInteractionBehaviours;
import com.simibubi.create.AllMovementBehaviours;
import com.simibubi.create.api.behaviour.interaction.MovingInteractionBehaviour;
import com.simibubi.create.api.behaviour.movement.MovementBehaviour;
import com.simibubi.create.content.contraptions.actors.trainControls.ControlsInteractionBehaviour;
import com.simibubi.create.content.contraptions.actors.seat.SeatInteractionBehaviour;
import de.raphicraft.grenzzeichen.block.ModBlocks;
import de.raphicraft.grenzzeichen.compat.create.FuehrerstandMovementBehaviour;

public class CreateContentCompat {

//    public static final CreateRegistrate REGISTRATE = CreateRegistrate.create(Grenzzeichen.MOD_ID);

    public static void register() {
        MovementBehaviour.REGISTRY.register(ModBlocks.FUEHRERSTAND, new FuehrerstandMovementBehaviour());
        MovingInteractionBehaviour.REGISTRY.register(ModBlocks.FUEHRERSTAND, new ControlsInteractionBehaviour());
        MovementBehaviour.REGISTRY.register(ModBlocks.FUEHRERSTAND_BR_146, new FuehrerstandMovementBehaviour());
        MovingInteractionBehaviour.REGISTRY.register(ModBlocks.FUEHRERSTAND_BR_146, new ControlsInteractionBehaviour());
        MovementBehaviour.REGISTRY.register(ModBlocks.FUEHRERSTAND_BR_442, new FuehrerstandMovementBehaviour());
        MovingInteractionBehaviour.REGISTRY.register(ModBlocks.FUEHRERSTAND_BR_442, new ControlsInteractionBehaviour());
        MovingInteractionBehaviour.REGISTRY.register(ModBlocks.BR_146_DRIVER_SEAT, new SeatInteractionBehaviour());
        MovingInteractionBehaviour.REGISTRY.register(ModBlocks.BR_146_SECOND_SEAT, new SeatInteractionBehaviour());
        MovingInteractionBehaviour.REGISTRY.register(ModBlocks.BR_442_DRIVER_SEAT, new SeatInteractionBehaviour());

//        REGISTRATE.register();
    }

}
