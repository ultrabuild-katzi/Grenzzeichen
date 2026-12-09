package de.raphicraft.grenzzeichen.block.settings;

import de.raphicraft.grenzzeichen.Grenzzeichen;
import de.raphicraft.grenzzeichen.block.entity.RegionalCabEntity;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;

public final class RegionalCab extends FuehrerstandBr146 {
    public enum Series {
        BR_403("403", -12), BR_440("440", -12), BR_642("642", -13), BR_766("766", -12);

        public final String id;
        public final Identifier geometry, texture;
        public final double seatZ;

        Series(String number, int seatZ) {
            id = "fuehrerstand_br_" + number;
            geometry = Grenzzeichen.MOD_ID("geo/" + id + ".geo.json");
            texture = Grenzzeichen.MOD_ID("textures/block/" + id + ".png");
            this.seatZ = seatZ / 16.;
        }
    }

    public final Series series;
    public final Block driverSeat;

    public RegionalCab(Settings settings, Series series, Block driverSeat) {
        super(settings);
        this.series = series;
        this.driverSeat = driverSeat;
    }

    @Override public BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
        return new RegionalCabEntity(pos, state);
    }
}
