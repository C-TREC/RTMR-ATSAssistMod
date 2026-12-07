package jp.kaiz.atsassistmod;

import jp.kaiz.atsassistmod.item.DataMapEditor;
import jp.kaiz.atsassistmod.item.TrainProtectionSelector;
import net.minecraft.world.item.Item;

/** 1.7.10 "ATSAssistMod:ATSAssistMod:trainProtectionSelector" / "...:itemDataMapEditor" (1.12.2: train_protection_selector) */
public class ATSAssistItem {
    public static Item itemTrainProtectionSelector;
    public static Item itemDataMapEditor;

    public void preInit() {
        itemTrainProtectionSelector = ATSAssistBlock.registerItem("train_protection_selector", new TrainProtectionSelector());
        itemDataMapEditor = ATSAssistBlock.registerItem("item_datamap_editor", new DataMapEditor());
    }
}
