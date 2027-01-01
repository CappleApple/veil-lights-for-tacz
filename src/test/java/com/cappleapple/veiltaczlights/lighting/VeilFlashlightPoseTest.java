package com.cappleapple.veiltaczlights.lighting;

import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

class VeilFlashlightPoseTest {
    @Test
    void shaderHandTracksYawPitchAndRollIncludingTheLensOffset() {
        Matrix4f hand = new Matrix4f().translation(0.16F, -0.24F, -0.72F);
        for (float yaw : new float[]{0, 0.7F, 1.57F, 3.14F, -2.4F}) {
            Quaternionf camera = new Quaternionf().rotationYXZ(yaw, -0.62F, 0.19F);
            Matrix4fc emitter = VeilFlashlightManager.cameraRelativePose(hand, true, new Matrix4f(), camera);
            assertVector(camera.transform(new Vector3f(0.16F, -0.24F, -0.72F)),
                    emitter.transformPosition(new Vector3f()));
            assertVector(camera.transform(new Vector3f(0, 0, -1)),
                    emitter.transformDirection(new Vector3f(0, 0, -1)));
            assertVector(camera.transform(new Vector3f(0, 1, 0)),
                    emitter.transformDirection(new Vector3f(0, 1, 0)));
        }
    }

    @Test
    void vanillaHandAlreadyIncludesCameraRotation() {
        Quaternionf camera = new Quaternionf().rotationYXZ(1.3F, -0.5F, 0.06F);
        Matrix4f view = new Matrix4f().rotation(camera).invert();
        Matrix4f hand = new Matrix4f().rotation(camera).translate(0.12F, -0.16F, -0.8F)
                .rotateX(0.21F).rotateZ(-0.2F).scale(0.6F);
        Matrix4f original = new Matrix4f(hand);
        Matrix4fc emitter = VeilFlashlightManager.cameraRelativePose(hand, true, view, camera);
        assertPose(original, emitter);
        assertEquals(original, hand);
    }

    @Test
    void movingBobBetweenTheHandAndModelViewPreservesTheAnimatedPose() {
        Quaternionf camera = new Quaternionf().rotationYXZ(-1.05F, 0.42F, -0.31F);
        Matrix4f bob = new Matrix4f().translation(0.02F, -0.01F, 0.0F).rotateZ(-0.11F);
        Matrix4f originalBob = new Matrix4f(bob);
        Matrix4f lamp = new Matrix4f().translation(0.2F, -0.3F, -0.7F).rotateY(-0.25F);
        Matrix4f vanilla = new Matrix4f().rotation(camera).mul(bob).mul(lamp);
        assertPose(vanilla, VeilFlashlightManager.cameraRelativePose(lamp, true, bob, camera));
        assertEquals(originalBob, bob);
    }

    @Test
    void thirdPersonAlreadyUsesWorldAxes() {
        Matrix4f lamp = new Matrix4f().translation(5, 3, -8).rotateY(1.2F);
        Matrix4f view = new Matrix4f().rotateX(0.3F).rotateY(0.6F);
        Quaternionf camera = new Quaternionf().rotationY(-1.5F);
        assertSame(lamp, VeilFlashlightManager.cameraRelativePose(lamp, false, view, camera));
    }

    private static void assertPose(Matrix4fc expected, Matrix4fc actual) {
        assertVector(expected.transformPosition(new Vector3f()), actual.transformPosition(new Vector3f()));
        assertVector(expected.transformDirection(new Vector3f(0, 0, -1)),
                actual.transformDirection(new Vector3f(0, 0, -1)));
        assertVector(expected.transformDirection(new Vector3f(0, 1, 0)),
                actual.transformDirection(new Vector3f(0, 1, 0)));
    }

    private static void assertVector(Vector3f expected, Vector3f actual) {
        assertEquals(expected.x, actual.x, 1.0E-5F);
        assertEquals(expected.y, actual.y, 1.0E-5F);
        assertEquals(expected.z, actual.z, 1.0E-5F);
    }
}
