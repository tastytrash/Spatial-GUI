package org.tastytrash.spatialGUI.mixin.render;

import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.GameRenderer;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.tastytrash.spatialGUI.render.SpatialGUIRenderer;

@Mixin(GameRenderer.class)
public class GameRendererBobMixin {
    @Unique private static final Matrix4f spatialGUI$beforeBob = new Matrix4f();

    @Inject(method = "bobHurt", at = @At("HEAD"), require = 0)
    private void spatialGUI$beforeBob(CallbackInfo ci, @Local(argsOnly = true) PoseStack poseStack) {
        spatialGUI$beforeBob.set(poseStack.last().pose());
    }

    @Inject(method = {"bobHurt", "bobView"}, at = @At("RETURN"), require = 0)
    private void spatialGUI$afterBob(CallbackInfo ci, @Local(argsOnly = true) PoseStack poseStack) {
        SpatialGUIRenderer.inverseBob.set(poseStack.last().pose()).invert().mul(spatialGUI$beforeBob);
    }
}