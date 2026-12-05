package com.novapx.client.mixin;

import java.util.function.IntSupplier;
import net.minecraft.client.gui.screens.LoadingOverlay;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Fondo oscuro de Nova en la pantalla de arranque (en vez del rojo de Mojang). */
@Mixin(LoadingOverlay.class)
public abstract class SplashColorMixin {
    @Redirect(method = "extractRenderState", at = @At(value = "INVOKE", target = "Ljava/util/function/IntSupplier;getAsInt()I"))
    private int nova$fondo(IntSupplier brand) {
        return 0xFF070B14;
    }
}
