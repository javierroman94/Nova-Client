package com.novapx.client.mixin;

import com.mojang.blaze3d.platform.NativeImage;
import java.io.IOException;
import java.io.InputStream;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** La pantalla de arranque dibuja el logo de Nova en lugar del de Mojang (el juego lo lee de su paquete base, no de los mods). */
@Mixin(targets = "net.minecraft.client.gui.screens.LoadingOverlay$LogoTexture")
public abstract class SplashLogoMixin {
    @Redirect(method = "loadContents", at = @At(value = "INVOKE",
        target = "Lcom/mojang/blaze3d/platform/NativeImage;read(Ljava/io/InputStream;)Lcom/mojang/blaze3d/platform/NativeImage;"))
    private NativeImage nova$logo(InputStream original) throws IOException {
        try (InputStream nova = SplashLogoMixin.class.getResourceAsStream("/assets/nova_client/splash.png")) {
            if (nova != null) return NativeImage.read(nova);
        }
        return NativeImage.read(original);
    }
}
