package com.novapx.client.mixin;

import java.io.IOException;
import java.io.InputStream;
import net.minecraft.client.texture.NativeImage;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * La pantalla de arranque dibuja el logo de Nova en lugar del de Mojang.
 * El juego lee ese logo de su paquete base (no de los mods), así que se cambia la imagen justo cuando la lee.
 */
@Mixin(targets = "net.minecraft.client.gui.screen.SplashScreen$LogoTexture")
public abstract class SplashLogo15Mixin {
    @Redirect(method = {"loadTextureData", "loadContents"}, at = @At(value = "INVOKE",
        target = "Lnet/minecraft/client/texture/NativeImage;read(Ljava/io/InputStream;)Lnet/minecraft/client/texture/NativeImage;"))
    private NativeImage nova$logo(InputStream original) throws IOException {
        try (InputStream nova = SplashLogo15Mixin.class.getResourceAsStream("/assets/nova_client/splash15.png")) {
            if (nova != null) return NativeImage.read(nova);
        }
        return NativeImage.read(original); // sin el logo de Nova queda el normal
    }
}
