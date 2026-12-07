package jp.kaiz.atsassistmod.utils;

import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

public class KaizTileEntityUtils {
    public static Level getWorld(BlockEntity tileEntity) {
        return tileEntity.getLevel();
    }

    public static int getX(BlockEntity tileEntity) {
        return tileEntity.getBlockPos().getX();
    }

    public static int getY(BlockEntity tileEntity) {
        return tileEntity.getBlockPos().getY();
    }

    public static int getZ(BlockEntity tileEntity) {
        return tileEntity.getBlockPos().getZ();
    }
}
