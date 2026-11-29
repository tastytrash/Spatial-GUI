package org.tastytrash.spatialGUI.compat;

import net.minecraft.client.player.LocalPlayer;

import java.lang.reflect.Method;

public class HandycamCompat {
    private static boolean initialized = false;
    private static Method syncMethod;

    private static void init() {
        if (initialized) return;
        initialized = true;
        try {
            syncMethod = Class.forName("dev.vercim.handycam.camera.PlayerState").getMethod("sync", LocalPlayer.class);
        } catch (Throwable t) {
            syncMethod = null;
        }
    }

    public static void syncRotation(LocalPlayer player) {
        if (!initialized) init();
        if (syncMethod == null) return;
        try {
            syncMethod.invoke(null, player);
        } catch (Throwable ignored) {}
    }
}
