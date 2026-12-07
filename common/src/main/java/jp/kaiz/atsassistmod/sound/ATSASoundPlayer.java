package jp.kaiz.atsassistmod.sound;

import jp.ngt.ngtlib.util.NGTUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.entity.BlockEntity;

public class ATSASoundPlayer {
    private ATSASoundPlayer() {
    }

    public void playSound(BlockEntity tile, ResourceLocation src, boolean repeat) {
    }

    public void playSound(BlockEntity tile, int[] pos, ResourceLocation src, boolean repeat, float volume) {
    }

    public void stopSound() {
    }

    public boolean isPlaying() {
        return false;
    }

    public static ATSASoundPlayer create() {
        return NGTUtil.isServer() ? new ATSASoundPlayer() : new ATSASoundPlayerClient();
    }

    private static class ATSASoundPlayerClient extends ATSASoundPlayer {
        private ATSAMovingSoundTileEntity sound;

        @Override
        public void playSound(BlockEntity tile, ResourceLocation src, boolean repeat) {
            this.stopSound();
            this.sound = new ATSAMovingSoundTileEntity(tile, src, repeat, 10.0F);
            Minecraft.getInstance().getSoundManager().play(this.sound);
        }

        @Override
        public void playSound(BlockEntity tile, int[] pos, ResourceLocation src, boolean repeat, float volume) {
            if (pos == null) {
                return;
            }
            this.stopSound();
            this.sound = new ATSAMovingSoundTileEntity(tile, pos, src, repeat, volume);
            Minecraft.getInstance().getSoundManager().play(this.sound);
        }

        @Override
        public void stopSound() {
            if (this.sound != null) {
                this.sound.stop();
                this.sound = null;
            }
        }

        @Override
        public boolean isPlaying() {
            return this.sound != null;
        }
    }
}
