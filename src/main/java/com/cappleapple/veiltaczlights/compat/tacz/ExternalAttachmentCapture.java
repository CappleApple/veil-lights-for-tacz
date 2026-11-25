package com.cappleapple.veiltaczlights.compat.tacz;

import com.github.mcmodderanchor.simplebedrockmodel.v2.common.model.runtime.BoneState;
import com.cappleapple.veiltaczlights.config.ClientConfig;
import com.mojang.blaze3d.vertex.PoseStack;
import com.tacz.guns.api.TimelessAPI;
import com.tacz.guns.api.item.IAttachment;
import com.tacz.guns.api.item.IGun;
import com.tacz.guns.client.model.DisplayGunModelInstance;
import com.tacz.guns.client.model.ExternalGunModel;
import com.tacz.guns.client.renderer.item.SbmGunTransforms;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

import java.util.Arrays;

/** Only TaCZ 1.2's optional third-person mixin loads this baked-model adapter. */
public final class ExternalAttachmentCapture {
    public static void capture(Object renderedModel, ItemStack stack, PoseStack pose) {
        if (!ClientConfig.ENABLED.get() || !ClientConfig.THIRD_PERSON.get()) return;
        var attachment = IAttachment.getIAttachmentOrNull(stack);
        var owner = RenderOwnerTracker.current();
        if (attachment == null || owner == null || !owner.isAlive()) return;
        ItemStack gun = owner.getMainHandItem();
        if (IGun.getIGunOrNull(gun) == null) return;

        ExternalGunModel model = (ExternalGunModel) renderedModel;
        TaczRenderContext.begin(stack, gun, ItemDisplayContext.THIRD_PERSON_RIGHT_HAND);
        pose.pushPose();
        try {
            var instance = model.displayInstance();
            String name = selectEmitter(instance);
            if ("@attachment".equals(name)) {
                // AttachmentRender offsets the Bedrock origin by -1.5 Y.
                // The baked renderer reverses both X and Y.
                SbmGunTransforms.bedrockToSbm(pose);
                TaczRenderContext.captureRoot(pose.last().pose());
                return;
            }
            int bone = name == null ? -1 : instance.getIndex(name);
            if (bone < 0) {
                // Distant meshes can omit the lamp. Borrow its detailed pivot only
                // when TaCZ is actually drawing that attachment's low-detail mesh.
                var index = TimelessAPI.getClientAttachmentIndex(attachment.getAttachmentId(stack)).orElse(null);
                if (index == null) return;
                var lod = index.getExternalLodModel();
                if (lod == null || lod.getLeft() != model) return;
                var full = index.getExternalModel();
                if (full == null) return;
                instance = full.displayInstance();
                name = selectEmitter(instance);
                if (name == null) return;
                bone = instance.getIndex(name);
            }
            if (bone < 0 || !visible(instance, instance.getBone(bone))) return;
            SbmGunTransforms.applyBonePivot(pose, instance, bone);
            pose.scale(-1, -1, 1);
            TaczRenderContext.capturePart(name, pose.last().pose());
        } finally {
            pose.popPose();
            TaczRenderContext.end();
        }
    }

    private static String selectEmitter(DisplayGunModelInstance instance) {
        // Explicit profiles only need their configured name. Traverse the rendered
        // variant's visible bones lazily when automatic recognition is enabled.
        return TaczRenderContext.selectExternalEmitter(() -> Arrays.stream(instance.getBoneIndexes())
                .filter(bone -> visible(instance, bone)).map(BoneState::name).iterator());
    }

    private static boolean visible(DisplayGunModelInstance instance, BoneState bone) {
        while (bone != null) {
            if (!bone.visible) return false;
            int parent = bone.parentIndex();
            bone = parent < 0 ? null : instance.getBone(parent);
        }
        return true;
    }

    private ExternalAttachmentCapture() {}
}
