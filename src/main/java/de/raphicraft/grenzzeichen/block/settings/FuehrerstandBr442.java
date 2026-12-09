package de.raphicraft.grenzzeichen.block.settings;

import de.raphicraft.grenzzeichen.block.entity.FuehrerstandBr442Entity;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.util.math.BlockPos;

public class FuehrerstandBr442 extends FuehrerstandBr146 {
    public FuehrerstandBr442(Settings settings) { super(settings); }

    @Override public BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
        return new FuehrerstandBr442Entity(pos, state);
    }
}
