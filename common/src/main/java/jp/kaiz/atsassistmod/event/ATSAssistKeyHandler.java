package jp.kaiz.atsassistmod.event;

import jp.kaiz.atsassistmod.ATSAssistCore;
import jp.kaiz.atsassistmod.network.PacketEmergencyBrake;
import jp.ngt.rtm.event.RTMKeyHandlerClient;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import jp.kaiz.atsassistmod.platform.ATSAClientPlatform;

/**
 * 1.7.10: InputEvent.KeyInputEvent handler consuming RTM's EB key (KeyBinding#isPressed). It was registered in
 * preInit, before RTM's own key handler (registered in RTM's init), so it consumed the EB press first and RTM's EB
 * branch did not see it. The RTM port consumes its keys at the client tick start (Architectury CLIENT_PRE); this
 * handler runs before it (Fabric: an earlier START_CLIENT_TICK phase; Forge: a higher ClientTickEvent priority), which
 * keeps that order.
 */
@Environment(EnvType.CLIENT)
public class ATSAssistKeyHandler {
    public void register() {
        ATSAClientPlatform.registerClientTickStartBeforeRtm(mc -> {
            if (mc.player != null && mc.level != null && mc.screen == null) {
                this.onKeyDown();
            }
        });
    }

    public void onKeyDown() {
        if (RTMKeyHandlerClient.KEY_EB.consumeClick()) {
            ATSAssistCore.NETWORK_WRAPPER.sendToServer(new PacketEmergencyBrake());
        }
    }
}
