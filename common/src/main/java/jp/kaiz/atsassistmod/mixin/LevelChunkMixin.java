package jp.kaiz.atsassistmod.mixin;

import jp.kaiz.atsassistmod.block.GroundUnit;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 1.7.10 Forge replaced a modded tile entity when the metadata of its block changed (TileEntity#shouldRefresh); the
 * ground unit's metadata selects its tile entity class. 1.20.4 keeps the block entity when only the state of the
 * same block changes, so the old one is removed first (both sides) and the chunk creates the one for the new meta.
 */
@Mixin(LevelChunk.class)
public abstract class LevelChunkMixin {
    @Inject(method = "setBlockState", at = @At("HEAD"))
    private void atsassist$refreshGroundUnit(BlockPos pos, BlockState state, boolean moved, CallbackInfoReturnable<BlockState> cir) {
        LevelChunk self = (LevelChunk) (Object) this;
        BlockState old = self.getBlockState(pos);
        if (old.getBlock() instanceof GroundUnit && state.getBlock() instanceof GroundUnit
                && old.getValue(GroundUnit.META).intValue() != state.getValue(GroundUnit.META).intValue()) {
            self.removeBlockEntity(pos);
        }
    }
}
