package org.tastytrash.spatialGUI.mixin.compat;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.tastytrash.spatialGUI.client.SpatialGUIClient;

@Pseudo
@Mixin(targets = "xaero.map.MapProcessor", remap = false)
public class XaeroWorldMapMixin {
    @ModifyReturnValue(method = "actuallySkippingWorldRender", at = @At("RETURN"), remap = false, require = 0)
    private boolean spatialGUI$keepWorldRendering(boolean skipping) {
        if (!skipping) return false;
        var renderer = SpatialGUIClient.renderer();
        boolean spatialActive = renderer != null && SpatialGUIClient.isEnabled()
                && (renderer.shouldCapture() || renderer.isClosing());
        return !spatialActive;
    }
}
