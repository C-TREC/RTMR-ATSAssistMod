package jp.kaiz.atsassistmod.network;

import jp.ngt.rtm.entity.train.EntityTrainBase;
import net.minecraft.world.entity.player.Player;

public class ATSAssistAPIHandlerServer {
    public static final ATSAssistAPIHandlerServer INSTANCE = new ATSAssistAPIHandlerServer();

    private ATSAssistAPIHandlerServer() {
    }

    public void onUseAPI(Player player, byte notch) {
        EntityTrainBase train = this.getRidingTrain(player);
        if (train != null) {
            train.setNotch(notch);
        }
    }

    public void onUseAPI(EntityTrainBase entityID, byte notch) {
        if (entityID != null) {
            entityID.setNotch(notch);
        }
    }


    private EntityTrainBase getRidingTrain(Player player) {
        return player.isPassenger() && player.getVehicle() instanceof EntityTrainBase ? (EntityTrainBase) player.getVehicle() : null;
    }
}
