package com.novapx.client.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Fondo oscuro de Nova en la pantalla de arranque de 1.16 (en vez del rojo de Mojang). */
@Mixin(targets = "net.minecraft.client.gui.screen.SplashScreen")
public abstract class SplashColorOldMixin {
    @Redirect(method = "render", at = @At(value = "FIELD", opcode = 178 /* GETSTATIC */,
        target = "Lnet/minecraft/client/gui/screen/SplashScreen;BRAND_ARGB:I"))
    private int nova$fondoArgb() {
        return 0xFF070B14;
    }

    @Redirect(method = "render", at = @At(value = "FIELD", opcode = 178 /* GETSTATIC */,
        target = "Lnet/minecraft/client/gui/screen/SplashScreen;BRAND_RGB:I"))
    private int nova$fondoRgb() {
        return 0x070B14;
    }
}
