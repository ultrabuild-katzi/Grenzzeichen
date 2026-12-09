package de.raphicraft.grenzzeichen.client;

import com.simibubi.create.content.trains.entity.CarriageContraptionEntity;
import de.raphicraft.grenzzeichen.compat.create.CabTrainReading;
import de.raphicraft.grenzzeichen.compat.create.Br146TrainState;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

public final class Br146TrainStateClientNetworking {
    private Br146TrainStateClientNetworking() {}

    public static void register() {
        ClientPlayNetworking.registerGlobalReceiver(Br146TrainState.UPDATE, (client, handler, buf, response) -> {
            int entityId = buf.readVarInt();
            CabTrainReading reading = CabTrainReading.read(buf);
            client.execute(() -> {
                if (client.world != null && client.world.getEntityById(entityId) instanceof CarriageContraptionEntity train)
                    Br146TrainState.setClientState(train, reading);
            });
        });
    }
}
