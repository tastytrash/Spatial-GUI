package org.tastytrash.spatialGUI.compat;

//? if >1.21.1 {
import net.minecraft.client.Minecraft;
import org.tastytrash.spatialGUI.SpatialGUI;
import org.tastytrash.spatialGUI.render.SpatialGUIRenderer;
//?}
//? if >=26.1.2 {
import net.minecraft.client.renderer.state.gui.GuiElementRenderState;
//?} else if >1.21.1 {
/*import net.minecraft.client.gui.render.state.GuiElementRenderState;
*///?}

//? if >1.21.1 {
public final class XaeroCompat {
    private static Object mapFramePipeline;
    private static boolean resolved;

    private XaeroCompat() {}

    public static boolean isMapFrame(GuiElementRenderState element) {
        if (!resolved) {
            resolved = true;
            try {
                mapFramePipeline = Class.forName("xaero.lib.client.graphics.XaeroRenderType").getField("RP_MAP_FRAME").get(null);
            } catch (ReflectiveOperationException | LinkageError e) {
                SpatialGUI.LOGGER.warn("Couldn't find Xaero's map frame pipeline: {}", e.getMessage());
            }
        }
        return mapFramePipeline != null && element.pipeline() == mapFramePipeline;
    }

    public static void redirectMapFrame(SpatialGUIRenderer renderer, GuiElementRenderState element) {
        var window = Minecraft.getInstance().getWindow();
        renderer.createIsolatedGraphics().fill(0, 0, window.getWidth(), window.getHeight(), 0xFF000000);
        //? if >=26.1.2 {
        renderer.getScreenRenderState().addGuiElement(element);
         //?} else {
        /*renderer.getScreenRenderState().submitGuiElement(element);
        *///?}
    }
}
//?}