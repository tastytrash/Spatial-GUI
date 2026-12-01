package org.tastytrash.spatialGUI.config.preview;

import dev.isxander.yacl3.config.v2.api.ConfigField;
import dev.isxander.yacl3.config.v2.api.autogen.CustomImage;
import dev.isxander.yacl3.config.v2.api.autogen.OptionAccess;
import dev.isxander.yacl3.gui.image.ImageRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import org.tastytrash.spatialGUI.config.SpatialGUIConfig.EasingType;
import org.tastytrash.spatialGUI.util.AnimationUtil;
import org.tastytrash.spatialGUI.util.UiColors;

import java.util.concurrent.CompletableFuture;

public final class AnimationPreview implements ImageRenderer {
    private final OptionAccess access;

    private AnimationPreview(OptionAccess access) {
        this.access = access;
    }

    public static final class Factory implements CustomImage.CustomImageFactory<Object> {
        @Override
        public CompletableFuture<ImageRenderer> createImage(Object value, ConfigField<Object> field, OptionAccess access) {
            return CompletableFuture.completedFuture(new AnimationPreview(access));
        }
    }

    @Override
    public int render(GuiGraphicsExtractor graphics, int x, int y, int renderWidth, float tickDelta) {
        int height = renderWidth / 2;

        boolean scaleOn = (boolean) pending("enableScaleAnimation");
        boolean fadeOn = (boolean) pending("enableFadeAnimation");
        int scaleMs = Math.max(1, (int) pending("openAnimationDurationMs"));
        int fadeMs = Math.max(1, (int) pending("fadeDurationMs"));
        float startScale = (int) pending("animationStartScalePercent") / 100f;
        EasingType easing = (EasingType) pending("animationEasing");

        long elapsed = System.currentTimeMillis() % (Math.max(scaleMs, fadeMs) + 700L);
        float scale = scaleOn ? Mth.lerp(AnimationUtil.applyEasing(easing, Math.min(1f, elapsed / (float) scaleMs)), startScale, 1f) : 1f;
        float alpha = fadeOn ? Math.min(1f, elapsed / (float) fadeMs) : 1f;

        graphics.centeredText(Minecraft.getInstance().font, Component.translatable("yacl3.spatial-gui.config.preview.title"), x + renderWidth / 2, y, UiColors.WHITE);

        int halfWidth = Math.round(renderWidth * 0.3f * scale);
        int halfHeight = Math.round(height * 0.35f * scale);
        int centerX = x + renderWidth / 2;
        int centerY = y + height / 2 + 5;
        int left = centerX - halfWidth;
        int top = centerY - halfHeight;
        int right = centerX + halfWidth;
        int bottom = centerY + halfHeight;

        int alphaByte = Math.round(alpha * 255);
        int background = (alphaByte << 24) | (UiColors.DARK_GRAY & 0xFFFFFF);
        int borderColor = (alphaByte << 24) | (UiColors.SKY_BLUE & 0xFFFFFF);

        graphics.fill(left, top, right, bottom, background);
        graphics.outline(left, top, right - left, bottom - top, borderColor);
        graphics.outline(left + 1, top + 1, right - left - 2, bottom - top - 2, borderColor);
        return height;
    }

    private Object pending(String field) {
        return access.getOption(field).pendingValue();
    }

    @Override
    public void close() {
    }
}
