package de.raphicraft.grenzzeichen.compat.create;

import com.simibubi.create.content.contraptions.actors.trainControls.ControlsMovementBehaviour;
import com.simibubi.create.content.contraptions.actors.trainControls.ControlsHandler;
import com.simibubi.create.content.contraptions.behaviour.MovementContext;
import com.simibubi.create.content.contraptions.render.ContraptionMatrices;
import com.simibubi.create.content.trains.entity.CarriageContraptionEntity;
import com.simibubi.create.foundation.virtualWorld.VirtualRenderWorld;
import de.raphicraft.grenzzeichen.block.entity.DoorPhase;
import de.raphicraft.grenzzeichen.block.entity.FuehrerstandBr146Entity;
import de.raphicraft.grenzzeichen.block.entity.Traction;
import de.raphicraft.grenzzeichen.block.settings.FUEHRERSTAND;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.structure.StructureTemplate.StructureBlockInfo;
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
        if (!(renderWorld.getBlockEntity(context.localPos) instanceof FuehrerstandBr146Entity cab))
            return;
        if (!(context.contraption.entity instanceof CarriageContraptionEntity train)) {
            cab.setControlAnimation(false, false);
            cab.setDoorPhase(DoorPhase.CLOSED);
            cab.setTraction(Traction.IDLE);
            return;
        }
        cab.setDoorPhase(Br146TrainState.clientDoors(train));
        cab.setTraction(Br146TrainState.clientTraction(train));

        StructureBlockInfo info = context.contraption.getBlocks().get(context.localPos);
        if (info == null || !info.state().contains(FUEHRERSTAND.FACING)) {
            cab.setControlAnimation(false, false);
            return;
        }
        Direction orientation = train.getInitialOrientation().rotateYCounterclockwise();
        boolean inverted = !info.state().get(FUEHRERSTAND.FACING).equals(orientation);
        boolean backwards = train.movingBackwards ^ inverted;
        cab.setTrainData(train.getPos().distanceTo(train.getPrevPositionVec()) * 72, backwards);
        if (ControlsHandler.getContraption() != train || !context.localPos.equals(ControlsHandler.getControlsPos())) {
            cab.setControlAnimation(false, false);
            return;
        }
        boolean forwardInput = ControlsHandler.currentlyPressed.contains(0);
        boolean reverseInput = ControlsHandler.currentlyPressed.contains(1);
        cab.setControlAnimation(forwardInput && !reverseInput, reverseInput && !forwardInput);
    }
}
