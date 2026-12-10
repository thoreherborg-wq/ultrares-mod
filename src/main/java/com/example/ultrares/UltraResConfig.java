package com.example.ultrares;

import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public class UltraResConfig {
    public static final float MIN_SCALE = 0.25f;
    public static final float MAX_SCALE = 4.0f;
    public static final int MAX_DIMENSION = 16384;

    public static float renderScale = 1.0f;
    public static boolean enabled = true;

    private static final Path CONFIG_PATH = FabricLoader.getInstance()
            .getConfigDir()
            .resolve("ultrares.properties");

    public static void setRenderScale(float scale) {
        float clamped = Math.max(MIN_SCALE, Math.min(MAX_SCALE, scale));
        renderScale = Math.round(clamped * 100.0f) / 100.0f;
    }

    public static int getScaledWidth(int baseWidth) {
        if (!enabled) return baseWidth;
        int scaled = Math.round(baseWidth * renderScale);
        return Math.max(64, Math.min(MAX_DIMENSION, scaled));
    }

    public static int getScaledHeight(int baseHeight) {
        if (!enabled) return baseHeight;
        int scaled = Math.round(baseHeight * renderScale);
        return Math.max(64, Math.min(MAX_DIMENSION, scaled));
    }

    public static long getTotalPixels(int baseWidth, int baseHeight) {
        return (long) getScaledWidth(baseWidth) * (long) getScaledHeight(baseHeight);
    }

    public static void load() {
        if (!Files.exists(CONFIG_PATH)) {
            save();
            return;
        }
        Properties props = new Properties();
        try (InputStream in = Files.newInputStream(CONFIG_PATH)) {
            props.load(in);
            enabled = Boolean.parseBoolean(props.getProperty("enabled", "true"));
            setRenderScale(Float.parseFloat(props.getProperty("renderScale", "1.0")));
        } catch (IOException | NumberFormatException ignored) {
            enabled = true;
            renderScale = 1.0f;
        }
    }

    public static void save() {
        Properties props = new Properties();
        props.setProperty("enabled", Boolean.toString(enabled));
        props.setProperty("renderScale", Float.toString(renderScale));
        try {
            Files.createDirectories(CONFIG_PATH.getParent());
            try (OutputStream out = Files.newOutputStream(CONFIG_PATH)) {
                props.store(out, "UltraRes Configuration");
            }
        } catch (IOException ignored) {
        }
    }
}
