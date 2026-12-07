package jp.kaiz.atsassistmod.event;

import jp.kaiz.atsassistmod.controller.TrainControllerManager;
import dev.architectury.event.events.common.TickEvent;

/**
 * 1.7.10 subscribed to TickEvent.ServerTickEvent without checking the phase, so the train controllers were updated
 * at the start and at the end of every server tick; both are kept.
 */
public class ATSAssistEventHandler {
    public void register() {
        // Architectury SERVER_PRE / SERVER_POST (Fabric: ServerTickEvents START / END_SERVER_TICK)
        TickEvent.SERVER_PRE.register(server -> this.onTick());
        TickEvent.SERVER_POST.register(server -> this.onTick());
    }

    public void onTick() {
        TrainControllerManager.onTick();
    }
}
