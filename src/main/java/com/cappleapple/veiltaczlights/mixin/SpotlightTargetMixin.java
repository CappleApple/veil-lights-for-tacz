package com.cappleapple.veiltaczlights.mixin;

import com.cappleapple.veiltaczlights.client.IrisSpotlightCompat;
import foundry.veil.Veil;
import foundry.veil.api.client.render.vertex.VertexArray;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = VertexArray.class, remap = false)
abstract class SpotlightTargetMixin {
    @Inject(method = "setup", at = @At("TAIL"))
    private void veiltaczlights$restoreSpotlightTarget(CallbackInfo ci) {
        if (Veil.IRIS) {
            IrisSpotlightCompat.restoreTarget();
        }
    }
}
