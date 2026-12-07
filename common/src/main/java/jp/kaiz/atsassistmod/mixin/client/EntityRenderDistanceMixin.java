package jp.kaiz.atsassistmod.mixin.client;

import jp.ngt.rtm.entity.train.parts.EntityVehiclePart;
import jp.kaiz.atsassistmod.event.EntityRenderDistance;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** the vehicle part case of {@link VehicleRenderDistanceMixin} (parts use Entity's own distance check) */
@Mixin(Entity.class)
public abstract class EntityRenderDistanceMixin {
    @Inject(method = "shouldRenderAtSqrDistance", at = @At("HEAD"), cancellable = true)
    private void atsassist$renderDistance(double distance, CallbackInfoReturnable<Boolean> cir) {
        if ((Object) this instanceof EntityVehiclePart) {
            cir.setReturnValue(EntityRenderDistance.inRange((Entity) (Object) this, distance));
        }
    }
}
