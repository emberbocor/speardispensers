package io.github.emberbocor.speardispensers.jab;

import java.lang.ref.WeakReference;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;

import org.jetbrains.annotations.Nullable;

import com.mojang.authlib.GameProfile;

import io.github.emberbocor.speardispensers.mixin.ServerPlayerGameModeInvoker;
import io.netty.channel.ChannelFutureListener;
import net.minecraft.advancements.triggers.CriteriaTriggers;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ClientInformation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.stats.Stat;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.GameType;

/** The player that holds the spear during a jab. Never added to the world. */
public final class SpearFakePlayer extends ServerPlayer {
    private static final GameProfile PROFILE =
            new GameProfile(UUID.fromString("7d2f6a3e-5b1c-4e8a-9f04-6c3b2a1d8e57"), "Spear Dispenser");
    private static final Map<ServerLevel, WeakReference<SpearFakePlayer>> PLAYERS = new WeakHashMap<>();

    private SpearFakePlayer(ServerLevel level) {
        super(level.getServer(), level, PROFILE, ClientInformation.createDefault());
        new FakeListener(level.getServer(), this);
        setPermanentlyInvulnerable(true);
        ((ServerPlayerGameModeInvoker) gameMode).speardispensers$setGameModeForPlayer(GameType.SURVIVAL, null);
    }

    public static SpearFakePlayer get(ServerLevel level) {
        WeakReference<SpearFakePlayer> reference = PLAYERS.get(level);
        SpearFakePlayer player = reference == null ? null : reference.get();
        if (player == null) {
            player = new SpearFakePlayer(level);
            PLAYERS.put(level, new WeakReference<>(player));
        }
        return player;
    }

    @Override
    public void awardStat(Stat<?> stat, int amount) {
    }

    // No kill scores or kill advancements for the fake player; the victim's own trigger stays.
    @Override
    public void awardKillScore(Entity killed, DamageSource damageSource) {
        if (killed instanceof ServerPlayer victim) {
            CriteriaTriggers.ENTITY_KILLED_PLAYER.trigger(victim, this, damageSource);
        }
    }

    // NeoForge's IPlayerExtension; a plain method elsewhere.
    public boolean isFakePlayer() {
        return true;
    }

    private static final class FakeListener extends ServerGamePacketListenerImpl {
        FakeListener(MinecraftServer server, ServerPlayer player) {
            super(server, new FakeConnection(), player, CommonListenerCookie.createInitial(player.getGameProfile(), false));
        }

        @Override
        public void send(Packet<?> packet) {
        }

        @Override
        public void send(Packet<?> packet, @Nullable ChannelFutureListener listener) {
        }
    }

    // Fully qualified: WaypointTransmitter.Connection is inherited through ServerPlayer.
    private static final class FakeConnection extends net.minecraft.network.Connection {
        FakeConnection() {
            super(PacketFlow.SERVERBOUND);
        }
    }
}
