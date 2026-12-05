package com.novapx.client.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** La barra de carga de 1.15 pasa del rojo de Mojang al cian de Nova (el borde y el relleno, cada uno con sus tres componentes de color). */
@Mixin(targets = "net.minecraft.client.gui.screen.SplashScreen")
public abstract class SplashBar15Mixin {
    @Redirect(method = "renderProgressBar", at = @At(value = "INVOKE", target = "Ljava/lang/Math;round(F)I", ordinal = 0))
    private int nova$rojo(float f) { return 0; }

    @Redirect(method = "renderProgressBar", at = @At(value = "INVOKE", target = "Ljava/lang/Math;round(F)I", ordinal = 1))
    private int nova$verde(float f) { return 190; }

    @Redirect(method = "renderProgressBar", at = @At(value = "INVOKE", target = "Ljava/lang/Math;round(F)I", ordinal = 2))
    private int nova$azul(float f) { return 230; }

    @Redirect(method = "renderProgressBar", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/math/MathHelper;lerp(FFF)F", ordinal = 0))
    private float nova$rojo2(float t, float a, float b) { return 0f; }

    @Redirect(method = "renderProgressBar", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/math/MathHelper;lerp(FFF)F", ordinal = 1))
    private float nova$verde2(float t, float a, float b) { return 190f; }

    @Redirect(method = "renderProgressBar", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/math/MathHelper;lerp(FFF)F", ordinal = 2))
    private float nova$azul2(float t, float a, float b) { return 230f; }
}
