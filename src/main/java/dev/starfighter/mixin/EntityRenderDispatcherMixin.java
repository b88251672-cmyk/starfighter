package dev.starfighter.mixin;

import dev.starfighter.StarfighterClient;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Hides the normal player model while the ship is drawn instead. */
@Mixin(EntityRenderDispatcher.class)
public class EntityRenderDispatcherMixin {
    @Inject(method = "shouldRender", at = @At("HEAD"), cancellable = true)
    private <E extends Entity> void starfighter$hideGlider(E entity, Frustum culler,
            double camX, double camY, double camZ, float partialTick,
            CallbackInfoReturnable<Boolean> cir) {
        if (StarfighterClient.isShip(entity)) {
            cir.setReturnValue(false);
        }
    }
}
