package jp.kaiz.atsassistmod;

import dev.architectury.registry.CreativeTabRegistry;
import tw.com.c_trec.rtmr.platform.RtmRegistry;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;

/**
 * 1.7.10 tab "ATSAssist_utils" (label "ATSAssist", icon: the IFTTT block). Contents as 1.7.10 listed them: the blocks
 * and items with setCreativeTab in registration order, one stack each (Block#getSubBlocks default = meta 0):
 * ground unit, IFTTT block, train protection selector. The station announce block and the DataMap editor had no tab.
 */
public class CreativeTabATSAssist {
    public static CreativeModeTab tabUtils;

    public static void register() {
        // CreativeTabRegistry#create = FabricItemGroup.builder() on Fabric, CreativeModeTab.builder() on Forge
        tabUtils = RtmRegistry.register(Registries.CREATIVE_MODE_TAB, new ResourceLocation(ATSAssistCore.DOMAIN, "atsassist_utils"),
                CreativeTabRegistry.create(builder -> builder
                        .title(Component.literal("ATSAssist"))
                        .icon(() -> new ItemStack(ATSAssistBlock.itemIFTTT))
                        .displayItems((params, output) -> {
                            output.accept(ATSAssistBlock.itemGroundUnit);
                            output.accept(ATSAssistBlock.itemIFTTT);
                            output.accept(ATSAssistItem.itemTrainProtectionSelector);
                        })));
    }
}
