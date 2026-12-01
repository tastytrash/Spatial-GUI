//? if >=26.1.2 {
package org.tastytrash.spatialGUI.mixin.compat.controlify;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.tastytrash.spatialGUI.api.SpatialGUIAPI;
import org.tastytrash.spatialGUI.editor.EditorScreen;
import org.tastytrash.spatialGUI.render.SpatialGUIRenderer;

@Pseudo
@Mixin(targets = "dev.isxander.controlify.impl.screenop.behaviours.virtualmouse.CursorRenderBehaviour", remap = false)
public class ControlifyCursorRenderMixin {
    @ModifyExpressionValue(method = "extractRenderState", at = @At(value = "INVOKE", target = "Ldev/isxander/controlify/impl/screenop/VirtualMouseState;isEnabled()Z"), require = 0, remap = false)
    private boolean spatialGUI$hideCursorInCrosshair(boolean enabled) {
        return enabled
                && !SpatialGUIRenderer.isCrosshairModeActive()
                && !(SpatialGUIAPI.getCurrentScreen() instanceof EditorScreen);
    }
}
//?}
