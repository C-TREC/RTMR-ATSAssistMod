package jp.kaiz.atsassistmod.item;

import jp.kaiz.atsassistmod.ATSAssistCore;
import tw.com.c_trec.rtmr.compat.gui.LegacyGuiHandler;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class TrainProtectionSelector extends Item {
    public TrainProtectionSelector() {
        super(new Item.Properties());
    }

    @Override
    public String getDescriptionId() {
        return "item.ATSAssistMod:TrainProtectionSelector.name";
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level world, Player player, InteractionHand hand) {
        LegacyGuiHandler.openGui(player, ATSAssistCore.MODID, ATSAssistCore.guiId_TrainProtectionSelector, world,
                Mth.ceil(player.getX()),
                Mth.ceil(player.getY()),
                Mth.ceil(player.getZ()));
        // 1.7.10 onItemRightClick returned the stack (no swing, no further use)
        return InteractionResultHolder.consume(player.getItemInHand(hand));
    }
}
