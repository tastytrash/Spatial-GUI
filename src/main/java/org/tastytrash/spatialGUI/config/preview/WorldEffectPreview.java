package org.tastytrash.spatialGUI.config.preview;

import dev.isxander.yacl3.config.v2.api.ConfigField;
import dev.isxander.yacl3.config.v2.api.autogen.CustomImage;
import dev.isxander.yacl3.config.v2.api.autogen.OptionAccess;
import dev.isxander.yacl3.gui.image.ImageRenderer;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.util.Mth;
import org.tastytrash.spatialGUI.config.SpatialGUIConfig.WorldEffect;

import java.util.concurrent.CompletableFuture;

public final class WorldEffectPreview implements ImageRenderer {
    private static final int GRADIENT_HEIGHT = 16;
    private static final int GAP = 4;

    private final OptionAccess access;

    private WorldEffectPreview(OptionAccess access) {
        this.access = access;
    }

    public static final class Factory implements CustomImage.CustomImageFactory<Object> {
        @Override
        public CompletableFuture<ImageRenderer> createImage(Object value, ConfigField<Object> field, OptionAccess access) {
            return CompletableFuture.completedFuture(new WorldEffectPreview(access));
        }
    }

    @Override
    public int render(GuiGraphicsExtractor graphics, int x, int y, int renderWidth, float tickDelta) {
        WorldEffect effect = (WorldEffect) pending("worldEffect");
        int blockWidth = Math.max(1, renderWidth / 16);
        int afterTop = y + GRADIENT_HEIGHT + GAP;

        for (int column = 0; column < renderWidth; column++) {
            float position = column / (float) renderWidth;
            float sourcePosition = effect == WorldEffect.PIXELATE ? blockCenter(column, blockWidth, renderWidth) : position;

            graphics.fill(x + column, y, x + column + 1, y + GRADIENT_HEIGHT, color(position));
            graphics.fill(x + column, afterTop, x + column + 1, afterTop + GRADIENT_HEIGHT, apply(effect, color(sourcePosition)));
        }
        return GRADIENT_HEIGHT * 2 + GAP;
    }

    private static float blockCenter(int column, int blockWidth, int width) {
        float center = (column / blockWidth) * blockWidth + blockWidth / 2f;
        return Math.min(1f, center / width);
    }

    private static int color(float t) {
        return 0xFF000000 | Mth.hsvToRgb(t * 0.85f, 0.65f, 0.9f);
    }

    private static int apply(WorldEffect effect, int argb) {
        float r = argb >> 16 & 0xFF;
        float g = argb >> 8 & 0xFF;
        float b = argb & 0xFF;
        float gray = r * 0.2126f + g * 0.7152f + b * 0.0722f;
        return switch (effect) {
            case DIM -> rgb(r * 0.5f, g * 0.5f, b * 0.5f);
            case DARK -> rgb(r * 0.25f, g * 0.25f, b * 0.25f);
            case GRAYSCALE -> rgb(gray, gray, gray);
            case DESATURATE -> rgb(Mth.lerp(0.6f, r, gray), Mth.lerp(0.6f, g, gray), Mth.lerp(0.6f, b, gray));
            default -> argb;
        };
    }

    private static int rgb(float r, float g, float b) {
        return 0xFF000000 | Math.round(r) << 16 | Math.round(g) << 8 | Math.round(b);
    }

    private Object pending(String field) {
        return access.getOption(field).pendingValue();
    }

    @Override
    public void close() {
    }
}