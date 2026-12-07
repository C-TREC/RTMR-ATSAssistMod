package jp.kaiz.atsassistmod;

import jp.kaiz.atsassistmod.block.GroundUnit;
import jp.kaiz.atsassistmod.block.IFTTT;
import jp.kaiz.atsassistmod.block.StationAnnounce;
import jp.kaiz.atsassistmod.item.ItemBlockWithMetadataCustom;
import tw.com.c_trec.rtmr.platform.RtmRegistry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

/**
 * 1.7.10 registry names: "ATSAssistMod:tile.ATSAssistMod:groundUnit", "...:IFTTT", "...:stationAnnounceBase".
 * 1.20.4 names follow the 1.12.2 port (lower case, no ':' in the path): atsassistmod:groundunit, atsassistmod:ifttt
 * and atsassistmod:stationannouncebase. Old-world names are mapped in {@link jp.kaiz.atsassistmod.compat.LegacyRestore}.
 */
public class ATSAssistBlock {
    public static Block blockGroundUnit, blockStationAnnounce, blockIFTTT;
    public static Item itemGroundUnit, itemStationAnnounce, itemIFTTT;

    public void preInit() {
        //Block登録
        blockGroundUnit = register("groundunit", new GroundUnit());
        itemGroundUnit = registerItem("groundunit", new ItemBlockWithMetadataCustom(blockGroundUnit));
        blockIFTTT = register("ifttt", new IFTTT());
        itemIFTTT = registerItem("ifttt", new ItemBlockWithMetadataCustom(blockIFTTT));
        blockStationAnnounce = register("stationannouncebase", new StationAnnounce());
        itemStationAnnounce = registerItem("stationannouncebase", new ItemBlockWithMetadataCustom(blockStationAnnounce));
    }

    private static Block register(String name, Block block) {
        // at once, in call order (the RTM port's registry helper; Forge: registries kept open by jp.kaiz.atsassistmod.forge)
        return RtmRegistry.register(Registries.BLOCK, new ResourceLocation(ATSAssistCore.DOMAIN, name), block);
    }

    static Item registerItem(String name, Item item) {
        return RtmRegistry.register(Registries.ITEM, new ResourceLocation(ATSAssistCore.DOMAIN, name), item);
    }
}
