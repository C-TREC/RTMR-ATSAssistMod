package jp.kaiz.atsassistmod.compat;

import tw.com.c_trec.rtmr.compat.legacy.LegacyBlocks;
import tw.com.c_trec.rtmr.compat.world.convert.LegacyIds;
import tw.com.c_trec.rtmr.compat.world.convert.LegacyWorld;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.LevelResource;

/**
 * 1.7.10 numeric block id + metadata (IFTTT "SetBlock", KaizWorldUtils.setBlock) to a 1.20.4 state.
 * <ul>
 *   <li>vanilla ids: the RTM port's {@link LegacyBlocks} (vanilla's own flattening of the id / meta);</li>
 *   <li>in a world converted from 1.7.10 / 1.12.2: the world's old id table (the RTM converter's record) gives the
 *       name of a modded id; RTM blocks map like the converter maps them, ATSAssistMod blocks to this mod's;</li>
 *   <li>an id the old table did not know: air (1.7.10 Block.getBlockById of an unused id);</li>
 *   <li>a modded block without a 1.20.4 counterpart: null (nothing is placed; 1.7.10 placed that block).</li>
 * </ul>
 */
public final class LegacyIdResolver {
    private LegacyIdResolver() {
    }

    public static BlockState resolve(Level level, int id, int meta) {
        LegacyWorld w = legacyWorld(level);
        if (w == null || !w.isLegacy()) {
            return LegacyBlocks.toState(id, meta);
        }
        String name = w.blockName(id);
        if (name == null) {
            return id >= 0 && id < 256 ? LegacyBlocks.toState(id, meta) : Blocks.AIR.defaultBlockState();
        }
        if (name.startsWith("minecraft:")) {
            return LegacyBlocks.toState(id, meta);
        }
        if (LegacyIds.isRtmName(name)) {
            String port = LegacyIds.blockName(name, w.is1710());
            if (port == null || port.equals(LegacyIds.DROP)) {
                return null;
            }
            return LegacyIds.blockState(port, name, meta, w.is1710());
        }
        return LegacyRestore.blockState(name, meta);
    }

    private static LegacyWorld legacyWorld(Level level) {
        MinecraftServer server = level == null ? null : level.getServer();
        if (server == null) {
            return null;
        }
        try {
            return LegacyWorld.forRoot(server.getWorldPath(LevelResource.ROOT));
        } catch (Throwable t) {
            return null;
        }
    }
}
