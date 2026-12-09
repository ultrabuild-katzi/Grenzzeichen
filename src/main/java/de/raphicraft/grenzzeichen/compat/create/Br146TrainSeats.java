package de.raphicraft.grenzzeichen.compat.create;

import com.simibubi.create.content.contraptions.Contraption;
import de.raphicraft.grenzzeichen.block.ModBlocks;
import de.raphicraft.grenzzeichen.block.settings.Br146Layout;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.structure.StructureTemplate.StructureBlockInfo;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

import java.util.HashMap;
import java.util.Map;

/** Create owns the seat list and passenger indices. These bindings supply the sub-block cushion positions. */
public final class Br146TrainSeats {
    public interface Holder { Br146TrainSeats grenzzeichen$cabSeats(); }
    public static Br146TrainSeats of(Contraption train) { return ((Holder) train).grenzzeichen$cabSeats(); }
    public record Seat(BlockPos cab, int kind) {
        public Vec3d center(StructureBlockInfo info) {
            return Br146Layout.seatCenter(cab, info.state(), Br146Layout.offset(info.nbt()), kind);
        }
    }

    private final Map<BlockPos, Seat> byKey = new HashMap<>();
    private final Map<Seat, BlockPos> keys = new HashMap<>();

    public Seat at(BlockPos key) { return byKey.get(key); }
    public BlockPos key(BlockPos cab, int kind) { return keys.get(new Seat(cab, kind)); }

    public void syncCab(Contraption train, StructureBlockInfo info) {
        if (info.nbt() == null) return;
        int mask = info.nbt().getInt(Br146Layout.SEATS);
        for (int kind = Br146Layout.DRIVER; kind <= Br146Layout.SECOND; kind <<= 1) {
            if ((mask & kind) == 0) continue;
            Seat seat = new Seat(info.pos(), kind);
            BlockPos old = keys.get(seat);
            BlockPos key = BlockPos.ofFloored(seat.center(info));
            // A real block at this coordinate must keep its own Create interaction. No blocks are inserted.
            while (train.getBlocks().containsKey(key) || (!key.equals(old) && train.getSeats().contains(key)))
                key = key.up();
            if (key.equals(old)) continue;
            if (old == null) {
                train.getSeats().add(key);
            } else {
                train.getSeats().set(train.getSeats().indexOf(old), key);
                byKey.remove(old);
            }
            bind(key, seat);
        }
    }

    public void syncAll(Contraption train) {
        train.getBlocks().values().stream().filter(info -> info.state().isOf(ModBlocks.FUEHRERSTAND_BR_146))
                .sorted(java.util.Comparator.comparing(StructureBlockInfo::pos)).forEach(info -> syncCab(train, info));
    }

    private void bind(BlockPos key, Seat seat) {
        byKey.put(key, seat);
        keys.put(seat, key);
    }

    public void write(NbtCompound tag) {
        if (byKey.isEmpty()) return;
        NbtList list = new NbtList();
        byKey.forEach((key, seat) -> {
            NbtCompound entry = new NbtCompound();
            entry.putLong("Key", key.asLong());
            entry.putLong("Cab", seat.cab().asLong());
            entry.putInt("Kind", seat.kind());
            list.add(entry);
        });
        tag.put("Br146SeatBindings", list);
    }

    public void read(Contraption train, NbtCompound tag) {
        byKey.clear();
        keys.clear();
        for (var element : tag.getList("Br146SeatBindings", NbtElement.COMPOUND_TYPE)) {
            NbtCompound entry = (NbtCompound) element;
            bind(BlockPos.fromLong(entry.getLong("Key")), new Seat(BlockPos.fromLong(entry.getLong("Cab")), entry.getInt("Kind")));
        }
        syncAll(train); // Also upgrade already-assembled cabs from before Create seat registration.
    }
}
