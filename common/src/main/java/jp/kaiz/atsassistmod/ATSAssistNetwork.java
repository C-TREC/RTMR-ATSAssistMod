package jp.kaiz.atsassistmod;

import jp.kaiz.atsassistmod.gui.ATSAssistGUIHandler;
import jp.kaiz.atsassistmod.network.*;
import tw.com.c_trec.rtmr.compat.gui.LegacyGuiHandler;
import net.fabricmc.api.EnvType;

import static jp.kaiz.atsassistmod.ATSAssistCore.NETWORK_WRAPPER;

/** same discriminators and directions as 1.7.10 (channel "atsassistmod:main" of the RTM port's SimpleNetworkWrapper) */
public class ATSAssistNetwork {
    public void init() {
        NETWORK_WRAPPER.registerMessage(PacketSetNotch.class, PacketSetNotch.class, 0, EnvType.SERVER);
        NETWORK_WRAPPER.registerMessage(PacketSetNotchController.class, PacketSetNotchController.class, 1, EnvType.SERVER);
        NETWORK_WRAPPER.registerMessage(PacketSetTrainState.class, PacketSetTrainState.class, 2, EnvType.SERVER);
        NETWORK_WRAPPER.registerMessage(PacketEmergencyBrake.class, PacketEmergencyBrake.class, 3, EnvType.SERVER);

        NETWORK_WRAPPER.registerMessage(PacketGroundUnitTileInit.class, PacketGroundUnitTileInit.class, 10, EnvType.SERVER);
        NETWORK_WRAPPER.registerMessage(PacketGroundUnitTileInit.class, PacketGroundUnitTileInit.class, 11, EnvType.CLIENT);
        NETWORK_WRAPPER.registerMessage(PacketGroundUnitTile.class, PacketGroundUnitTile.class, 12, EnvType.SERVER);

        NETWORK_WRAPPER.registerMessage(PacketTrainControllerToClient.class, PacketTrainControllerToClient.class, 20, EnvType.CLIENT);
        NETWORK_WRAPPER.registerMessage(PacketTrainProtectionSetter.class, PacketTrainProtectionSetter.class, 21, EnvType.SERVER);
        NETWORK_WRAPPER.registerMessage(PacketTrainDriveMode.class, PacketTrainDriveMode.class, 22, EnvType.SERVER);
        NETWORK_WRAPPER.registerMessage(PacketManualDrive.class, PacketManualDrive.class, 23, EnvType.SERVER);

        NETWORK_WRAPPER.registerMessage(PacketIFTTT.class, PacketIFTTT.class, 30, EnvType.SERVER);
        NETWORK_WRAPPER.registerMessage(PacketPlaySoundIFTTT.class, PacketPlaySoundIFTTT.class, 32, EnvType.CLIENT);

        NETWORK_WRAPPER.registerMessage(PacketPlaySounds.class, PacketPlaySounds.class, 40, EnvType.CLIENT);
        NETWORK_WRAPPER.registerMessage(PacketPlaySoundsEntity.class, PacketPlaySoundsEntity.class, 41, EnvType.CLIENT);

        NETWORK_WRAPPER.registerMessage(PacketFormationSync.class, PacketFormationSync.class, 90, EnvType.SERVER);
        NETWORK_WRAPPER.registerMessage(PacketFormationSync.class, PacketFormationSync.class, 91, EnvType.CLIENT);

        LegacyGuiHandler.registerGuiHandler(ATSAssistCore.MODID, new ATSAssistGUIHandler());
    }
}
