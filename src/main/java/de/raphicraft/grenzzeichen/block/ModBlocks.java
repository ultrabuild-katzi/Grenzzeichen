package de.raphicraft.grenzzeichen.block;

import de.raphicraft.grenzzeichen.Grenzzeichen;
import de.raphicraft.grenzzeichen.block.custom.Orby;
import de.raphicraft.grenzzeichen.block.custom.hauptsignalblock;
import de.raphicraft.grenzzeichen.block.custom.hauptsignalbruecke;
import de.raphicraft.grenzzeichen.block.custom.vorsignal;
import de.raphicraft.grenzzeichen.block.settings.*;
import de.raphicraft.grenzzeichen.item.custom.FuehrerstandBlockItem;
import net.fabricmc.fabric.api.object.builder.v1.block.FabricBlockSettings;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.RedstoneLampBlock;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.DyeColor;
import net.minecraft.util.Identifier;

import static net.minecraft.block.Blocks.REDSTONE_LAMP;
import static net.minecraft.block.Blocks.createLightLevelFromLitBlockState;

public class ModBlocks {
    public static final Block GRENZZEICHEN = registerWithItem("grenzzeichen", new GrenzzeichenBlock(
            AbstractBlock.Settings.create().strength(1.5F, 6.0F)
                    .requiresTool()));

public static final Block WEICHENSIGNAL = registerWithItem("weichensignal", new WeichensignalBlock(
            AbstractBlock.Settings.create().strength(1.5F, 6.0F)
                    .requiresTool().nonOpaque()));

    public static final Block V100DB = registerWithItem("v100db", new V100db(
            AbstractBlock.Settings.create().strength(1.5F, 6.0F)
                    .requiresTool().nonOpaque()));

    public static final Block V100DBROT = registerWithItem("v100dbrot", new V100dbRot(
            AbstractBlock.Settings.create().strength(1.5F, 6.0F)
                    .requiresTool().nonOpaque()));

    public static final Block V200DB = registerWithItem("v200db", new V200db(
            AbstractBlock.Settings.create().strength(1.5F, 6.0F)
                    .requiresTool().nonOpaque()));

    public static final Block UICYWAGENGRUEN = registerWithItem("uicywagengruen", new UICYWagengruen(
            AbstractBlock.Settings.create().strength(1.5F, 6.0F)
                    .requiresTool().nonOpaque()));

    public static final Block UICYWAGENGRUEN2 = registerWithItem("uicywagengruen2", new UICYWagengruen2(
            AbstractBlock.Settings.create().strength(1.5F, 6.0F)
                    .requiresTool().nonOpaque()));

    public static final Block UICYWAGENROT = registerWithItem("uicywagenrot", new UICYWagenrot(
            AbstractBlock.Settings.create().strength(1.5F, 6.0F)
                    .requiresTool().nonOpaque()));

    public static final Block UICYWAGENADVANCEMENTS = registerWithItem("uicywagenadvancements", new uicywagenadvancements(
            AbstractBlock.Settings.create().strength(1.5F, 6.0F)
                    .requiresTool().nonOpaque()));

    public static final Block DBEAOS = registerWithItem("dbeaos", new DBEAOS(
            AbstractBlock.Settings.create().strength(1.5F, 6.0F)
                    .requiresTool().nonOpaque()));

    public static final Block DBBRE94 = registerWithItem("dbbre94", new DBBRE94(
            AbstractBlock.Settings.create().strength(1.5F, 6.0F)
                    .requiresTool().nonOpaque()));

    public static final Block TRAINSEAT = registerWithItem("trainseat1", new trainseat(
            AbstractBlock.Settings.create().strength(1.5F, 6.0F)
                    .requiresTool().nonOpaque()));

    public static final Block RAILSLOP121 = registerWithItem("railslop121", new railslop121(
            AbstractBlock.Settings.create().strength(1.5F, 6.0F)
                    .requiresTool().nonOpaque()));

    public static final Block RAILSLOP122 = registerWithItem("railslop122", new railslop122(
            AbstractBlock.Settings.create().strength(1.5F, 6.0F)
                    .requiresTool().nonOpaque()));

