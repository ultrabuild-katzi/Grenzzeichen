package de.raphicraft.grenzzeichen.compat.create;

import com.simibubi.create.content.trains.entity.Train;
import de.raphicraft.grenzzeichen.block.entity.DoorPhase;
import de.raphicraft.grenzzeichen.block.entity.FuehrerstandBr143Entity;
import de.raphicraft.grenzzeichen.block.entity.FuehrerstandEntity;
import de.raphicraft.grenzzeichen.block.entity.Traction;
import net.minecraft.network.PacketByteBuf;

/** One server sample, shared by every cab on a carriage. Speed retains Create's direction sign. */
public record CabTrainReading(double signedSpeedKmh, DoorPhase doors, Traction traction, int fahrstufe) {
    public static CabTrainReading sample(Train train, DoorPhase doors, Traction traction, int fahrstufe) {
        return new CabTrainReading(train.speed * 72.0, doors, traction, fahrstufe); // blocks/tick -> km/h at 20 TPS
    }

    public void applyMotion(FuehrerstandEntity instruments, boolean inverted) {
        instruments.setTrainData(Math.abs(signedSpeedKmh), signedSpeedKmh != 0 && ((signedSpeedKmh < 0) ^ inverted));
        if (instruments instanceof FuehrerstandBr143Entity cab) cab.setFahrstufe(fahrstufe);
    }

    public void write(PacketByteBuf buf) {
        buf.writeDouble(signedSpeedKmh);
        buf.writeEnumConstant(doors);
        buf.writeEnumConstant(traction);
        buf.writeByte(fahrstufe);
    }

    public static CabTrainReading read(PacketByteBuf buf) {
        return new CabTrainReading(buf.readDouble(), buf.readEnumConstant(DoorPhase.class),
                buf.readEnumConstant(Traction.class), buf.readUnsignedByte());
    }
}
