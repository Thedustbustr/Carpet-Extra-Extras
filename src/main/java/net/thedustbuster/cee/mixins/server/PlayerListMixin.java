package net.thedustbuster.cee.mixins.server;

import net.minecraft.network.Connection;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.server.players.PlayerList;
import net.thedustbuster.cee.server.CarpetExtraExtrasServer;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerList.class)
public abstract class PlayerListMixin {
  @Shadow
  @Final
  private MinecraftServer server;

  @Inject(method = "placeNewPlayer", at = @At("HEAD"))
  private void cee$onPlayerJoining(Connection connection, ServerPlayer player, CommonListenerCookie cookie, CallbackInfo ci) {
    CarpetExtraExtrasServer.onPlayerJoining(this.server, player);
  }
}