    public static final Block RAILSLOP123 = registerWithItem("railslop123", new railslop123(
            AbstractBlock.Settings.create().strength(1.5F, 6.0F)
                    .requiresTool().nonOpaque()));

    public static final Block RAILSLOP124 = registerWithItem("railslop124", new railslop124(
            AbstractBlock.Settings.create().strength(1.5F, 6.0F)
                    .requiresTool().nonOpaque()));

    public static final Block DB_SIGN = registerWithItem("db_sign", new db_sign(
            AbstractBlock.Settings.create().strength(1.5F, 6.0F)
                    .requiresTool()));

    public static final Block OBERLEITUNGSENDESCHILD = registerWithItem("oberleitungsendeschild", new OberleitungsEndeSchild(
            AbstractBlock.Settings.create().strength(1.5F, 6.0F)
                    .requiresTool().nonOpaque()));

    public static final Block STROMWECHSELSTART = registerWithItem("stromwechselstart", new StromwechselStart(
            AbstractBlock.Settings.create().strength(1.5F, 6.0F)
                    .requiresTool().nonOpaque()));

    public static final Block STROMWECHSELENDE = registerWithItem("stromwechselende", new StromWechselEnde(
            AbstractBlock.Settings.create().strength(1.5F, 6.0F)
                    .requiresTool().nonOpaque()));

    public static final Block PFEIFTAFEL = registerWithItem("pfeiftafel", new PFEIFTAFEL(
            AbstractBlock.Settings.create().strength(1.5F, 6.0F)
                    .requiresTool().nonOpaque()));


    public static final Block DOPPELTEPFEIFTAFEL = registerWithItem("doppeltepfeiftafel", new DOPPELTEPFEIFTAFEL(
            AbstractBlock.Settings.create().strength(1.5F, 6.0F)
                    .requiresTool().nonOpaque()));

    public static final Block FUEHRERSTAND = registerWithCabItem("fuehrerstand", new FUEHRERSTAND(
            AbstractBlock.Settings.create().strength(1.5F, 6.0F)
                    .requiresTool().nonOpaque()), "geo/fuehrerstand.geo.json", "textures/block/fuehrerstand.png");

    public static final Block FUEHRERSTAND_BR_143 = registerWithCabItem("fuehrerstand_br_143", new FuehrerstandBr143(
            AbstractBlock.Settings.create().strength(1.5F, 6.0F).requiresTool().nonOpaque()),
            "geo/fuehrerstand_br_143.geo.json", "textures/block/fuehrerstand_br_143.png");

    public static final Block FUEHRERSTAND_BR_146 = registerWithCabItem("fuehrerstand_br_146", new FuehrerstandBr146(
            AbstractBlock.Settings.create().strength(1.5F, 6.0F)
                    .requiresTool().nonOpaque()),
            "geo/fuehrerstand_br_146_2.geo.json", "textures/block/fuehrerstand_br_146_2.png");

    public static final Block FUEHRERSTAND_BR_442 = registerWithCabItem("fuehrerstand_br_442", new FuehrerstandBr442(
            AbstractBlock.Settings.create().strength(1.5F, 6.0F)
                    .requiresTool().nonOpaque()),
            "geo/fuehrerstand_br_442.geo.json", "textures/block/fuehrerstand_br_442.png");

    public static final Block BR_146_DRIVER_SEAT = registerWithItem("br_146_driver_seat", new Br146Seat(
            AbstractBlock.Settings.create().strength(1.5F, 6.0F).requiresTool().nonOpaque()));
    public static final Block BR_146_SECOND_SEAT = registerWithItem("br_146_second_seat", new Br146Seat(
            AbstractBlock.Settings.create().strength(1.5F, 6.0F).requiresTool().nonOpaque()));
    public static final Block BR_143_DRIVER_SEAT = registerWithItem("br_143_driver_seat", new Br146Seat(
            AbstractBlock.Settings.create().strength(1.5F, 6.0F).requiresTool().nonOpaque()));
    public static final Block BR_143_SECOND_SEAT = registerWithItem("br_143_second_seat", new Br146Seat(
            AbstractBlock.Settings.create().strength(1.5F, 6.0F).requiresTool().nonOpaque(), DyeColor.LIGHT_GRAY));
    public static final Block BR_442_DRIVER_SEAT = registerWithItem("br_442_driver_seat", new Br146Seat(
            AbstractBlock.Settings.create().strength(1.5F, 6.0F).requiresTool().nonOpaque(), DyeColor.LIGHT_GRAY));

