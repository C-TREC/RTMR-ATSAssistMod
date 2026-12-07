package jp.kaiz.atsassistmod.event;

import net.minecraft.world.entity.Entity;

public final class EntityRenderDistance {
    private EntityRenderDistance() {
    }

    /** 1.7.10 Entity#isInRangeToRenderDist with the weight ATSAssistMod set (times the 1.20 entity distance option, as the RTM port) */
    public static boolean inRange(Entity entity, double distance) {
        double d0 = entity.getBoundingBox().getSize();
        if (Double.isNaN(d0)) {
            d0 = 1.0D;
        }
        d0 = d0 * 64.0D * ATSAssistEventHandlerClient.renderDistanceWeight() * Entity.getViewScale();
        return distance < d0 * d0;
    }
}
