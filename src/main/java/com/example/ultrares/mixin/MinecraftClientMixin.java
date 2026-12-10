package com.example.ultrares.mixin;

import com.example.ultrares.RealWindowSize;
import com.example.ultrares.UltraResConfig;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.util.Window;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(MinecraftClient.class)
public abstract class MinecraftClientMixin {

    @Shadow @Final private Window window;

    @Redirect(
            method = "render(Z)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gl/Framebuffer;draw(II)V")
    )
    private void ultrares$drawToRealWindowSize(Framebuffer framebuffer, int width, int height) {
        RealWindowSize real = (RealWindowSize) (Object) this.window;
        if (UltraResConfig.enabled && UltraResConfig.renderScale > 1.0f) {
            framebuffer.setTexFilter(GL11.GL_LINEAR);
        } else {
            framebuffer.setTexFilter(GL11.GL_NEAREST);
        }
        framebuffer.draw(real.ultrares$getRealFramebufferWidth(), real.ultrares$getRealFramebufferHeight());
    }
}
