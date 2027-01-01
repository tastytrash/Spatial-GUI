package org.tastytrash.spatialGUI.mixin.hud;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.tastytrash.spatialGUI.api.SpatialGUIAPI;
import org.tastytrash.spatialGUI.client.SpatialGUIClient;
import org.tastytrash.spatialGUI.render.SpatialGUIRenderer;
import net.minecraft.client.gui.GuiGraphicsExtractor;
//? if >1.20.1 {
import net.minecraft.client.DeltaTracker;

//?} else if fabric {
/*import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import net.minecraft.client.gui.components.ChatComponent;
*///?}

//? if >=26.2 {
/*@Mixin(net.minecraft.client.gui.Hud.class)
 *///?} else {
@Mixin(net.minecraft.client.gui.Gui.class)
//?}
public abstract class HudMixin {
    @Unique private boolean spatialGUI$vanillaHidden;
    //? if >=26.2 {
    /*@Shadow private boolean isHidden;
     *///?}

    //? if >1.21.11 {
    @Shadow protected abstract void extractVignette(GuiGraphicsExtractor graphics, Entity camera);
    @Unique private void spatialGUI$drawVignette(GuiGraphicsExtractor graphics) {
        Minecraft mc = Minecraft.getInstance();
        if (!spatialGUI$vanillaHidden && mc.options.vignette().get()) extractVignette(graphics, mc.getCameraEntity());
    }
    //?} else if 1.21.11 {
    /*@Shadow protected abstract void renderVignette(GuiGraphicsExtractor graphics, Entity camera);
    @Unique private void spatialGUI$drawVignette(GuiGraphicsExtractor graphics) {
        Minecraft mc = Minecraft.getInstance();
        if (!spatialGUI$vanillaHidden && mc.options.vignette().get()) renderVignette(graphics, mc.getCameraEntity());
    }
    *///?} else {
    /*@Shadow protected abstract void renderVignette(GuiGraphicsExtractor graphics, Entity camera);
    @Unique private void spatialGUI$drawVignette(GuiGraphicsExtractor graphics) {
        if (!spatialGUI$vanillaHidden && Minecraft.useFancyGraphics()) renderVignette(graphics, Minecraft.getInstance().getCameraEntity());
    }
    *///?}

    //? if >26.3 {
    /*@Shadow protected abstract void extractCrosshair(GuiGraphicsExtractor graphics);
    @Unique private void spatialGUI$drawCrosshair(GuiGraphicsExtractor graphics) {
        if (!spatialGUI$vanillaHidden && !SpatialGUIClient.shouldHideCrosshair()) extractCrosshair(graphics);
    }
    *///?} else if >=26.1.2 {
    @Shadow protected abstract void extractCrosshair(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker);
    @Unique private void spatialGUI$drawCrosshair(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
        if (!spatialGUI$vanillaHidden && !SpatialGUIClient.shouldHideCrosshair()) extractCrosshair(graphics, deltaTracker);
    }
    //?} else if >1.20.1 {
    /*@Shadow protected abstract void renderCrosshair(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker);
    @Unique private void spatialGUI$drawCrosshair(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
        if (!spatialGUI$vanillaHidden && !SpatialGUIClient.shouldHideCrosshair()) renderCrosshair(graphics, deltaTracker);
    }
    *///?} else {
    /*@Shadow protected abstract void renderCrosshair(GuiGraphicsExtractor graphics);
    @Unique private void spatialGUI$drawCrosshair(GuiGraphicsExtractor graphics, float deltaTracker) {
        if (!spatialGUI$vanillaHidden && !SpatialGUIClient.shouldHideCrosshair()) renderCrosshair(graphics);
    }
    *///?}

    //? if >=26.1.2 {
    @Inject(method = "extractCrosshair", at = @At("HEAD"), cancellable = true)
    //?} else {
    /*@Inject(method = "renderCrosshair", at = @At("HEAD"), cancellable = true)
     *///?}
    private void spatialGUI$hideCrosshair(CallbackInfo ci) {
        if (SpatialGUIClient.shouldHideCrosshair()) {
            ci.cancel();
        }
    }

