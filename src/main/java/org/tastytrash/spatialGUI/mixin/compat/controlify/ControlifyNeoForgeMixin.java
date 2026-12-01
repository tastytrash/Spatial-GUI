
//? if >=26.1.2 {
//? if neoforge {
/*package org.tastytrash.spatialGUI.mixin.compat;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.tastytrash.spatialGUI.api.SpatialGUIAPI;
import org.tastytrash.spatialGUI.client.SpatialGUIClient;
import org.tastytrash.spatialGUI.render.SpatialGUIRenderer;

@Pseudo
@Mixin(targets = "dev.isxander.controlify.impl.screenop.ScreenContextImpl", remap = false)
public class ControlifyNeoForgeMixin {
    @Inject(method = "extractRenderState", at = @At("HEAD"), cancellable = true, require = 0, remap = false)
    private void spatialGUI$onlyDrawInIsolated(CallbackInfo ci) {
        if (SpatialGUIClient.isEnabled()
                && SpatialGUIClient.shouldHookScreen(SpatialGUIAPI.getCurrentScreen())
                && !SpatialGUIRenderer.isExtractingScreen) {
            ci.cancel();
        }
    }
}
*///?}
//?}