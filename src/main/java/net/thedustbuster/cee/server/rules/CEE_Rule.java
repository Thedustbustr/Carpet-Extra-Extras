package net.thedustbuster.cee.server.rules;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

public interface CEE_Rule {
  default void onTick() { }

  default void onPlayerJoining(MinecraftServer server, ServerPlayer player) { }

  default void onPlayerLoggedIn(ServerPlayer player) { }

  default void onPlayerLoggedOut(ServerPlayer player) { }

  default void onServerLoadedCleanup() { }

  default void onServerLoadedWorlds(MinecraftServer server) { }
}