package jp.kaiz.atsassistmod.utils;

import jp.kaiz.atsassistmod.ATSAssistCore;
import net.fabricmc.api.EnvType;
import dev.architectury.platform.Platform;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.apache.commons.lang3.EnumUtils;

import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.LineUnavailableException;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;

public class KaizUtils {
    @SuppressWarnings({"unchecked", "rawtypes"})
    public static Enum<?> getNextEnum(Enum<?> e) {
        List<?> enumList = EnumUtils.getEnumList((Class) e.getDeclaringClass());
        int index = enumList.indexOf(e);
        return (Enum<?>) enumList.get(enumList.size() > index + 1 ? index + 1 : 0);
    }

    /** 1.7.10 FMLCommonHandler#getSide() == SERVER: a dedicated server */
    public static boolean isServer() {
        return Platform.getEnv() == EnvType.SERVER;
    }

    public static void playSound(AudioInputStream ais) {
        try {
            Clip clip = AudioSystem.getClip();
            clip.open(ais);
            clip.start();
        } catch (LineUnavailableException | IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * 1.7.10 streamed the audio into paulscode's SoundSystem as a positional source (linear attenuation over radius).
     * port: paulscode does not exist in 1.20.4 (OpenAL through LWJGL 3); the audio is played without position.
     */
    public static void playSound(AudioInputStream ais, float x, float y, float z, float radius) {
        playSound(ais);
    }


    public static void playSounds(BlockEntity tile, List<int[]> posList, List<Object> orderList, float volume) {
        if (posList != null && orderList != null) {
            ATSAssistCore.proxy.playSounds(tile, posList, orderList, volume);
        }
    }

    public static void playSounds(BlockEntity tile, int[][] posArray, Object[] orderArray, float volume) {
        if (posArray == null || orderArray == null) {
            return;
        }

        playSounds(tile, Arrays.asList(posArray), Arrays.asList(orderArray), volume);
    }


    public static void playSounds(Entity entity, List<Object> orderList, float volume) {
        if (orderList != null) {
            ATSAssistCore.proxy.playSounds(entity, orderList, volume);
        }
    }

    public static void playSounds(Entity entity, Object[] orderArray, float volume) {
        if (orderArray == null) {
            return;
        }

        playSounds(entity, Arrays.asList(orderArray), volume);
    }
}
