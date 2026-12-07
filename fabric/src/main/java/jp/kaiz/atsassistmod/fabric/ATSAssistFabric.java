package jp.kaiz.atsassistmod.fabric;

import jp.kaiz.atsassistmod.ATSAssistCore;
import net.fabricmc.api.ModInitializer;

/** Fabric "main" entrypoint: {@link ATSAssistCore#onInitialize} (the 1.20.4 port's main entrypoint) */
public class ATSAssistFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        new ATSAssistCore().onInitialize();
    }
}
