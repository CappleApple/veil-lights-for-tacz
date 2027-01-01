package com.cappleapple.veiltaczlights.client;

import io.github.ocelot.glslprocessor.api.GlslParser;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.util.HashMap;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class IrisSpotlightCompatTest {
    @Test
    void adaptsTheLibrarySpotlightWithoutReplacingItsLightCalculations() throws Exception {
        String path = "/assets/veil/pinwheel/shaders/program/light/area.fsh";
        try (var stream = getClass().getResourceAsStream(path)) {
            assertNotNull(stream);
            String source = new String(stream.readAllBytes(), StandardCharsets.UTF_8);
            // The shader manager normally supplies these includes before our processor runs.
            source = source.replaceAll("(?m)^#(?:extension|include).*", "");
            var macros = new HashMap<String, String>();
            macros.put("SPOTLIGHT", "1");
            var tree = GlslParser.preprocessParse(source, macros);
            IrisSpotlightCompat.supplyMaterial(tree);
            String adapted = tree.toSourceString().replaceAll("\\s+", "");
            assertTrue(adapted.contains("texture(VtlScene,screenUv)"));
            assertTrue(adapted.contains("cross(dFdx(vtlViewPos),dFdy(vtlViewPos))"));
            assertFalse(adapted.contains("texture(AlbedoSampler,"));
            assertFalse(adapted.contains("texture(NormalSampler,"));
            assertTrue(adapted.contains("voxelshadowVisibility("));
            assertTrue(adapted.contains("veilVolumeTransmission("));
        }
    }

    @Test
    void leavesUnrecognizedResourcePackShadersAlone() throws Exception {
        var tree = GlslParser.parse("void main() { vec4 albedoColor = vec4(1.0); }");
        String original = tree.toSourceString();
        IrisSpotlightCompat.supplyMaterial(tree);
        assertEquals(original, tree.toSourceString());
    }
}
