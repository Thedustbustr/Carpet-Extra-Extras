package net.thedustbuster.cee.server;

import carpet.api.settings.CarpetRule;
import carpet.api.settings.Rule;
import carpet.api.settings.Validator;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.world.scores.TeamColor;
import net.thedustbuster.cee.server.commands.WarpCommand;
import net.thedustbuster.cee.server.rules.CarpetBotTeam;
import net.thedustbuster.cee.server.rules.PearlTracking;
import org.jetbrains.annotations.Nullable;

import static net.thedustbuster.cee.server.CarpetExtraExtrasServer.getMinecraftServer;
import static net.thedustbuster.cee.server.adaptors.minecraft.text.TextBuffer.text;

public class CarpetExtraExtrasSettings {
  public static final String MOD = "CarpetExtraExtras";
  public static final String FEATURE = "Feature";
  public static final String BUGFIX = "Bugfix";
  public static final String LTS = "LTS";
  public static final String COMMAND = "Command";
  public static final String VANILLA = "Vanilla";
  public static final String OPTIMIZATION = "Optimization";
  public static final String EXPERIMENTAL = "Experimental";
  public static final int MAX_TEAM_NAME_LENGTH = 64;
  public static final int MAX_TEAM_PREFIX_LENGTH = 16;

  private static void updateTeam() {
    // Prevents updating teams on startup
    if (CarpetExtraExtrasServer.getMinecraftServer().isEmpty()) return;
    // Validators run before the new value is set, so this has to be scheduled
    CarpetExtraExtrasServer.runOnServerThread(server -> {
      if (carpetBotTeam) CarpetBotTeam.updateTeam(server);
    });
  }

  private static void removeTeam(String name) {
    if (CarpetExtraExtrasServer.getMinecraftServer().isEmpty()) return;
    CarpetExtraExtrasServer.runOnServerThread(server -> CarpetBotTeam.removeTeam(server.getScoreboard(), name));
  }

  // ###################### [ Type Conversion ] ###################### \\
  public static int getStackableShulkerLimitAllContainers() {
    return stackableShulkerLimitAllContainersParsed;
  }

  public static int getStackableShulkerLimitHoppers() {
    return stackableShulkerLimitHoppersParsed;
  }

  public static int getStackableShulkerLimitDroppers() {
    return stackableShulkerLimitDroppersParsed;
  }

  public static int getStackableShulkerLimitDispensers() {
    return stackableShulkerLimitDispensersParsed;
  }

  // ###################### [ Rules ] ###################### \\
  @Rule(categories = { VANILLA, MOD }, validators = trackEnderPearlsValidator.class)
  public static boolean trackEnderPearls = false;

  @Rule(categories = { FEATURE, LTS, MOD })
  public static boolean pre21ThrowableEntityBehavior = false;

  @Rule(categories = { FEATURE, EXPERIMENTAL, OPTIMIZATION, MOD })
  public static boolean optimizedTNTInteraction = false;

  @Rule(categories = { BUGFIX, EXPERIMENTAL, MOD })
  public static boolean pistonPushDesyncFix = false;

  @Rule(categories = { FEATURE, MOD })
  public static boolean tintedGlassHidesBeaconBeam = false;

  @Rule(categories = { FEATURE, LTS, MOD }, options = { "false", "1", "16", "64" }, strict = false, validators = StackableShulkerValidator.class)
  public static String stackableShulkerLimitAllContainers = "false";
  private static int stackableShulkerLimitAllContainersParsed = -1;

  @Rule(categories = { FEATURE, LTS, MOD }, options = { "false", "1", "16", "64" }, strict = false, validators = StackableShulkerValidator.class)
  public static String stackableShulkerLimitHoppers = "false";
  private static int stackableShulkerLimitHoppersParsed = -1;

  @Rule(categories = { FEATURE, LTS, MOD }, options = { "false", "1", "16", "64" }, strict = false, validators = StackableShulkerValidator.class)
  public static String stackableShulkerLimitDroppers = "false";
  private static int stackableShulkerLimitDroppersParsed = -1;

  @Rule(categories = { FEATURE, LTS, MOD }, options = { "false", "1", "16", "64" }, strict = false, validators = StackableShulkerValidator.class)
  public static String stackableShulkerLimitDispensers = "false";
  private static int stackableShulkerLimitDispensersParsed = -1;

  @Rule(categories = { FEATURE, MOD })
  public static boolean carpetBotsSkipNight = false;

  @Rule(categories = { FEATURE, MOD }, validators = CarpetBotTeamValidator.class)
  public static boolean carpetBotTeam = false;

  @Rule(categories = { FEATURE, MOD }, validators = CarpetBotTeamNameValidator.class)
  public static String carpetBotTeamName = "cee_bots";

  @Rule(categories = { FEATURE, MOD }, validators = CarpetBotTeamPrefixValidator.class)
  public static String carpetBotTeamPrefix = "[Bot]";

  @Rule(categories = { FEATURE, MOD }, validators = CarpetBotTeamColorValidator.class)
  public static TeamColor carpetBotTeamColor = TeamColor.GRAY;

