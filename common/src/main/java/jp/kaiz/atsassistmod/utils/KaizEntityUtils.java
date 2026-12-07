package jp.kaiz.atsassistmod.utils;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;

public class KaizEntityUtils {
    public static Level getWorld(Entity entity) {
        return entity.level();
    }

    /** 1.7.10 Entity#serverPosX: the entity tracker's position in 1/32 blocks */
    public static int getX(Entity entity) {
        return Mth.floor(entity.getX() * 32.0D);
    }

    public static double getPosX(Entity entity) {
        return entity.getX();
    }

    public static int getY(Entity entity) {
        return Mth.floor(entity.getY() * 32.0D);
    }

    public static double getPosY(Entity entity) {
        return entity.getY();
    }

    public static int getZ(Entity entity) {
        return Mth.floor(entity.getZ() * 32.0D);
    }

    public static double getPosZ(Entity entity) {
        return entity.getZ();
    }
}
