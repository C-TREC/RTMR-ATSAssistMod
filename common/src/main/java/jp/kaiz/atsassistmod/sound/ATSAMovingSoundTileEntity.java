package jp.kaiz.atsassistmod.sound;

import jp.ngt.ngtlib.sound.MovingSoundCustom;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.entity.BlockEntity;

@Environment(EnvType.CLIENT)
public class ATSAMovingSoundTileEntity extends MovingSoundCustom {
    protected final BlockEntity entity;

    public ATSAMovingSoundTileEntity(BlockEntity tileEntity, ResourceLocation src, boolean repeat, float volume) {
        super(src.toString(), repeat);
        this.entity = tileEntity;
        this.setPos(tileEntity.getBlockPos().getX(), tileEntity.getBlockPos().getY(), tileEntity.getBlockPos().getZ());
        this.looping = repeat;
        this.volume = volume;
    }

    public ATSAMovingSoundTileEntity(BlockEntity tileEntity, int[] pos, ResourceLocation src, boolean repeat, float volume) {
        super(src.toString(), repeat);
        this.entity = tileEntity;
        this.setPos(pos[0], pos[1], pos[2]);
        this.looping = repeat;
        this.volume = volume;
    }

    private void setPos(int x, int y, int z) {
        this.x = (float) x + 0.5F;
        this.y = (float) y + 0.5F;
        this.z = (float) z + 0.5F;
    }

    @Override
    public void update() {
        super.update();
        if (this.entity.isRemoved()) {
            this.donePlaying = true;
        }
    }

    @Override
    public void stop() {
        this.donePlaying = true;
    }
}
