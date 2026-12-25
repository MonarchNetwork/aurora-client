package dev.aurora.client.mixin;

import dev.aurora.client.module.ModuleManager;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Entity.class)
public abstract class EntityMixin {
    @ModifyVariable(method = "changeLookDirection", at = @At("HEAD"), ordinal = 0, argsOnly = true)
    private double aurora$zoomX(double value) {
        return (Object) this == MinecraftClient.getInstance().player
                ? value * ModuleManager.ZOOM.getMouseMultiplier() : value;
    }

    @ModifyVariable(method = "changeLookDirection", at = @At("HEAD"), ordinal = 1, argsOnly = true)
    private double aurora$zoomY(double value) {
        return (Object) this == MinecraftClient.getInstance().player
                ? value * ModuleManager.ZOOM.getMouseMultiplier() : value;
    }

    @Inject(method = "changeLookDirection", at = @At("HEAD"), cancellable = true)
    private void aurora$freelook(double cursorDeltaX, double cursorDeltaY, CallbackInfo ci) {
        if ((Object) this == MinecraftClient.getInstance().player && ModuleManager.FREELOOK.isActive()) {
            ModuleManager.FREELOOK.rotate(cursorDeltaX, cursorDeltaY);
            ci.cancel();
        }
    }
}
