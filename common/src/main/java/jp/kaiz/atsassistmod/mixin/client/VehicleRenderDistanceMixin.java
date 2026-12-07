package jp.kaiz.atsassistmod.mixin.client;

import jp.ngt.rtm.entity.train.EntityBogie;
import jp.ngt.rtm.entity.vehicle.EntityVehicleBase;
import jp.kaiz.atsassistmod.event.EntityRenderDistance;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 1.7.10 ATSAssistEventHandlerClient#onEntityJoinWorld: RTM vehicles, bogies and vehicle parts got
 * renderDistanceWeight = 16 * renderDistanceChunks (Entity#isInRangeToRenderDist: d &lt; (box size * 64 * weight)^2).
 */
@Mixin({EntityVehicleBase.class, EntityBogie.class})
public abstract class VehicleRenderDistanceMixin {
    @Inject(method = "shouldRenderAtSqrDistance", at = @At("HEAD"), cancellable = true)
    private void atsassist$renderDistance(double distance, CallbackInfoReturnable<Boolean> cir) {
        cir.setReturnValue(EntityRenderDistance.inRange((Entity) (Object) this, distance));
    }
}
