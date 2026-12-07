package jp.kaiz.atsassistmod;

import jp.kaiz.atsassistmod.block.tileentity.TileEntityGroundUnit;
import jp.kaiz.atsassistmod.block.tileentity.TileEntityIFTTT;
import jp.kaiz.atsassistmod.network.PacketPlaySounds;
import jp.kaiz.atsassistmod.network.PacketPlaySoundsEntity;
import tw.com.c_trec.rtmr.platform.RtmRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.BiFunction;

public class CommonProxy {
    /** tile entity class -> its 1.20.4 type (1.7.10 GameRegistry.registerTileEntity(class, key)) */
    public static final Map<Class<? extends BlockEntity>, BlockEntityType<?>> TILE_TYPES = new LinkedHashMap<>();
    /** 1.7.10 tile entity key ("TileGU_None") -> class, for old-world data */
    public static final Map<String, Class<? extends BlockEntity>> LEGACY_TILE_KEYS = new LinkedHashMap<>();

    @SuppressWarnings("unchecked")
    public static <T extends BlockEntity> BlockEntityType<T> typeOf(Class<T> clazz) {
        BlockEntityType<?> type = TILE_TYPES.get(clazz);
        if (type == null) {
            throw new IllegalStateException("tile entity type not registered: " + clazz.getName());
        }
        return (BlockEntityType<T>) type;
    }

    /*
     * TileEntityのserver側登録メソッド。
     * 1.20.4 ids: "atsassistmod:" + the 1.7.10 key in lower case (the 1.12.2 port's minecraft:tilegu_none etc.)
     */
    public void registerTileEntity() {
        Block gu = ATSAssistBlock.blockGroundUnit;
        register(TileEntityGroundUnit.None.class, TileEntityGroundUnit.None::new, "TileGU_None", gu);

        register(TileEntityGroundUnit.ATCSpeedLimitNotice.class, TileEntityGroundUnit.ATCSpeedLimitNotice::new, "TileGU_ATC_SpeedLimit_Notice", gu);

        register(TileEntityGroundUnit.ATCSpeedLimitCancel.class, TileEntityGroundUnit.ATCSpeedLimitCancel::new, "TileGU_ATC_SpeedLimit_Cancel", gu);

        register(TileEntityGroundUnit.ATCSpeedLimitReset.class, TileEntityGroundUnit.ATCSpeedLimitReset::new, "TileGU_ATC_SpeedLimit_Reset", gu);

        register(TileEntityGroundUnit.TASCStopPositionNotice.class, TileEntityGroundUnit.TASCStopPositionNotice::new, "TileGU_TASC_StopPosition_Notice", gu);

        register(TileEntityGroundUnit.TASCDisable.class, TileEntityGroundUnit.TASCDisable::new, "TileGU_TASC_Cancel", gu);

        register(TileEntityGroundUnit.TASCStopPositionCorrection.class, TileEntityGroundUnit.TASCStopPositionCorrection::new, "TileGU_TASC_StopPosition_Correction", gu);

        register(TileEntityGroundUnit.TASCStopPosition.class, TileEntityGroundUnit.TASCStopPosition::new, "TileGU_TASC_StopPosition", gu);

        register(TileEntityGroundUnit.ATODepartureSignal.class, TileEntityGroundUnit.ATODepartureSignal::new, "TileGU_ATO_Departure_Signal", gu);

        register(TileEntityGroundUnit.ATODisable.class, TileEntityGroundUnit.ATODisable::new, "TileGU_ATO_Cancel", gu);

        register(TileEntityGroundUnit.ATOChangeSpeed.class, TileEntityGroundUnit.ATOChangeSpeed::new, "TileGU_ATO_Change_Speed", gu);

        register(TileEntityGroundUnit.TrainStateSet.class, TileEntityGroundUnit.TrainStateSet::new, "TileGU_TrainState", gu);

        register(TileEntityGroundUnit.ChangeTrainProtection.class, TileEntityGroundUnit.ChangeTrainProtection::new, "TileGU_ATACS_Enable", gu);

        register(TileEntityGroundUnit.ATACSDisable.class, TileEntityGroundUnit.ATACSDisable::new, "TileGU_ATACS_Disable", gu);

        register(TileEntityIFTTT.class, TileEntityIFTTT::new, "TileATSA_IFTTT", ATSAssistBlock.blockIFTTT);
    }

    private static <T extends BlockEntity> void register(Class<T> clazz, BiFunction<BlockPos, BlockState, T> factory, String key, Block block) {
        // FabricBlockEntityTypeBuilder#build = BlockEntityType.Builder#build(null)
        BlockEntityType<T> type = BlockEntityType.Builder.of(factory::apply, block).build(null);
        RtmRegistry.register(Registries.BLOCK_ENTITY_TYPE, new ResourceLocation(ATSAssistCore.DOMAIN, key.toLowerCase(Locale.ROOT)), type);
        TILE_TYPES.put(clazz, type);
        LEGACY_TILE_KEYS.put(key, clazz);
    }

    public void preInit() {
    }

    public void init() {
    }

    public Level getWorld() {
        return null;
    }

    public Player getPlayer() {
        return null;
    }

    public Object getMinecraft() {
        return null;
    }

    public void playSounds(BlockEntity tile, List<int[]> posList, List<Object> orderList, float volume) {
        ATSAssistCore.NETWORK_WRAPPER.sendToAll(new PacketPlaySounds(tile, posList, orderList, volume));
    }

    public void playSounds(Entity entity, List<Object> orderList, float volume) {
        ATSAssistCore.NETWORK_WRAPPER.sendToAll(new PacketPlaySoundsEntity(entity, orderList, volume));
    }
}
