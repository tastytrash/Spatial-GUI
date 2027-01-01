package org.tastytrash.spatialGUI.util;

import org.joml.*;
import org.tastytrash.spatialGUI.client.SpatialGUIClient;
import org.tastytrash.spatialGUI.compat.AeroCamSyncCompat;
import org.tastytrash.spatialGUI.compat.ModLoaded;
import org.tastytrash.spatialGUI.config.ConfigManager;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import org.tastytrash.spatialGUI.mixin.accessor.GameRendererInvoker;

import java.lang.Math;

public final class RenderUtil {
    private RenderUtil() {}

    public record ScreenShape(Matrix4f pose, float aspect, float scale, float arc) {
        public float halfWidth() { return aspect * 0.5f * scale; }
        public float halfHeight() { return 0.5f * scale; }
        public Vector3f right() { return pose.transformDirection(new Vector3f(1f, 0f, 0f)).normalize(); }
        public Vector3f up() { return pose.transformDirection(new Vector3f(0f, 1f, 0f)).normalize(); }
        public ScreenShape flat() { return new ScreenShape(pose, aspect, scale, 0f); }
    }

    public static void addQuadVertex(VertexConsumer buffer, Matrix4f pose, float x, float y, float z, float u, float v) {
        addQuadVertex(buffer, pose, x, y, z, u, v, 255, ConfigManager.config().screenAlpha);
    }

    public static void addQuadVertex(VertexConsumer buffer, Matrix4f pose, float x, float y, float z, float u, float v, int rgb, int a) {
        //? if >1.20.1 {
        buffer.addVertex(pose, x, y, z).setUv(u, v).setColor(rgb, rgb, rgb, a);
        //?} else {
        /*buffer.vertex(pose, x, y, z).uv(u, v).color(rgb, rgb, rgb, a).endVertex();
         *///?}
    }

    public static void addScreenQuad(VertexConsumer buffer, Matrix4f pose, float aspect) {
        addScreenQuad(buffer, pose, aspect, 255, ConfigManager.config().screenAlpha);
    }

    public static void addScreenQuad(VertexConsumer buffer, Matrix4f pose, float aspect, int rgb, int a) {
        float halfWidth = aspect * 0.5F;
        float halfHeight = 0.5F;
        if (ModLoaded.VULKANMOD) {
            addQuadVertex(buffer, pose, -halfWidth, -halfHeight, 0.0F, 0.0F, 1.0F, rgb, a);
            addQuadVertex(buffer, pose, halfWidth, -halfHeight, 0.0F, 1.0F, 1.0F, rgb, a);
            addQuadVertex(buffer, pose, halfWidth, halfHeight, 0.0F, 1.0F, 0.0F, rgb, a);
            addQuadVertex(buffer, pose, -halfWidth, halfHeight, 0.0F, 0.0F, 0.0F, rgb, a);
        } else {
            addQuadVertex(buffer, pose, -halfWidth, -halfHeight, 0.0F, 0.0F, 0.0F, rgb, a);
            addQuadVertex(buffer, pose, halfWidth, -halfHeight, 0.0F, 1.0F, 0.0F, rgb, a);
            addQuadVertex(buffer, pose, halfWidth, halfHeight, 0.0F, 1.0F, 1.0F, rgb, a);
            addQuadVertex(buffer, pose, -halfWidth, halfHeight, 0.0F, 0.0F, 1.0F, rgb, a);
        }
    }

    public static void applyScreenTransform(PoseStack matrices, boolean isFirstPerson,
            float yawRadians, float pitchRadians, ScreenTransformConfig config,
            double lookX, double lookY, double lookZ) {
        float yawOffsetRad = (float) Math.toRadians(config.yawOffset);
        float pitchOffsetRad = (float) Math.toRadians(config.pitchOffset);
        
        if (isFirstPerson) {
            matrices.translate(
                    lookX * config.distance + Math.cos(yawRadians) * config.sideOffset,
                    lookY * config.distance + config.heightOffset,
                    lookZ * config.distance + Math.sin(yawRadians) * config.sideOffset
            );
            matrices.mulPose(new Quaternionf()
                    .rotateY(-yawRadians + yawOffsetRad)
                    .rotateX(-pitchRadians + pitchOffsetRad)
                    //? if >1.20.1 {
                    .get(new Matrix4f())
                    //?}
            );
        } else {
            matrices.translate(
                    -Mth.sin(yawRadians) * config.distance + Math.cos(yawRadians) * config.sideOffset,
                    config.heightOffset,
                    Mth.cos(yawRadians) * config.distance + Math.sin(yawRadians) * config.sideOffset
            );
            matrices.mulPose(new Quaternionf()
                    .rotateY(-yawRadians + yawOffsetRad)
                    .rotateX(pitchOffsetRad)
                    //? if >1.20.1 {
                    .get(new Matrix4f())
                    //?}
            );
        }
    }

