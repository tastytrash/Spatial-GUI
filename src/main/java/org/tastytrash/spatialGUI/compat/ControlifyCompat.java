package org.tastytrash.spatialGUI.compat;

//? if <26.1.2 {
/*//? if controlify {
import dev.isxander.controlify.Controlify;
import dev.isxander.controlify.controller.ControllerEntity;
import dev.isxander.controlify.controller.input.ControllerStateView;
import dev.isxander.controlify.controller.input.GamepadInputs;
import dev.isxander.controlify.controller.input.InputComponent;
import net.minecraft.client.gui.GuiGraphicsExtractor;
//? if fabric {
import net.fabricmc.loader.api.FabricLoader;
 //?} else {
/^import net.neoforged.fml.ModList;
^///?}
//?}
import org.tastytrash.spatialGUI.api.SpatialGUIAPI;
import org.tastytrash.spatialGUI.editor.EditorScreen;
import org.tastytrash.spatialGUI.util.MouseHandlerUtil;

public final class ControlifyCompat {
    public static boolean inVirtualMove;
    public static boolean drawingEditorCursor;

    public static final class LookSettings {
        public float h = 1f, v = 1f;
        public boolean invH, invV;
        public float deadzone = 0.15f;

        public double shape(double raw) {
            double a = Math.abs(raw);
            if (a <= deadzone) return 0;
            double n = Math.min(1.0, (a - deadzone) / (1.0 - deadzone));
            return Math.signum(raw) * n * n;
        }

        public double[] stick(double rx, double ry) {
            return new double[]{shape(rx) * h * (invH ? -1 : 1), shape(ry) * v * (invV ? -1 : 1)};
        }
    }

    public static boolean isVirtualMouseActive() {
        //? if controlify {
        if (loaded()) return Bridge.isVirtualMouseActive();
        //?}
        return false;
    }

    public static void renderVirtualMouse(Object graphics) {
        //? if controlify {
        if (loaded()) Bridge.renderVirtualMouse(graphics);
        //?}
    }

    public static void drawEditorCursor(Object graphics) {
        //? if controlify {
        if (!loaded()) return;
        drawingEditorCursor = true;
        try {
            Bridge.renderVirtualMouse(graphics);
        } finally {
            drawingEditorCursor = false;
        }
        //?}
    }

    public static LookSettings readLookSettings() {
        //? if controlify {
        if (loaded()) return Bridge.readLookSettings();
        //?}
        return new LookSettings();
    }

    public static double[] pollLookStick(LookSettings s) {
        //? if controlify {
        if (loaded()) return Bridge.pollLookStick(s);
        //?}
        return null;
    }

    public static void handleFreeLook(boolean crosshairModeActive) {
        inVirtualMove = false;
        //? if controlify {
        if (loaded() && SpatialGUIAPI.getCurrentScreen() instanceof EditorScreen) Bridge.enableVirtualMouse();
        //?}
        if (crosshairModeActive) {
            MouseHandlerUtil.addStickLook(pollLookStick(readLookSettings()));
        } else {
            MouseHandlerUtil.resetLookClock();
        }
    }

    //? if controlify {
    private static boolean loaded() {
        //? if fabric {
        return FabricLoader.getInstance().isModLoaded("controlify");
         //?} else {
        /^return ModList.get().isLoaded("controlify");
        ^///?}
    }

    private static final class Bridge {
        private static InputComponent input() {
            return Controlify.instance().getCurrentController()
                    .flatMap(ControllerEntity::input)
                    .orElse(null);
        }

        static boolean isVirtualMouseActive() {
            var handler = Controlify.instance().virtualMouseHandler();
            return handler != null && handler.isVirtualMouseEnabled();
        }

        static void renderVirtualMouse(Object graphics) {
            var handler = Controlify.instance().virtualMouseHandler();
            if (handler == null) return;
            handler.renderVirtualMouse((GuiGraphicsExtractor) graphics);
        }

        static void enableVirtualMouse() {
            var controlify = Controlify.instance();
            var handler = controlify.virtualMouseHandler();
            if (handler == null || handler.isVirtualMouseEnabled()) return;
            if (!controlify.currentInputMode().isController()) return;
            handler.enableVirtualMouse();
        }

        static LookSettings readLookSettings() {
            LookSettings s = new LookSettings();
            InputComponent input = input();
            if (input == null) return s;

            var sens = input.settings().sensitivity;
            s.h = sens.hLookSensitivity;
            s.v = sens.vLookSensitivity;
            //? if >1.21.11 {
            s.invH = sens.hLookInvert;
             //?}
            s.invV = sens.vLookInvert;
            s.deadzone = sens.defaultDeadzone;
            return s;
        }

        static double[] pollLookStick(LookSettings s) {
            InputComponent input = input();
            if (input == null) return null;

            ControllerStateView raw = input.rawStateNow();
            double rx = raw.getAxisState(GamepadInputs.RIGHT_STICK_AXIS_RIGHT) - raw.getAxisState(GamepadInputs.RIGHT_STICK_AXIS_LEFT);
            double ry = raw.getAxisState(GamepadInputs.RIGHT_STICK_AXIS_DOWN) - raw.getAxisState(GamepadInputs.RIGHT_STICK_AXIS_UP);
            return s.stick(rx, ry);
        }
    }
    //?}
}
*///?}

