package jp.kaiz.atsassistmod.event;

import jp.kaiz.atsassistmod.ATSAssistCore;
import jp.kaiz.atsassistmod.network.PacketFormationSync;
import jp.kaiz.atsassistmod.render.TrainGuiRender;
import jp.ngt.rtm.entity.train.EntityBogie;
import jp.ngt.rtm.entity.train.EntityTrainBase;
import jp.ngt.rtm.entity.train.parts.EntityVehiclePart;
import jp.ngt.rtm.entity.vehicle.EntityVehicleBase;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import dev.architectury.event.events.client.ClientTickEvent;
import jp.kaiz.atsassistmod.platform.ATSAClientPlatform;
import tw.com.c_trec.rtmr.platform.client.ClientEntityEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.world.entity.Entity;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

@Environment(EnvType.CLIENT)
public class ATSAssistEventHandlerClient {
    private final TrainGuiRender guiRender;
    public static final List<SoundInstance> soundList = new CopyOnWriteArrayList<>();

    public ATSAssistEventHandlerClient(Minecraft mc) {
        this.guiRender = new TrainGuiRender(mc);
    }

    public void register() {
        // RenderGameOverlayEvent.Pre(HOTBAR), lowest priority: drawn with the HUD (not with F1)
        // (Fabric: HudRenderCallback; Forge: see ATSAClientPlatformImpl in jp.kaiz.atsassistmod.platform.forge)
        ATSAClientPlatform.registerHud(this.guiRender::onRenderGui);
        // the RTM port's platform event (Fabric: ClientEntityEvents.ENTITY_LOAD; Forge: the same point by mixin)
        ClientEntityEvents.ENTITY_LOAD.register((entity, world) -> this.onEntityJoinWorld(entity));
        // TickEvent.ClientTickEvent without a phase check: start and end of the tick (Architectury CLIENT_PRE / POST =
        // Fabric START / END_CLIENT_TICK)
        ClientTickEvent.CLIENT_PRE.register(mc -> this.onClientTick());
        ClientTickEvent.CLIENT_POST.register(mc -> this.onClientTick());
    }

    /** 1.7.10 renderDistanceWeight given to RTM vehicles, bogies and parts (applied by the render distance mixins) */
    public static double renderDistanceWeight() {
        return 16 * Minecraft.getInstance().options.getEffectiveRenderDistance();
    }

    public static boolean isRTMVehicle(Entity entity) {
        return entity instanceof EntityVehicleBase || entity instanceof EntityBogie || entity instanceof EntityVehiclePart;
    }

    public void onEntityJoinWorld(Entity entity) {
        if (isRTMVehicle(entity)) {
            // renderDistanceWeight = 16 * renderDistanceChunks: see the render distance mixins
            entity.noCulling = true;
        }
        if (entity instanceof EntityTrainBase) {
            if (((EntityTrainBase) entity).getFormation() == null) {
                ATSAssistCore.NETWORK_WRAPPER.sendToServer(new PacketFormationSync((EntityTrainBase) entity, false));
            }
        }
    }

    public void onClientTick() {
        SoundManager soundHandler = Minecraft.getInstance().getSoundManager();
        soundList.forEach(soundHandler::play);
        soundList.clear();
    }
}
