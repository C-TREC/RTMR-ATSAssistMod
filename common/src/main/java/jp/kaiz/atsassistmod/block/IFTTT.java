package jp.kaiz.atsassistmod.block;

import jp.kaiz.atsassistmod.ATSAssistCore;
import jp.kaiz.atsassistmod.block.tileentity.TileEntityCustom;
import jp.kaiz.atsassistmod.block.tileentity.TileEntityIFTTT;
import tw.com.c_trec.rtmr.compat.gui.LegacyGuiHandler;
import jp.ngt.rtm.electric.IBlockConnective;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/** 1.7.10 BlockContainer(Material.rock), hardness 0; RTM wires connect to it (IBlockConnective) */
public class IFTTT extends BaseEntityBlock implements IBlockConnective {

    public IFTTT() {
        super(GroundUnit.rockProperties());
        //modidないとテクスチャおかしくなる
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public InteractionResult use(BlockState state, Level world, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        //ブロックを右クリックした際の動作
        LegacyGuiHandler.openGui(player, ATSAssistCore.MODID, ATSAssistCore.guiId_IFTTT, player.level(), pos.getX(), pos.getY(), pos.getZ());
        return InteractionResult.sidedSuccess(world.isClientSide);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new TileEntityIFTTT(pos, state);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return (l, p, s, be) -> {
            if (be instanceof TileEntityCustom te) {
                te.updateEntity();
            }
        };
    }

    @Override
    public boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    public int getAnalogOutputSignal(BlockState state, Level world, BlockPos pos) {
        // port: 1.7.10 cast without a check (a missing tile entity crashed); 0 instead
        return world.getBlockEntity(pos) instanceof TileEntityIFTTT te ? te.getRedStoneOutput() : 0;
    }

    @Override
    public boolean canConnect(Level world, int i, int i1, int i2) {
        return true;
    }
}