    @Inject(method = {
            //? if neoforge && 1.21.11 {
            /*"renderHotbar", "renderItemHotbar", "renderHealthLevel", "renderArmorLevel",
            "renderFoodLevel", "renderAirLevel", "renderVehicleHealth", "renderContextualInfoBarBackground",
            "renderExperienceLevel", "renderContextualInfoBar", "renderSelectedItemName", "renderEffects",
            "renderBossOverlay"
            *///?} else if neoforge && >=26.1.2 {
            /*"extractHotbar", "extractHealthLevel", "extractVehicleHealth",
            "extractContextualInfoBarBackground", "extractExperienceLevel", "extractContextualInfoBar",
            "maybeExtractSelectedItemName", "maybeExtractSpectatorTooltip", "extractEffects",
            "extractBossOverlay"
            *///?} else if >=26.1.2 {
            "extractHotbarAndDecorations", "extractEffects", "extractBossOverlay"
            //?} else if >1.21.1 {
            /*"renderHotbarAndDecorations", "renderEffects", "renderBossOverlay"
             *///?} else if >1.20.1 {
            /*"renderItemHotbar", "renderPlayerHealth", "renderHealthLevel", "renderVehicleHealth",
            "renderExperienceBar", "renderExperienceLevel", "renderJumpMeter", "renderSelectedItemName",
            "renderFoodLevel", "renderArmorLevel", "renderAirLevel", "renderEffects"
            *///?} else {
            /*"renderHotbar", "renderPlayerHealth", "renderVehicleHealth",
            "renderExperienceBar", "renderJumpMeter", "renderSelectedItemName"
            *///?}
    }, at = @At("HEAD"), cancellable = true
            //? if <=1.21.1 {
            /*, require = 0
            *///?}
    )
    private void spatialGUI$hideHotbar(CallbackInfo ci) {
        if (SpatialGUIClient.shouldHideHotbar()) {
            ci.cancel();
        }
    }

    //? if >1.20.1 {
    //? if >=26.1.2 {
    @Inject(method = "extractTitle", at = @At("HEAD"), cancellable = true)
    //?} else {
    /*@Inject(method = "renderTitle", at = @At("HEAD"), cancellable = true)
     *///?}
    private void spatialGUI$hideTitle(CallbackInfo ci) {
        if (SpatialGUIAPI.isActive()) ci.cancel();
    }

    //? if >=26.1.2 {
    @Inject(method = "extractChat", at = @At("HEAD"), cancellable = true)
    //?} else {
    /*@Inject(method = "renderChat", at = @At("HEAD"), cancellable = true)
     *///?}
    private void spatialGUI$hideChat(CallbackInfo ci) {
        if (SpatialGUIClient.shouldHideChat()) ci.cancel();
    }
    //?} else if fabric {
    /*@ModifyExpressionValue(method = "render", at = @At(value = "FIELD", target = "Lnet/minecraft/client/gui/Gui;titleTime:I", ordinal = 0))
    private int spatialGUI$hideTitle(int original) {
        return SpatialGUIAPI.isActive() ? 0 : original;
    }

    @WrapWithCondition(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/components/ChatComponent;render(Lnet/minecraft/client/gui/GuiGraphicsExtractor;III)V"))
    private boolean spatialGUI$hideChat(ChatComponent chat, GuiGraphicsExtractor graphics, int tickCount, int mouseX, int mouseY) {
        return !SpatialGUIClient.shouldHideChat();
    }
    *///?}

