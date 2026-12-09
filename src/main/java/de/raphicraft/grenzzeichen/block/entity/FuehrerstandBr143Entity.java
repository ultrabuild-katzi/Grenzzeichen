package de.raphicraft.grenzzeichen.block.entity;

import net.minecraft.block.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;

public class FuehrerstandBr143Entity extends FuehrerstandBr146Entity {
    public static final int MAX_FAHRSTUFE = 30;
    private int fahrstufe;

    public FuehrerstandBr143Entity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.FUEHRERSTAND_BR_143_ENTITY, pos, state);
    }

    /** Mechanical positions: Aus, Ein (moving below the first notch), then 10 to 120 km/h. */
    public int selectorPosition() {
        if (!hasTrainData() || getSpeedKmh() == 0) return 0;
        return 1 + (int)Math.round(Math.min(getSpeedKmh(), 120) / 10);
    }

    public int getFahrstufe() { return fahrstufe; }

    public void setFahrstufe(int stage) {
        fahrstufe = MathHelper.clamp(stage, 0, MAX_FAHRSTUFE);
    }

    @Override
    public void clearTrainData() {
        super.clearTrainData();
        fahrstufe = 0;
    }
}
