package jp.kaiz.atsassistmod.platform.forge;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.EventPriority;

import java.util.function.Consumer;

/** Forge side of {@link jp.kaiz.atsassistmod.platform.ATSAClientPlatform} */
@OnlyIn(Dist.CLIENT)
public final class ATSAClientPlatformImpl {
    private ATSAClientPlatformImpl() {
    }

    /**
     * Architectury's CLIENT_PRE (where RTM consumes its keys) is TickEvent.ClientTickEvent START at the default
     * priority: this listener runs before it (Fabric: a START_CLIENT_TICK phase before the default one)
     */
    public static void registerClientTickStartBeforeRtm(Consumer<Minecraft> listener) {
        MinecraftForge.EVENT_BUS.addListener(EventPriority.HIGH, (TickEvent.ClientTickEvent e) -> {
            if (e.phase == TickEvent.Phase.START) {
                listener.accept(Minecraft.getInstance());
            }
        });
    }

    /**
     * Fabric HudRenderCallback = the end of Gui#render (after the whole HUD, not with F1). ForgeGui#render draws the
     * overlay list instead of Gui#render; its end is RenderGuiEvent.Post.
     */
    public static void registerHud(Consumer<GuiGraphics> listener) {
        MinecraftForge.EVENT_BUS.addListener((RenderGuiEvent.Post e) -> listener.accept(e.getGuiGraphics()));
    }
}
