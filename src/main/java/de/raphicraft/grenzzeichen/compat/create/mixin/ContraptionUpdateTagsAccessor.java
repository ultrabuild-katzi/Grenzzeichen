package de.raphicraft.grenzzeichen.compat.create.mixin;

import com.simibubi.create.content.contraptions.Contraption;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import java.util.Map;

@Mixin(value = Contraption.class, remap = false)
public interface ContraptionUpdateTagsAccessor {
    @Accessor("updateTags")
    Map<BlockPos, NbtCompound> grenzzeichen$getUpdateTags();
}
