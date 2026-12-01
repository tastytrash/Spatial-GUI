//? if controlify {
package org.tastytrash.spatialGUI.mixin.compat.controlify;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.tastytrash.spatialGUI.render.SpatialGUIRenderer;
//? if >=26.1.2 {
import dev.isxander.controlify.impl.gui.guide.GuideInstanceImpl;
//?} else {
/*import dev.isxander.controlify.gui.guide.GuideDomain;
*///?}

@Pseudo
//? if >=26.1.2 {
@Mixin(targets = "dev.isxander.controlify.impl.gui.guide.GuideRenderer", remap = false)
//?} else {
/*@Mixin(targets = "dev.isxander.controlify.gui.guide.GuideRenderer", remap = false)
*///?}
public class ControlifyGuideMixin {
    //? if >=26.1.2 {
    @WrapMethod(method = "extractRenderState", require = 0, remap = false)
    private static void spatialGUI$skipWindowOverride(GuiGraphicsExtractor graphics, GuideInstanceImpl<?> guideInstance, Minecraft minecraft, boolean bottomAligned, boolean textContrast, int guiScale, Operation<Void> original) {
        if (!SpatialGUIRenderer.isExtractingScreen) {
            original.call(graphics, guideInstance, minecraft, bottomAligned, textContrast, guiScale);
            return;
        }
        boolean prev = SpatialGUIRenderer.skipWindowOverride;
        SpatialGUIRenderer.skipWindowOverride = true;
        try {
            original.call(SpatialGUIRenderer.cursorTarget, guideInstance, minecraft, bottomAligned, textContrast, guiScale);
        } finally {
            SpatialGUIRenderer.skipWindowOverride = prev;
        }
    }
    //?} else {
    /*@WrapMethod(method = "render(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Ldev/isxander/controlify/gui/guide/GuideDomain;Lnet/minecraft/client/Minecraft;ZZ)V", require = 0, remap = false)
    private static void spatialGUI$skipWindowOverride(GuiGraphicsExtractor graphics, GuideDomain<?> domain, Minecraft minecraft, boolean bottomAligned, boolean textContrast, Operation<Void> original) {
        if (!SpatialGUIRenderer.isExtractingScreen) {
            original.call(graphics, domain, minecraft, bottomAligned, textContrast);
            return;
        }
        boolean prev = SpatialGUIRenderer.skipWindowOverride;
        SpatialGUIRenderer.skipWindowOverride = true;
        try {
            original.call(SpatialGUIRenderer.cursorTarget, domain, minecraft, bottomAligned, textContrast);
        } finally {
            SpatialGUIRenderer.skipWindowOverride = prev;
        }
    }
    *///?}
}
//?}
