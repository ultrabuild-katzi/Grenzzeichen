package de.raphicraft.grenzzeichen.block.entity;

import net.minecraft.block.BlockState;
import net.minecraft.util.math.BlockPos;

/** BR 442 (Talent 2) cab; shares the BR 146 train state, gauges and model offsets. */
public class FuehrerstandBr442Entity extends FuehrerstandBr146Entity {
    public FuehrerstandBr442Entity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.FUEHRERSTAND_BR_442_ENTITY, pos, state);
    }
}
