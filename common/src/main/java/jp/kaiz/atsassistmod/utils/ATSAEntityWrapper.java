package jp.kaiz.atsassistmod.utils;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;

/** script helper; getX/Y/Z = 1.7.10 Entity#serverPosX.. (the tracker's 1/32 block position) */
public class ATSAEntityWrapper {
    private final Entity entity;

    public ATSAEntityWrapper(Entity entity) {
        this.entity = entity;
    }

    public int getX() {
        return KaizEntityUtils.getX(this.entity);
    }

    public double getPosX() {
        return this.entity.getX();
    }

    public int getY() {
        return KaizEntityUtils.getY(this.entity);
    }

    public double getPosY() {
        return this.entity.getY();
    }

    public int getZ() {
        return KaizEntityUtils.getZ(this.entity);
    }

    public double getPosZ() {
        return this.entity.getZ();
    }

    public Level getWorld() {
        return this.entity.level();
    }
}
