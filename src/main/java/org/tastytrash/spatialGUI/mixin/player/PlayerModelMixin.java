package org.tastytrash.spatialGUI.mixin.player;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.tastytrash.spatialGUI.client.SpatialGUIClient;
import org.tastytrash.spatialGUI.config.ConfigManager;
import org.tastytrash.spatialGUI.render.SpatialGUIRenderer;

//? if >1.21.1 {
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
//?} else {
/*import net.minecraft.client.model.PlayerModel;
import net.minecraft.world.entity.LivingEntity;
*///?}

@Mixin(PlayerModel.class)
public class PlayerModelMixin {
    @Unique private static final double HIDE_DISTANCE_SQ = 0.6 * 0.6;
    @Unique private static ModelPart spatialGUI$hiddenHead;
    @Unique private static ModelPart spatialGUI$hiddenHat;
    @Unique private static boolean spatialGUI$hatWasVisible;

    @Unique
    private static void spatialGUI$restoreHead() {
        if (spatialGUI$hiddenHead == null) return;
        spatialGUI$hiddenHead.visible = true;
        spatialGUI$hiddenHat.visible = spatialGUI$hatWasVisible;
        spatialGUI$hiddenHead = null;
        spatialGUI$hiddenHat = null;
    }

    @Unique
    private void spatialGUI$hideHead(ModelPart head, ModelPart hat, double x, double y, double z, float eyeHeight, boolean isLocalPlayer) {
        spatialGUI$restoreHead();

        if (!isLocalPlayer) return;
        if (!SpatialGUIRenderer.renderingLevel) return;

        var renderer = SpatialGUIClient.renderer();
        Vec3 cameraPos = SpatialGUIClient.getCameraPosition();
        if (renderer == null || cameraPos == null || !SpatialGUIClient.isEnabled() || (SpatialGUIClient.getEffectiveFirstPersonMode() && !SpatialGUIClient.getWasThirdPersonCamera())) {
            return;
        }
        if (!renderer.shouldCapture() && !renderer.isClosing() && !SpatialGUIClient.getWasClosing()) {
            return;
        }
        if (!ConfigManager.config().hidePlayerHeadWhenCameraClose) {
            return;
        }

        double dx = cameraPos.x - x;
        double dy = cameraPos.y - (y + eyeHeight);
        double dz = cameraPos.z - z;
        if (dx * dx + dy * dy + dz * dz < HIDE_DISTANCE_SQ) {
            spatialGUI$hiddenHead = head;
            spatialGUI$hiddenHat = hat;
            spatialGUI$hatWasVisible = hat.visible;
            head.visible = false;
            hat.visible = false;
        }
    }

    //? if >1.21.1 {
    @Inject(method = "setupAnim(Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;)V", at = @At("HEAD"))
    private void spatialGUI$restoreHeadBeforeAnim(AvatarRenderState state, CallbackInfo ci) {
        spatialGUI$restoreHead();
    }

    @Inject(method = "setupAnim(Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;)V", at = @At("TAIL"))
    private void spatialGUI$hideHeadWhenCameraIsClose(AvatarRenderState state, CallbackInfo ci) {
        Minecraft client = Minecraft.getInstance();
        LocalPlayer player = client.player;
        if (client.level == null) return;

        PlayerModel model = (PlayerModel) (Object) this;
        spatialGUI$hideHead(model.head, model.hat, state.x, state.y, state.z, state.eyeHeight, player != null && state.id == player.getId());
    }
    //?} else {
    /*@Inject(method = "setupAnim(Lnet/minecraft/world/entity/LivingEntity;FFFFF)V", at = @At("TAIL"))
    private void spatialGUI$hideHeadWhenCameraIsClose(LivingEntity entity, float f, float g, float h, float i, float j, CallbackInfo ci) {
        PlayerModel<?> model = (PlayerModel<?>) (Object) this;
        spatialGUI$hideHead(model.head, model.hat, entity.getX(), entity.getY(), entity.getZ(), entity.getEyeHeight(), entity == Minecraft.getInstance().player);
    }
    *///?}
}