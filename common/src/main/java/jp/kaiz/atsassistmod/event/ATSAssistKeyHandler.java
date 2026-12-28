package jp.kaiz.atsassistmod.event;

import jp.kaiz.atsassistmod.ATSAssistCore;
import jp.kaiz.atsassistmod.network.PacketEmergencyBrake;
import jp.ngt.rtm.event.RTMKeyHandlerClient;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import jp.kaiz.atsassistmod.platform.ATSAClientPlatform;

/**
 * Takes the EB key press before RTM:Reborn does. RTM:Reborn consumes its keys at the client tick start (Architectury
 * CLIENT_PRE); this handler runs before it (Fabric: an earlier START_CLIENT_TICK phase; Forge: a higher ClientTickEvent
 * priority).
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
