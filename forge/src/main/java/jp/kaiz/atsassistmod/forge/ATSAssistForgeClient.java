package jp.kaiz.atsassistmod.forge;

import jp.kaiz.atsassistmod.ClientProxy;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/** the client part of {@link ATSAssistForge}: the Fabric "client" entrypoint ({@link ClientProxy#onInitializeClient}) */
@OnlyIn(Dist.CLIENT)
public final class ATSAssistForgeClient {
    private ATSAssistForgeClient() {
    }

    static void init() {
        new ClientProxy().onInitializeClient();
    }
}
