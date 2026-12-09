package de.raphicraft.grenzzeichen.block.entity;

import de.raphicraft.grenzzeichen.Grenzzeichen;
import de.raphicraft.grenzzeichen.block.ModBlocks;
import de.raphicraft.grenzzeichen.block.settings.RotatableSignalBlock;
import net.minecraft.block.Block;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public class ModBlockEntities {

    // Statische Felddeklarationen


    public static BlockEntityType<OrbyEntity> ORBY_ENTITY;
    public static BlockEntityType<hauptsignalbrueckeEntity> HAUPTSIGNALBRUECKEENTITY;
    public static BlockEntityType<HauptsignalblockEntity> HAUPTSIGNALBLOCKENTITY;
    public static BlockEntityType<VorsignalEntity> VORSIGNALENTITY;
    public static BlockEntityType<FuehrerstandEntity> FUEHRERSTAND_ENTITY;
    public static BlockEntityType<FuehrerstandBr143Entity> FUEHRERSTAND_BR_143_ENTITY;
    public static BlockEntityType<FuehrerstandBr146Entity> FUEHRERSTAND_BR_146_ENTITY;
    public static BlockEntityType<FuehrerstandBr442Entity> FUEHRERSTAND_BR_442_ENTITY;
    public static BlockEntityType<RegionalCabEntity> REGIONAL_CAB_ENTITY;
    public static BlockEntityType<hauptsignalbrueckeEntity> FREEZERENTITY;
    public static BlockEntityType<RotatedSignalBlockEntity> ROTATED_SIGNAL;

    // Generische Methode zum Registrieren von Block-Entitäten
    public static <T extends BlockEntityType<?>> T register(String path, T blockEntityType) {
        return Registry.register(Registries.BLOCK_ENTITY_TYPE,
                new Identifier(Grenzzeichen.MOD_ID, path), blockEntityType);
    }

    // Initialisierung aller Block-Entitäten
    public static void registerAllBlockEntities() {
        ORBY_ENTITY = Registry.register(Registries.BLOCK_ENTITY_TYPE,
                new Identifier(Grenzzeichen.MOD_ID, "orby_entity"),
                FabricBlockEntityTypeBuilder.create(OrbyEntity::new, ModBlocks.ORBY).build());

        HAUPTSIGNALBRUECKEENTITY = Registry.register(Registries.BLOCK_ENTITY_TYPE,
                new Identifier(Grenzzeichen.MOD_ID, "hauptsignalbruecke_entity"),
                FabricBlockEntityTypeBuilder.create(hauptsignalbrueckeEntity::new, ModBlocks.HAUPTSIGNALBRUECKE).build());

        HAUPTSIGNALBLOCKENTITY = Registry.register(Registries.BLOCK_ENTITY_TYPE,
                new Identifier(Grenzzeichen.MOD_ID, "hauptsignalblockentity"),
                FabricBlockEntityTypeBuilder.create(HauptsignalblockEntity::new, ModBlocks.HAUPTSIGNALBLOCK).build());

        VORSIGNALENTITY = Registry.register(Registries.BLOCK_ENTITY_TYPE,
                new Identifier(Grenzzeichen.MOD_ID, "vorsignalentity"),
                FabricBlockEntityTypeBuilder.create(VorsignalEntity::new, ModBlocks.VORSIGNAL).build());

        FUEHRERSTAND_ENTITY = Registry.register(Registries.BLOCK_ENTITY_TYPE,
                new Identifier(Grenzzeichen.MOD_ID, "fuehrerstand_entity"),
                FabricBlockEntityTypeBuilder.create(FuehrerstandEntity::new, ModBlocks.FUEHRERSTAND).build());

        FUEHRERSTAND_BR_143_ENTITY = register("fuehrerstand_br_143_entity",
                FabricBlockEntityTypeBuilder.create(FuehrerstandBr143Entity::new, ModBlocks.FUEHRERSTAND_BR_143).build());

        FUEHRERSTAND_BR_146_ENTITY = Registry.register(Registries.BLOCK_ENTITY_TYPE,
                new Identifier(Grenzzeichen.MOD_ID, "fuehrerstand_br_146_entity"),
                FabricBlockEntityTypeBuilder.create(FuehrerstandBr146Entity::new, ModBlocks.FUEHRERSTAND_BR_146).build());

        FUEHRERSTAND_BR_442_ENTITY = Registry.register(Registries.BLOCK_ENTITY_TYPE,
                new Identifier(Grenzzeichen.MOD_ID, "fuehrerstand_br_442_entity"),
                FabricBlockEntityTypeBuilder.create(FuehrerstandBr442Entity::new, ModBlocks.FUEHRERSTAND_BR_442).build());
        REGIONAL_CAB_ENTITY = register("regional_cab_entity", FabricBlockEntityTypeBuilder.create(RegionalCabEntity::new,
                ModBlocks.SERIES_CABS.toArray(Block[]::new)).build());

        FREEZERENTITY = Registry.register(Registries.BLOCK_ENTITY_TYPE,
                new Identifier(Grenzzeichen.MOD_ID, "freezerentity"),
                FabricBlockEntityTypeBuilder.create(hauptsignalbrueckeEntity::new, ModBlocks.HAUPTSIGNALBRUECKE).build());

        Block[] rotatable = Registries.BLOCK.stream()
                .filter(b -> b instanceof RotatableSignalBlock)
                .toArray(Block[]::new);
        ROTATED_SIGNAL = Registry.register(Registries.BLOCK_ENTITY_TYPE,
                new Identifier(Grenzzeichen.MOD_ID, "rotated_signal"),
                FabricBlockEntityTypeBuilder.create(RotatedSignalBlockEntity::new, rotatable).build());
    }
}