package jp.kaiz.atsassistmod.network;

import io.netty.buffer.ByteBuf;
import jp.kaiz.atsassistmod.block.tileentity.TileEntityIFTTT;
import jp.kaiz.atsassistmod.ifttt.IFTTTContainer;
import jp.kaiz.atsassistmod.ifttt.IFTTTUtil;
import tw.com.c_trec.rtmr.compat.net.IMessage;
import tw.com.c_trec.rtmr.compat.net.IMessageHandler;
import tw.com.c_trec.rtmr.compat.net.MessageContext;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public class PacketIFTTT implements IMessage, IMessageHandler<PacketIFTTT, IMessage> {
    private int x, y, z;
    private byte[] serialized;
    private int ifcbIndex;
    private int type;
    private boolean anyMatch;

    public PacketIFTTT() {
    }

    public PacketIFTTT(TileEntityIFTTT tile, IFTTTContainer ifcb, int ifcbIndex, int type) {
        this.x = tile.getBlockPos().getX();
        this.y = tile.getBlockPos().getY();
        this.z = tile.getBlockPos().getZ();
        this.serialized = IFTTTUtil.convertClassSafe(ifcb);
        this.ifcbIndex = ifcbIndex;
        this.type = type;
        this.anyMatch = tile.isAnyMatch();
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        this.x = buf.readInt();
        this.y = buf.readInt();
        this.z = buf.readInt();
        this.serialized = new byte[buf.readInt()];
        buf.readBytes(this.serialized);
        this.ifcbIndex = buf.readInt();
        this.type = buf.readInt();
        this.anyMatch = buf.readBoolean();
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeInt(this.x);
        buf.writeInt(this.y);
        buf.writeInt(this.z);
        buf.writeInt(this.serialized.length);
        buf.writeBytes(this.serialized);
        buf.writeInt(this.ifcbIndex);
        buf.writeInt(this.type);
        buf.writeBoolean(this.anyMatch);
    }

    @Override
    public IMessage onMessage(PacketIFTTT message, MessageContext ctx) {
        PacketThreads.server(ctx, player -> {
            Level world = player.level();
            BlockPos pos = new BlockPos(message.x, message.y, message.z);
            TileEntityIFTTT tile = (TileEntityIFTTT) world.getBlockEntity(pos);
            if (message.type == 3) {
                tile.setAnyMatch(message.anyMatch);
            } else if (message.ifcbIndex == -1) {
                tile.addIFTTT(IFTTTUtil.convertClassSafe(message.serialized));
            } else if (message.type == 2) {
                tile.removeIFTTT(IFTTTUtil.convertClassSafe(message.serialized), message.ifcbIndex);
            } else {
                tile.setIFTTT(IFTTTUtil.convertClassSafe(message.serialized), message.ifcbIndex);
            }
            tile.setChanged();
            BlockState state = world.getBlockState(pos);
            world.sendBlockUpdated(pos, state, state, 3);
            world.updateNeighborsAt(pos, tile.getBlockType());
        });
        return null;
    }
}
