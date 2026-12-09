package de.raphicraft.grenzzeichen.client;

import com.simibubi.create.content.contraptions.AbstractContraptionEntity;
import de.raphicraft.grenzzeichen.block.ModBlocks;
import de.raphicraft.grenzzeichen.block.settings.Br146Layout;
import de.raphicraft.grenzzeichen.compat.create.Br146TrainSeats;
import de.raphicraft.grenzzeichen.network.Br146OffsetNetworking;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.structure.StructureTemplate.StructureBlockInfo;
import net.minecraft.util.math.BlockPos;

public final class Br146OffsetClientNetworking {
    private Br146OffsetClientNetworking() {}

    public static void register() {
        ClientPlayNetworking.registerGlobalReceiver(Br146OffsetNetworking.UPDATE, (client, handler, buf, response) -> {
            int entityId = buf.readVarInt();
            BlockPos pos = buf.readBlockPos();
            int x = buf.readInt(), y = buf.readInt(), z = buf.readInt(), seats = buf.readUnsignedByte();
            client.execute(() -> {
                if (client.world == null || !(client.world.getEntityById(entityId) instanceof AbstractContraptionEntity train)
                        || train.getContraption() == null) return;
                var contraption = train.getContraption();
                StructureBlockInfo info = contraption.getBlocks().get(pos);
                if (info == null || !info.state().isOf(ModBlocks.FUEHRERSTAND_BR_146)) return;
                NbtCompound nbt = info.nbt() == null ? new NbtCompound() : info.nbt().copy();
                nbt.putInt("ModelOffsetX", x);
                nbt.putInt("ModelOffsetY", y);
                nbt.putInt("ModelOffsetZ", z);
                nbt.putInt(Br146Layout.SEATS, seats);
                var updated = new StructureBlockInfo(pos, info.state(), nbt);
                contraption.getBlocks().put(pos, updated);
                Br146TrainSeats.of(contraption).syncCab(contraption, updated);
                contraption.resetClientContraption();
            });
        });
    }
}
