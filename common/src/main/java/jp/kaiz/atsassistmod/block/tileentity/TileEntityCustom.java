package jp.kaiz.atsassistmod.block.tileentity;

import jp.kaiz.atsassistmod.ATSAssistCore;
import jp.ngt.rtm.RTMItem;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 1.7.10 TileEntityCustom on a 1.20.4 BlockEntity.
 * <ul>
 *   <li>readFromNBT / writeToNBT = load / saveAdditional (same keys);</li>
 *   <li>the description packet (full writeToNBT, read with readFromNBT on the client) = the update tag / packet;</li>
 *   <li>updateEntity runs every tick on both sides (block entity ticker);</li>
 *   <li>65536 max render distance squared + infinite render box = the renderer's view distance 256 / off screen.</li>
 * </ul>
 */
public abstract class TileEntityCustom extends BlockEntity {
    protected TileEntityCustom(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    /** 1.7.10 TileEntity#readFromNBT (after the base data) */
    public void readFromNBT(CompoundTag tag) {
    }

    /** 1.7.10 TileEntity#writeToNBT (after the base data) */
    public void writeToNBT(CompoundTag tag) {
    }

    @Override
    public final void load(CompoundTag tag) {
        super.load(tag);
        this.readFromNBT(tag);
    }

    @Override
    protected final void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        this.writeToNBT(tag);
    }

    /** 1.7.10 TileEntity#updateEntity, both sides */
    public void updateEntity() {
    }

    @Override
    public final Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public final CompoundTag getUpdateTag() {
        return this.saveWithoutMetadata();
    }

    /** 1.7.10 markDirty + worldObj.markBlockForUpdate: save and send the description packet */
    public void markBlockForUpdate() {
        if (this.level != null) {
            BlockState state = this.getBlockState();
            this.level.sendBlockUpdated(this.worldPosition, state, state, 3);
        }
    }

    /** 1.7.10 worldObj.notifyBlockChange(x, y, z, block) = notifyBlocksOfNeighborChange */
    public void notifyBlockChange(Block block) {
        if (this.level != null) {
            this.level.updateNeighborsAt(this.worldPosition, block);
        }
    }

    /** 1.7.10 TileEntity#getBlockType */
    public Block getBlockType() {
        return this.getBlockState().getBlock();
    }

    @Environment(EnvType.CLIENT)
    public boolean isRenderBeam() {
        Player player = ATSAssistCore.proxy.getPlayer();
        ItemStack held = player.getMainHandItem();
        return !held.isEmpty() && held.getItem().equals(RTMItem.crowbar);
    }
}
