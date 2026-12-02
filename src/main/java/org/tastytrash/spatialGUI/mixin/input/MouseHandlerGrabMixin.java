package org.tastytrash.spatialGUI.mixin.input;

import net.minecraft.client.MouseHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.tastytrash.spatialGUI.client.SpatialGUIClient;
import org.tastytrash.spatialGUI.mixin.accessor.MouseHandlerAccessor;
import org.tastytrash.spatialGUI.util.MouseHandlerUtil;

@Mixin(value = MouseHandler.class, priority = 900)
public class MouseHandlerGrabMixin {
    @Inject(method = "grabMouse", at = @At("HEAD"))
    private void spatialGUI$restorePhysicalCursor(CallbackInfo ci) {
        if (!SpatialGUIClient.isEnabled()) return;
        var acc = (MouseHandlerAccessor) this;
        if (acc.getMouseGrabbed()) return;
        acc.setRawXpos(MouseHandlerUtil.getPhysicalX(acc.getRawXpos()));
        acc.setRawYpos(MouseHandlerUtil.getPhysicalY(acc.getRawYpos()));
    }
}
