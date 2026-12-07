package jp.kaiz.atsassistmod.network;

import io.netty.buffer.ByteBuf;
import jp.kaiz.atsassistmod.ATSAssistBlock;
import jp.kaiz.atsassistmod.ATSAssistCore;
import jp.kaiz.atsassistmod.block.GroundUnit;
import jp.kaiz.atsassistmod.block.tileentity.TileEntityGroundUnit;
import tw.com.c_trec.rtmr.compat.gui.LegacyGuiHandler;
import tw.com.c_trec.rtmr.compat.net.IMessage;
import tw.com.c_trec.rtmr.compat.net.IMessageHandler;
import tw.com.c_trec.rtmr.compat.net.MessageContext;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public class PacketGroundUnitTileInit implements IMessage, IMessageHandler<PacketGroundUnitTileInit, IMessage> {
    public int x, y, z;
    public int id;


    public PacketGroundUnitTileInit() {
    }

    public PacketGroundUnitTileInit(int id, TileEntityGroundUnit tileEntity) {
        this.x = tileEntity.getBlockPos().getX();
        this.y = tileEntity.getBlockPos().getY();
        this.z = tileEntity.getBlockPos().getZ();
        this.id = id;
    }

    public PacketGroundUnitTileInit(int x, int y, int z) {
        this.x = x;
        this.y = y;
        this.z = z;
        this.id = -1;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        this.x = buf.readInt();
        this.y = buf.readInt();
        this.z = buf.readInt();
        this.id = buf.readInt();
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeInt(this.x);
        buf.writeInt(this.y);
        buf.writeInt(this.z);
        buf.writeInt(this.id);
    }

    @Override
    public IMessage onMessage(PacketGroundUnitTileInit message, MessageContext ctx) {
        if (message.id == -1) {
            PacketThreads.client(() -> {
                Level world = ATSAssistCore.proxy.getWorld();
                LegacyGuiHandler.openGui(ATSAssistCore.proxy.getPlayer(), ATSAssistCore.MODID, ATSAssistCore.guiId_GroundUnit, world, message.x, message.y, message.z);
            });
            return null;
        } else {
            PacketThreads.server(ctx, player -> {
                Level world = player.level();
                BlockPos pos = new BlockPos(message.x, message.y, message.z);
                world.setBlock(pos, ATSAssistBlock.blockGroundUnit.defaultBlockState().setValue(GroundUnit.META, message.id & 15), 3);
                TileEntityGroundUnit tile = (TileEntityGroundUnit) world.getBlockEntity(pos);
                tile.setChanged();
                BlockState state = world.getBlockState(pos);
                world.sendBlockUpdated(pos, state, state, 3);
                world.updateNeighborsAt(pos, ATSAssistBlock.blockGroundUnit);
                // the 1.7.10 handler's reply
                ATSAssistCore.NETWORK_WRAPPER.sendTo(new PacketGroundUnitTileInit(message.x, message.y, message.z), player);
            });
            return null;
        }
    }
}
