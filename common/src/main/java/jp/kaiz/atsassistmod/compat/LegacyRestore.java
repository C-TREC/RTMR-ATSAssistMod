package jp.kaiz.atsassistmod.compat;

import jp.kaiz.atsassistmod.ATSAssistBlock;
import jp.kaiz.atsassistmod.ATSAssistCore;
import jp.kaiz.atsassistmod.ATSAssistItem;
import jp.kaiz.atsassistmod.block.GroundUnit;
import jp.ngt.ngtlib.item.ItemUtil;
import tw.com.c_trec.rtmr.compat.world.convert.LegacyPlaceholderStore;
import tw.com.c_trec.rtmr.compat.world.convert.LegacyPlaceholders;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Restores ATSAssistMod content of old worlds that RTM:Reborn's world converter kept as placeholders, through RTM's
 * legacy restore API ({@code tw.com.c_trec.rtmr.compat.world.convert.LegacyRestore}, RTM 0.0.12-alpha+), so RTM's
 * {@code /rtm legacy scan} and {@code /rtm legacy restore [atsassistmod]} cover it too:
 * <ul>
 *   <li>Blocks: a Java block restorer for the old ATSAssistMod names. RTM calls it for stored placeholders
 *       ({@code rtm:legacy_block} + {@code LegacyPlaceholderStore} entry with name, metadata, source version and tile
 *       entity NBT) when their chunk loads and for {@code /rtm legacy restore}; the block becomes the ground unit / IFTTT /
 *       station announce block again, its tile entity is loaded from the original NBT ({@link #fixTileData}), and RTM
 *       archives the store entry.</li>
 *   <li>Items: an item restorer for {@code rtm:legacy_placeholder} stacks ({@code Legacy = {Name, Meta, Source, Tag}}); RTM
 *       applies it to containers, item frames, dropped items, mob equipment, player inventories and ender chests.</li>
 *   <li>The older converter format ({@code rtm:legacy_placeholder} block entity with {@code Legacy = {Name, Meta, Source,
 *       TileEntity}}) is not covered by RTM's API for other mods' names, so it is still restored here when chunks load.</li>
 * </ul>
 */
public final class LegacyRestore {
    // 1.7.10 Forge registry names (modid "ATSAssistMod", GameRegistry names "tile.ATSAssistMod:..." / "ATSAssistMod:...")
    // and the 1.12.2 port's names
    private static final Map<String, Integer> BLOCKS = new HashMap<>();
    private static final Map<String, Integer> ITEMS = new HashMap<>();
    private static final int GROUND_UNIT = 0, IFTTT = 1, STATION_ANNOUNCE = 2, TP_SELECTOR = 3, DATAMAP_EDITOR = 4;

    static {
        BLOCKS.put("ATSAssistMod:tile.ATSAssistMod:groundUnit", GROUND_UNIT);
        BLOCKS.put("ATSAssistMod:tile.ATSAssistMod:IFTTT", IFTTT);
        BLOCKS.put("ATSAssistMod:tile.ATSAssistMod:stationAnnounceBase", STATION_ANNOUNCE);
        BLOCKS.put("atsassistmod:groundunit", GROUND_UNIT);
        BLOCKS.put("atsassistmod:ifttt", IFTTT);
        BLOCKS.put("atsassistmod:stationannounce", STATION_ANNOUNCE);
        ITEMS.putAll(BLOCKS);
        ITEMS.put("ATSAssistMod:ATSAssistMod:trainProtectionSelector", TP_SELECTOR);
        ITEMS.put("ATSAssistMod:ATSAssistMod:itemDataMapEditor", DATAMAP_EDITOR);
        ITEMS.put("atsassistmod:train_protection_selector", TP_SELECTOR);
        ITEMS.put("atsassistmod:item_datamap_editor", DATAMAP_EDITOR);
    }

    private static final ResourceLocation PLACEHOLDER_ITEM = new ResourceLocation("rtm", "legacy_placeholder");

    /** chunks to look at for old-format placeholder block entities */
    private static final Deque<Object[]> QUEUE = new ArrayDeque<>();
    private static int restoredBlocks;

    private LegacyRestore() {
    }

    /** the old block names this mod restores (1.7.10 and 1.12.2 registry names) */
    public static java.util.Set<String> oldBlockNames() {
        return java.util.Collections.unmodifiableSet(BLOCKS.keySet());
    }

    public static void init() {
        tw.com.c_trec.rtmr.compat.world.convert.LegacyRestore.registerBlockRestorer(BLOCKS.keySet(), LegacyRestore::restoreStored);
        tw.com.c_trec.rtmr.compat.world.convert.LegacyRestore.registerItemRestorer(LegacyRestore::restoreStack);

        dev.architectury.event.events.common.LifecycleEvent.SERVER_STOPPED.register(server -> {
            synchronized (QUEUE) {
                QUEUE.clear();
            }
        });
        // RTM:Reborn's platform event (Fabric: ServerChunkEvents.CHUNK_LOAD; Forge: ChunkEvent.Load)
        tw.com.c_trec.rtmr.platform.event.ServerChunkEvents.CHUNK_LOAD.register((level, chunk) -> {
            synchronized (QUEUE) {
                QUEUE.add(new Object[]{level.dimension(), chunk.getPos()});
            }
        });
        dev.architectury.event.events.common.TickEvent.SERVER_POST.register(LegacyRestore::tick);
    }

    private static void tick(MinecraftServer server) {
        long end = System.nanoTime() + 20_000_000L;
        while (System.nanoTime() < end) {
            Object[] job;
            synchronized (QUEUE) {
                job = QUEUE.poll();
            }
            if (job == null) break;
            @SuppressWarnings("unchecked")
            ServerLevel level = server.getLevel((ResourceKey<Level>) job[0]);
            ChunkPos cp = (ChunkPos) job[1];
            // getChunkNow, not hasChunk: hasChunk is already true while the chunk is still loading, and getChunk then
            // made the server thread wait for it; a chunk that becomes loaded again queues its job again
            if (level == null || level.getChunkSource().getChunkNow(cp.x, cp.z) == null) continue;
            try {
                restoreOldFormat(level, level.getChunk(cp.x, cp.z));
            } catch (RuntimeException e) {
                ATSAssistCore.LOGGER.error("[ATSAssist] restoring old-world blocks of chunk {} failed", cp, e);
            }
        }
    }

    // ------------------------------------------------------------------ blocks

    /** the 1.20.4 state of an old ATSAssistMod block name + metadata, null for other names */
    public static BlockState blockState(String name, int meta) {
        Integer kind = BLOCKS.get(name);
        if (kind == null) return null;
        return switch (kind) {
            case GROUND_UNIT -> ATSAssistBlock.blockGroundUnit.defaultBlockState().setValue(GroundUnit.META, meta & 15);
            case IFTTT -> ATSAssistBlock.blockIFTTT.defaultBlockState();
            default -> ATSAssistBlock.blockStationAnnounce.defaultBlockState();
        };
    }

    /** RTM block restorer: a stored placeholder of an ATSAssistMod block (RTM archives the entry when this returns true) */
    private static boolean restoreStored(ServerLevel level, LegacyPlaceholderStore.Entry e) {
        BlockState state = blockState(e.name(), e.meta());
        if (state == null) return false;
        restore(level, e.pos(), e.name(), state, e.source(), e.tileEntity());
        return true;
    }

    /** old-format placeholder block entities of ATSAssistMod blocks in a chunk */
    public static void restoreOldFormat(ServerLevel level, LevelChunk chunk) {
        List<BlockEntity> tiles = new ArrayList<>(chunk.getBlockEntities().values());
        for (BlockEntity be : tiles) {
            if (!(be instanceof LegacyPlaceholders.TileEntityLegacyPlaceholder p)) continue;
            CompoundTag legacy = p.getLegacyData();
            String name = legacy.getString("Name");
            BlockState state = blockState(name, legacy.getInt("Meta"));
            if (state == null) continue;
            CompoundTag te = legacy.contains("TileEntity", Tag.TAG_COMPOUND) ? legacy.getCompound("TileEntity") : null;
            restore(level, be.getBlockPos(), name, state, legacy.getString("Source"), te);
        }
    }

    private static void restore(ServerLevel level, BlockPos pos, String name, BlockState state, String source, CompoundTag te) {
        level.removeBlockEntity(pos);
        level.setBlock(pos, state, Block.UPDATE_CLIENTS);
        BlockEntity be = level.getBlockEntity(pos);
        if (be != null && te != null) {
            CompoundTag t = te.copy();
            fixTileData(t, state, source);
            be.load(t);
            be.setChanged();
        }
        restoredBlocks++;
        if (restoredBlocks <= 10 || restoredBlocks % 100 == 0) {
            ATSAssistCore.LOGGER.info("[ATSAssist] restored old-world {} (meta {}, {}) at {} ({} so far)", name,
                    state.hasProperty(GroundUnit.META) ? state.getValue(GroundUnit.META) : 0, source, pos, restoredBlocks);
        }
    }

    /**
     * Tile entity data written by the 1.12.2 ports (Kai-Z 1.12.2 branch, C-TREC 1.8.0-rc.x): their TASC distance /
     * correction units and train protection change blocks have no "version" (the 1.7.10 version 0 -> 1 migration
     * subtracted 2 m / forced ATACS; the 1.12.2 data already has the current meaning), so they are marked version 1.
     */
    public static void fixTileData(CompoundTag t, BlockState state, String source) {
        if (!"1.12.2".equals(source) || !state.hasProperty(GroundUnit.META) || t.contains("version")) return;
        int meta = state.getValue(GroundUnit.META);
        if (meta == 4 || meta == 6 || meta == 14) {
            t.putByte("version", (byte) 1);
        }
    }

    // ------------------------------------------------------------------ items

    private static Item item(int kind) {
        return switch (kind) {
            case GROUND_UNIT -> ATSAssistBlock.itemGroundUnit;
            case IFTTT -> ATSAssistBlock.itemIFTTT;
            case STATION_ANNOUNCE -> ATSAssistBlock.itemStationAnnounce;
            case TP_SELECTOR -> ATSAssistItem.itemTrainProtectionSelector;
            default -> ATSAssistItem.itemDataMapEditor;
        };
    }

    /** RTM item restorer: an ATSAssistMod item for a placeholder stack, or null */
    public static ItemStack restoreStack(ItemStack stack) {
        if (stack.isEmpty() || !stack.hasTag() || !PLACEHOLDER_ITEM.equals(BuiltInRegistries.ITEM.getKey(stack.getItem()))) return null;
        CompoundTag legacy = stack.getTag().getCompound("Legacy");
        Integer kind = ITEMS.get(legacy.getString("Name"));
        if (kind == null) return null;
        int meta = kind == GROUND_UNIT || kind == IFTTT || kind == STATION_ANNOUNCE ? legacy.getInt("Meta") : 0;
        ItemStack out = ItemUtil.create(item(kind), stack.getCount(), meta);
        if (legacy.contains("Tag", Tag.TAG_COMPOUND)) {
            CompoundTag tag = legacy.getCompound("Tag").copy();
            if (out.hasTag()) tag.merge(out.getTag());
            out.setTag(tag);
        }
        return out;
    }
}
