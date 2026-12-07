package jp.kaiz.atsassistmod.item;

import jp.ngt.ngtlib.item.ItemUtil;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;

import java.util.Map;

/**
 * 1.7.10 ItemBlockWithMetadata: the item damage (the RTM port keeps it in the stack's "Damage" tag, see
 * {@link ItemUtil}) is the placed metadata; name key "tile.ATSAssistMod:&lt;block name&gt;.&lt;damage&gt;.name" as in the
 * 1.7.10 lang files.
 */
public class ItemBlockWithMetadataCustom extends BlockItem {
    /** 1.7.10 Block#setBlockName values */
    private static final Map<String, String> BLOCK_NAMES = Map.of(
            "groundunit", "ATSAssistMod:GroundUnit",
            "ifttt", "ATSAssistMod:IFTTT",
            "stationannouncebase", "ATSAssistMod:stationAnnounce");

    //名前わける用
    //ドロップを常に0にすれば不要 言語ファイル変更必要
    public ItemBlockWithMetadataCustom(Block block) {
        super(block, new Item.Properties());
    }

    private String legacyBlockName() {
        String path = net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(this.getBlock()).getPath();
        return "tile." + BLOCK_NAMES.getOrDefault(path, path);
    }

    @Override
    public String getDescriptionId(ItemStack itemStack) {
        return this.legacyBlockName() + "." + ItemUtil.getMetadata(itemStack) + ".name";
    }

    @Override
    public String getDescriptionId() {
        return this.legacyBlockName() + ".0.name";
    }
}
