package jp.kaiz.atsassistmod.network;

import io.netty.buffer.ByteBuf;
import jp.kaiz.atsassistmod.controller.TrainControllerManager;
import tw.com.c_trec.rtmr.compat.net.IMessage;
import tw.com.c_trec.rtmr.compat.net.IMessageHandler;
import tw.com.c_trec.rtmr.compat.net.MessageContext;
import jp.ngt.rtm.entity.train.EntityTrainBase;

public class PacketSetNotchController implements IMessage, IMessageHandler<PacketSetNotchController, IMessage> {

    private byte notch;

    public PacketSetNotchController() {
    }

    public PacketSetNotchController(byte notch) {
        this.notch = notch;
    }

    @Override
    public void toBytes(ByteBuf buffer) {
        buffer.writeByte(this.notch);
    }

    @Override
    public void fromBytes(ByteBuf buffer) {
        this.notch = buffer.readByte();
    }

    @Override
    public IMessage onMessage(PacketSetNotchController message, MessageContext ctx) {
        PacketThreads.server(ctx, player -> {
            if (player.isPassenger() && player.getVehicle() instanceof EntityTrainBase) {
                EntityTrainBase train = (EntityTrainBase) player.getVehicle();
                if (train.isControlCar()) {
                    TrainControllerManager.getTrainController(train).setControllerNotch(message.notch);
                }
            }
        });
        return null;
    }
}
