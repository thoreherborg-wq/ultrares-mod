package com.example.ultrares;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.text.Text;

import java.util.Locale;

public class UltraResScreen extends Screen {
    private final Screen parent;
    private ScaleSliderWidget scaleSlider;
    private ButtonWidget toggleButton;

    public UltraResScreen(Screen parent) {
        super(Text.literal("UltraRes - Render-Auflösung"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int centerX = this.width / 2;
        int centerY = this.height / 2;

        // Ein/Aus Button
        this.toggleButton = ButtonWidget.builder(getToggleText(), button -> {
            UltraResConfig.enabled = !UltraResConfig.enabled;
            button.setMessage(getToggleText());
            applyResolutionChange();
        }).dimensions(centerX - 110, centerY - 30, 220, 20).build();
        this.addDrawableChild(this.toggleButton);

        // Schieberegler für Render-Skalierung (0.25x bis 4.0x)
        this.scaleSlider = new ScaleSliderWidget(centerX - 110, centerY - 4, 220, 20);
        this.addDrawableChild(this.scaleSlider);

        // Schnellauswahl-Buttons (Presets)
        float[] presets = {0.5f, 1.0f, 1.5f, 2.0f, 3.0f, 4.0f};
        int btnWidth = 34;
        int gap = 3;
        int totalWidth = presets.length * btnWidth + (presets.length - 1) * gap;
        int startX = centerX - totalWidth / 2;

        for (int i = 0; i < presets.length; i++) {
            float preset = presets[i];
            String label = String.format(Locale.US, "%.1fx", preset);
            this.addDrawableChild(ButtonWidget.builder(Text.literal(label), button -> {
                UltraResConfig.enabled = true;
                UltraResConfig.setRenderScale(preset);
                if (this.toggleButton != null) {
                    this.toggleButton.setMessage(getToggleText());
                }
                if (this.scaleSlider != null) {
                    this.scaleSlider.syncFromConfig();
                }
                applyResolutionChange();
            }).dimensions(startX + i * (btnWidth + gap), centerY + 22, btnWidth, 20).build());
        }

        // Fertig-Button
        this.addDrawableChild(ButtonWidget.builder(Text.literal("Fertig"), button -> {
            UltraResConfig.save();
            if (this.client != null) {
                this.client.setScreen(this.parent);
            }
        }).dimensions(centerX - 110, centerY + 52, 220, 20).build());
    }

    private Text getToggleText() {
        return Text.literal("UltraRes: " + (UltraResConfig.enabled ? "AN" : "AUS"));
    }

    private void applyResolutionChange() {
        UltraResConfig.save();
        MinecraftClient client = MinecraftClient.getInstance();
        if (client != null) {
            client.onResolutionChanged();
        }
    }

    @Override
    public void close() {
        UltraResConfig.save();
        if (this.client != null) {
            this.client.setScreen(this.parent);
        }
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        this.renderBackground(context);
        super.render(context, mouseX, mouseY, delta);

        int centerX = this.width / 2;
        int centerY = this.height / 2;

        context.drawCenteredTextWithShadow(this.textRenderer, this.title, centerX, centerY - 82, 0xFFFFFF);

        if (this.client != null) {
            RealWindowSize realWindow = (RealWindowSize) (Object) this.client.getWindow();
            int nativeW = realWindow.ultrares$getRealFramebufferWidth();
            int nativeH = realWindow.ultrares$getRealFramebufferHeight();

            int renderW = this.client.getWindow().getFramebufferWidth();
            int renderH = this.client.getWindow().getFramebufferHeight();
            long totalPixels = (long) renderW * (long) renderH;
            double megapixels = totalPixels / 1_000_000.0;

            String nativeInfo = String.format(Locale.GERMANY, "Monitor / Fenster: %d x %d", nativeW, nativeH);
            String renderInfo = String.format(Locale.GERMANY, "Aktuell gerendert: %d x %d (%,d Pixel | %.2f MP)",
                    renderW, renderH, totalPixels, megapixels);

            context.drawCenteredTextWithShadow(this.textRenderer, Text.literal(nativeInfo), centerX, centerY - 64, 0xAAAAAA);
            context.drawCenteredTextWithShadow(this.textRenderer, Text.literal(renderInfo), centerX, centerY - 50, 0x55FF55);
        }
    }

    private class ScaleSliderWidget extends SliderWidget {
        public ScaleSliderWidget(int x, int y, int width, int height) {
            super(x, y, width, height, Text.empty(), toNormalized(UltraResConfig.renderScale));
            this.updateMessage();
        }

        private static double toNormalized(float scale) {
            return (scale - UltraResConfig.MIN_SCALE) / (UltraResConfig.MAX_SCALE - UltraResConfig.MIN_SCALE);
        }

        public void syncFromConfig() {
            this.value = toNormalized(UltraResConfig.renderScale);
            this.updateMessage();
        }

        @Override
        protected void updateMessage() {
            int percent = Math.round(UltraResConfig.renderScale * 100.0f);
            this.setMessage(Text.literal(String.format(Locale.US, "Skalierung: %.2fx (%d%%)",
                    UltraResConfig.renderScale, percent)));
        }

        @Override
        protected void applyValue() {
            float raw = UltraResConfig.MIN_SCALE
                    + (float) (this.value * (UltraResConfig.MAX_SCALE - UltraResConfig.MIN_SCALE));
            // Auf 0.05er Schritte runden für saubere Steuerung
            float stepped = Math.round(raw * 20.0f) / 20.0f;
            UltraResConfig.setRenderScale(stepped);
            this.updateMessage();
            applyResolutionChange();
        }
    }
}
