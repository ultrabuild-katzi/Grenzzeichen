package de.raphicraft.grenzzeichen;

import de.raphicraft.grenzzeichen.block.ModBlocks;
import de.raphicraft.grenzzeichen.block.entity.ModBlockEntities;
import de.raphicraft.grenzzeichen.commands.SpawnCommands;
import de.raphicraft.grenzzeichen.network.Br146OffsetNetworking;
import de.raphicraft.grenzzeichen.compat.CreateCompat;
import de.raphicraft.grenzzeichen.compat.CreateContentCompat;
import de.raphicraft.grenzzeichen.item.ModItemGroups;
import de.raphicraft.grenzzeichen.item.ModItems;
import de.raphicraft.grenzzeichen.network.PrecisePlacementNetworking;
import de.raphicraft.grenzzeichen.world.gen.ModWorldGeneration;
import net.fabricmc.api.ModInitializer;
import net.minecraft.util.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import software.bernie.geckolib.GeckoLib;

public class Grenzzeichen implements ModInitializer {

    public static final String MOD_ID = "grenzzeichen";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static Identifier MOD_ID(String name) {
        return Identifier.of(MOD_ID, name);
    }

    @Override
    public void onInitialize() {
        ModBlocks.registerModBlocks();
        Br146OffsetNetworking.registerServer();
        ModItems.registerModItems();
        if(CreateCompat.IS_CREATE_AVAILABLE)
            CreateContentCompat.register();
        ModItemGroups.registerItemGroups();
        SpawnCommands.register();
        PrecisePlacementNetworking.registerServer();
        ModBlockEntities.registerAllBlockEntities();

        ModWorldGeneration.generateModWorldGen();

        GeckoLib.initialize();
        LOGGER.info("Loading Grenzzeichen Mod");
    }
}