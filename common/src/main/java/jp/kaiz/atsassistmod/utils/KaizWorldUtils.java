package jp.kaiz.atsassistmod.utils;

import jp.kaiz.atsassistmod.block.GroundUnit;
import tw.com.c_trec.rtmr.compat.legacy.LegacyBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * script helpers. Numeric block ids / metadata go through the RTM port's {@link LegacyBlocks} (the 1.7.10 / 1.12
 * id + meta of vanilla blocks, as vanilla's own world upgrade maps them); ATSAssistMod's ground unit keeps its meta
 * property.
 */
public class KaizWorldUtils {
    public static Block getBlock(Level world, int x, int y, int z) {
        return world.getBlockState(new BlockPos(x, y, z)).getBlock();
    }

    public static BlockEntity getTileEntity(Level world, int x, int y, int z) {
        return world.getBlockEntity(new BlockPos(x, y, z));
    }

    public static int getBlockMeta(Level world, int x, int y, int z) {
        BlockState state = world.getBlockState(new BlockPos(x, y, z));
        if (state.hasProperty(GroundUnit.META)) {
            return state.getValue(GroundUnit.META);
        }
        return LegacyBlocks.metaOf(state);
    }

    /** 1.7.10 World#playSoundEffect(x, y, z, name, volume, pitch): sent to the players around */
    public static void playSound(Level world, String soundName, double x, double y, double z, float volume, float pitch) {
        ResourceLocation rl = ResourceLocation.tryParse(soundName);
        if (rl == null) {
            return;
        }
        SoundEvent event = BuiltInRegistries.SOUND_EVENT.getOptional(rl).orElseGet(() -> SoundEvent.createVariableRangeEvent(rl));
        world.playSound(null, x, y, z, event, SoundSource.BLOCKS, volume, pitch);
    }

    public static void setBlock(Level world, int x, int y, int z, int id) {
        world.setBlock(new BlockPos(x, y, z), LegacyBlocks.toState(id, 0), 3);
    }

    public static void setBlock(Level world, int x, int y, int z, int id, int meta) {
        world.setBlock(new BlockPos(x, y, z), LegacyBlocks.toState(id, meta), 3);
    }

    public static int getBlockId(Level world, int x, int y, int z) {
        LegacyBlocks.LegacyBlock b = LegacyBlocks.blockOf(world.getBlockState(new BlockPos(x, y, z)));
        return b != null ? b.id : -1;
    }
}
