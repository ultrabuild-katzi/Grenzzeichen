package de.raphicraft.grenzzeichen.compat.create;

import com.simibubi.create.content.contraptions.actors.trainControls.ControlsMovementBehaviour;
import com.simibubi.create.content.contraptions.actors.trainControls.ControlsHandler;
import com.simibubi.create.content.contraptions.behaviour.MovementContext;
import com.simibubi.create.content.contraptions.render.ContraptionMatrices;
import com.simibubi.create.content.trains.entity.CarriageContraptionEntity;
import com.simibubi.create.foundation.virtualWorld.VirtualRenderWorld;
import de.raphicraft.grenzzeichen.block.entity.DoorPhase;
import de.raphicraft.grenzzeichen.block.entity.FuehrerstandBr146Entity;
import de.raphicraft.grenzzeichen.block.entity.FuehrerstandEntity;
import de.raphicraft.grenzzeichen.block.entity.Traction;
import de.raphicraft.grenzzeichen.block.settings.FUEHRERSTAND;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.util.math.Direction;

public class FuehrerstandMovementBehaviour extends ControlsMovementBehaviour {

    @Override
    public void tick(MovementContext context) {
        super.tick(context);
        if (!context.world.isClient && context.contraption.entity instanceof CarriageContraptionEntity train)
            Br146TrainState.tick(context, train);
    }

    @Override
    public void renderInContraption(MovementContext context, VirtualRenderWorld renderWorld, ContraptionMatrices matrices, VertexConsumerProvider buffer) {
        if (!(renderWorld.getBlockEntity(context.localPos) instanceof FuehrerstandEntity instruments))
            return;
        var train = context.contraption.entity instanceof CarriageContraptionEntity c ? c : null;
        var reading = train == null ? null : Br146TrainState.clientReading(train);
        if (reading == null) {
            instruments.clearTrainData();
        } else {
            Direction orientation = train.getInitialOrientation().rotateYCounterclockwise();
            boolean inverted = context.state.get(FUEHRERSTAND.FACING) != orientation;
            reading.applyMotion(instruments, inverted);
        }
        if (!(instruments instanceof FuehrerstandBr146Entity cab)) return;
        cab.setDoorPhase(reading == null ? DoorPhase.CLOSED : reading.doors());
        cab.setTraction(reading == null ? Traction.IDLE : reading.traction());
        if (train == null || ControlsHandler.getContraption() != train || !context.localPos.equals(ControlsHandler.getControlsPos())) {
            cab.setControlAnimation(false, false);
            return;
        }
        boolean forwardInput = ControlsHandler.currentlyPressed.contains(0);
        boolean reverseInput = ControlsHandler.currentlyPressed.contains(1);
        cab.setControlAnimation(forwardInput && !reverseInput, reverseInput && !forwardInput);
    }
}
