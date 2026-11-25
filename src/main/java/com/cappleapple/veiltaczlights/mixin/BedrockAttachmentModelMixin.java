package com.cappleapple.veiltaczlights.mixin;

import com.cappleapple.veiltaczlights.compat.tacz.TaczRenderContext;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalBooleanRef;
import com.mojang.blaze3d.vertex.PoseStack;
import com.tacz.guns.client.model.BedrockAttachmentModel;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = BedrockAttachmentModel.class, remap = false)
abstract class BedrockAttachmentModelMixin {
    private static final String ARGS = "render(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemStack;"
            + "Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/world/item/ItemDisplayContext;"
            + "Lnet/minecraft/client/renderer/RenderType;II";
    private static final String LEGACY = ARGS + ")V";
    private static final String BUFFERED = ARGS + "FLnet/minecraft/client/renderer/MultiBufferSource;)V";

    // Only the implementation sets currentGunItem. On 1.2 the old entry point delegates
    // to the buffered overload, and some callers go straight to the buffered overload.
    @Inject(method = {LEGACY, BUFFERED}, at = @At(value = "FIELD", opcode = Opcodes.PUTFIELD,
            target = "Lcom/tacz/guns/client/model/BedrockAttachmentModel;currentGunItem:Lnet/minecraft/world/item/ItemStack;"),
            require = 1, allow = 1)
    private void veiltaczlights$begin(CallbackInfo ci,
                                      @Local(argsOnly = true, ordinal = 0) ItemStack attachmentItem,
                                      @Local(argsOnly = true, ordinal = 1) ItemStack gunItem,
                                      @Local(argsOnly = true) PoseStack poseStack,
                                      @Local(argsOnly = true) ItemDisplayContext transformType,
                                      @Share("captured") LocalBooleanRef captured) {
        TaczRenderContext.begin(attachmentItem, gunItem, transformType);
        captured.set(true);
        TaczRenderContext.captureRoot(poseStack.last().pose());
    }

    @Inject(method = {LEGACY, BUFFERED}, at = @At("RETURN"))
    private void veiltaczlights$end(CallbackInfo ci, @Share("captured") LocalBooleanRef captured) {
        if (captured.get()) {
            TaczRenderContext.end();
        }
    }
}
