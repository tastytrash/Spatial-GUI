package org.tastytrash.spatialGUI.mixin.compat;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.tastytrash.spatialGUI.api.SpatialGUIAPI;

@Pseudo
@Mixin(targets = "xaero.hud.minimap.waypoint.render.world.WaypointWorldRenderer", remap = false)
public class XaeroMinimapWaypointMixin {
    @ModifyReturnValue(method = "shouldRender", at = @At("RETURN"), remap = false, require = 0)
    private boolean spatialGUI$hideWaypointsForScreen(boolean original) {
        return original && !SpatialGUIAPI.isScreenInWorld();
    }
}
