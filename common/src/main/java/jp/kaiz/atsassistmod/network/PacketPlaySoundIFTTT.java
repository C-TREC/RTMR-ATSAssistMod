package jp.kaiz.atsassistmod.network;

import io.netty.buffer.ByteBuf;
import jp.kaiz.atsassistmod.block.tileentity.TileEntityIFTTT;
import jp.kaiz.atsassistmod.ifttt.IFTTTContainer;
import jp.ngt.ngtlib.io.ResourceLocationCustom;
import tw.com.c_trec.rtmr.compat.net.ByteBufUtils;
import tw.com.c_trec.rtmr.compat.net.IMessage;
import tw.com.c_trec.rtmr.compat.net.IMessageHandler;
import tw.com.c_trec.rtmr.compat.net.MessageContext;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.entity.BlockEntity;

public class PacketPlaySoundIFTTT implements IMessage, IMessageHandler<PacketPlaySoundIFTTT, IMessage> {
    private boolean finish;

    private int tilePosX;
    private int tilePosY;
    private int tilePosZ;
    private int posX;
    private int posY;
    private int posZ;
    private ResourceLocation src;
    private boolean repeat;

    public PacketPlaySoundIFTTT() {

    }

    public PacketPlaySoundIFTTT(BlockEntity tile) {
        this.finish = true;
        this.tilePosX = tile.getBlockPos().getX();
        this.tilePosY = tile.getBlockPos().getY();
        this.tilePosZ = tile.getBlockPos().getZ();
    }

    public PacketPlaySoundIFTTT(BlockEntity tile, int[] pos, ResourceLocation src, boolean repeat) {
        this.finish = false;
        this.tilePosX = tile.getBlockPos().getX();
        this.tilePosY = tile.getBlockPos().getY();
        this.tilePosZ = tile.getBlockPos().getZ();
        this.posX = pos[0];
        this.posY = pos[1];
        this.posZ = pos[2];
        this.src = src;
        this.repeat = repeat;
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeBoolean(this.finish);
        buf.writeInt(this.tilePosX);
        buf.writeInt(this.tilePosY);
        buf.writeInt(this.tilePosZ);
        if (!finish) {
            buf.writeInt(this.posX);
            buf.writeInt(this.posY);
            buf.writeInt(this.posZ);
            ByteBufUtils.writeUTF8String(buf, this.src.getNamespace());
            ByteBufUtils.writeUTF8String(buf, this.src.getPath());
            buf.writeBoolean(this.repeat);
        }
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        this.finish = buf.readBoolean();
        this.tilePosX = buf.readInt();
        this.tilePosY = buf.readInt();
        this.tilePosZ = buf.readInt();
        if (!finish) {
            this.posX = buf.readInt();
            this.posY = buf.readInt();
            this.posZ = buf.readInt();
            String domain = ByteBufUtils.readUTF8String(buf);
            String path = ByteBufUtils.readUTF8String(buf);
            this.src = new ResourceLocationCustom(domain, path);
            this.repeat = buf.readBoolean();
        }
    }

    @Override
    public IMessage onMessage(PacketPlaySoundIFTTT message, MessageContext ctx) {
        PacketThreads.client(() -> {
            BlockEntity tile = Minecraft.getInstance().level.getBlockEntity(new BlockPos(message.tilePosX, message.tilePosY, message.tilePosZ));
            if (tile instanceof TileEntityIFTTT) {
                ((TileEntityIFTTT) tile).getThatList().stream()
                        .filter(IFTTTContainer.That.Minecraft.PlaySound.class::isInstance)
                        .map(IFTTTContainer.That.Minecraft.PlaySound.class::cast)
                        .forEach(iftttContainer -> {
                            if (message.finish) {
                                iftttContainer.finishSound();
                            } else {
                                iftttContainer.playSound((TileEntityIFTTT) tile);
                            }
                        });
            }
        });
        return null;
    }
}
