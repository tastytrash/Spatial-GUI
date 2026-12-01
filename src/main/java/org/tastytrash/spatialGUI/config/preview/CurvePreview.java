package org.tastytrash.spatialGUI.config.preview;

import dev.isxander.yacl3.config.v2.api.ConfigField;
import dev.isxander.yacl3.config.v2.api.autogen.CustomImage;
import dev.isxander.yacl3.config.v2.api.autogen.OptionAccess;
import dev.isxander.yacl3.gui.image.ImageRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import org.tastytrash.spatialGUI.util.DrawUtil;
import org.tastytrash.spatialGUI.util.UiColors;

import java.util.concurrent.CompletableFuture;

public final class CurvePreview implements ImageRenderer {
    private final OptionAccess access;
    private final boolean thirdPerson;

    private CurvePreview(OptionAccess access, boolean thirdPerson) {
        this.access = access;
        this.thirdPerson = thirdPerson;
    }

    public static final class Factory implements CustomImage.CustomImageFactory<Object> {
        @Override
        public CompletableFuture<ImageRenderer> createImage(Object value, ConfigField<Object> field, OptionAccess access) {
            boolean thirdPerson = field.access().name().startsWith("thirdPerson");
            return CompletableFuture.completedFuture(new CurvePreview(access, thirdPerson));
        }
    }

    @Override
    public int render(GuiGraphicsExtractor graphics, int x, int y, int renderWidth, float tickDelta) {
        int height = renderWidth / 2 + 32;
        String prefix = thirdPerson ? "thirdPersonCurvedScreen" : "curvedScreen";
        int degrees = (int) pending(prefix + "ArcDegrees");
        if (degrees == 0) degrees = 1;

        float arc = (float) -Math.toRadians(degrees);
        float radius = renderWidth / arc;
        float cx = x + renderWidth / 2.0F;
        float cy = y + height / 2.0F;

        for (int i = 0; i < renderWidth; i++) {
            float angle = arc * (i / (float) renderWidth - 0.5F);
            int px = (int) (cx + radius * (float) Math.sin(angle));
            int py = (int) (cy - radius * (1.0F - (float) Math.cos(angle)));
            graphics.fill(px, py, px + 1, py + 1, 0xFFFFFFFF);
        }

        graphics.centeredText(Minecraft.getInstance().font, Component.translatable("yacl3.spatial-gui.config.preview.top-down"), x + renderWidth / 2, y + 10, UiColors.WHITE);

        int scale = 2;
        DrawUtil.pushScale(graphics, scale);
        graphics.centeredText(Minecraft.getInstance().font, "↑", (x + renderWidth / 2) / scale, (y + height - 30) / scale, UiColors.WHITE);
        DrawUtil.popScale(graphics);

        return height;
    }

    private Object pending(String field) {
        return access.getOption(field).pendingValue();
    }

    @Override
    public void close() {
    }
}
