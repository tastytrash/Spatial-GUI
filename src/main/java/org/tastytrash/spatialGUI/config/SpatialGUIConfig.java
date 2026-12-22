package org.tastytrash.spatialGUI.config;

import dev.isxander.yacl3.api.*;
import dev.isxander.yacl3.api.controller.CyclingListControllerBuilder;
import dev.isxander.yacl3.api.controller.DoubleSliderControllerBuilder;
import dev.isxander.yacl3.config.v2.api.ConfigClassHandler;
import dev.isxander.yacl3.config.v2.api.SerialEntry;
import dev.isxander.yacl3.config.v2.api.autogen.*;
import dev.isxander.yacl3.config.v2.api.serializer.GsonConfigSerializerBuilder;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import org.tastytrash.spatialGUI.compat.RecipeViewerCompat;
import org.tastytrash.spatialGUI.compat.ShaderCompat;
import org.tastytrash.spatialGUI.config.preview.*;
import org.tastytrash.spatialGUI.screenmanager.ScreenManagerScreen;
//? if fabric {
import net.fabricmc.loader.api.FabricLoader;
//?} else if neoforge {
/*import net.neoforged.fml.loading.FMLPaths;
 *///?} else if forge {
/*import net.minecraftforge.fml.loading.FMLPaths;
 *///?}