//? if >=26.1.2 {
//? if controlify {
import dev.isxander.controlify.api.input.LogicalInput;
import dev.isxander.controlify.api.screenop.VirtualMouse;
import dev.isxander.controlify.api.utils.event.EventSource;
import dev.isxander.controlify.api.screenop.VirtualMouseMode;
import dev.isxander.controlify.impl.Controlify;
import dev.isxander.controlify.impl.controller.ControllerImpl;
import dev.isxander.controlify.impl.input.mapping.GamepadInputs;
import dev.isxander.controlify.impl.input.signal.LogicalSignal;
import dev.isxander.controlify.impl.screenop.ScreenContextHolder;
import dev.isxander.controlify.impl.screenop.ScreenRuntime;
import dev.isxander.controlify.impl.utils.CUtil;
import dev.isxander.controlify.impl.utils.ControllerUtils;
//? if >26.3 {
/*import net.minecraft.client.gui.GuiPipeline;
*///?} else {
import net.minecraft.client.renderer.RenderPipelines;
//?}
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.resources.Identifier;
import org.joml.Vector2d;
import org.tastytrash.spatialGUI.util.DrawUtil;
import java.util.HashMap;
import java.util.Map;
//?}
import net.minecraft.client.gui.GuiGraphicsExtractor;
import org.tastytrash.spatialGUI.api.SpatialGUIAPI;
import org.tastytrash.spatialGUI.editor.EditorScreen;
import org.tastytrash.spatialGUI.util.MouseHandlerUtil;
//? if fabric {
import net.fabricmc.loader.api.FabricLoader;
//?} else {
/*import net.neoforged.fml.ModList;
 *///?}

public final class ControlifyCompat {
    public static boolean inVirtualMove;
    public static boolean drawingEditorCursor;

    //? if fabric {
    private static final boolean LOADED = FabricLoader.getInstance().isModLoaded("controlify");
    //?} else {
    /*private static final boolean LOADED = ModList.get().isLoaded("controlify");
     *///?}

    public static boolean isVirtualMouseActive() {
        return LOADED && Bridge.isCursorEnabled();
    }

    public static void handleFreeLook(boolean crosshairModeActive) {
        inVirtualMove = false;
        boolean editor = SpatialGUIAPI.getCurrentScreen() instanceof EditorScreen;
        if (LOADED) Bridge.forceCursor(crosshairModeActive || editor);
        if (crosshairModeActive) {
            MouseHandlerUtil.addStickLook(LOADED ? Bridge.readLookStick() : null);
        } else {
            MouseHandlerUtil.resetLookClock();
        }
    }
    //? if neoforge {
    /*public static void renderVirtualMouse(Object g) {
        if (LOADED) Bridge.renderCursor((GuiGraphicsExtractor) g);
    }
    *///?}

    public static void drawEditorCursor(Object g) {
        if (LOADED) Bridge.drawCursor((GuiGraphicsExtractor) g);
    }

