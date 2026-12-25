package dev.aurora.client.mixin;

import dev.aurora.client.module.ModuleManager;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GameRenderer.class)
public abstract class GameRendererMixin {
    @Inject(method = "getFov", at = @At("RETURN"), cancellable = true)
    private void aurora$zoom(Camera camera, float tickDelta, boolean changingFov,
                             CallbackInfoReturnable<Double> cir) {
        // changingFov is false for the held item, which should not zoom.
        if (changingFov) {
            double zoom = ModuleManager.ZOOM.update();
            if (zoom != 1) {
                cir.setReturnValue(cir.getReturnValueD() / zoom);
            }
        }
    }
}