    public static final Block BR_403_DRIVER_SEAT = registerWithItem("br_403_driver_seat", new Br146Seat(cabSettings()));
    public static final Block BR_440_DRIVER_SEAT = registerWithItem("br_440_driver_seat", new Br146Seat(cabSettings(), DyeColor.BLACK));
    public static final Block BR_642_DRIVER_SEAT = registerWithItem("br_642_driver_seat", new Br146Seat(cabSettings()));
    public static final Block BR_766_DRIVER_SEAT = registerWithItem("br_766_driver_seat", new Br146Seat(cabSettings()));
    public static final RegionalCab FUEHRERSTAND_BR_403 = regionalCab(RegionalCab.Series.BR_403, BR_403_DRIVER_SEAT);
    public static final RegionalCab FUEHRERSTAND_BR_440 = regionalCab(RegionalCab.Series.BR_440, BR_440_DRIVER_SEAT);
    public static final RegionalCab FUEHRERSTAND_BR_642 = regionalCab(RegionalCab.Series.BR_642, BR_642_DRIVER_SEAT);
    public static final RegionalCab FUEHRERSTAND_BR_766 = regionalCab(RegionalCab.Series.BR_766, BR_766_DRIVER_SEAT);
    public static final java.util.List<RegionalCab> SERIES_CABS = java.util.List.of(
            FUEHRERSTAND_BR_403, FUEHRERSTAND_BR_440, FUEHRERSTAND_BR_642, FUEHRERSTAND_BR_766);

    private static AbstractBlock.Settings cabSettings() {
        return AbstractBlock.Settings.create().strength(1.5F, 6.0F).requiresTool().nonOpaque();
    }

    private static RegionalCab regionalCab(RegionalCab.Series series, Block seat) {
        return registerWithCabItem(series.id, new RegionalCab(cabSettings(), series, seat),
                series.geometry.getPath(), series.texture.getPath());
    }

    public static final Block WHITESTONE = registerWithItem("whitestone", new Block(
            AbstractBlock.Settings.create().strength(1.5F, 6.0F)
                    .requiresTool()));

    public static final Block BLACKSTONE = registerWithItem("blackstone", new Block(
            AbstractBlock.Settings.create().strength(1.5F, 6.0F)
                    .requiresTool()));

    public static final Block REDSTONE = registerWithItem("redstone", new Block(
            AbstractBlock.Settings.create().strength(1.5F, 6.0F)
                    .requiresTool()));

    public static final Block DVB = registerWithItem("dvb", new dvb(
            AbstractBlock.Settings.create().strength(1.5F, 6.0F)
                    .requiresTool().nonOpaque()));

    public static final Block ICE1LOKF = registerWithItem("ice1lokf", new ice1lokf(
            AbstractBlock.Settings.create().strength(1.5F, 6.0F)
                    .requiresTool()),new Item.Settings().maxCount(2));

    public static final Block ICE1LOKB = registerWithItem("ice1lokb", new ice1lokb(
            AbstractBlock.Settings.create().strength(1.5F, 6.0F)
                    .requiresTool().nonOpaque()),new Item.Settings().maxCount(2));

    public static final Block ICE1WAGEN = registerWithItem("ice1wagen", new ice1wagen(
            AbstractBlock.Settings.create().strength(1.5F, 6.0F)
                    .requiresTool().nonOpaque()),new Item.Settings().maxCount(16));

    public static final Block ICE1BISTRO = registerWithItem("ice1bistro", new ice1bistro(
            AbstractBlock.Settings.create().strength(1.5F, 6.0F)
                    .requiresTool().nonOpaque()),new Item.Settings().maxCount(2));

