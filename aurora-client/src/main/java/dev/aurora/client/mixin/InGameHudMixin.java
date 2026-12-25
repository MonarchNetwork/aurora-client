package dev.aurora.client.mixin;

import dev.aurora.client.module.ModuleManager;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.render.RenderTickCounter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InGameHud.class)
public abstract class InGameHudMixin {
    @Inject(method = "renderCrosshair", at = @At("HEAD"), cancellable = true)
    private void aurora$crosshair(DrawContext context, RenderTickCounter tickCounter, CallbackInfo ci) {
        MinecraftClient client = MinecraftClient.getInstance();
        // Third person, spectator and the F3 screen keep vanilla behaviour.
        if (ModuleManager.CROSSHAIR.isEnabled()
                && client.player != null
                && !client.player.isSpectator()
                && client.options.getPerspective().isFirstPerson()
                && !client.inGameHud.getDebugHud().shouldShowDebugHud()) {
            ModuleManager.CROSSHAIR.draw(context);
            ci.cancel();
        }
    }
}
