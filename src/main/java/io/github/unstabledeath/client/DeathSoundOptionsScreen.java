package io.github.unstabledeath.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.Options;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.OptionsSubScreen;
import net.minecraft.network.chat.Component;

final class DeathSoundOptionsScreen extends OptionsSubScreen {
    private final OptionInstance<Boolean> proximitySound;
    private final OptionInstance<Integer> volume;

    DeathSoundOptionsScreen(Screen parent) {
        super(parent, Minecraft.getInstance().options, Component.literal("Unstable Death"));
        DeathSoundSettings settings = DeathSoundSettings.get();
        proximitySound = OptionInstance.createBoolean(
            "unstable_death.options.proximity_sound",
            OptionInstance.cachedConstantTooltip(Component.translatable("unstable_death.options.proximity_sound.tooltip")),
            settings.proximitySound()
        );
        volume = new OptionInstance<>(
            "unstable_death.options.volume",
            OptionInstance.noTooltip(),
            (label, percent) -> Options.genericValueLabel(label, Component.literal(percent + "%")),
            new OptionInstance.IntRange(0, 100, true),
            settings.volume(),
            percent -> {}
        );
    }

    @Override
    protected void addOptions() {
        list.addBig(proximitySound);
        list.addBig(volume);
    }

    @Override
    public void removed() {
        DeathSoundSettings.save(new DeathSoundSettings(proximitySound.get(), volume.get()));
        super.removed();
    }
}
