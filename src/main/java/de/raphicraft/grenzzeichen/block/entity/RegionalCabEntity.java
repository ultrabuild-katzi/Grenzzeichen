package de.raphicraft.grenzzeichen.block.entity;

import de.raphicraft.grenzzeichen.block.settings.RegionalCab;
import net.minecraft.block.BlockState;
import net.minecraft.util.math.BlockPos;

public final class RegionalCabEntity extends FuehrerstandBr146Entity {
    public RegionalCabEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.REGIONAL_CAB_ENTITY, pos, state);
    }

    public RegionalCab.Series series() {
        return ((RegionalCab)getCachedState().getBlock()).series;
    }
}
