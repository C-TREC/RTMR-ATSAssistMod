package jp.kaiz.atsassistmod;

import jp.kaiz.atsassistmod.compat.LegacyRestore;
import jp.kaiz.atsassistmod.event.ATSAssistEventHandler;
import tw.com.c_trec.rtmr.compat.net.SimpleNetworkWrapper;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * 1.7.10 {@code @Mod(modid = "ATSAssistMod")}. The Forge phases run in order inside onInitialize: preInit (blocks,
 * items, proxy preInit) then init (network, tile entities, proxy init, tick handler). The client part of the proxy
 * (key / render / event handlers) is {@link ClientProxy#onInitializeClient}. Called by the loader glue: the Fabric
 * "main" entrypoint (jp.kaiz.atsassistmod.fabric) / the Forge mod's construct work (jp.kaiz.atsassistmod.forge).
 */
public class ATSAssistCore {
    //変更するとブロック消える
    /** the 1.7.10 mod id: network channel name ("atsassistmod:main"), GUI handler key, legacy registry prefix */
    public static final String MODID = "ATSAssistMod";
    /** the Fabric mod id / 1.20.4 registry namespace (1.12.2 port: "atsassistmod") */
    public static final String DOMAIN = "atsassistmod";

    public static final String VERSION = "1.8.0-rc.2";

    public static ATSAssistCore INSTANCE;

    public static final Logger LOGGER = LogManager.getLogger("ATSAssistMod");

    private static int guiId = 0;
    public static final int guiId_GroundUnit;
    public static final int guiId_StationAnnounce;
    public static final int guiId_TrainProtectionSelector;
    public static final int guiId_IFTTT;
    public static final int guiId_DataMapEditor;

    /** the 1.7.10 SidedProxy: the client entrypoint replaces it with {@link ClientProxy} */
    public static CommonProxy proxy = new CommonProxy();

    public static final SimpleNetworkWrapper NETWORK_WRAPPER = new SimpleNetworkWrapper(MODID);

    public void onInitialize() {
        INSTANCE = this;
        this.preInit();
        this.init();
    }

    //preInit init postInitの順
    public void init() {
        new ATSAssistNetwork().init();

        //proxy噛まさなくてもいいかも
        proxy.registerTileEntity();
        proxy.init();
        new ATSAssistEventHandler().register();

        // old worlds converted by the RTM port: ATSAssistMod blocks kept as placeholders are restored
        LegacyRestore.init();
    }

    public void preInit() {
        System.out.println("[ATSAssist]Loading...");

        //Block登録
        new ATSAssistBlock().preInit();

        //Item登録
        new ATSAssistItem().preInit();

        CreativeTabATSAssist.register();

        proxy.preInit();
    }

    static {
        guiId_GroundUnit = guiId++;
        guiId_StationAnnounce = guiId++;
        guiId_TrainProtectionSelector = guiId++;
        guiId_IFTTT = guiId++;
        guiId_DataMapEditor = guiId++;
    }
}
