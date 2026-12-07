package jp.kaiz.atsassistmod.utils;

import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;

public class ATSATileEntityWrapper {
    private final BlockEntity tileEntity;

    public ATSATileEntityWrapper(BlockEntity tileEntity) {
        this.tileEntity = tileEntity;
    }

    public int getX() {
        return this.tileEntity.getBlockPos().getX();
    }

    public int getY() {
        return this.tileEntity.getBlockPos().getY();
    }

    public int getZ() {
        return this.tileEntity.getBlockPos().getZ();
    }

    public int[] getPos() {
        return new int[]{this.getX(), this.getY(), this.getZ()};
    }

    public Level getWorld() {
        return this.tileEntity.getLevel();
    }

    public int getBlockMetadata() {
        return KaizWorldUtils.getBlockMeta(this.getWorld(), this.getX(), this.getY(), this.getZ());
    }

    public Block getBlockType() {
        return this.tileEntity.getBlockState().getBlock();
    }

    /** 1.7.10 World#getBlockPowerInput: the strongest direct (strong) power into the block */
    public int getBlockPowerInput() {
        return this.getWorld().getDirectSignalTo(this.tileEntity.getBlockPos());
    }
}
