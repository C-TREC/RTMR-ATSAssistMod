package jp.kaiz.atsassistmod.network;

import io.netty.buffer.ByteBuf;
import jp.kaiz.atsassistmod.controller.TrainControllerManager;
import tw.com.c_trec.rtmr.compat.net.IMessage;
import tw.com.c_trec.rtmr.compat.net.IMessageHandler;
import tw.com.c_trec.rtmr.compat.net.MessageContext;
import jp.ngt.rtm.entity.train.EntityTrainBase;
import net.minecraft.world.entity.Entity;

public class PacketEmergencyBrake implements IMessage, IMessageHandler<PacketEmergencyBrake, IMessage> {

    public PacketEmergencyBrake() {
    }

    @Override
    public void fromBytes(ByteBuf buf) {
    }

    @Override
    public void toBytes(ByteBuf buf) {
    }

    @Override
    public IMessage onMessage(PacketEmergencyBrake message, MessageContext ctx) {
        PacketThreads.server(ctx, player -> {
            Entity entity = player.getVehicle();
            if (player.isPassenger() && entity instanceof EntityTrainBase && ((EntityTrainBase) entity).isControlCar()) {
                TrainControllerManager.getTrainController((EntityTrainBase) entity).setEB();
            }
        });
        return null;
    }
}