    public static final Block ZS3FUSS = registerWithItem("zs3fuss", new zs3fuss(
            AbstractBlock.Settings.create().strength(1.5F, 6.0F)
                    .requiresTool().nonOpaque()),new Item.Settings());

    public static final Block ZS3HALTER = registerWithItem("zs3halter", new zs3halter(
            AbstractBlock.Settings.create().strength(1.5F, 6.0F)
                    .requiresTool().nonOpaque()),new Item.Settings());

    public static final Block ZS3VERLAENGERUNG = registerWithItem("zs3verlaengerung", new zs3verlaengerung(
            AbstractBlock.Settings.create().strength(1.5F, 6.0F)
                    .requiresTool().nonOpaque()),new Item.Settings());

    public static final Block ZS3WANDH = registerWithItem("zs3wandh", new zs3wandh(
            AbstractBlock.Settings.create().strength(1.5F, 6.0F)
                    .requiresTool().nonOpaque()),new Item.Settings());

    public static final Block GLEIS5ZOLL = registerWithItem("gleis5zoll", new gleis5zoll(
            AbstractBlock.Settings.create().strength(1.5F, 6.0F)
                    .requiresTool().nonOpaque()),new Item.Settings());

    public static final Block APPROACHSIGNAL = registerWithItem("approachsignal", new approachsignal(
            AbstractBlock.Settings.create().strength(1.5F, 6.0F)
                    .requiresTool().nonOpaque()),new Item.Settings());

    public static final Block BLACK_IRON_ORE = registerWithItem("black_iron_ore",
            new Block(FabricBlockSettings.copyOf(Blocks.STONE).strength(2f)));

    public static final Block DEEPSLATE_BLACK_IRON_ORE = registerWithItem("deepslate_black_iron_ore",
            new Block(FabricBlockSettings.copyOf(Blocks.STONE).strength(2f)));

    public static final Block GRAY_IRON_BLOCK = registerWithItem("gray_iron_block", new Block(
            AbstractBlock.Settings.create().strength(4F, 6.0F)
                    .requiresTool()));

    public static final Block FAHRDIENSTLEITERKASTEN = registerWithItem("fahrdienstleiterkasten", new fahrdienstleiterkasten(
            AbstractBlock.Settings.create().strength(4F, 6.0F)
                    .requiresTool().nonOpaque()));

    public static final Block TEST = registerWithItem("test", new Block(
            AbstractBlock.Settings.create().strength(4F, 6.0F)
                    .requiresTool()));

    public static final Block TRACK_PLOUGH = register("track_plough", new track_plough(
            AbstractBlock.Settings.create().strength(4F, 6.0F)
                    .requiresTool().nonOpaque()));


    public static final Block RA10 = registerWithItem("ra10", new Ra10(
            AbstractBlock.Settings.create().strength(4F, 6.0F)
                    .requiresTool().nonOpaque()));

    public static final Block RA10LEER = registerWithItem("ra10leer", new Ra10leer(
            AbstractBlock.Settings.create().strength(4F, 6.0F)
                    .requiresTool().nonOpaque()));

    public static final Block HAZARDBLOCK = registerWithItem("hazardblock", new Block(
            AbstractBlock.Settings.create().strength(4F, 6.0F)
                    .requiresTool().nonOpaque()));

    public static final Block DRUCKLUFTGERUEST = registerWithItem("druckluftgeruest", new druckluftgeruest(
            AbstractBlock.Settings.create().strength(4F, 6.0F)
                    .requiresTool().nonOpaque()));

    public static final Block DRUCKLUFTGERUEST2 = registerWithItem("druckluftgeruest2", new druckluftgeruest2(
            AbstractBlock.Settings.create().strength(4F, 6.0F)
                    .requiresTool().nonOpaque()));

    public static final Block DRUCKLUFTGERUEST3 = registerWithItem("druckluftgeruest3", new druckluftgeruest3(
            AbstractBlock.Settings.create().strength(4F, 6.0F)
                    .requiresTool().nonOpaque()));

    public static final Block KOMPRESSOR = registerWithItem("kompressor", new Kompressor(
            AbstractBlock.Settings.create().strength(4F, 6.0F)
                    .requiresTool().nonOpaque()));

