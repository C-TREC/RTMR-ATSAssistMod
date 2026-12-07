package jp.kaiz.atsassistmod;

import jp.kaiz.atsassistmod.block.tileentity.TileEntityCustom;
import jp.kaiz.atsassistmod.event.ATSAssistEventHandlerClient;
import jp.kaiz.atsassistmod.event.ATSAssistKeyHandler;
import jp.kaiz.atsassistmod.render.TileEntityBeamRenderer;
import jp.kaiz.atsassistmod.sound.ATSAMovingSoundEntity;
import jp.kaiz.atsassistmod.sound.ATSAMovingSoundTileEntity;
import jp.ngt.ngtlib.io.ResourceLocationCustom;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import org.apache.commons.lang3.math.NumberUtils;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * the 1.7.10 client proxy; {@link #onInitializeClient} is run by the loader glue's client init (Fabric "client"
 * entrypoint / Forge construct work), it installs itself as {@link ATSAssistCore#proxy}
 */
@Environment(EnvType.CLIENT)
public class ClientProxy extends CommonProxy {

    public void onInitializeClient() {
        ATSAssistCore.proxy = this;
        // the Forge preInit / init client parts (the common parts ran in ATSAssistCore#onInitialize)
        this.preInit();
        this.init();
    }

    @Override
    public void preInit() {
        ATSAssistEventHandlerClient handler = new ATSAssistEventHandlerClient(Minecraft.getInstance());
        handler.register();
        new ATSAssistKeyHandler().register();
    }

    @Override
    @SuppressWarnings({"unchecked", "rawtypes"})
    public void init() {
        // 1.7.10 bindTileEntitySpecialRenderer(TileEntityCustom.class, ...): every subclass (ground units, IFTTT)
        for (java.util.Map.Entry<Class<? extends BlockEntity>, BlockEntityType<?>> e : TILE_TYPES.entrySet()) {
            if (TileEntityCustom.class.isAssignableFrom(e.getKey())) {
                // (Architectury: Fabric BlockEntityRendererRegistry, Forge EntityRenderersEvent.RegisterRenderers)
                dev.architectury.registry.client.rendering.BlockEntityRendererRegistry.register((BlockEntityType) e.getValue(), ctx -> new TileEntityBeamRenderer());
            }
        }
        // 1.7.10 ItemBlockWithMetadata: the ground unit item shows the icon of its damage (item model overrides)
        // (Architectury: Fabric = FabricModelPredicateProviderRegistry, Forge = ItemProperties#register)
        dev.architectury.registry.item.ItemPropertiesRegistry.register(ATSAssistBlock.itemGroundUnit,
                new ResourceLocation(ATSAssistCore.DOMAIN, "meta"), (stack, level, entity, seed) -> jp.ngt.ngtlib.item.ItemUtil.getMetadata(stack) / 16.0F);
    }

    @Override
    public Level getWorld() {
        return this.getMinecraft().level;
    }

    @Override
    public Player getPlayer() {
        return this.getMinecraft().player;
    }

    @Override
    public Minecraft getMinecraft() {
        return Minecraft.getInstance();
    }

    /** 1.7.10 SoundHandler#isSoundPlaying, asked on the client thread (the sequence threads only wait) */
    private static boolean isSoundPlaying(SoundInstance sound) {
        Minecraft mc = Minecraft.getInstance();
        SoundManager soundHandler = mc.getSoundManager();
        return mc.submit(() -> soundHandler.isActive(sound)).join();
    }

    @Override
    public void playSounds(BlockEntity tile, List<int[]> posList, List<Object> orderList, float volume) {
        new Thread(() -> {
            orderList.stream().filter(Objects::nonNull).map(Object::toString).forEach(order -> {
                try {
                    if (order.contains(":")) {
                        String[] domainPath = order.split(":");
                        ResourceLocation src = new ResourceLocationCustom(domainPath[0], domainPath[1]);

                        List<SoundInstance> trackList = posList.stream()
                                .filter(Objects::nonNull)
                                .map(pos -> new ATSAMovingSoundTileEntity(tile, pos, src, false, volume))
                                .collect(Collectors.toList());
                        ATSAssistEventHandlerClient.soundList.addAll(trackList);
                        Thread.sleep(50L);
                        while (isSoundPlaying(trackList.get(0))) {
                            Thread.sleep(50L);
                        }
                    } else if (NumberUtils.isNumber(order)) {
                        Thread.sleep((long) (1000L * Double.parseDouble(order)));
                    }
                } catch (Throwable e) {
                    e.printStackTrace();
                }
            });
        }).start();
    }

    @Override
    public void playSounds(Entity entity, List<Object> orderList, float volume) {
        new Thread(() -> {
            orderList.stream().filter(Objects::nonNull).map(Object::toString).forEach(order -> {
                try {
                    if (order.contains(":")) {
                        String[] domainPath = order.split(":");
                        ResourceLocation src = new ResourceLocationCustom(domainPath[0], domainPath[1]);

                        SoundInstance track = new ATSAMovingSoundEntity(entity, src, false, volume);
                        ATSAssistEventHandlerClient.soundList.add(track);
                        Thread.sleep(50L);
                        while (isSoundPlaying(track)) {
                            Thread.sleep(50L);
                        }
                    } else if (NumberUtils.isNumber(order)) {
                        Thread.sleep((long) (1000L * Double.parseDouble(order)));
                    }
                } catch (Throwable e) {
                    e.printStackTrace();
                }
            });
        }).start();
    }
}
