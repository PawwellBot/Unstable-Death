package io.github.unstabledeath.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;

public final class DeathSound {
    public static final String MOD_ID = "unstable_death";
    public static final Identifier VANILLA_DEATH = Identifier.withDefaultNamespace("entity.player.death");

    private static final Identifier DEATH = Identifier.fromNamespaceAndPath(MOD_ID, "death");
    private static final Identifier DEATH_FILE = Identifier.fromNamespaceAndPath(MOD_ID, "sounds/death.ogg");

    private DeathSound() {
    }

    public static boolean hasCustomSound(Minecraft client) {
        return client.getResourceManager().getResource(DEATH_FILE).isPresent();
    }

    public static void play(Minecraft client) {
        play(client, Vec3.ZERO, false);
    }

    public static void playTracked(Minecraft client, Vec3 position) {
        if (DeathSoundSettings.get().proximitySound()) {
            play(client, position, true);
        } else {
            play(client);
        }
    }

    private static void play(Minecraft client, Vec3 position, boolean positional) {
        float volume = DeathSoundSettings.get().volume() / 100.0F;
        if (volume == 0.0F || !hasCustomSound(client)) {
            return;
        }

        client.getSoundManager().play(new SimpleSoundInstance(
            DEATH, SoundSource.PLAYERS, volume, 1.0F, RandomSource.create(), false, 0,
            positional ? SoundInstance.Attenuation.LINEAR : SoundInstance.Attenuation.NONE,
            position.x, position.y, position.z, !positional
        ));
    }
}

