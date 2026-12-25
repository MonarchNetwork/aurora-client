package dev.aurora.client.mixin;

import dev.aurora.client.module.ModuleManager;
import dev.aurora.client.module.impl.ViewmodelModule;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.render.model.json.ModelTransformationMode;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HeldItemRenderer.class)
public abstract class HeldItemRendererMixin {
    private static final String RENDER_ITEM = "renderItem(Lnet/minecraft/entity/LivingEntity;"
            + "Lnet/minecraft/item/ItemStack;Lnet/minecraft/client/render/model/json/ModelTransformationMode;"
            + "ZLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;I)V";

    @Inject(method = RENDER_ITEM, at = @At("HEAD"))
    private void aurora$before(LivingEntity entity, ItemStack stack, ModelTransformationMode mode,
                               boolean leftHanded, MatrixStack matrices,
                               VertexConsumerProvider vertexConsumers, int light, CallbackInfo ci) {
        // Balanced by the RETURN injection below.
        matrices.push();
        ViewmodelModule viewmodel = ModuleManager.VIEWMODEL;
        if (viewmodel.isEnabled() && mode.isFirstPerson()) {
            float x = viewmodel.offsetX.getFloat();
            matrices.translate(leftHanded ? -x : x, viewmodel.offsetY.getFloat(), viewmodel.offsetZ.getFloat());
            matrices.scale(viewmodel.scaleX.getFloat(), viewmodel.scaleY.getFloat(), viewmodel.scaleZ.getFloat());
        }
    }

    @Inject(method = RENDER_ITEM, at = @At("RETURN"))
    private void aurora$after(LivingEntity entity, ItemStack stack, ModelTransformationMode mode,
                              boolean leftHanded, MatrixStack matrices,
                              VertexConsumerProvider vertexConsumers, int light, CallbackInfo ci) {
        matrices.pop();
    }
}
