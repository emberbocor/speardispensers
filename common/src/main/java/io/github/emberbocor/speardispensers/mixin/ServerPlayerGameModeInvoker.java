package io.github.emberbocor.speardispensers.mixin;

import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

import net.minecraft.server.level.ServerPlayerGameMode;
import net.minecraft.world.level.GameType;

@Mixin(ServerPlayerGameMode.class)
public interface ServerPlayerGameModeInvoker {
    @Invoker("setGameModeForPlayer")
    void speardispensers$setGameModeForPlayer(GameType gameMode, @Nullable GameType previousGameMode);
}
