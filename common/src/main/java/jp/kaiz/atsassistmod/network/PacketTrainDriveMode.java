package jp.kaiz.atsassistmod.network;

import tw.com.c_trec.rtmr.compat.net.IMessage;
import tw.com.c_trec.rtmr.compat.net.IMessageHandler;
import tw.com.c_trec.rtmr.compat.net.MessageContext;
import io.netty.buffer.ByteBuf;
import jp.kaiz.atsassistmod.controller.TrainController;
import jp.kaiz.atsassistmod.controller.TrainControllerManager;
import jp.ngt.rtm.entity.train.EntityTrainBase;

public class PacketTrainDriveMode implements IMessage, IMessageHandler<PacketTrainDriveMode, IMessage> {
    private int mode;

    public PacketTrainDriveMode() {
    }

    public PacketTrainDriveMode(int driveMode) {
        //0手動
        //1TASC
        //2TASC/ATO
        this.mode = driveMode;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        this.mode = buf.readInt();
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeInt(this.mode);
    }

    @Override
    public IMessage onMessage(PacketTrainDriveMode message, MessageContext ctx) {
        PacketThreads.server(ctx, player -> {
        if (player.isPassenger() && player.getVehicle() instanceof EntityTrainBase) {
            EntityTrainBase train = (EntityTrainBase) player.getVehicle();
            TrainController tc = TrainControllerManager.getTrainController(train);
            if (train.isControlCar()) {
                switch (message.mode) {
                    case 0:
                        tc.disableATO();
                        tc.tascController.disable();
                        break;
                    case 1:
                        tc.disableATO();
                        break;
                    case 2:
                        break;
                }
            }
        }
        });
        return null;
    }
}