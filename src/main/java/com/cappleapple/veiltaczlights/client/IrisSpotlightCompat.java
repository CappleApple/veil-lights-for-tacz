package com.cappleapple.veiltaczlights.client;

import foundry.veil.api.client.render.VeilRenderSystem;
import foundry.veil.api.client.render.framebuffer.VeilFramebuffers;
import foundry.veil.api.client.render.shader.processor.ShaderPreProcessor;
import foundry.veil.api.compat.IrisCompat;
import foundry.veil.forge.event.ForgeVeilAddShaderProcessorsEvent;
import io.github.ocelot.glslprocessor.api.GlslInjectionPoint;
import io.github.ocelot.glslprocessor.api.GlslParser;
import io.github.ocelot.glslprocessor.api.GlslSyntaxException;
import io.github.ocelot.glslprocessor.api.node.GlslTree;
import io.github.ocelot.glslprocessor.api.node.variable.GlslNewFieldNode;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;

import static org.lwjgl.opengl.GL11C.GL_TEXTURE_2D;
import static org.lwjgl.opengl.GL11C.GL_COLOR_BUFFER_BIT;
import static org.lwjgl.opengl.GL30C.GL_COLOR_ATTACHMENT0;

/** Veil disables its normal and albedo targets whenever Iris is installed. */
public final class IrisSpotlightCompat {
    private static final ResourceLocation SPOT = ResourceLocation.fromNamespaceAndPath("veil", "light/spot");
    private static final ResourceLocation SCATTER = ResourceLocation.fromNamespaceAndPath("veil", "light/inscattering/spot");
    private static final ResourceLocation AREA = ResourceLocation.fromNamespaceAndPath("veil", "light/area");

    static void register(ForgeVeilAddShaderProcessorsEvent event) {
        event.addPreprocessor(IrisSpotlightCompat::supplyMaterial, false);
    }

    // Iris can switch draw targets during RenderType setup. Restore only Veil's
    // spotlight targets immediately before their respective draws.
    public static void restoreTarget() {
        var shader = VeilRenderSystem.getShader();
        if (shader == null) {
            return;
        }
        var name = shader.getName();
        if (!(SPOT.equals(name) || SCATTER.equals(name))
                || IrisCompat.INSTANCE == null || !IrisCompat.INSTANCE.areShadersLoaded()) {
            return;
        }
        var target = VeilRenderSystem.renderer().getFramebufferManager().getFramebuffer(
                SPOT.equals(name) ? VeilFramebuffers.LIGHT : VeilFramebuffers.LIGHT_INSCATTERING);
        if (target != null) {
            target.bindDraw(true);
        }
    }

    static void beginFrame() {
        var minecraft = Minecraft.getInstance();
        if (minecraft.level == null) {
            return;
        }
        var renderer = VeilRenderSystem.renderer();
        // Veil normally clears this additive target during its separate hand
        // pass. Iris skips that pass, so stale beams would persist across frames.
        if (IrisCompat.INSTANCE != null && IrisCompat.INSTANCE.areShadersLoaded()) {
            var volume = renderer.getFramebufferManager().getFramebuffer(VeilFramebuffers.LIGHT_INSCATTERING);
            if (volume != null) {
                volume.clear(GL_COLOR_BUFFER_BIT, GL_COLOR_ATTACHMENT0);
            }
        }
        var shader = renderer.getShaderManager().getShader(SPOT);
        if (shader != null) {
            shader.setTexture("VtlScene", GL_TEXTURE_2D, minecraft.getMainRenderTarget().getColorTextureId());
        }
    }

    private static void supplyMaterial(ShaderPreProcessor.Context ctx, GlslTree tree) throws GlslSyntaxException {
        // The same file is compiled for area lights, spotlights and inscattering.
        if (!(ctx instanceof ShaderPreProcessor.VeilContext) || !ctx.isFragment() || !AREA.equals(ctx.name())
                || !ctx.macros().containsKey("SPOTLIGHT") || ctx.macros().containsKey("INSCATTERING")) {
            return;
        }
        supplyMaterial(tree);
    }

    static void supplyMaterial(GlslTree tree) throws GlslSyntaxException {
        var main = tree.mainFunction().orElse(null);
        if (main == null || main.getBody() == null) {
            return;
        }
        var body = main.getBody();
        GlslNewFieldNode albedo = null;
        GlslNewFieldNode normal = null;
        boolean hasScreenUv = false;
        for (var node : body) {
            if (node instanceof GlslNewFieldNode field) {
                if ("screenUv".equals(field.getName())) {
                    hasScreenUv = true;
                } else if ("albedoColor".equals(field.getName())) {
                    albedo = field;
                } else if ("normalVS".equals(field.getName())) {
                    normal = field;
                }
            }
        }
        if (!hasScreenUv || albedo == null || normal == null
                || tree.fields().noneMatch(field -> "DepthSampler".equals(field.getName()))) {
            return;
        }
        // Use the resolved scene as an approximation of surface color. A dark
        // surface must still reflect the lamp in a completely unlit room.
        tree.getBody().add(GlslInjectionPoint.BEFORE_MAIN, GlslParser.parseExpression("uniform sampler2D VtlScene"));
        albedo.setInitializer(GlslParser.parseExpression(
                "vec4(clamp(texture(VtlScene, screenUv).rgb * 2.0 + 0.25, 0.0, 1.0), 1.0)"));
        body.add(body.indexOf(normal), GlslParser.parseExpression(
                "vec3 vtlViewPos = screenToViewSpace(screenUv, texture(DepthSampler, screenUv).r).xyz"));
        normal.setInitializer(GlslParser.parseExpression("normalize(cross(dFdx(vtlViewPos), dFdy(vtlViewPos)))"));
    }

    private IrisSpotlightCompat() {
    }
}
