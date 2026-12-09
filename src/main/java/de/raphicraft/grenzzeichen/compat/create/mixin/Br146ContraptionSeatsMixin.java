package de.raphicraft.grenzzeichen.compat.create.mixin;

import com.simibubi.create.content.contraptions.AbstractContraptionEntity;
import com.simibubi.create.content.contraptions.Contraption;
import com.simibubi.create.content.contraptions.StructureTransform;
import de.raphicraft.grenzzeichen.block.entity.FuehrerstandBr146Entity;
import de.raphicraft.grenzzeichen.block.settings.Br146Layout;
import de.raphicraft.grenzzeichen.compat.create.Br146TrainSeats;
import de.raphicraft.grenzzeichen.compat.create.Br146WorldSeats;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.*;

import java.util.List;
import java.util.Map;

@Mixin(value = Contraption.class, remap = false)
public abstract class Br146ContraptionSeatsMixin implements Br146TrainSeats.Holder {
    @Shadow public BlockPos anchor;
    @Shadow private Map<BlockPos, Entity> initialPassengers;
    @Unique private final Br146TrainSeats grenzzeichen$seats = new Br146TrainSeats();

    @Override public Br146TrainSeats grenzzeichen$cabSeats() { return grenzzeichen$seats; }

    @Inject(method = "onEntityCreated", at = @At("HEAD"))
    private void registerCabSeats(AbstractContraptionEntity entity, CallbackInfo ci) {
        grenzzeichen$seats.syncAll((Contraption)(Object)this);
    }

    @Inject(method = "removeBlocksFromWorld", at = @At("HEAD"))
    private void collectSeatedPlayers(World world, BlockPos offset, CallbackInfo ci) {
        if (world.isClient) return;
        var train = (Contraption)(Object)this;
        grenzzeichen$seats.syncAll(train);
        for (BlockPos key : train.getSeats()) {
            var seat = grenzzeichen$seats.at(key);
            if (seat == null) continue;
            BlockPos pos = seat.cab().add(anchor).add(offset);
            if (world.getBlockEntity(pos) instanceof FuehrerstandBr146Entity cab) {
                var mount = Br146WorldSeats.occupied(world, pos, seat.kind(), Br146WorldSeats.center(cab, seat.kind()));
                if (mount != null) initialPassengers.put(key, mount.getFirstPassenger());
            }
        }
    }

    @Inject(method = "addPassengersToWorld", at = @At("HEAD"))
    private void restoreCabSeats(World world, StructureTransform transform, List<Entity> passengers, CallbackInfo ci) {
        if (world.isClient) return;
        var train = (Contraption)(Object)this;
        for (Entity rider : passengers) {
            if (!(rider instanceof PlayerEntity player)) continue;
            var seat = grenzzeichen$seats.at(train.getSeatOf(player.getUuid()));
            if (seat != null && world.getBlockEntity(transform.apply(seat.cab())) instanceof FuehrerstandBr146Entity cab
                    && (cab.getAttachedSeats() & seat.kind()) != 0) {
                player.stopRiding();
                Br146WorldSeats.sit(player, cab, seat.kind());
            }
        }
    }

    @Inject(method = "writeNBT", at = @At("RETURN"))
    private void saveCabSeats(boolean spawn, CallbackInfoReturnable<NbtCompound> cir) {
        grenzzeichen$seats.write(cir.getReturnValue());
    }

    @Inject(method = "readNBT", at = @At("RETURN"))
    private void loadCabSeats(World world, NbtCompound nbt, boolean spawn, CallbackInfo ci) {
        grenzzeichen$seats.read((Contraption)(Object)this, nbt);
    }
}