    public record ScreenTransformConfig(float distance, float sideOffset, float heightOffset, float yawOffset, float pitchOffset, float scale) { }

    private static float calculateFovScaleMultiplier(boolean autoScaleByFov, boolean settled) {
        if (!autoScaleByFov) return 1.0f;

        //? if >=26.1.2 {
        float currentFov = settled ? settledFov() : cameraFov();
        //?} else {
        /*float currentFov = settledFov();
        *///?}
        float baselineFov = (float) ConfigManager.config().autoScaleBaselineFov;
        float power = (float) ConfigManager.config().autoScaleScreenPower;

        float ratio = currentFov / baselineFov;
        return (float) Math.pow(ratio, power);
    }

    public static ScreenTransformConfig getScreenTransformConfig(boolean isFirstPerson) {
        return createScreenTransformConfig(isFirstPerson, false);
    }

    public static ScreenTransformConfig getSettledScreenTransformConfig(boolean isFirstPerson) {
        return createScreenTransformConfig(isFirstPerson, true);
    }

    private static ScreenTransformConfig createScreenTransformConfig(boolean isFirstPerson, boolean settled) {
        float fovMultiplier = calculateFovScaleMultiplier(ConfigManager.config().autoScaleByFov, settled);

        if (isFirstPerson) {
            return new ScreenTransformConfig(
                    (float) ConfigManager.config().firstPersonScreenDistance,
                    (float) ConfigManager.config().firstPersonScreenSideOffset,
                    (float) ConfigManager.config().firstPersonScreenHeightOffset,
                    (float) ConfigManager.config().firstPersonScreenYawOffset,
                    (float) ConfigManager.config().firstPersonScreenPitchOffset,
                    (float) ConfigManager.config().firstPersonScreenScale * fovMultiplier
            );
        }

        float thirdPersonFovMultiplier = 1.0f + (fovMultiplier - 1.0f) * (float) ConfigManager.config().autoScaleThirdPersonScreenMultiplier;
        float sideOffset = (float) ConfigManager.config().screenSideOffset;
        float heightOffset = (float) ConfigManager.config().screenHeightOffset;
        float yawOffset = (float) ConfigManager.config().screenYawOffset;

        var player = Minecraft.getInstance().player;
        if (player != null && player.isFallFlying()) {
            sideOffset += (float) ConfigManager.config().elytraFlyingSideOffset;
            heightOffset += (float) ConfigManager.config().elytraFlyingHeightOffset;
        }

        if (ConfigManager.config().mirrorThirdPerson) {
            sideOffset = -sideOffset;
            yawOffset = -yawOffset;
        }

        float recipeViewerMultiplier = ModLoaded.RECIPE_VIEWER
                ? (float) ConfigManager.config().recipeViewerScaleMultiplier
                : 1.0f;

        return new ScreenTransformConfig(
                (float) ConfigManager.config().screenDistance,
                sideOffset,
                heightOffset,
                yawOffset,
                (float) ConfigManager.config().screenPitchOffset,
                (float) ConfigManager.config().screenScale * thirdPersonFovMultiplier * recipeViewerMultiplier
        );
    }

    private static float cameraFov() {
        Minecraft mc = Minecraft.getInstance();
        var camera = mc.gameRenderer.getMainCamera();
        //? if >=26.1.2 {
        return camera.getFov();
        //?} else if >1.20.1 {
        /*return (float) ((GameRendererInvoker) mc.gameRenderer).spatialGUI$getFov(camera, camera.getPartialTickTime(), true);
        *///?} else {
        /*return (float) ((GameRendererInvoker) mc.gameRenderer).spatialGUI$getFov(camera, mc.getFrameTime(), true);
        *///?}
    }

    private static float settledFov() {
        return ConfigManager.config().overrideFov ? ConfigManager.config().getEffectiveTargetFov() : cameraFov();
    }

    private static Vector3d cameraRay(double mouseX, double mouseY, float yaw, float pitch, float fov) {
        var window = Minecraft.getInstance().getWindow();
        double tan = Math.tan(Math.toRadians(fov / 2.0));
        double aspect = (double) window.getScreenWidth() / window.getScreenHeight();
        Vector3d ray = new Vector3d(
                (mouseX / window.getScreenWidth() * 2.0 - 1.0) * tan * aspect,
                (1.0 - mouseY / window.getScreenHeight() * 2.0) * tan,
                -1.0)
                .rotateX(Math.toRadians(-pitch))
                .rotateY(Math.toRadians(180.0 - yaw))
                .normalize();
        //? if aerocamsync {
        /*float[] tilted = {(float) ray.x, (float) ray.y, (float) ray.z};
        AeroCamSyncCompat.tiltRay(tilted, Minecraft.getInstance().gameRenderer.getMainCamera().getPartialTickTime());
        ray.set(tilted[0], tilted[1], tilted[2]);
        *///?}
        return ray;
    }

