package de.raphicraft.grenzzeichen.block.settings;

import de.raphicraft.grenzzeichen.block.entity.FuehrerstandBr143Entity;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.util.math.BlockPos;

public class FuehrerstandBr143 extends FuehrerstandBr146 {
    public FuehrerstandBr143(Settings settings) { super(settings); }

    @Override public BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
        return new FuehrerstandBr143Entity(pos, state);
    }
}
