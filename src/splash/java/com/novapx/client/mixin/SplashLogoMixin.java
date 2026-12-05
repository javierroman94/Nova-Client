package com.novapx.client.mixin;

import java.io.InputStream;
import net.minecraft.client.resource.metadata.TextureResourceMetadata;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.ResourceTexture;
import net.minecraft.resource.ResourceManager;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** La pantalla de arranque dibuja el logo de Nova en lugar del de Mojang (el juego lo lee de su paquete base, no de los mods). */
@Mixin(targets = "net.minecraft.client.gui.screen.SplashOverlay$LogoTexture")
public abstract class SplashLogoMixin extends ResourceTexture {
    // Solo para poder nombrar ResourceTexture.TextureData (es protegida); el mixin nunca se instancia.
    private SplashLogoMixin(Identifier id) { super(id); }

    @Inject(method = "loadTextureData", at = @At("HEAD"), cancellable = true)
    private void nova$logo(ResourceManager manager, CallbackInfoReturnable<ResourceTexture.TextureData> cir) {
        try (InputStream in = SplashLogoMixin.class.getResourceAsStream("/assets/nova_client/splash.png")) {
            if (in == null) return;
            cir.setReturnValue(new ResourceTexture.TextureData(new TextureResourceMetadata(true, true), NativeImage.read(in)));
        } catch (Exception ignored) {
            // Si algo falla, queda el logo normal del juego.
        }
    }
}
