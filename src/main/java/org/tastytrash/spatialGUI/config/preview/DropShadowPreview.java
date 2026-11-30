package org.tastytrash.spatialGUI.config.preview;

import dev.isxander.yacl3.config.v2.api.ConfigField;
import dev.isxander.yacl3.config.v2.api.autogen.CustomImage;
import dev.isxander.yacl3.config.v2.api.autogen.OptionAccess;
import dev.isxander.yacl3.gui.image.ImageRenderer;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.util.Mth;
import org.tastytrash.spatialGUI.util.UiColors;

import java.util.concurrent.CompletableFuture;

public final class DropShadowPreview implements ImageRenderer {
    private static final double MAX_OFFSET = 0.05;
    private static final int MAX_OFFSET_PX = 10;

    private final OptionAccess access;

    private DropShadowPreview(OptionAccess access) {
        this.access = access;
    }

    public static final class Factory implements CustomImage.CustomImageFactory<Object> {
        @Override
        public CompletableFuture<ImageRenderer> createImage(Object value, ConfigField<Object> field, OptionAccess access) {
            return CompletableFuture.completedFuture(new DropShadowPreview(access));
        }
    }

    @Override
    public int render(GuiGraphicsExtractor graphics, int x, int y, int renderWidth, float tickDelta) {
        int height = renderWidth / 2;

        int alpha = Mth.clamp((int) pending("dropShadowAlpha"), 0, 255);
        int dx = offsetToPx((double) pending("dropShadowHorizontalOffset"));
        int dy = -offsetToPx((double) pending("dropShadowVerticalOffset"));

        graphics.fill(x, y, x + renderWidth, y + height, UiColors.withOpacity(UiColors.LIGHT_GRAY, 40));

        int panelWidth = renderWidth / 2;
        int panelHeight = height * 3 / 5;
        int left = x + (renderWidth - panelWidth) / 2;
        int top = y + (height - panelHeight) / 2;
        int right = left + panelWidth;
        int bottom = top + panelHeight;

        graphics.fill(left + dx, top + dy, right + dx, bottom + dy, alpha << 24);
        graphics.fill(left, top, right, bottom, UiColors.SKY_BLUE);
        graphics.fill(left + 1, top + 1, right - 1, bottom - 1, UiColors.DARKEST_GRAY);

        return height;
    }

    private static int offsetToPx(double offset) {
        return (int) Math.round(Mth.clamp(offset / MAX_OFFSET, -1.0, 1.0) * MAX_OFFSET_PX);
    }

    private Object pending(String field) {
        return access.getOption(field).pendingValue();
    }

    @Override
    public void close() {
    }
}
