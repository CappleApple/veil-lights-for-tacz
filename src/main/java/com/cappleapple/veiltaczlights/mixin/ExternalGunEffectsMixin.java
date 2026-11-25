package com.cappleapple.veiltaczlights.mixin;

import com.cappleapple.veiltaczlights.compat.tacz.ExternalAttachmentCapture;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "com.tacz.guns.client.renderer.external.ExternalGunEffects", remap = false)
abstract class ExternalGunEffectsMixin {
    @Inject(method = "renderLasers(Lcom/tacz/guns/client/model/ExternalGunModel;Lnet/minecraft/world/item/ItemStack;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;)V",
            at = @At("HEAD"))
    private static void veiltaczlights$captureExternal(@Coerce Object model, ItemStack stack, PoseStack pose,
                                                      MultiBufferSource buffers, CallbackInfo ci) {
        ExternalAttachmentCapture.capture(model, stack, pose);
    }
}
