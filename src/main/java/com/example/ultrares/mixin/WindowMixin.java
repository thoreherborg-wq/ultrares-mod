package com.example.ultrares.mixin;

import com.example.ultrares.RealWindowSize;
import com.example.ultrares.UltraResConfig;
import net.minecraft.client.util.Window;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Window.class)
public abstract class WindowMixin implements RealWindowSize {

    @Shadow private int framebufferWidth;
    @Shadow private int framebufferHeight;
    @Shadow private double scaleFactor;

    @Override
    public int ultrares$getRealFramebufferWidth() {
        return this.framebufferWidth;
    }

    @Override
    public int ultrares$getRealFramebufferHeight() {
        return this.framebufferHeight;
    }

    @Inject(method = "getFramebufferWidth", at = @At("HEAD"), cancellable = true)
    private void onGetFramebufferWidth(CallbackInfoReturnable<Integer> cir) {
        if (UltraResConfig.enabled && UltraResConfig.renderScale != 1.0f) {
            cir.setReturnValue(UltraResConfig.getScaledWidth(this.framebufferWidth));
        }
    }

    @Inject(method = "getFramebufferHeight", at = @At("HEAD"), cancellable = true)
    private void onGetFramebufferHeight(CallbackInfoReturnable<Integer> cir) {
        if (UltraResConfig.enabled && UltraResConfig.renderScale != 1.0f) {
            cir.setReturnValue(UltraResConfig.getScaledHeight(this.framebufferHeight));
        }
    }

    // Hält das GUI und die Fensterposition exakt auf der echten Bildschirmgröße
    @Inject(method = "setScaleFactor", at = @At("TAIL"))
    private void onSetScaleFactor(double scaleFactor, CallbackInfo ci) {
        if (UltraResConfig.enabled && UltraResConfig.renderScale != 1.0f) {
            this.scaleFactor = scaleFactor;
        }
    }
}
