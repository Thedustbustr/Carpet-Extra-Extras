package net.thedustbuster.cee.server.rules;

import carpet.CarpetServer;
import carpet.patches.EntityPlayerMPFake;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.scores.Scoreboard;
import net.thedustbuster.cee.server.CarpetExtraExtrasServer;
import net.thedustbuster.cee.server.CarpetExtraExtrasSettings;
import net.thedustbuster.cee.server.adaptors.carpet.LoggerHelper;
import net.thedustbuster.cee.server.adaptors.minecraft.text.TextBuffer;
import net.thedustbuster.libs.core.classloading.LoadAtRuntime;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import static net.thedustbuster.libs.func.option.Option.Option;

@LoadAtRuntime
public final class CarpetBotTeam implements CEE_Rule {
  private static final CarpetBotTeam INSTANCE = new CarpetBotTeam();
  private CarpetBotTeam() { }

  static {
    CarpetExtraExtrasServer.registerRule(INSTANCE);
  }

  @Override
  public void onServerLoadedWorlds(MinecraftServer server) {
    removeTeam(server.getScoreboard(), CarpetExtraExtrasSettings.carpetBotTeamName);
    if (CarpetExtraExtrasSettings.carpetBotTeam) updateTeam(server);
  }

  @Override
  public void onPlayerJoining(MinecraftServer server, ServerPlayer player) {
    if (!CarpetExtraExtrasSettings.carpetBotTeam) return;

    Scoreboard scoreboard = server.getScoreboard();
    String name = player.getScoreboardName();

    if (isBot(player)) scoreboard.addPlayerToTeam(name, getOrCreateTeam(scoreboard));
    else {
      Option(scoreboard.getPlayersTeam(name))
        .filter(team -> team.getName().equals(CarpetExtraExtrasSettings.carpetBotTeamName))
        .whenDefined(team -> scoreboard.removePlayerFromTeam(name, team));
    }
  }

  public static boolean isBot(Player player) {
    return player instanceof EntityPlayerMPFake;
  }

  public static Component[] createHUD() {
    TextBuffer text = new TextBuffer()
      .addText("Players: ", List.of(ChatFormatting.WHITE))
      .addText(String.valueOf(CarpetServer.minecraft_server.getPlayerCount() - getBots()), List.of(ChatFormatting.DARK_GREEN))
      .addText(" Bots: ", List.of(ChatFormatting.WHITE))
      .addText(String.valueOf(getBots()), List.of(ChatFormatting.GOLD));

    return LoggerHelper.createText(text);
  }

  public static int getBots() {
    return getBotPlayers().size();
  }

  private static Set<ServerPlayer> getBotPlayers() {
    return CarpetExtraExtrasServer.getMinecraftServer()
      .map(server -> server.getPlayerList().getPlayers().stream()
        .filter(CarpetBotTeam::isBot)
        .collect(Collectors.toSet()))
      .getOrElse(Set.of());
  }

  public static void updateTeam(MinecraftServer server) {
    Scoreboard scoreboard = server.getScoreboard();
    PlayerTeam team = getOrCreateTeam(scoreboard);

    updateTeamProperties(team);
    server.getPlayerList().getPlayers().stream()
      .filter(CarpetBotTeam::isBot)
      .forEach(bot -> scoreboard.addPlayerToTeam(bot.getScoreboardName(), team));
  }

  public static void removeTeam(Scoreboard scoreboard, String name) {
    Option(scoreboard.getPlayerTeam(name)).whenDefined(scoreboard::removePlayerTeam);
  }

  private static PlayerTeam getOrCreateTeam(Scoreboard scoreboard) {
    return Option(scoreboard.getPlayerTeam(CarpetExtraExtrasSettings.carpetBotTeamName)).getOrElse(() -> {
      PlayerTeam team = scoreboard.addPlayerTeam(CarpetExtraExtrasSettings.carpetBotTeamName);
      updateTeamProperties(team);
      return team;
    });
  }

  private static void updateTeamProperties(PlayerTeam team) {
    team.setPlayerPrefix(Component.literal(CarpetExtraExtrasSettings.carpetBotTeamPrefix + " ").withStyle(CarpetExtraExtrasSettings.carpetBotTeamPrefixColor));
    team.setColor(Optional.of(CarpetExtraExtrasSettings.carpetBotTeamColor));
  }
}