package org.tastytrash.spatialGUI.client;

import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.*;
import net.minecraft.world.phys.Vec3;
import org.tastytrash.spatialGUI.api.SpatialGUIAPI;
import org.tastytrash.spatialGUI.compat.VisorCompat;
import org.tastytrash.spatialGUI.config.ConfigManager;
import org.tastytrash.spatialGUI.editor.EditorMode;
import org.tastytrash.spatialGUI.editor.EditorScreen;
import org.tastytrash.spatialGUI.render.SpatialGUIRenderer;
import org.tastytrash.spatialGUI.SpatialGUI;
import org.tastytrash.spatialGUI.config.SpatialGUIConfig;
import org.tastytrash.spatialGUI.screenmanager.ScreenManagerScreen;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;

//? if fabric {
 import net.fabricmc.api.ClientModInitializer;
 import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
//? } else if neoforge {
/*import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.common.Mod;
*///? } else if forge {
/*import net.minecraftforge.client.ConfigScreenHandler;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;
*///? }

//? if fabric {
 public class SpatialGUIClient implements ClientModInitializer {
//? } else if neoforge{
/*public class SpatialGUIClient {
*///?} else if forge {
/*@Mod(value = SpatialGUI.MOD_ID)
public class SpatialGUIClient {
*///?}

    private static SpatialGUIRenderer renderer;
    private static boolean effectiveFirstPersonMode = false;
    private static boolean switchedToFirstPersonDueToBlock = false;
    private static boolean wasThirdPersonCamera = false;
    private static boolean openTransitionFinished;
    private static CameraType originalCameraType;
    private static boolean capturingPanorama = false;
    private static Vec3 cameraPosition;
    private static Vec3 screenAnchorDelta = Vec3.ZERO;
    private static boolean wasClosing = false;
    private static boolean inShouldHookScreen = false;

    private static final String[] EXCLUDED_NAMES = {
            "TitleScreen", "ReceivingLevelScreen", "LevelLoadingScreen", "yacl", "Reconfig",
            "Progress", "GenericMessage", "Disconnected", "ConnectScreen", "GenericDirtMessage", "GenericWaiting",
            "WaitingForResponse", "JoinMultiplayer", "SelectWorld", "ErrorScreen", "OutOfMemory",
            "DatapackLoadFailure", "WinScreen", "FileFixer"
    };
    private static final Pattern ANONYMOUS_CLASS = Pattern.compile(".*\\$\\d+$");
    private static final Set<String> recordedScreens = new HashSet<>();

    private record ScreenInfo(String id, boolean excluded, boolean locked, boolean anonymous) {}

    private static ScreenInfo screenInfo(Class<?> type) {
        String id = type.getName();
        boolean excluded = false;
        for (String part : EXCLUDED_NAMES) {
            if (id.contains(part)) {
                excluded = true;
                break;
            }
        }
        boolean locked = id.startsWith("net.minecraft.") || id.contains("yacl");
        return new ScreenInfo(id, excluded, locked, ANONYMOUS_CLASS.matcher(id).matches());
    }

    //? if fabric {
    @Override
    public void onInitializeClient() {
        SpatialGUI.initCommon();
        renderer = new SpatialGUIRenderer();
        SpatialGUIKeybinds.register();

        ScreenEvents.BEFORE_INIT.register((clientArg, screen, scaledWidth, scaledHeight) -> {
            if (SpatialGUIClient.shouldHookScreen(screen)) {
                renderer.hookScreen(screen);
            }
        });
    }
    //? } else if neoforge {
    /*public SpatialGUIClient(net.neoforged.bus.api.IEventBus modBus) {
        renderer = new SpatialGUIRenderer();

        modBus.addListener((RegisterKeyMappingsEvent e) -> SpatialGUIKeybinds.register(e));

        NeoForge.EVENT_BUS.addListener(this::onScreenInit);
    }

    private void onScreenInit(ScreenEvent.Init.Pre event) {
        var screen = event.getScreen();

        if (SpatialGUIClient.shouldHookScreen(screen)) {
            renderer.hookScreen(screen);
        }
    }
    *///?} else if forge {
    /*public SpatialGUIClient() {
        if (FMLEnvironment.dist != Dist.CLIENT) return;
        SpatialGUI.initCommon();
        renderer = new SpatialGUIRenderer();

        ModLoadingContext.get().registerExtensionPoint(
        ConfigScreenHandler.ConfigScreenFactory.class,
        () -> new ConfigScreenHandler.ConfigScreenFactory(
                (mc, parent) -> SpatialGUIConfig.createScreen(parent))
        );

        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        modBus.addListener(SpatialGUIKeybinds::register);
        MinecraftForge.EVENT_BUS.addListener(this::onScreenInit);
    }

    private void onScreenInit(ScreenEvent.Init.Pre event) {
        var screen = event.getScreen();
        if (shouldHookScreen(screen)) renderer.hookScreen(screen);
    }
    *///?}

    public static boolean isEnabled() {
        if (ConfigManager.config() == null) return false;
        if (VisorCompat.isActive()) return false;
        if (capturingPanorama) return false;
        return ConfigManager.config().enabled;
    }

    public static boolean shouldHideHud() {
        return SpatialGUIAPI.isActive() && ConfigManager.config().hideHud;
    }

    public static boolean shouldHideHotbar() {
        if (!SpatialGUIAPI.isActive()) return false;
        var renderer = renderer();
        boolean editorOpen = renderer != null && renderer.getHookedScreen() instanceof EditorScreen;
        return editorOpen || ConfigManager.config().hideHotbar;
    }

    public static boolean shouldHideCrosshair() {
        return SpatialGUIAPI.isFirstPersonMode()
                && (!ConfigManager.config().useCrosshairForFirstPerson || EditorMode.mouseFree());
    }

    public static boolean shouldHookScreen(Screen screen) {
        if (screen == null) return false;
        if (screen instanceof EditorScreen) return true;

        //? if >1.20.1 {
        if (screen instanceof net.minecraft.client.gui.screens.GenericMessageScreen) return false;
        //?} else {
        /*if (screen instanceof net.minecraft.client.gui.screens.GenericDirtMessageScreen) return false;
        *///?}
        //? if <1.21.11 {
        /*if (screen instanceof net.minecraft.client.gui.screens.LevelLoadingScreen
         || screen instanceof net.minecraft.client.gui.screens.ReceivingLevelScreen) return false;
        *///?}

        SpatialGUIConfig config = SpatialGUI.config;
        if (config == null || screen instanceof ScreenManagerScreen) return false;
        var client = Minecraft.getInstance();
        if (client.level == null) return false;
        boolean isFirstPerson;

        if (inShouldHookScreen) {
            isFirstPerson = true;
        } else {
            inShouldHookScreen = true;
            try {
                isFirstPerson = client.options.getCameraType() == CameraType.FIRST_PERSON;
            } finally {
                inShouldHookScreen = false;
            }
        }

        if (isFirstPerson && config.disableFirstPerson) return false;
        if (!isFirstPerson && config.disableThirdPerson) return false;

        ScreenInfo info = screenInfo(screen.getClass());
        String id = info.id();
        boolean listable = !info.anonymous() && (!info.excluded() || !info.locked());
        if (listable && client.isSameThread() && recordedScreens.add(id)) recordSeen(config, id);

        if (config.disabledScreens.contains(id)) return false;
        boolean enabled = config.enabledScreens.contains(id);
        if (info.excluded() && (info.locked() || !enabled)) return false;

        if (screen instanceof InventoryScreen || screen instanceof CreativeModeInventoryScreen) return config.inventory;
        if (screen instanceof AbstractContainerScreen<?>) return config.containers;
        return enabled || config.allScreens;
    }

    private static void recordSeen(SpatialGUIConfig config, String id) {
        if (config.seenScreens.contains(id)) return;
        List<String> seen = new ArrayList<>(config.seenScreens);
        seen.add(id);
        config.seenScreens = seen;
    }

    public static void showScreen(Minecraft client, Screen screen) {
        //? if >1.21.11 {
        client.setScreen(screen);
        //?} else {
        /*client.setScreen(screen);
        *///?}
    }

    public static SpatialGUIRenderer renderer() {
        return renderer;
    }

    public static void clearTarget() {
        if (!SpatialGUIAPI.isActive()) {
            return;
        }
        var client = Minecraft.getInstance();
        client.hitResult = net.minecraft.world.phys.BlockHitResult.miss(Vec3.ZERO, net.minecraft.core.Direction.UP, net.minecraft.core.BlockPos.ZERO);
        client.crosshairPickEntity = null;
    }

    public static boolean getEffectiveFirstPersonMode() {
        return effectiveFirstPersonMode;
    }

    public static void setEffectiveFirstPersonMode(boolean value) {
        effectiveFirstPersonMode = value;
    }

    public static boolean getSwitchedToFirstPersonDueToBlock() {
        return switchedToFirstPersonDueToBlock;
    }

    public static void setSwitchedToFirstPersonDueToBlock(boolean value) {
        switchedToFirstPersonDueToBlock = value;
    }

    public static boolean getWasThirdPersonCamera() {
        return wasThirdPersonCamera;
    }

    public static void setOpenTransitionFinished(boolean value) {
        openTransitionFinished = value;
    }

    public static boolean isOpeningFromThirdPerson() {
        return wasThirdPersonCamera && !switchedToFirstPersonDueToBlock && !openTransitionFinished;
    }

    public static void setWasThirdPersonCamera(boolean value) {
        wasThirdPersonCamera = value;
    }

    public static boolean shouldUseFirstPersonMode(Screen screen) {
        if (screen instanceof EditorScreen) {
            Boolean forced = EditorMode.viewOverride();
            if (forced != null) return forced;
        }
        if (ConfigManager.config().autoDetectCameraMode) {
            var client = Minecraft.getInstance();
            return switchedToFirstPersonDueToBlock || client.options.getCameraType() == net.minecraft.client.CameraType.FIRST_PERSON;
        } else {
            return ConfigManager.config().viewMode == SpatialGUIConfig.ViewMode.FIRST_PERSON
                || switchedToFirstPersonDueToBlock;
        }
    }

    public static void setCapturingPanorama(boolean value) {
        capturingPanorama = value;
    }

    private static long handPokeStart = -1;

    public static void startHandPoke() {
        handPokeStart = System.nanoTime();
    }

    public static float handPokeOffset() {
        if (handPokeStart < 0) return 0f;
        float t = (System.nanoTime() - handPokeStart) / (ConfigManager.config().handPokeDurationMs * 1_000_000f);
        if (t >= 1f) {
            handPokeStart = -1;
            return 0f;
        }
        return (float) (0.05 * ConfigManager.config().handPokeStrength * Math.sin(Math.PI * Math.pow(t, 0.45)));
    }

    public static Vec3 getCameraPosition() {
        return cameraPosition;
    }

    public static void setCameraPosition(Vec3 position) {
        cameraPosition = position;
    }

    public static boolean getWasClosing() {
        return wasClosing;
    }

    public static void setWasClosing(boolean value) {
        wasClosing = value;
    }

    public static CameraType getOriginalCameraType() {
        return originalCameraType;
    }

    public static void setOriginalCameraType(CameraType value) {
        originalCameraType = value;
    }

    public static Vec3 getScreenAnchorDelta() {
        return screenAnchorDelta;
    }

    public static void setScreenAnchorDelta(Vec3 delta) {
        screenAnchorDelta = delta;
    }
 }