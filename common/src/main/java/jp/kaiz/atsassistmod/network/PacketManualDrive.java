package jp.kaiz.atsassistmod.network;

import io.netty.buffer.ByteBuf;
import jp.kaiz.atsassistmod.controller.TrainControllerManager;
import tw.com.c_trec.rtmr.compat.net.IMessage;
import tw.com.c_trec.rtmr.compat.net.IMessageHandler;
import tw.com.c_trec.rtmr.compat.net.MessageContext;
import jp.ngt.rtm.entity.train.EntityTrainBase;
import net.minecraft.world.entity.Entity;

public class PacketManualDrive implements IMessage, IMessageHandler<PacketManualDrive, IMessage> {
    private boolean manualDrive;

    public PacketManualDrive() {
    }

    public PacketManualDrive(boolean manualDrive) {
        this.manualDrive = manualDrive;
    }

    @Override
    public void fromBytes(ByteBuf byteBuf) {
        this.manualDrive = byteBuf.readBoolean();
    }

    @Override
    public void toBytes(ByteBuf byteBuf) {
        byteBuf.writeBoolean(this.manualDrive);
    }

    @Override
    public IMessage onMessage(PacketManualDrive message, MessageContext ctx) {
        PacketThreads.server(ctx, player -> {
            Entity entity = player.getVehicle();
            if (player.isPassenger() && entity instanceof EntityTrainBase && ((EntityTrainBase) entity).isControlCar()) {
                TrainControllerManager.getTrainController((EntityTrainBase) entity).setManualDrive(message.manualDrive);
            }
        });
        return null;
    }
}
