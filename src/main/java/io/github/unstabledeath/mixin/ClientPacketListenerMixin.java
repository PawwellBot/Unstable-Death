package io.github.unstabledeath.mixin;

import io.github.unstabledeath.client.DeathSound;
import io.github.unstabledeath.client.DeathSoundSettings;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.network.protocol.game.ClientboundEntityEventPacket;
import net.minecraft.network.protocol.game.ClientboundPlayerCombatKillPacket;
import net.minecraft.network.protocol.game.ClientboundSystemChatPacket;
import net.minecraft.world.entity.EntityEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPacketListener.class)
abstract class ClientPacketListenerMixin {
    @Inject(method = "handlePlayerCombatKill", at = @At("TAIL"))
    private void unstableDeath$onOwnDeath(ClientboundPlayerCombatKillPacket packet, CallbackInfo callback) {
        Minecraft client = Minecraft.getInstance();
        if (client.player != null && packet.playerId() == client.player.getId()) {
            DeathSound.play(client);
        }
    }

    @Inject(method = "handleEntityEvent", at = @At("TAIL"))
    private void unstableDeath$onTrackedDeath(ClientboundEntityEventPacket packet, CallbackInfo callback) {
        Minecraft client = Minecraft.getInstance();
        if (packet.getEventId() == EntityEvent.DEATH
            && client.level != null
            && packet.getEntity(client.level) instanceof Player player
            && player != client.player) {
            DeathSound.playTracked(client, player.position());
        }
    }

    @Inject(method = "handleSystemChat", at = @At("TAIL"))
    private void unstableDeath$onDistantDeath(ClientboundSystemChatPacket packet, CallbackInfo callback) {
        Minecraft client = Minecraft.getInstance();
        if (packet.overlay() || client.player == null || client.level == null
            || !(packet.content().getContents() instanceof TranslatableContents message)
            || !message.getKey().startsWith("death.")
            || DeathSoundSettings.get().proximitySound()) {
            return;
        }

        Object[] arguments = message.getArgs();
        if (arguments.length == 0) {
            return;
        }

        UUID victim = unstableDeath$findVictim(arguments[0], client.player.getType());
        // Tracked players have a separate entity event for the same death.
        if (victim != null && !victim.equals(client.player.getUUID()) && client.level.getPlayerByUUID(victim) == null) {
            DeathSound.play(client);
        }
    }

    @Unique
    private UUID unstableDeath$findVictim(Object argument, EntityType<?> playerType) {
        ClientPacketListener connection = (ClientPacketListener) (Object) this;
        if (argument instanceof Component name) {
            if (name.getStyle().getHoverEvent() instanceof HoverEvent.ShowEntity entity) {
                return entity.entity().type == playerType ? entity.entity().uuid : null;
            }
            argument = name.getString();
        }
        if (argument instanceof String name) {
            PlayerInfo player = connection.getPlayerInfo(name);
            return player == null ? null : player.getProfile().id();
        }
        return null;
    }
}