    public static final Block FREEZER = registerWithItem("freezer", new Freezer(
            AbstractBlock.Settings.copy(Blocks.CHEST).strength(4F, 6.0F)
                    .requiresTool()));

    public static final Block STW_SIGN = registerWithItem("stw_sign", new STW_SIGN(
            AbstractBlock.Settings.copy(Blocks.CHEST).strength(4F, 6.0F)
                    .requiresTool()));

    public static final Block RED_LIGHT_1 = registerWithItem("red_light_1", new Block(
            AbstractBlock.Settings.create().strength(1.5F, 6.0F)
                    .requiresTool().luminance(state -> 7)),new Item.Settings());

    public static final Block WHITE_LIGHT_1 = registerWithItem("white_light_1", new Block(
            AbstractBlock.Settings.create().strength(1.5F, 6.0F)
                    .requiresTool().luminance(state -> 15)),new Item.Settings());

    public static final Block WHITE_LIGHT_2 = registerWithItem("white_light_2", new Block(
            AbstractBlock.Settings.create().strength(1.5F, 6.0F)
                    .requiresTool().luminance(state -> 10)),new Item.Settings());

    public static final Block BLACK_IRON_CRYSTAL_LAMP = registerWithItem("black_iron_crystal_lamp", new RedstoneLampBlock
            (AbstractBlock.Settings.copy(REDSTONE_LAMP).luminance(createLightLevelFromLitBlockState(15))));

    public static final Block SCHAFENBERGKUPPLUNG = registerWithItem("schafenbergkupplung", new schafenbergkupplung(
            AbstractBlock.Settings.create().strength(4F, 6.0F)
                    .requiresTool().nonOpaque()));

    public static final Block STROMKASTEN = registerWithItem("stromkasten", new stromkasten(
            AbstractBlock.Settings.create().strength(4F, 6.0F)
                    .requiresTool().nonOpaque()));

    public static final Block NE5WEISS = registerWithItem("ne5weiss", new ne5weiss(
            AbstractBlock.Settings.create().strength(4F, 6.0F)
                    .requiresTool().nonOpaque()));

    public static final Block NE5SCHWARZ = registerWithItem("ne5schwarz", new ne5schwarz(
            AbstractBlock.Settings.create().strength(4F, 6.0F)
                    .requiresTool().nonOpaque()));

    //ZS3
    public static final Block ZS3_10 = registerWithItem("zs3_10", new zs3_10(
            AbstractBlock.Settings.create().strength(1.5F, 6.0F)
                    .requiresTool()),new Item.Settings());

    public static final Block ZS3_20 = registerWithItem("zs3_20", new zs3_20(
            AbstractBlock.Settings.create().strength(1.5F, 6.0F)
                    .requiresTool()),new Item.Settings());

    public static final Block ZS3_30 = registerWithItem("zs3_30", new zs3_30(
            AbstractBlock.Settings.create().strength(1.5F, 6.0F)
                    .requiresTool()),new Item.Settings());

    public static final Block ZS3_40 = registerWithItem("zs3_40", new zs3_40(
            AbstractBlock.Settings.create().strength(1.5F, 6.0F)
                    .requiresTool()),new Item.Settings());

    public static final Block ZS3_50 = registerWithItem("zs3_50", new zs3_50(
            AbstractBlock.Settings.create().strength(1.5F, 6.0F)
                    .requiresTool()),new Item.Settings());

    public static final Block ZS3_60 = registerWithItem("zs3_60", new zs3_60(
            AbstractBlock.Settings.create().strength(1.5F, 6.0F)
                    .requiresTool()),new Item.Settings());

    public static final Block ZS3_70 = registerWithItem("zs3_70", new zs3_70(
            AbstractBlock.Settings.create().strength(1.5F, 6.0F)
                    .requiresTool()),new Item.Settings());

    public static final Block ZS3_80 = registerWithItem("zs3_80", new zs3_80(
            AbstractBlock.Settings.create().strength(1.5F, 6.0F)
                    .requiresTool()),new Item.Settings());

