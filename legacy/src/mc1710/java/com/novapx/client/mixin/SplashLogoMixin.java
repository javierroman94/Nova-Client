package com.novapx.client.mixin;

import net.minecraft.client.MinecraftClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import javax.imageio.ImageIO;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;

/**
 * Pantalla de arranque de 1.8.9: Minecraft pinta un solo cuadro con la imagen del logo de Mojang (el color de su
 * primer píxel rellena toda la ventana). Se entrega la imagen de Nova: fondo azul noche y el logo NOVA en blanco.
 */
@Mixin(MinecraftClient.class)
public class SplashLogoMixin {
    @Redirect(method = "method_2915", at = @At(value = "INVOKE", target = "Ljavax/imageio/ImageIO;read(Ljava/io/InputStream;)Ljava/awt/image/BufferedImage;"))
    private BufferedImage nova$logo(InputStream original) throws IOException {
        try (InputStream in = SplashLogoMixin.class.getResourceAsStream("/assets/nova_client/splash.png")) {
            if (in != null) {
                BufferedImage logo = ImageIO.read(in);
                BufferedImage out = new BufferedImage(256, 256, BufferedImage.TYPE_INT_ARGB);
                Graphics2D g = out.createGraphics();
                g.setColor(new Color(7, 11, 20));
                g.fillRect(0, 0, 256, 256);
                g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
                g.drawImage(logo, 0, 0, 256, 256, null); // el logo ya viene de 256x256, sin escalar
                g.dispose();
                return out;
            }
        } catch (IOException | RuntimeException e) {
            // Si algo falla se muestra la imagen original.
        }
        return ImageIO.read(original);
    }
}
