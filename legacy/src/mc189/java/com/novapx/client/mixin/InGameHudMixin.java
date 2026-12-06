package com.novapx.client.mixin;

import com.novapx.client.NovaClient;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.hud.InGameHud;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InGameHud.class)
public class InGameHudMixin {
    @Inject(method = "render", at = @At("TAIL"))
    private void nova$hud(float tickDelta, CallbackInfo ci) {
        MinecraftClient c = MinecraftClient.getInstance();
        if (NovaClient.modules != null && c.player != null) NovaClient.modules.draw(c);
    }
}
