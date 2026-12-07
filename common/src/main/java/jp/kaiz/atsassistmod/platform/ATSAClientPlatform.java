package jp.kaiz.atsassistmod.platform;

import dev.architectury.injectables.annotations.ExpectPlatform;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

import java.util.function.Consumer;

/**
 * Client hooks the Architectury API does not offer with the 1.20.4 Fabric timing; implemented per loader
 * (jp.kaiz.atsassistmod.platform.fabric / .forge ATSAClientPlatformImpl).
 */
@Environment(EnvType.CLIENT)
public final class ATSAClientPlatform {
    private ATSAClientPlatform() {
    }

    /**
     * At the start of the client tick, before the RTM port consumes its keys there (Architectury CLIENT_PRE).
     * Fabric: a START_CLIENT_TICK phase before the default one; Forge: TickEvent.ClientTickEvent START, priority HIGH.
     */
    @ExpectPlatform
    public static void registerClientTickStartBeforeRtm(Consumer<Minecraft> listener) {
        throw new AssertionError();
    }

    /** Drawn with the in-game HUD. Fabric: HudRenderCallback; Forge: see the Forge implementation. */
    @ExpectPlatform
    public static void registerHud(Consumer<GuiGraphics> listener) {
        throw new AssertionError();
    }
}
