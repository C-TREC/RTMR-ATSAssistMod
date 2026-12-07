package jp.kaiz.atsassistmod.item;

import jp.kaiz.atsassistmod.ATSAssistCore;
import tw.com.c_trec.rtmr.compat.gui.LegacyGuiHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

public class DataMapEditor extends Item {
    public DataMapEditor() {
        super(new Item.Properties());
    }

    @Override
    public String getDescriptionId() {
        return "item.ATSAssistMod:itemDataMapEditor.name";
    }

    @Override
    public InteractionResult useOn(UseOnContext ctx) {
        Level world = ctx.getLevel();
        Player player = ctx.getPlayer();
        BlockPos pos = ctx.getClickedPos();
        if (world.isClientSide && player != null && player.isShiftKeyDown()) {
            LegacyGuiHandler.openGui(player, ATSAssistCore.MODID, ATSAssistCore.guiId_DataMapEditor, world, pos.getX(), pos.getY(), pos.getZ());
        }
        return InteractionResult.PASS;
    }
}