//? if >=1.21.11 {
import org.tastytrash.spatialGUI.editor.EditorMode;
//?} else {
/*import org.tastytrash.spatialGUI.editor.EditorMode;
*///?}
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class SpatialGUIConfig {

    public static final ConfigClassHandler<SpatialGUIConfig> HANDLER =
            ConfigClassHandler.createBuilder(SpatialGUIConfig.class)
                    //? if >=1.21.11 {
                    .id(Identifier.fromNamespaceAndPath("spatial-gui", "config"))
                    //?} else if >1.20.1 {
                    /*.id(Identifier.fromNamespaceAndPath("spatial-gui", "config"))
                     *///?} else {
                    /*.id(new Identifier("spatial-gui", "config"))
                     *///?}
                    .serializer(config -> GsonConfigSerializerBuilder.create(config)
                            .setPath(configDir().resolve("spatial-gui.json5"))
                            .setJson5(true)
                            .build())
                    .build();

    private static boolean migrationChecked = false;

    public static SpatialGUIConfig get() {
        SpatialGUIConfig config = HANDLER.instance();
        if (!migrationChecked) {
            migrationChecked = true;
            config.migrate();
        }
        return config;
    }

    private void migrate() {
        if (configVersion >= 2) return;
        String chatScreen = "net.minecraft.client.gui.screens.ChatScreen";
        if (disabledScreens == null) disabledScreens = new ArrayList<>();
        if (enabledScreens == null) enabledScreens = new ArrayList<>();
        if (!enabledScreens.contains(chatScreen) && !disabledScreens.contains(chatScreen)) {
            disabledScreens.add(chatScreen);
        }
        configVersion = 2;
        HANDLER.save();
    }

    // ========
    // general
    // ========
    @SerialEntry
    @AutoGen(category = "general")
    @TickBox
    public boolean enabled = true;

    @SerialEntry
    @AutoGen(category = "general")
    @TickBox
    public boolean editorPausesGame = false;

    // viewMode 
    @MasterTickBox(value = {"viewMode"}, invert = true)
    @SerialEntry
    @AutoGen(category = "general", group = "viewMode")
    public boolean autoDetectCameraMode = false;

    @SerialEntry
    @AutoGen(category = "general", group = "viewMode")
    @EnumCycler
    public ViewMode viewMode = ViewMode.THIRD_PERSON;

    public enum ViewMode {
        FIRST_PERSON,
        THIRD_PERSON
    }

    @SerialEntry
    @AutoGen(category = "general", group = "viewMode")
    @TickBox
    public boolean useCrosshairForFirstPerson = true;

    @SerialEntry
    @AutoGen(category = "thirdPerson")
    @TickBox
    public boolean mirrorThirdPerson = false;

    // hud 
    @MasterTickBox(value = {"hideHotbar"}, invert = true)
    @SerialEntry
    @AutoGen(category = "general", group = "hud")
    public boolean hideHud = false;

    @SerialEntry
    @AutoGen(category = "general", group = "hud")
    @TickBox
    public boolean hideHotbar = false;

    // guiScale 
    @MasterTickBox(value = {"guiScale"})
    @SerialEntry
    @AutoGen(category = "general", group = "guiScale")
    public boolean overrideGuiScale = false;

    @SerialEntry
    @AutoGen(category = "general", group = "guiScale")
    @IntSlider(min = 1, max = 6, step = 1)
    public int guiScale = 4;

    // ========
    // screens
    // ========
    @SerialEntry
    @AutoGen(category = "screens", group = "screenTypes")
    @TickBox
    public boolean inventory = true;

    @SerialEntry
    @AutoGen(category = "screens", group = "screenTypes")
    @TickBox
    public boolean containers = true;

    @SerialEntry
    @AutoGen(category = "screens", group = "screenTypes")
    @TickBox
    public boolean allScreens = false;

    @SerialEntry
    @AutoGen(category = "screens", group = "cameraMode")
    @TickBox
    public boolean disableFirstPerson = false;

    @SerialEntry
    @AutoGen(category = "screens", group = "cameraMode")
    @TickBox
    public boolean disableThirdPerson = false;

    @SerialEntry
    public List<String> enabledScreens = defaultEnabledScreens();

    @SerialEntry
    public List<String> disabledScreens = defaultDisabledScreens();

    @SerialEntry
    public List<String> seenScreens = new ArrayList<>();

    @SerialEntry
    public int configVersion = 1;

    // ==========
    // appearance
    // ==========
    // worldEffects
    @MasterTickBox(value = {"screenOverPlayerAlpha"})
    @SerialEntry
    @AutoGen(category = "appearance", group = "worldEffects")
    public boolean renderPlayerInFront = true;

    @SerialEntry
    @AutoGen(category = "appearance", group = "worldEffects")
    @IntSlider(min = 0, max = 255, step = 1)
    public int screenOverPlayerAlpha = 50;

    //? if >=26.1.2 {
    @MasterTickBox(value = {"worldBlurStrength"})
    @SerialEntry
    @AutoGen(category = "appearance", group = "worldEffects")
    public boolean blurWorldBackground = false;

    @SerialEntry
    @AutoGen(category = "appearance", group = "worldEffects")
    @IntSlider(min = 1, max = 10, step = 1)
    public int worldBlurStrength = 5;
    //?}

    @SerialEntry
    @AutoGen(category = "appearance", group = "worldEffects")
    @EnumCycler
    @CustomImage(factory = WorldEffectPreview.Factory.class)
    public WorldEffect worldEffect = WorldEffect.NONE;

    public enum WorldEffect {
        NONE(null),
        DIM("spatial_gui:dim"),
        DARK("spatial_gui:dark"),
        PIXELATE("spatial_gui:pixelate"),
        GRAYSCALE("spatial_gui:grayscale"),
        DESATURATE("spatial_gui:desaturate");

        public final String chain;

        WorldEffect(String chain) {
            this.chain = chain;
        }
    }

    // size
    @SerialEntry
    @AutoGen(category = "appearance", group = "size")
    @IntSlider(min = 25, max = 100, step = 1
            //? if >=26.1.2
            , format = "%d%%"
    )
    public int renderScalePercent = 100;

    @SerialEntry
    @AutoGen(category = "appearance", group = "size")
    @DoubleSlider(min = 1.0, max = 3.0, step = 0.05
            //? if >=26.1.2
            , format = "%.2f×"
    )
    public double recipeBookShrinkFactor = 1.5;

    // firstPersonHands
    @MasterTickBox(value = {"hideShieldInFirstPerson"}, invert = true)
    @SerialEntry
    @AutoGen(category = "appearance", group = "firstPersonHands")
    public boolean hideHandsInFirstPerson = false;

    @SerialEntry
    @AutoGen(category = "appearance", group = "firstPersonHands")
    @TickBox
    public boolean hideShieldInFirstPerson = true;

    @MasterTickBox(value = {"handPokeAnimation"}, invert = true)
    @SerialEntry
    @AutoGen(category = "appearance", group = "firstPersonHands")
    public boolean armSwing = false;

    @MasterTickBox(value = {"handPokeStrength", "handPokeDurationMs"})
    @SerialEntry
    @AutoGen(category = "appearance", group = "firstPersonHands")
    public boolean handPokeAnimation = false;

    @SerialEntry
    @AutoGen(category = "appearance", group = "firstPersonHands")
    @DoubleSlider(min = 0.25, max = 2.5, step = 0.05
    //? if >=26.1.2
            , format = "%.2f×"
    )
    public double handPokeStrength = 1.0;

    @SerialEntry
    @AutoGen(category = "appearance", group = "firstPersonHands")
    @IntSlider(min = 50, max = 500, step = 10
    //? if >=26.1.2
            , format = "%d ms"
    )
    public int handPokeDurationMs = 150;

    // dropShadow
    @MasterTickBox(value = {"dropShadowAlpha", "dropShadowHorizontalOffset", "dropShadowVerticalOffset", "dropShadowDepthOffset"})
    @SerialEntry
    @AutoGen(category = "appearance", group = "dropShadow")
    @CustomImage(factory = DropShadowPreview.Factory.class)
    public boolean dropShadowEnabled = true;

    @SerialEntry
    @AutoGen(category = "appearance", group = "dropShadow")
    @CustomImage(factory = DropShadowPreview.Factory.class)
    @IntSlider(min = 0, max = 255, step = 1)
    public int dropShadowAlpha = 120;

    @SerialEntry
    @AutoGen(category = "appearance", group = "dropShadow")
    @CustomImage(factory = DropShadowPreview.Factory.class)
    @DoubleSlider(min = -0.05, max = 0.05, step = 0.001
    //? if >=26.1.2
            , format = "%.3f blocks"
    )
    public double dropShadowHorizontalOffset = 0.008;

    @SerialEntry
    @AutoGen(category = "appearance", group = "dropShadow")
    @CustomImage(factory = DropShadowPreview.Factory.class)
    @DoubleSlider(min = -0.05, max = 0.05, step = 0.001
    //? if >=26.1.2
            , format = "%.3f blocks"
    )
    public double dropShadowVerticalOffset = -0.012;

    @SerialEntry
    @AutoGen(category = "appearance", group = "dropShadow")
    @DoubleSlider(min = 0.0, max = 0.05, step = 0.001
    //? if >=26.1.2
            , format = "%.3f blocks"
    )
    public double dropShadowDepthOffset = 0.002;

    // texture
    @SerialEntry
    @AutoGen(category = "appearance", group = "texture")
    @CustomImage(factory = ScreenAlphaPreview.Factory.class)
    @IntSlider(min = 0, max = 255, step = 1)
    public int screenAlpha = 255;

    @SerialEntry
    @AutoGen(category = "appearance", group = "texture")
    @TickBox
    public boolean useLinearFiltering = true;

    @SerialEntry
    @AutoGen(category = "appearance", group = "texture")
    @TickBox
    public boolean useAnisotropicFiltering = true;

    // lighting
    @MasterTickBox(value = {"lightingTintStrength"})
    @SerialEntry
    @AutoGen(category = "appearance", group = "lighting")
    public boolean enableWorldLightingTint = false;

    @SerialEntry
    @AutoGen(category = "appearance", group = "lighting")
    @DoubleSlider(min = 0.0, max = 120.0, step = 1.0
    //? if >=26.1.2
            , format = "%.0f"
    )
    public double lightingTintStrength = 50.0;

    // ===========
    // thirdPerson
    // ===========
    // screen
    @MasterTickBox(value = {"thirdPersonCurvedScreenArcDegrees"})
    @SerialEntry
    @AutoGen(category = "thirdPerson", group = "screen")
    @CustomImage(factory = CurvePreview.Factory.class)
    public boolean thirdPersonCurvedScreenEnabled = false;

    @SerialEntry
    @AutoGen(category = "thirdPerson", group = "screen")
    @IntSlider(min = -180, max = 180, step = 1
    //? if >=26.1.2
            , format = "%d°"
    )
    @CustomImage(factory = CurvePreview.Factory.class)
    public int thirdPersonCurvedScreenArcDegrees = 30;

    @SerialEntry
    @AutoGen(category = "thirdPerson", group = "screen")
    @DoubleSlider(min = 0.1, max = 10.0, step = 0.05
    //? if >=26.1.2
            , format = "%.2f blocks"
    )
    public double screenDistance = 2.5;

    @SerialEntry
    @AutoGen(category = "thirdPerson", group = "screen")
    @DoubleSlider(min = -5.0, max = 5.0, step = 0.05
    //? if >=26.1.2
            , format = "%.2f blocks"
    )
    public double screenSideOffset = -0.6;

    @SerialEntry
    @AutoGen(category = "thirdPerson", group = "screen")
    @DoubleSlider(min = -3.0, max = 3.0, step = 0.05
    //? if >=26.1.2
            , format = "%.2f blocks"
    )
    public double screenHeightOffset = -0.4;

    @SerialEntry
    @AutoGen(category = "thirdPerson", group = "screen")
    @DoubleSlider(min = -360.0, max = 360.0, step = 1.0
    //? if >=26.1.2
            , format = "%.0f°"
    )
    public double screenYawOffset = 160.0;

    @SerialEntry
    @AutoGen(category = "thirdPerson", group = "screen")
    @DoubleSlider(min = -90.0, max = 90.0, step = 1.0
    //? if >=26.1.2
            , format = "%.0f°"
    )
    public double screenPitchOffset = 0.0;

    @SerialEntry
    @AutoGen(category = "thirdPerson", group = "screen")
    @DoubleSlider(min = 0.5, max = 10.0, step = 0.05
    //? if >=26.1.2
            , format = "%.2f×"
    )
    public double screenScale = 3.5;

    @SerialEntry
    public double recipeViewerScaleMultiplier = 0.65;

    @SerialEntry
    @AutoGen(category = "thirdPerson", group = "screen")
    @DoubleSlider(min = -2.0, max = 2.0, step = 0.05
    //? if >=26.1.2
            , format = "%.2f blocks"
    )
    public double elytraFlyingSideOffset = -0.5;

    @SerialEntry
    @AutoGen(category = "thirdPerson", group = "screen")
    @DoubleSlider(min = -2.0, max = 2.0, step = 0.05
    //? if >=26.1.2
            , format = "%.2f blocks"
    )
    public double elytraFlyingHeightOffset = -0.4;

    // camera 
    @SerialEntry
    @AutoGen(category = "thirdPerson", group = "camera")
    @DoubleSlider(min = -1.0, max = 6.0, step = 0.05
    //? if >=26.1.2
            , format = "%.2f blocks"
    )
    public double cameraDistance = 1.7;

    @SerialEntry
    @AutoGen(category = "thirdPerson", group = "camera")
    @DoubleSlider(min = -4.0, max = 4.0, step = 0.05
    //? if >=26.1.2
            , format = "%.2f blocks"
    )
    public double cameraSideOffset = -1.2;

    @SerialEntry
    @AutoGen(category = "thirdPerson", group = "camera")
    @DoubleSlider(min = -1.0, max = 4.0, step = 0.05
    //? if >=26.1.2
            , format = "%.2f blocks"
    )
    public double cameraHeightOffset = 1.5;

    @SerialEntry
    @AutoGen(category = "thirdPerson", group = "camera")
    @DoubleSlider(min = -180.0, max = 180.0, step = 1.0
    //? if >=26.1.2
            , format = "%.0f°"
    )
    public double cameraOrbitYaw = 0.0;

    @SerialEntry
    @AutoGen(category = "thirdPerson", group = "camera")
    @DoubleSlider(min = -90.0, max = 90.0, step = 1.0
    //? if >=26.1.2
            , format = "%.0f°"
    )
    public double cameraTargetPitch = 10.0;

    @SerialEntry
    @AutoGen(category = "thirdPerson", group = "camera")
    @TickBox
    public boolean lerpCameraPitch = true;

    @SerialEntry
    @AutoGen(category = "thirdPerson", group = "camera")
    @TickBox
    public boolean disableThirdPersonParallax = false;

    @SerialEntry
    @AutoGen(category = "thirdPerson", group = "camera")
    @TickBox
    public boolean fallbackToFirstPersonOnBlockCollision = false;

    @SerialEntry
    @AutoGen(category = "thirdPerson", group = "camera")
    @TickBox
    public boolean hidePlayerHeadWhenCameraClose = true;

    @MasterTickBox(value = {"adjustAvatarForFrontView"})
    @SerialEntry
    @AutoGen(category = "thirdPerson", group = "camera")
    public boolean thirdPersonFrontSpecialCase = true;

    // avatar
    @SerialEntry
    @AutoGen(category = "thirdPerson", group = "avatar")
    @TickBox
    public boolean mirrorHeadMovement = false;

    @SerialEntry
    @AutoGen(category = "thirdPerson", group = "avatar")
    @DoubleSlider(min = -180.0, max = 180.0, step = 1.0
    //? if >=26.1.2
            , format = "%.0f°"
    )
    public double avatarBaseYawOffset = 30.0;

    @SerialEntry
    @AutoGen(category = "thirdPerson", group = "avatar")
    @DoubleSlider(min = -180.0, max = 180.0, step = 1.0
    //? if >=26.1.2
            , format = "%.0f°"
    )
    public double avatarBodyRotationOffset = 20.0;

    @SerialEntry
    @AutoGen(category = "thirdPerson", group = "avatar")
    @IntSlider(min = 0, max = 90, step = 1
    //? if >=26.1.2
            , format = "%d°"
    )
    public int avatarMaxYawOffset = 40;

    @SerialEntry
    @AutoGen(category = "thirdPerson", group = "avatar")
    @IntSlider(min = 0, max = 90, step = 1
    //? if >=26.1.2
            , format = "%d°"
    )
    public int avatarMaxPitchOffset = 25;

    @SerialEntry
    @AutoGen(category = "thirdPerson", group = "avatar")
    @TickBox
    public boolean adjustAvatarForFrontView = true;

    // transition 
    @SerialEntry
    @AutoGen(category = "thirdPerson", group = "transition")
    @IntSlider(min = 1, max = 5000, step = 10
    //? if >=26.1.2
            , format = "%d ms"
    )
    public int transitionDurationMs = 300;

    @SerialEntry
    @AutoGen(category = "thirdPerson", group = "transition")
    @IntSlider(min = 0, max = 100, step = 1
    //? if >=26.1.2
            , format = "%d%%"
    )
    public int transitionSkipPercentage = 15;

    // controls
    @SerialEntry
    @AutoGen(category = "thirdPerson", group = "controls")
    @DoubleSlider(min = 0.01, max = 1.0, step = 0.01)
    public double thirdPersonMouseSensitivityYaw = 0.1;

    @SerialEntry
    @AutoGen(category = "thirdPerson", group = "controls")
    @DoubleSlider(min = 0.01, max = 1.0, step = 0.01)
    public double thirdPersonMouseSensitivityPitch = 0.03;

    // ===========
    // firstPerson
    // ===========
    // screen 

    @MasterTickBox(value = {"curvedScreenArcDegrees"})
    @SerialEntry
    @AutoGen(category = "firstPerson", group = "screen")
    @CustomImage(factory = CurvePreview.Factory.class)
    public boolean curvedScreenEnabled = false;

    @SerialEntry
    @AutoGen(category = "firstPerson", group = "screen")
    @IntSlider(min = -180, max = 180, step = 1
    //? if >=26.1.2
            , format = "%d°"
    )
    @CustomImage(factory = CurvePreview.Factory.class)
    public int curvedScreenArcDegrees = 30;

    @SerialEntry
    @AutoGen(category = "firstPerson", group = "screen")
    @DoubleSlider(min = 0.1, max = 10.0, step = 0.05
    //? if >=26.1.2
            , format = "%.2f blocks"
    )
    public double firstPersonScreenDistance = 1.5;

    @SerialEntry
    @AutoGen(category = "firstPerson", group = "screen")
    @DoubleSlider(min = -3.0, max = 3.0, step = 0.05
    //? if >=26.1.2
            , format = "%.2f blocks"
    )
    public double firstPersonScreenSideOffset = 0.0;

    @SerialEntry
    @AutoGen(category = "firstPerson", group = "screen")
    @DoubleSlider(min = -3.0, max = 3.0, step = 0.05
    //? if >=26.1.2
            , format = "%.2f blocks"
    )
    public double firstPersonScreenHeightOffset = 0.0;

    @SerialEntry
    @AutoGen(category = "firstPerson", group = "screen")
    @DoubleSlider(min = -360.0, max = 360.0, step = 1.0
    //? if >=26.1.2
            , format = "%.0f°"
    )
    public double firstPersonScreenYawOffset = 180.0;

    @SerialEntry
    @AutoGen(category = "firstPerson", group = "screen")
    @DoubleSlider(min = -90.0, max = 90.0, step = 1.0
    //? if >=26.1.2
            , format = "%.0f°"
    )
    public double firstPersonScreenPitchOffset = 0.0;

    @SerialEntry
    @AutoGen(category = "firstPerson", group = "screen")
    @DoubleSlider(min = 0.5, max = 10.0, step = 0.05
    //? if >=26.1.2
            , format = "%.2f×"
    )
    public double firstPersonScreenScale = 1.8;

    // camera 
    @SerialEntry
    @AutoGen(category = "firstPerson", group = "camera")
    @TickBox
    public boolean keepFirstPersonCameraAngle = true;

    @SerialEntry
    @AutoGen(category = "firstPerson", group = "camera")
    @TickBox
    public boolean disableFirstPersonParallax = false;

    // controls
    @SerialEntry
    @AutoGen(category = "firstPerson", group = "controls")
    @IntSlider(min = 0, max = 90, step = 1
            //? if >=26.1.2
            , format = "%d°"
    )
    public int firstPersonPitchClamp = 40;

    @SerialEntry
    @AutoGen(category = "firstPerson", group = "controls")
    @DoubleSlider(min = 0.01, max = 1.0, step = 0.01)
    public double firstPersonMouseSensitivityYaw = 0.4;

    @SerialEntry
    @AutoGen(category = "firstPerson", group = "controls")
    @DoubleSlider(min = 0.01, max = 1.0, step = 0.01)
    public double firstPersonMouseSensitivityPitch = 0.12;


    // ==========
    // animations
    // ==========
    @SerialEntry
    @AutoGen(category = "animations")
    @TickBox
    public boolean enableCloseAnimation = true;

    // fade
    @MasterTickBox(value = {"fadeDurationMs"})
    @SerialEntry
    @AutoGen(category = "animations", group = "fade")
    @CustomImage(factory = AnimationPreview.Factory.class)
    public boolean enableFadeAnimation = true;

    @SerialEntry
    @AutoGen(category = "animations", group = "fade")
    @CustomImage(factory = AnimationPreview.Factory.class)
    @IntSlider(min = 0, max = 1000, step = 10
    //? if >=26.1.2
            , format = "%d ms"
    )
    public int fadeDurationMs = 150;

    // scale 
    @MasterTickBox(value = {"openAnimationDurationMs", "animationStartScalePercent", "animationEasing"})
    @SerialEntry
    @AutoGen(category = "animations", group = "scale")
    @CustomImage(factory = AnimationPreview.Factory.class)
    public boolean enableScaleAnimation = true;

    @SerialEntry
    @AutoGen(category = "animations", group = "scale")
    @CustomImage(factory = AnimationPreview.Factory.class)
    @IntSlider(min = 50, max = 1000, step = 10
    //? if >=26.1.2
            , format = "%d ms"
    )
    public int openAnimationDurationMs = 300;

    @SerialEntry
    @AutoGen(category = "animations", group = "scale")
    @CustomImage(factory = AnimationPreview.Factory.class)
    @IntSlider(min = 1, max = 100, step = 1
    //? if >=26.1.2
            , format = "%d%%"
    )
    public int animationStartScalePercent = 75;

    @SerialEntry
    @AutoGen(category = "animations", group = "scale")
    @CustomImage(factory = AnimationPreview.Factory.class)
    @EnumCycler
    public EasingType animationEasing = EasingType.Back;

    public enum EasingType {
        Cubic,
        Elastic,
        Bounce,
        Back,
        Exponential,
        Quadratic,
        Quartic
    }

    // ====
    // fov
    // ====
    // override 
    @MasterTickBox(value = {"fovLerpSpeed", "targetFov", "targetFovPercent"})
    @SerialEntry
    @AutoGen(category = "fov", group = "override")
    public boolean overrideFov = false;

    @SerialEntry
    @AutoGen(category = "fov", group = "override")
    @EnumCycler
    public FovOverrideMode fovOverrideMode = FovOverrideMode.ABSOLUTE;

    public enum FovOverrideMode {
        ABSOLUTE,
        PERCENTAGE
    }

    @SerialEntry
    @AutoGen(category = "fov", group = "override")
    @IntSlider(min = 30, max = 110, step = 1)
    public int targetFov = 70;

    @SerialEntry
    @AutoGen(category = "fov", group = "override")
    @IntSlider(min = 50, max = 125, step = 1
    //? if >=26.1.2
            , format = "%d%%"
    )
    public int targetFovPercent = 100;

    @SerialEntry
    @AutoGen(category = "fov", group = "override")
    @IntSlider(min = 0, max = 50, step = 1)
    public int fovLerpSpeed = 10;

    // autoScale 
    @MasterTickBox(value = {
            "autoScaleBaselineFov",
            "autoScaleScreenPower",
            "autoScaleSideOffsetMultiplier",
            "autoScaleDistanceMultiplier",
            "autoScaleThirdPersonScreenMultiplier"
    })
    @SerialEntry
    @AutoGen(category = "fov", group = "autoScale")
    public boolean autoScaleByFov = true;

    @SerialEntry
    @AutoGen(category = "fov", group = "autoScale")
    @DoubleSlider(min = 30.0, max = 110.0, step = 1.0
    //? if >=26.1.2
            , format = "%.0f"
    )
    public double autoScaleBaselineFov = 70.0;

    @SerialEntry
    @AutoGen(category = "fov", group = "autoScale")
    @DoubleSlider(min = 0.1, max = 3.0, step = 0.05
    //? if >=26.1.2
            , format = "%.2f×"
    )
    public double autoScaleScreenPower = 1.2;

    @SerialEntry
    @AutoGen(category = "fov", group = "autoScale")
    @DoubleSlider(min = -2.0, max = 2.0, step = 0.05
    //? if >=26.1.2
            , format = "%.2f×"
    )
    public double autoScaleSideOffsetMultiplier = -0.3;

    @SerialEntry
    @AutoGen(category = "fov", group = "autoScale")
    @DoubleSlider(min = 0.1, max = 3.0, step = 0.05
    //? if >=26.1.2
            , format = "%.2f×"
    )
    public double autoScaleDistanceMultiplier = 0.8;

    @SerialEntry
    @AutoGen(category = "fov", group = "autoScale")
    @DoubleSlider(min = 0.1, max = 2.0, step = 0.01
    //? if >=26.1.2
            , format = "%.2f×"
    )
    public double autoScaleThirdPersonScreenMultiplier = 0.82;

    // non-config variables
    @SerialEntry
    public String activePreset = PresetManager.DEFAULT_ID;

    @SerialEntry
    public boolean editorIntroSeen = false;

    @SerialEntry
    public boolean profilePickerTipSeen = false;

    @SerialEntry
    public boolean jeiAlignmentChecked = false;


    public int getEffectiveGuiScale() {
        if (overrideGuiScale) {
            var window = Minecraft.getInstance().getWindow();
            int maxFit = Mth.clamp(Math.min(window.getWidth() / 320, window.getHeight() / 240), 1, 6);
            return Mth.clamp(guiScale, 1, maxFit);
        }
        Minecraft mc = Minecraft.getInstance();
        return mc.getWindow().calculateScale(mc.options.guiScale().get(), mc.isEnforceUnicode());
    }

    public float getEffectiveTargetFov() {
        if (fovOverrideMode == FovOverrideMode.PERCENTAGE) {
            float baseFov = (float) Minecraft.getInstance().options.fov().get();
            return baseFov * (targetFovPercent / 100f);
        }
        return (float) targetFov;
    }


    private static List<String> defaultDisabledScreens() {
        return new ArrayList<>(List.of("net.minecraft.client.gui.screens.ChatScreen"));
    }

    private static List<String> defaultEnabledScreens() {
        String pkg = "net.minecraft.client.gui.screens.inventory.";
        List<String> list = new ArrayList<>();
        for (String name : new String[] {
                "BookViewScreen", "BookEditScreen", "BookSignScreen",
                "CraftingScreen",
                "FurnaceScreen", "SmokerScreen", "BlastFurnaceScreen",
                "AnvilScreen", "EnchantmentScreen", "BeaconScreen", "BrewingStandScreen",
                "MerchantScreen", "ContainerScreen", "ShulkerBoxScreen", "HopperScreen",
                "DispenserScreen", "GrindstoneScreen", "SmithingScreen", "CartographyTableScreen",
                "LoomScreen", "StonecutterScreen", "LecternScreen",
                "InventoryScreen", "CreativeModeInventoryScreen"
        }) {
            list.add(pkg + name);
        }
        List<String> modded = List.of(
                "dev.emi.emi.screen.RecipeScreen",
                "mezz.jei.gui.recipes.RecipesGui",
                "me.shedaniel.rei.impl.client.gui.screen.DefaultDisplayViewingScreen",
                "cc.cassian.rrv.common.recipe.inventory.RecipeViewScreen"
        );
        list.addAll(modded);
        return list;
    }

    public static java.nio.file.Path configDir() {
        //? if fabric {
        return FabricLoader.getInstance().getConfigDir();
        //?} else {
        /*return FMLPaths.CONFIGDIR.get();
         *///?}
    }

    private static ConfigCategory.Builder copyCategory(ConfigCategory source, Option<?> first) {
        ConfigCategory.Builder builder = ConfigCategory.createBuilder()
                .name(source.name())
                .tooltip(source.tooltip());

        if (first != null) {
            builder.option(first);
        }
        for (OptionGroup group : source.groups()) {
            if (group.isRoot()) {
                builder.options(group.options());
            } else {
                builder.group(isAutoScale(group) ? collapsed(group) : group);
            }
        }
        return builder;
    }

    private static boolean isAutoScale(OptionGroup group) {
        return group.name().getContents() instanceof TranslatableContents contents
                && contents.getKey().equals("yacl3.config.spatial-gui:config.category.fov.group.autoScale");
    }

    private static OptionGroup collapsed(OptionGroup group) {
        return OptionGroup.createBuilder()
                .name(group.name())
                .description(group.description())
                .options(group.options())
                .collapsed(true)
                .build();
    }

    private static ButtonOption createOpenEditorButton() {
        return ButtonOption.createBuilder()
                .name(Component.translatable("yacl3.spatial-gui.config.open_editor"))
                .description(OptionDescription.of(Component.translatable("yacl3.spatial-gui.config.open_editor.description")))
                .text(Component.translatable("yacl3.spatial-gui.config.open_editor.button"))
                .available(Minecraft.getInstance().level != null)
                .action((screen, option) -> {
                    screen.finishOrSave();
                    EditorMode.toggle(Minecraft.getInstance());
                })
                .build();
    }

    private static final List<String> CATEGORY_ORDER = List.of("general", "screens", "appearance", "thirdPerson", "firstPerson", "animations", "fov");

    private static boolean isCategory(ConfigCategory category, String id) {
        return category.name().getContents() instanceof TranslatableContents contents
                && contents.getKey().endsWith(".category." + id);
    }

    private static int categoryIndex(ConfigCategory category) {
        for (int i = 0; i < CATEGORY_ORDER.size(); i++) {
            if (isCategory(category, CATEGORY_ORDER.get(i))) return i;
        }
        return CATEGORY_ORDER.size();
    }

    public static Screen createScreen(Screen parent) {
        YetAnotherConfigLib generated = HANDLER.generateGui();

        if (ShaderCompat.shaderPackActive()) {
            String player = Component.translatable("yacl3.config.spatial-gui:config.renderPlayerInFront").getString();
            String alpha = Component.translatable("yacl3.config.spatial-gui:config.screenOverPlayerAlpha").getString();
            for (ConfigCategory category : generated.categories()) {
                for (OptionGroup group : category.groups()) {
                    for (Option<?> option : group.options()) {
                        String name = option.name().getString();
                        if (name.equals(player) || name.equals(alpha)) option.setAvailable(false);
                    }
                }
            }
        }
        ButtonOption openEditor = createOpenEditorButton();

        ButtonOption openScreenManager = ButtonOption.createBuilder()
                .name(Component.translatable("spatial-gui.screen_manager.title"))
                .description(OptionDescription.of(Component.translatable("yacl3.spatial-gui.config.screen_manager.description")))
                .text(Component.translatable("yacl3.spatial-gui.config.screen_manager.button"))
                .action((screen, option) -> {
                    screen.finishOrSave();
                    Minecraft.getInstance().setScreen(new ScreenManagerScreen(parent));
                })
                .build();

        PresetManager.reload();
        List<String> presetIds = PresetManager.names();
        String currentPreset = HANDLER.instance().activePreset;
        if (!presetIds.contains(currentPreset)) presetIds.add(0, currentPreset);
        String[] chosenPreset = {null};

        Option<String> presetOption = Option.<String>createBuilder()
                .name(Component.translatable("yacl3.spatial-gui.config.preset"))
                .description(PresetManager::presetDescription)
                .binding(PresetManager.DEFAULT_ID, () -> HANDLER.instance().activePreset, v -> chosenPreset[0] = v)
                .controller(o -> CyclingListControllerBuilder.create(o)
                        .values(presetIds)
                        .formatValue(id -> Component.translatableWithFallback("spatial-gui.preset." + id, id)))
                .build();

        List<ConfigCategory> categories = new ArrayList<>(generated.categories());
        categories.sort(Comparator.comparingInt(SpatialGUIConfig::categoryIndex));

        for (int i = 0; i < categories.size(); i++) {
            ConfigCategory category = categories.get(i);
            if (isCategory(category, "general")) {
                ConfigCategory.Builder general = copyCategory(category, null);
                general.option(openEditor);
                general.option(presetOption);

                if (RecipeViewerCompat.isRecipeViewerLoaded()) {
                    general.option(Option.<Double>createBuilder()
                            .name(Component.translatable("yacl3.config.spatial-gui:config.recipeViewerScaleMultiplier"))
                            .description(OptionDescription.of(Component.translatable("yacl3.config.spatial-gui:config.recipeViewerScaleMultiplier.desc")))
                            .binding(0.65, () -> HANDLER.instance().recipeViewerScaleMultiplier, v -> HANDLER.instance().recipeViewerScaleMultiplier = v)
                            .controller(o -> DoubleSliderControllerBuilder.create(o).range(0.1, 1.0).step(0.05))
                            .build());
                }
                categories.set(i, general.build());
            } else if (isCategory(category, "screens")) {
                categories.set(i, copyCategory(category, openScreenManager).build());
            } else if (isCategory(category, "firstPerson") || isCategory(category, "thirdPerson")) {
                categories.set(i, copyCategory(category, createOpenEditorButton()).build());
            } else {
                categories.set(i, copyCategory(category, null).build());
            }
        }

        return YetAnotherConfigLib.createBuilder()
                .title(generated.title())
                .categories(categories)
                .save(() -> {
                    generated.saveFunction().run();
                    if (chosenPreset[0] != null && !chosenPreset[0].equals(HANDLER.instance().activePreset)) {
                        PresetManager.apply(chosenPreset[0]);
                        Minecraft.getInstance().execute(() -> Minecraft.getInstance().setScreen(createScreen(parent)));
                    }
                })
                .build()
                .generateScreen(parent);
    }
}