    public static final Block ZS3_90 = registerWithItem("zs3_90", new zs3_90(
            AbstractBlock.Settings.create().strength(1.5F, 6.0F)
                    .requiresTool()),new Item.Settings());

    public static final Block ZS3_100 = registerWithItem("zs3_100", new zs3_100(
            AbstractBlock.Settings.create().strength(1.5F, 6.0F)
                    .requiresTool()),new Item.Settings());

    public static final Block ZS3_110 = registerWithItem("zs3_110", new zs3_110(
            AbstractBlock.Settings.create().strength(1.5F, 6.0F)
                    .requiresTool()),new Item.Settings());

    public static final Block ZS3_120 = registerWithItem("zs3_120", new zs3_120(
            AbstractBlock.Settings.create().strength(1.5F, 6.0F)
                    .requiresTool()),new Item.Settings());

    public static final Block ZS3_130 = registerWithItem("zs3_130", new zs3_130(
            AbstractBlock.Settings.create().strength(1.5F, 6.0F)
                    .requiresTool()),new Item.Settings());

    public static final Block ZS3_140 = registerWithItem("zs3_140", new zs3_140(
            AbstractBlock.Settings.create().strength(1.5F, 6.0F)
                    .requiresTool()),new Item.Settings());

    public static final Block ZS3_150 = registerWithItem("zs3_150", new zs3_150(
            AbstractBlock.Settings.create().strength(1.5F, 6.0F)
                    .requiresTool()),new Item.Settings());

    public static final Block ZS3_160 = registerWithItem("zs3_160", new zs3_160(
            AbstractBlock.Settings.create().strength(1.5F, 6.0F)
                    .requiresTool()),new Item.Settings());






    public static final Block ZS3V = registerWithItem("zs3v", new zs3v(
            AbstractBlock.Settings.create().strength(1.5F, 6.0F)
                    .requiresTool()),new Item.Settings());

                                   // Animated this part is only Animated

    public static final Block ORBY = Registry.register(Registries.BLOCK, new Identifier(Grenzzeichen.MOD_ID, "orby"),
            new Orby(FabricBlockSettings.copyOf(Blocks.STONE).strength(4.0f).requiresTool().nonOpaque()));
    public static final Block HAUPTSIGNALBRUECKE = Registry.register(Registries.BLOCK, new Identifier(Grenzzeichen.MOD_ID, "hauptsignalbruecke"),
            new hauptsignalbruecke(FabricBlockSettings.copyOf(Blocks.STONE).strength(4.0f).requiresTool().nonOpaque()));
    public static final Block HAUPTSIGNALBLOCK = Registry.register(Registries.BLOCK, new Identifier(Grenzzeichen.MOD_ID, "hauptsignalblock"),
            new hauptsignalblock(FabricBlockSettings.copyOf(Blocks.STONE).strength(4.0f).requiresTool().nonOpaque()));
    public static final Block VORSIGNAL = Registry.register(Registries.BLOCK, new Identifier(Grenzzeichen.MOD_ID, "vorsignal"),
            new vorsignal(FabricBlockSettings.copyOf(Blocks.STONE).strength(4.0f).requiresTool().nonOpaque()));


                                       // The end of Animated






    public static <T extends Block> T register(String name, T block) {
        return Registry.register(Registries.BLOCK, Grenzzeichen.MOD_ID(name), block);
    }

    public static <T extends Block> T registerWithItem(String name, T block, Item.Settings settings) {
        T registered = register(name, block);
        Registry.register(Registries.ITEM, Grenzzeichen.MOD_ID(name), new BlockItem(registered, settings));
        return registered;
    }

    /** Register every cab item with its own GeckoLib geometry and texture, rather than a placeholder icon. */
    public static <T extends Block> T registerWithCabItem(String name, T block, String model, String texture) {
        T registered = register(name, block);
        Registry.register(Registries.ITEM, Grenzzeichen.MOD_ID(name),
                new FuehrerstandBlockItem(registered, new Item.Settings(), model, texture));
        return registered;
    }

    public static <T extends Block> T registerWithItem(String name, T block) {
        return registerWithItem(name, block, new Item.Settings());
    }

    public static void registerModBlocks() {
    }



}