  @Rule(categories = { FEATURE, MOD }, validators = CarpetBotChatFormattingValidator.class)
  public static ChatFormatting carpetBotTeamPrefixColor = ChatFormatting.GOLD;

  @Rule(categories = { FEATURE, EXPERIMENTAL, MOD }, options = { "none" }, strict = false, validators = WarpValidator.class)
  public static String warpDestinations = "none";

  // ###################### [ Commands ] ###################### \\
  @Rule(categories = { FEATURE, COMMAND, MOD }, options = {"true", "false", "ops", "0", "1", "2", "3", "4"})
  public static String commandCam = "false";

  @Rule(categories = { FEATURE, COMMAND, MOD }, options = {"true", "false", "ops", "0", "1", "2", "3", "4"})
  public static String commandPing = "false";

  @Rule(categories = { FEATURE, EXPERIMENTAL, COMMAND, MOD }, options = {"true", "false", "ops", "0", "1", "2", "3", "4"})
  public static String commandWarp = "false";

  // ###################### [ Validators ] ###################### \\
  private static class trackEnderPearlsValidator extends Validator<Boolean> {
    @Override
    public Boolean validate(@Nullable CommandSourceStack source, CarpetRule<Boolean> changingRule, Boolean newValue, String userInput) {
      if (!newValue) getMinecraftServer().whenDefined(server -> server.execute(PearlTracking::removedAllTrackedPearls));

      return newValue;
    }
  }

  private static class StackableShulkerValidator extends Validator<String> {
    @Override
    public String validate(@Nullable CommandSourceStack source, CarpetRule<String> changingRule, String newValue, String userInput) {
      int parsed = -1;

      if (!newValue.equals("false")) {
        try {
          parsed = Integer.parseInt(newValue);
          if (parsed < 1 || parsed > 64) return null;
        } catch (NumberFormatException e) { return null; }
      }

      switch (changingRule.name()) {
        case "stackableShulkerLimitAllContainers" -> stackableShulkerLimitAllContainersParsed = parsed;
        case "stackableShulkerLimitHoppers" -> stackableShulkerLimitHoppersParsed = parsed;
        case "stackableShulkerLimitDroppers" -> stackableShulkerLimitDroppersParsed = parsed;
        case "stackableShulkerLimitDispensers" -> stackableShulkerLimitDispensersParsed = parsed;
      }

      return newValue;
    }

    @Override
    public String description() {
      return "Valid options include: false, 1-64";
    }
  }

  private static class CarpetBotTeamValidator extends Validator<Boolean> {
    @Override
    public Boolean validate(CommandSourceStack source, CarpetRule<Boolean> changingRule, Boolean newValue, String userInput) {
      if (newValue) updateTeam();
      else removeTeam(carpetBotTeamName);
      return newValue;
    }
  }

  private static class CarpetBotTeamNameValidator extends Validator<String> {
    @Override
    public String validate(@Nullable CommandSourceStack source, CarpetRule<String> changingRule, String newValue, String userInput) {
      if (newValue.length() > MAX_TEAM_NAME_LENGTH) return null;
      if (carpetBotTeam && !newValue.equals(carpetBotTeamName)) removeTeam(carpetBotTeamName);
      updateTeam();
      return newValue;
    }

    @Override
    public String description() {
      return "You must choose a value from 0 to 64";
    }
  }

  private static class CarpetBotTeamPrefixValidator extends Validator<String> {
    @Override
    public String validate(@Nullable CommandSourceStack source, CarpetRule<String> changingRule, String newValue, String userInput) {
      if (newValue.length() > MAX_TEAM_PREFIX_LENGTH) return null;
      updateTeam();
      return newValue;
    }

    @Override
    public String description() {
      return "You must choose a value from 0 to 16";
    }
  }

  private static class CarpetBotTeamColorValidator extends Validator<TeamColor> {
    @Override
    public TeamColor validate(@Nullable CommandSourceStack source, CarpetRule<TeamColor> changingRule, TeamColor newValue, String userInput) {
      updateTeam();
      return newValue;
    }
  }

  private static class CarpetBotChatFormattingValidator extends Validator<ChatFormatting> {
    @Override
    public ChatFormatting validate(@Nullable CommandSourceStack source, CarpetRule<ChatFormatting> changingRule, ChatFormatting newValue, String userInput) {
      updateTeam();
      return newValue;
    }
  }

  private static class WarpValidator extends Validator<String> {
    @Override
    public String validate(@Nullable CommandSourceStack source, CarpetRule<String> changingRule, String newValue, String userInput) {
      return WarpCommand.parseWarpDestinations(newValue).fold(
        err -> {
          // source is null when the rule is loaded from carpet.conf
          if (source != null) source.sendFailure(text(err));
          return null;
        },
        _ -> newValue
      );
    }

    @Override
    public String description() {
      return "A comma-separated list of warp destinations in the format `alias=host` or `alias=host:port`. Set the value to `none` to disable. *Note: This will only work on a dedicated server; Requires `commandWarp` to be enabled. Example: `lobby=play.example.net:25565,survival=mc.example.net`";
    }
  }
}