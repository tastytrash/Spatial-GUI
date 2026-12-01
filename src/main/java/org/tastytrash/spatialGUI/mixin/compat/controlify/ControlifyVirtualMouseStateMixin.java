//? if controlify {
//? if >=26.1.2 {
package org.tastytrash.spatialGUI.mixin.compat.controlify;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.tastytrash.spatialGUI.compat.ControlifyCompat;
import org.tastytrash.spatialGUI.render.SpatialGUIRenderer;

@Pseudo
@Mixin(targets = "dev.isxander.controlify.impl.screenop.VirtualMouseState", remap = false)
public class ControlifyVirtualMouseStateMixin {
    @Inject(method = {"updatePosition", "snapToPoint"}, at = @At("HEAD"), require = 0, remap = false)
    private void spatialGUI$moveStart(CallbackInfo ci) {
        ControlifyCompat.inVirtualMove = true;
    }

    @Inject(method = {"updatePosition", "snapToPoint"}, at = @At("RETURN"), require = 0, remap = false)
    private void spatialGUI$moveEnd(CallbackInfo ci) {
        ControlifyCompat.inVirtualMove = false;
    }

    @Inject(method = "addScroll", at = @At("HEAD"), cancellable = true, require = 0, remap = false)
    private void spatialGUI$noScrollInCrosshair(CallbackInfo ci) {
        if (SpatialGUIRenderer.isCrosshairModeActive()) ci.cancel();
    }
}
//?}
//?}
