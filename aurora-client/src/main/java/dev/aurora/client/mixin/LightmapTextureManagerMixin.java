package dev.aurora.client.mixin;

import dev.aurora.client.module.ModuleManager;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.SimpleOption;
import net.minecraft.client.render.LightmapTextureManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(LightmapTextureManager.class)
public abstract class LightmapTextureManagerMixin {
    // Changes only the value the lightmap reads; options.txt is never modified.
    @Redirect(method = "update", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/option/SimpleOption;getValue()Ljava/lang/Object;"))
    private Object aurora$fullbright(SimpleOption<?> option) {
        if (ModuleManager.FULLBRIGHT.isEnabled()
                && option == MinecraftClient.getInstance().options.getGamma()) {
            return ModuleManager.FULLBRIGHT.gamma.get();
        }
        return option.getValue();
    }
}