    //? if controlify {
    private static final class Bridge {
        private static final Identifier CURSOR_TEXTURE = CUtil.rl("textures/gui/virtual_mouse.png");
        private static VirtualMouse overriddenMouse;
        private static ControllerImpl stickController;
        private static EventSource.Subscription stickSubscription;
        private static final Map<Identifier, Float> stickAxes = new HashMap<>();

        static boolean isCursorEnabled() {
            VirtualMouse mouse = currentMouse();
            return mouse != null && mouse.isEnabled();
        }

        //? if neoforge {
        /*static void renderCursor(GuiGraphicsExtractor graphics) {
            ControllerImpl controller = Controlify.instance().getCurrentController().orElse(null);
            var runtime = ScreenRuntime.current();
            if (controller == null || runtime == null) return;
            runtime.extractRenderState(graphics, Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(false), controller);
        }
        *///?}

        static void drawCursor(GuiGraphicsExtractor g) {
            if (!isCursorEnabled()) return;
            var pose = g.pose().pushMatrix();
            pose.translate((float) DrawUtil.cursorX(), (float) DrawUtil.cursorY());
            g.nextStratum();
            pose.scale(0.5f, 0.5f);
            //? if >26.3 {
            /*g.blit(GuiPipeline.TEXTURED, CURSOR_TEXTURE, -16, -16, 0, 0, 32, 32, 32, 32);
            *///?} else {
            g.blit(RenderPipelines.GUI_TEXTURED, CURSOR_TEXTURE, -16, -16, 0, 0, 32, 32, 32, 32);
            //?}
            pose.popMatrix();
        }

        static void forceCursor(boolean wanted) {
            VirtualMouse mouse = wanted ? currentMouse() : null;

            if (overriddenMouse != null && overriddenMouse != mouse) {
                overriddenMouse.setMode(VirtualMouseMode.DEFAULT);
                overriddenMouse = null;
            }
            if (overriddenMouse == null && mouse != null && mouse.mode() == VirtualMouseMode.DEFAULT) {
                mouse.setMode(VirtualMouseMode.ENABLED);
                overriddenMouse = mouse;
            }
        }

        static double[] readLookStick() {
            ControllerImpl controller = Controlify.instance().getCurrentController().orElse(null);
            if (controller == null) return null;
            subscribeToStick(controller);

            var sens = controller.input().settings().sensitivity;
            double x = stick(GamepadInputs.RIGHT_STICK_AXIS_RIGHT) - stick(GamepadInputs.RIGHT_STICK_AXIS_LEFT);
            double y = stick(GamepadInputs.RIGHT_STICK_AXIS_DOWN) - stick(GamepadInputs.RIGHT_STICK_AXIS_UP);
            Vector2d v = ControllerUtils.applyEasingToLength(x, y, sens.lookInputCurve::apply);

            return new double[]{
                    v.x * sens.hLookSensitivity * (sens.hLookInvert ? -1 : 1),
                    v.y * sens.vLookSensitivity * (sens.vLookInvert ? -1 : 1)
            };
        }

        private static void subscribeToStick(ControllerImpl controller) {
            if (controller == stickController) return;
            if (stickSubscription != null) stickSubscription.close();
            stickAxes.clear();
            stickController = controller;
            stickSubscription = controller.input().inputPipeline().sourceLogicalSignals().subscribe(signal -> {
                if (signal instanceof LogicalSignal.AxisMoved a && a.input() instanceof LogicalInput.Single s) {
                    stickAxes.put(s.physicalInput(), a.value());
                }
            });
        }

        private static double stick(Identifier axis) {
            return stickAxes.getOrDefault(axis, 0f);
        }

        private static VirtualMouse currentMouse() {
            Minecraft client = Minecraft.getInstance();
            Screen screen = client.screen;
            if (!(screen instanceof ScreenContextHolder holder)) return null;
            var context = holder.controlify$existingScreenContext();
            return context == null ? null : context.virtualMouse();
        }
    }
    //?} else {
    /*private static final class Bridge {
        static boolean isCursorEnabled() { return false; }
        static void forceCursor(boolean wanted) {}
        static double[] readLookStick() { return null; }
        static void drawCursor(GuiGraphicsExtractor g) {}
        static void renderCursor(GuiGraphicsExtractor g) {}
    }
    *///?}
}
//?}