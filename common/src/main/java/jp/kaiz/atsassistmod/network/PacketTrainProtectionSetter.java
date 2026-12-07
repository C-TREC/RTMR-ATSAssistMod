package jp.kaiz.atsassistmod.network;

import tw.com.c_trec.rtmr.compat.net.IMessage;
import tw.com.c_trec.rtmr.compat.net.IMessageHandler;
import tw.com.c_trec.rtmr.compat.net.MessageContext;
import io.netty.buffer.ByteBuf;
import jp.kaiz.atsassistmod.controller.TrainControllerManager;
import jp.kaiz.atsassistmod.controller.trainprotection.TrainProtectionType;
import jp.ngt.rtm.entity.train.EntityTrainBase;

public class PacketTrainProtectionSetter implements IMessage, IMessageHandler<PacketTrainProtectionSetter, IMessage> {
    private TrainProtectionType type;

    public PacketTrainProtectionSetter() {
    }

    public PacketTrainProtectionSetter(TrainProtectionType type) {
        this.type = type;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        this.type = TrainProtectionType.getType(buf.readInt());
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeInt(this.type.id);
    }

    @Override
    public IMessage onMessage(PacketTrainProtectionSetter message, MessageContext ctx) {
        PacketThreads.server(ctx, player -> {
            // 1.7.10: (EntityTrainBase) ridingEntity; not riding a train threw ClassCastException (no effect)
            if (player.getVehicle() == null || player.getVehicle() instanceof EntityTrainBase) {
                TrainControllerManager.getTrainController((EntityTrainBase) player.getVehicle()).setTrainProtection(message.type);
            }
        });
        return null;
    }
}