    //? if (neoforge && (1.21.11 || >=26.1.2)) || 1.21.1 {
    /*//? if >=26.1.2 {
    @Inject(method = "extractRenderState", at = @At("HEAD"), cancellable = true)
    //? if >=26.4 {
    /^private void spatialGUI$hideHud(GuiGraphicsExtractor graphics, CallbackInfo ci) {
    ^///?} else {
    private void spatialGUI$hideHud(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker, CallbackInfo ci) {
    //?}
    //?} else {
    /^@Inject(method = "render", at = @At("HEAD"), cancellable = true)
    private void spatialGUI$hideHud(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker, CallbackInfo ci) {
    ^///?}
        if (SpatialGUIClient.shouldHideHud()) {
            //? if >=26.2 {
            /^spatialGUI$vanillaHidden = isHidden;
             ^///?} else {
            spatialGUI$vanillaHidden = Minecraft.getInstance().options.hideGui;
            //?}

            //? if >1.21.1 {
            SpatialGUIRenderer.skipWindowOverride = true;
            //?} else {
            /^SpatialGUIRenderer.skipWindowOverride = false;
             ^///?}
            spatialGUI$drawVignette(graphics);
            //? if >=26.4 {
            /^spatialGUI$drawCrosshair(graphics);
            ^///?} else {
            spatialGUI$drawCrosshair(graphics, deltaTracker);
            //?}
            SpatialGUIRenderer.skipWindowOverride = false;
            ci.cancel();
        }
    }
    *///?} else {
    //? if >=26.2 {
    /*@ModifyExpressionValue(method = "extractRenderState", at = @At(value = "FIELD", target = "Lnet/minecraft/client/gui/Hud;isHidden:Z"))
     *///?} else if >=26.1.2 {
    @ModifyExpressionValue(method = "extractRenderState", at = @At(value = "FIELD", target = "Lnet/minecraft/client/Options;hideGui:Z"))
    //?} else {
    /*@ModifyExpressionValue(method = "render", at = @At(value = "FIELD", target = "Lnet/minecraft/client/Options;hideGui:Z"))
     *///?}
    private boolean spatialGUI$hideHud(boolean original) {
        spatialGUI$vanillaHidden = original;
        return original || SpatialGUIClient.shouldHideHud();
    }

    //? if >=26.1.2 {
    @Inject(method = "extractRenderState", at = @At("RETURN"))
    //? if <26.4 {
    private void spatialGUI$restoreCrosshairWhileHidden(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker, CallbackInfo ci) {
    //?} else {
    /*private void spatialGUI$restoreCrosshairWhileHidden(GuiGraphicsExtractor graphics, CallbackInfo ci) {
    *///?}
    //?} else if >1.20.1 {
    /*@Inject(method = "render", at = @At("RETURN"))
    private void spatialGUI$keepCrosshairWhileHidden(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker, CallbackInfo ci) {
    *///?} else {
    /*@Inject(method = "render", at = @At("RETURN"))
    private void spatialGUI$keepCrosshairWhileHidden(GuiGraphicsExtractor graphics, float deltaTracker, CallbackInfo ci) {
    *///?}
        if (!SpatialGUIClient.shouldHideHud()) return;

        boolean prevSkip = SpatialGUIRenderer.skipWindowOverride;
        //? if >1.21.1 {
        SpatialGUIRenderer.skipWindowOverride = true;
        //?}
        try {
            //? if >26.3 {
            /*spatialGUI$drawCrosshair(graphics);
            *///?} else {
            spatialGUI$drawCrosshair(graphics, deltaTracker);
            //?}

            //? if >1.20.1 {
            spatialGUI$drawVignette(graphics);
            //?}
        } finally {
            SpatialGUIRenderer.skipWindowOverride = prevSkip;
        }
    }
    //?}

    //? if >=26.1.2 {
    @Inject(method = {"extractDebugOverlay", "extractDeferredSubtitles"}, at = @At("HEAD"), cancellable = true)
    //?} else if >1.21.1 {
    /*@Inject(method = {"renderDebugOverlay", "renderSubtitleOverlay"}, at = @At("HEAD"), cancellable = true)
     *///?}
    //? if >1.21.1 {
    private void spatialGUI$hideHudOverlays(CallbackInfo ci) {
        if (SpatialGUIClient.shouldHideHud()) {
            ci.cancel();
        }
    }
    //?}
}