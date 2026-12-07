package jp.kaiz.atsassistmod.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/**
 * 1.7.10 BlockContainer(Material.rock) whose createNewTileEntity returned null (no tile entity), no creative tab,
 * right click does nothing but counts as used. Unfinished in the original; kept for old worlds.
 */
public class StationAnnounce extends Block {

    public StationAnnounce() {
        super(GroundUnit.rockProperties());
        //modidないとテクスチャおかしくなる
    }

    @Override
    public InteractionResult use(BlockState state, Level world, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        //ブロックを右クリックした際の動作
        return InteractionResult.sidedSuccess(world.isClientSide);
    }
}