    public static Vector2f getScreenUv(double mouseX, double mouseY, ScreenShape shape) {
        return getScreenUv(cameraRay(mouseX, mouseY, CameraUtil.yaw(), CameraUtil.pitch(), cameraFov()), shape);
    }

    private static Vector2f getScreenUv(Vector3d cameraRay, ScreenShape shape) {
        Matrix4d inverse = new Matrix4d(shape.pose()).invert();
        Vector3d pos = inverse.transformPosition(new Vector3d());
        Vector3d ray = inverse.transformDirection(cameraRay);
        double arc = shape.arc();
        double radius = shape.aspect() / arc;

        double t;
        if (arc == 0) {
            t = -pos.z / ray.z;
        } else {
            double z = pos.z - radius;
            double a = ray.x * ray.x + ray.z * ray.z;
            double b = pos.x * ray.x + z * ray.z;
            double root = Math.sqrt(b * b - a * (pos.x * pos.x + z * z - radius * radius));
            t = (-b - root) / a;
            if (t <= 0) t = (-b + root) / a;
        }
        if (!(t > 0) || !Double.isFinite(t)) return null;

        pos.fma(t, ray);
        double u = arc == 0 ? pos.x / shape.aspect() : Math.atan2(pos.x / radius, 1.0 - pos.z / radius) / arc;
        return new Vector2f((float) u + 0.5f, (float) pos.y + 0.5f);
    }

    public static Vector2d getScreenPosition(double mouseX, double mouseY, ScreenShape shape) {
        return toScreenPosition(getScreenUv(mouseX, mouseY, shape));
    }

    public static Vector2d getSettledScreenPosition(double mouseX, double mouseY, ScreenShape settledShape) {
        Vector3d ray = cameraRay(mouseX, mouseY, SpatialGUIClient.getCameraTargetYaw(), SpatialGUIClient.getCameraTargetPitch(), settledFov());
        return toScreenPosition(getScreenUv(ray, settledShape));
    }

    private static Vector2d toScreenPosition(Vector2f uv) {
        if (uv == null) return null;
        var window = Minecraft.getInstance().getWindow();
        return new Vector2d(Mth.clamp(uv.x, 0.0f, 1.0f) * window.getWidth(), (1.0 - Mth.clamp(uv.y, 0.0f, 1.0f)) * window.getHeight());
    }

    public static boolean isMouseOver(double mouseX, double mouseY, ScreenShape shape) {
        Vector2f uv = shape == null ? null : getScreenUv(mouseX, mouseY, shape);
        return uv != null && uv.x >= 0f && uv.x <= 1f && uv.y >= 0f && uv.y <= 1f;
    }

    public static void addCurvedScreenQuad(VertexConsumer buffer, Matrix4f pose, float aspect, float arcRadians, int segments) {
        addCurvedScreenQuad(buffer, pose, aspect, arcRadians, segments, 255, ConfigManager.config().screenAlpha);
    }

    public static void addCurvedScreenQuad(VertexConsumer buffer, Matrix4f pose, float aspect, float arcRadians, int segments, int rgb, int a) {
        float radius = aspect / arcRadians;
        float halfArc = arcRadians * 0.5F;
        float prevX = radius * (float) Math.sin(-halfArc);
        float prevZ = radius * (1.0F - (float) Math.cos(-halfArc));
        float prevU = 0.0F;
        for (int i = 1; i <= segments; i++) {
            float angle = -halfArc + arcRadians * (i / (float) segments);
            float x = radius * (float) Math.sin(angle);
            float z = radius * (1.0F - (float) Math.cos(angle));
            float u = i / (float) segments;

            if (ModLoaded.VULKANMOD) {
                addQuadVertex(buffer, pose, prevX, -0.5F, prevZ, prevU, 1.0F, rgb, a);
                addQuadVertex(buffer, pose, x, -0.5F, z, u, 1.0F, rgb, a);
                addQuadVertex(buffer, pose, x, 0.5F, z, u, 0.0F, rgb, a);
                addQuadVertex(buffer, pose, prevX, 0.5F, prevZ, prevU, 0.0F, rgb, a);
            } else {
                addQuadVertex(buffer, pose, prevX, -0.5F, prevZ, prevU, 0.0F, rgb, a);
                addQuadVertex(buffer, pose, x, -0.5F, z, u, 0.0F, rgb, a);
                addQuadVertex(buffer, pose, x, 0.5F, z, u, 1.0F, rgb, a);
                addQuadVertex(buffer, pose, prevX, 0.5F, prevZ, prevU, 1.0F, rgb, a);
            }

            prevX = x;
            prevZ = z;
            prevU = u;
        }
    }
}
