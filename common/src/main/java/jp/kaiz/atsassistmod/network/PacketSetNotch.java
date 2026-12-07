package jp.kaiz.atsassistmod.network;

import io.netty.buffer.ByteBuf;
import tw.com.c_trec.rtmr.compat.net.IMessage;
import tw.com.c_trec.rtmr.compat.net.IMessageHandler;
import tw.com.c_trec.rtmr.compat.net.MessageContext;
import jp.ngt.rtm.entity.train.EntityTrainBase;
import net.minecraft.world.level.Level;

public class PacketSetNotch implements IMessage, IMessageHandler<PacketSetNotch, IMessage> {
    private int entityID;
    private byte notch;
    private int type;

    public PacketSetNotch() {
    }

    public PacketSetNotch(byte notch) {
        this.notch = notch;
        this.type = PacketCause.PLAYER.id;
    }

    public PacketSetNotch(EntityTrainBase train, byte notch) {
        this.entityID = train.getId();
        this.notch = notch;
        this.type = PacketCause.ENTITY_ID.id;
    }

    @Override
    public void toBytes(ByteBuf buffer) {
        buffer.writeInt(this.type);
        if (this.type == PacketCause.PLAYER.id) {
            buffer.writeByte(this.notch);
        } else if (this.type == PacketCause.ENTITY_ID.id) {
            buffer.writeInt(this.entityID);
            buffer.writeByte(this.notch);
        }
    }

    @Override
    public void fromBytes(ByteBuf buffer) {
        this.type = buffer.readInt();
        if (this.type == PacketCause.PLAYER.id) {
            this.notch = buffer.readByte();
        } else if (this.type == PacketCause.ENTITY_ID.id) {
            this.entityID = buffer.readInt();
            this.notch = buffer.readByte();
        }
    }

    @Override
    public IMessage onMessage(PacketSetNotch message, MessageContext ctx) {
        PacketThreads.server(ctx, player -> {
            Level world = player.level();
            if (message.type == PacketCause.PLAYER.id) {
                ATSAssistAPIHandlerServer.INSTANCE.onUseAPI(player, message.notch);
            } else if (message.type == PacketCause.ENTITY_ID.id) {
                EntityTrainBase entity = (EntityTrainBase) world.getEntity(message.entityID);
                ATSAssistAPIHandlerServer.INSTANCE.onUseAPI(entity, message.notch);
            }
        });
        return null;
    }
}
