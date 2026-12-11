package io.github.unstabledeath.mixin;

import io.github.unstabledeath.client.DeathSound;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.SoundEngine;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(SoundEngine.class)
abstract class SoundEngineMixin {
    @Inject(method = "play", at = @At("HEAD"), cancellable = true)
    private void unstableDeath$muteVanillaDeath(SoundInstance sound, CallbackInfoReturnable<SoundEngine.PlayResult> callback) {
        if (DeathSound.VANILLA_DEATH.equals(sound.getIdentifier()) && DeathSound.hasCustomSound(Minecraft.getInstance())) {
            callback.setReturnValue(SoundEngine.PlayResult.NOT_STARTED);
        }
    }
}

