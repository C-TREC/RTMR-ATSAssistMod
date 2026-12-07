package jp.kaiz.atsassistmod.network;

import io.netty.buffer.ByteBuf;
import jp.kaiz.atsassistmod.ATSAssistCore;
import jp.ngt.rtm.RTMCore;
import tw.com.c_trec.rtmr.compat.net.ByteBufUtils;
import tw.com.c_trec.rtmr.compat.net.IMessage;
import tw.com.c_trec.rtmr.compat.net.IMessageHandler;
import tw.com.c_trec.rtmr.compat.net.MessageContext;
import jp.ngt.rtm.entity.train.EntityTrainBase;
import jp.ngt.rtm.network.PacketFormation;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;

public class PacketFormationSync implements IMessage, IMessageHandler<PacketFormationSync, IMessage> {
    private boolean toClient;
    private int entityId;
    private CompoundTag nbtData = new CompoundTag();


    public PacketFormationSync() {
    }

    public PacketFormationSync(EntityTrainBase train, boolean toClient) {
        this.toClient = toClient;
        this.entityId = train.getId();
        if (toClient) {
            train.saveWithoutId(this.nbtData);
        }
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        this.toClient = buf.readBoolean();
        this.entityId = buf.readInt();
        if (this.toClient) {
            this.nbtData = ByteBufUtils.readTag(buf);
        }
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeBoolean(this.toClient);
        buf.writeInt(this.entityId);
        if (this.toClient) {
            ByteBufUtils.writeTag(buf, this.nbtData);
        }
    }

    @Override
    public IMessage onMessage(PacketFormationSync message, MessageContext ctx) {
        if (message.toClient) {
            PacketThreads.client(() -> {
                Entity entity = ATSAssistCore.proxy.getWorld().getEntity(message.entityId);
                if (message.nbtData != null && entity instanceof EntityTrainBase) {
                    entity.load(message.nbtData);
                }
            });
        } else {
            PacketThreads.server(ctx, player -> {
                Entity entity = player.level().getEntity(message.entityId);
                // port: a train without formation made 1.7.10 throw in PacketFormation (no reply); skipped here
                if (entity instanceof EntityTrainBase && ((EntityTrainBase) entity).getFormation() != null) {
                    RTMCore.NETWORK_WRAPPER.sendTo(new PacketFormation(((EntityTrainBase) entity).getFormation()), player);

//				return new PacketFormationSync((EntityTrainBase) entity, true);
                }
            });
        }
        return null;
    }
}
