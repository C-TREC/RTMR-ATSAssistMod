package jp.kaiz.atsassistmod.network;

import io.netty.buffer.ByteBuf;
import tw.com.c_trec.rtmr.compat.net.IMessage;
import tw.com.c_trec.rtmr.compat.net.IMessageHandler;
import tw.com.c_trec.rtmr.compat.net.MessageContext;
import jp.ngt.rtm.entity.train.EntityTrainBase;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;

public class PacketSetTrainState implements IMessage, IMessageHandler<PacketSetTrainState, IMessage> {
    private int id, entityID;
    private byte states;
    private int cause;


    public PacketSetTrainState() {
    }

    public PacketSetTrainState(int id, byte states) {
        this.cause = PacketCause.PLAYER.id;
        this.id = id;
        this.states = states;
    }

    public PacketSetTrainState(int entityID, int id, byte states) {
        this.cause = PacketCause.ENTITY_ID.id;
        this.entityID = entityID;
        this.id = id;
        this.states = states;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        this.cause = buf.readInt();
        if (this.cause == PacketCause.PLAYER.id) {
            this.id = buf.readInt();
            this.states = buf.readByte();
        } else if (this.cause == PacketCause.ENTITY_ID.id) {
            this.entityID = buf.readInt();
            this.id = buf.readInt();
            this.states = buf.readByte();
        }
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeInt(this.cause);
        if (this.cause == PacketCause.PLAYER.id) {
            buf.writeInt(this.id);
            buf.writeByte(this.states);
        } else if (this.cause == PacketCause.ENTITY_ID.id) {
            buf.writeInt(this.entityID);
            buf.writeInt(this.id);
            buf.writeByte(this.states);
        }
    }

    @Override
    public IMessage onMessage(PacketSetTrainState message, MessageContext ctx) {
        PacketThreads.server(ctx, player -> {
            Entity entity = null;
            if (message.cause == PacketCause.PLAYER.id) {
                if (player.isPassenger()) {
                    entity = player.getVehicle();
                }
            } else if (message.cause == PacketCause.ENTITY_ID.id) {
                Level world = player.level();
                entity = world.getEntity(message.entityID);
            }

            if (entity instanceof EntityTrainBase) {
                EntityTrainBase train = (EntityTrainBase) entity;
                train.setTrainStateData(message.id, message.states);
            }
        });
        return null;
    }
}
