package jp.kaiz.atsassistmod.sound;

import jp.ngt.ngtlib.sound.MovingSoundCustom;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;

/**
 * 1.7.10 MovingSound on the RTM port's {@link MovingSoundCustom} (1.12 MovingSound semantics, pack sound names
 * resolved like RTM's own sounds).
 */
@Environment(EnvType.CLIENT)
public class ATSAMovingSoundEntity extends MovingSoundCustom {
    protected final Entity entity;

    public ATSAMovingSoundEntity(Entity entity, ResourceLocation src, boolean repeat, float volume) {
        super(src.toString(), repeat);
        this.entity = entity;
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
        if (this.entity.isAlive()) {
            this.setPos((int) this.entity.getX(), (int) this.entity.getY(), (int) this.entity.getZ());
        } else {
            this.stop();
        }
    }

    @Override
    public void stop() {
        this.donePlaying = true;
    }
}
