package jp.kaiz.atsassistmod.forge;

import dev.architectury.platform.forge.EventBuses;
import jp.kaiz.atsassistmod.ATSAssistCore;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.ModContainer;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLConstructModEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

/**
 * The Forge mod. As RTM's Forge glue (tw.com.c_trec.rtmr.forge.RTMForge): the constructor (an FML worker thread) only
 * wires the mod bus; the mod's init (the Fabric "main" entrypoint {@link ATSAssistCore#onInitialize}, then on the
 * client the "client" one) runs as FMLConstructModEvent work on the main thread, after every mod is constructed and
 * after RTM's own init (mods.toml ordering AFTER rtm). ATSAssistMod registers its blocks / items / block entity types
 * at once and uses them right away (1.7.10 GameRegistry in preInit, the 1.20.4 port's Registry#register), so the
 * registries are opened for its init as RTM does for its own ({@link ForgeRegistryAccess}).
 */
@Mod(ATSAssistCore.DOMAIN)
public final class ATSAssistForge {
    public ATSAssistForge() {
        EventBuses.registerModEventBus(ATSAssistCore.DOMAIN, FMLJavaModLoadingContext.get().getModEventBus());
        ModContainer container = ModLoadingContext.get().getActiveContainer();
        FMLJavaModLoadingContext.get().getModEventBus().addListener((FMLConstructModEvent e) -> e.enqueueWork(() -> {
            ModLoadingContext.get().setActiveContainer(container);
            try {
                init();
            } finally {
                ModLoadingContext.get().setActiveContainer(null);
            }
        }));
    }

    private static void init() {
        Runnable closeRegistries = ForgeRegistryAccess.openRegistries();
        try {
            new ATSAssistCore().onInitialize();
        } catch (Throwable t) {
            ATSAssistCore.LOGGER.error("ATSAssistMod init failed", t);
            throw t;
        } finally {
            closeRegistries.run();
        }
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> ATSAssistForgeClient::init);
    }
}
