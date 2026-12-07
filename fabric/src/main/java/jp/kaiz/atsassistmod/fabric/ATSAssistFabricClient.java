package jp.kaiz.atsassistmod.fabric;

import jp.kaiz.atsassistmod.ClientProxy;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

/** Fabric "client" entrypoint: {@link ClientProxy#onInitializeClient} (the 1.20.4 port's client entrypoint) */
@Environment(EnvType.CLIENT)
public class ATSAssistFabricClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        new ClientProxy().onInitializeClient();
    }
}
