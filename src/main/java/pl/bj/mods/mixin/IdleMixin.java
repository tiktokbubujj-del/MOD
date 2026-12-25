package pl.bj.mods.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.RenderTickCounter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameRenderer.class)
public class IdleMixin {
    // gra w tle: ok. 15 FPS, mniej grzania i zużycia procesora
    @Inject(method = "render", at = @At("HEAD"))
    private void bj$idle(RenderTickCounter counter, boolean tick, CallbackInfo ci) {
        if (MinecraftClient.getInstance().isWindowFocused()) return;
        try { Thread.sleep(60); }
        catch (InterruptedException e) { Thread.currentThread().interrupt(); }
    }
}
