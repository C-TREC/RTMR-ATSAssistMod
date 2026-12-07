package jp.kaiz.atsassistmod.platform.fabric;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.event.Event;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;

import java.util.function.Consumer;

/** Fabric side of {@link jp.kaiz.atsassistmod.platform.ATSAClientPlatform}: the 1.20.4 port's Fabric API calls */
@Environment(EnvType.CLIENT)
public final class ATSAClientPlatformImpl {
    private static final ResourceLocation BEFORE_RTM = new ResourceLocation("atsassistmod", "before_rtm_keys");
    private static boolean phaseOrdered;

    private ATSAClientPlatformImpl() {
    }

    public static void registerClientTickStartBeforeRtm(Consumer<Minecraft> listener) {
        // Architectury's CLIENT_PRE (RTM's key handler) runs in the default phase of START_CLIENT_TICK
        if (!phaseOrdered) {
            phaseOrdered = true;
            ClientTickEvents.START_CLIENT_TICK.addPhaseOrdering(BEFORE_RTM, Event.DEFAULT_PHASE);
        }
        ClientTickEvents.START_CLIENT_TICK.register(BEFORE_RTM, listener::accept);
    }

    public static void registerHud(Consumer<GuiGraphics> listener) {
        HudRenderCallback.EVENT.register((graphics, partialTick) -> listener.accept(graphics));
    }
}
