package jp.kaiz.atsassistmod.network;

import io.netty.buffer.ByteBuf;
import jp.kaiz.atsassistmod.block.tileentity.TileEntityIFTTT;
import jp.kaiz.atsassistmod.utils.KaizUtils;
import tw.com.c_trec.rtmr.compat.net.ByteBufUtils;
import tw.com.c_trec.rtmr.compat.net.IMessage;
import tw.com.c_trec.rtmr.compat.net.IMessageHandler;
import tw.com.c_trec.rtmr.compat.net.MessageContext;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.IntStream;

public class PacketPlaySounds implements IMessage, IMessageHandler<PacketPlaySounds, IMessage> {

    private int tilePosX;
    private int tilePosY;
    private int tilePosZ;
    private final List<int[]> posList = new ArrayList<>();
    private final List<Object> sourceList = new ArrayList<>();
    private float volume;

    public PacketPlaySounds() {
    }

    public PacketPlaySounds(BlockEntity tile, int[][] posArray, Object[] sourceArray, float volume) {
        this.tilePosX = tile.getBlockPos().getX();
        this.tilePosY = tile.getBlockPos().getY();
        this.tilePosZ = tile.getBlockPos().getZ();
        Collections.addAll(this.posList, posArray);
        Collections.addAll(this.sourceList, sourceArray);
        this.volume = volume;
    }

    public PacketPlaySounds(BlockEntity tile, List<int[]> posList, List<Object> sourceList, float volume) {
        this.tilePosX = tile.getBlockPos().getX();
        this.tilePosY = tile.getBlockPos().getY();
        this.tilePosZ = tile.getBlockPos().getZ();
        this.posList.addAll(posList);
        this.sourceList.addAll(sourceList);
        this.volume = volume;
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeInt(this.tilePosX);
        buf.writeInt(this.tilePosY);
        buf.writeInt(this.tilePosZ);
        buf.writeInt(this.posList.size());
        this.posList.forEach(pos -> {
            buf.writeInt(pos[0]);
            buf.writeInt(pos[1]);
            buf.writeInt(pos[2]);
        });
        buf.writeInt(this.sourceList.size());
        this.sourceList.forEach(source -> ByteBufUtils.writeUTF8String(buf, source.toString()));
        buf.writeFloat(this.volume);
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        this.tilePosX = buf.readInt();
        this.tilePosY = buf.readInt();
        this.tilePosZ = buf.readInt();
        int posSize = buf.readInt();
        IntStream.range(0, posSize).forEach(i -> {
            int x = buf.readInt();
            int y = buf.readInt();
            int z = buf.readInt();
            this.posList.add(new int[]{x, y, z});
        });
        int sourceSize = buf.readInt();
        IntStream.range(0, sourceSize).forEach(i -> this.sourceList.add(ByteBufUtils.readUTF8String(buf)));
        this.volume = buf.readFloat();
    }

    @Override
    public IMessage onMessage(PacketPlaySounds message, MessageContext ctx) {
        PacketThreads.client(() -> {
            BlockEntity tile = Minecraft.getInstance().level.getBlockEntity(new BlockPos(message.tilePosX, message.tilePosY, message.tilePosZ));
            if (tile instanceof TileEntityIFTTT) {
                KaizUtils.playSounds(tile, message.posList, message.sourceList, message.volume);
            }
        });
        return null;
    }
}
