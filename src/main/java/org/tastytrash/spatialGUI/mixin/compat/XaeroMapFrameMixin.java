package org.tastytrash.spatialGUI.mixin.compat;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

//? if >1.21.1 {
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.tastytrash.spatialGUI.client.SpatialGUIClient;
import org.tastytrash.spatialGUI.compat.XaeroCompat;
import org.tastytrash.spatialGUI.render.SpatialGUIRenderer;
//?}
//? if >=26.1.2 {
import net.minecraft.client.renderer.state.gui.GuiElementRenderState;
import net.minecraft.client.renderer.state.gui.GuiRenderState;
//?} else if >1.21.1 {
/*import net.minecraft.client.gui.render.state.GuiElementRenderState;
import net.minecraft.client.gui.render.state.GuiRenderState;
*///?} else {
/*import net.minecraft.client.gui.Gui;
*///?}

//? if >1.21.1 {
@Mixin(GuiRenderState.class)
public class XaeroMapFrameMixin {
    @Unique private static boolean redirecting;

    //? if >=26.1.2 {
    @Inject(method = "addGuiElement", at = @At("HEAD"), cancellable = true, require = 0)
    //?} else {
    /*@Inject(method = "submitGuiElement", at = @At("HEAD"), cancellable = true, require = 0)
     *///?}
    private void spatialGUI$redirectXaeroMapFrame(GuiElementRenderState element, CallbackInfo ci) {
        if (redirecting || !SpatialGUIRenderer.isExtractingScreen || !XaeroCompat.isMapFrame(element)) return;
        var renderer = SpatialGUIClient.renderer();
        if (renderer == null) return;
        redirecting = true;
        try {
            XaeroCompat.redirectMapFrame(renderer, element);
        } finally {
            redirecting = false;
        }
        ci.cancel();
    }
}
//?}
