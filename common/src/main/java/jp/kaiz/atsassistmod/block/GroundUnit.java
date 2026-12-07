package jp.kaiz.atsassistmod.block;

import jp.kaiz.atsassistmod.ATSAssistCore;
import jp.kaiz.atsassistmod.block.tileentity.TileEntityCustom;
import jp.kaiz.atsassistmod.block.tileentity.TileEntityGroundUnit;
import jp.ngt.ngtlib.item.ItemUtil;
import tw.com.c_trec.rtmr.compat.gui.LegacyGuiHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.BlockHitResult;

/**
 * 1.7.10 BlockContainer(Material.rock) without setHardness (hardness 0, broken at once, drops itself (meta 0) only
 * with a pickaxe: rock needs a tool, Forge harvest check), no weak power conduction (shouldCheckWeakPower false),
 * comparator output = the tile entity's redstone output. The metadata (0-15) is the {@link #META} property; it picks
 * the tile entity class (GroundUnitType).
 */
public class GroundUnit extends BaseEntityBlock {
    public static final IntegerProperty META = IntegerProperty.create("meta", 0, 15);

    public GroundUnit() {
        super(rockProperties());
        //modidないとテクスチャおかしくなる
        this.registerDefaultState(this.stateDefinition.any().setValue(META, 0));
    }

    static BlockBehaviour.Properties rockProperties() {
        return BlockBehaviour.Properties.of()
                .mapColor(MapColor.STONE)
                .instrument(NoteBlockInstrument.BASEDRUM)
                .requiresCorrectToolForDrops()
                .strength(0.0F, 0.0F)
                .sound(SoundType.STONE)
                .isRedstoneConductor((state, level, pos) -> false);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(META);
    }

    public static int getMeta(BlockState state) {
        return state.hasProperty(META) ? state.getValue(META) : 0;
    }

    /** ItemBlockWithMetadata: the item damage is the placed metadata */
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return this.defaultBlockState().setValue(META, ItemUtil.getMetadata(context.getItemInHand()) & 15);
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

//    0:無動作
//
//    1:ATC制限予告
//    2:ATC制限解除
//
//    4:TASC停車距離設定
//    5:TASC電源OFF
//    6:TASC停車距離補正
//
//    9:ATO電源ON 出発信号
//    10:ATO電源OFF
//    11:ATO最高速度変更
//
//    13:列車状態変更
//    7:停車検知
//
//	  14:ATACS on
//	  15:atacs off

    @Override
    public InteractionResult use(BlockState state, Level world, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        //ブロックを右クリックした際の動作
        LegacyGuiHandler.openGui(player, ATSAssistCore.MODID, ATSAssistCore.guiId_GroundUnit, player.level(), pos.getX(), pos.getY(), pos.getZ());
        return InteractionResult.sidedSuccess(world.isClientSide);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return GroundUnitType.getType(getMeta(state)).getNewInstance(pos, state);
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
        return world.getBlockEntity(pos) instanceof TileEntityGroundUnit te ? te.getRedStoneOutput() : 0;
    }

    //メタデータによりドロップ品を変える 変えないほうが便利かも
//	@Override
//	public int damageDropped(int meta) {
//		return meta;
//	}
}
