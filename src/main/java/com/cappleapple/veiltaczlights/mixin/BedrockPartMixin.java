package com.cappleapple.veiltaczlights.mixin;

import com.cappleapple.veiltaczlights.compat.tacz.TaczRenderContext;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.mojang.blaze3d.vertex.PoseStack;
import com.tacz.guns.client.model.bedrock.BedrockPart;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Final;

import javax.annotation.Nullable;

@Mixin(value = BedrockPart.class, remap = false)
abstract class BedrockPartMixin {
    @Shadow @Final @Nullable public String name;

    // TaCZ:Accel can apply its cached bone transform and return before TaCZ's
    // method tail. Read the completed pose after either implementation returns.
    @WrapMethod(method = "translateAndRotateAndScale")
    private void veiltaczlights$captureEmitter(PoseStack poseStack, Operation<Void> original) {
        original.call(poseStack);
        TaczRenderContext.capturePart(name, poseStack.last().pose());
    }
}
