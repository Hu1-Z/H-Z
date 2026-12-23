package com.moulberry.axiom;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.moulberry.axiom.buildertools.BuilderTool;
import com.moulberry.axiom.buildertools.BuilderToolManager;
import com.moulberry.axiom.capabilities.AngelPlacement;
import com.moulberry.axiom.capabilities.ArcballCamera;
import com.moulberry.axiom.capabilities.BuildSymmetry;
import com.moulberry.axiom.capabilities.Bulldozer;
import com.moulberry.axiom.capabilities.Capability;
import com.moulberry.axiom.capabilities.FastPlace;
import com.moulberry.axiom.capabilities.ReplaceMode;
import com.moulberry.axiom.capabilities.Tinker;
import com.moulberry.axiom.configuration.AltMenuKeybindMode;
import com.moulberry.axiom.configuration.AxiomConfig;
import com.moulberry.axiom.custom_blocks.ServerCustomBlocks;
import com.moulberry.axiom.displayentity.DisplayEntityManipulator;
import com.moulberry.axiom.displayentity.ItemList;
import com.moulberry.axiom.editor.EditorUI;
import com.moulberry.axiom.editor.clipboard_installation.ClipboardInstallationHandler;
import com.moulberry.axiom.editor.keybinds.Keybinds;
import com.moulberry.axiom.editor.views.ViewManager;
import com.moulberry.axiom.editor.windows.clipboard.BlueprintBrowserWindow;
import com.moulberry.axiom.hooks.ScreenRenderHook;
import com.moulberry.axiom.integration.ServerIntegration;
import com.moulberry.axiom.marker.MarkerEntityManipulator;
import com.moulberry.axiom.operations.RebuildOperation;
import com.moulberry.axiom.packets.AxiomClientboundPacket;
import com.moulberry.axiom.packets.AxiomServerboundHello;
import com.moulberry.axiom.packets.AxiomServerboundSetNoPhysicalTrigger;
import com.moulberry.axiom.packets.AxiomServerboundTeleport;
import com.moulberry.axiom.packets.SupportedProtocol;
import com.moulberry.axiom.render.BiomeOverlayRenderer;
import com.moulberry.axiom.render.BlockRenderCache;
import com.moulberry.axiom.render.ChunkRenderOverrider;
import com.moulberry.axiom.render.CollisionMeshOverlayRenderer;
import com.moulberry.axiom.render.annotations.Annotations;
import com.moulberry.axiom.restrictions.AxiomPermission;
import com.moulberry.axiom.restrictions.ClientRestrictions;
import com.moulberry.axiom.screen.AxiomIntroductionScreen;
import com.moulberry.axiom.screen.SwitchBuilderToolScreen;
import com.moulberry.axiom.screen.SwitchHotbarScreen;
import com.moulberry.axiom.tools.ServerHeightmaps;
import com.moulberry.axiom.tools.Tool;
import com.moulberry.axiom.tools.ToolManager;
import com.moulberry.axiom.tools.annotation.AnnotationTool;
import com.moulberry.axiom.tools.annotation.AnnotationsDisabled;
import com.moulberry.axiom.utils.BooleanWrapper;
import com.moulberry.axiom.utils.ChatUtils;
import com.moulberry.axiom.utils.DFUHelper;
import com.moulberry.axiom.utils.InputHelper;
import com.moulberry.axiom.utils.IpAddressMatcher;
import com.moulberry.axiom.versioning.input_events.LegacyKeyEvent;
import com.moulberry.axiom.world_modification.Dispatcher;
import com.moulberry.axiom.world_properties.client.ClientWorldPropertiesRegistry;
import com.moulberry.axiοm.utils.Authorization;
import com.moulberry.axiοm.utils.Authorization.ServerAuthorization;
import com.replaymod.replay.ReplayModReplay;
import io.netty.channel.local.LocalAddress;
import java.net.HttpURLConnection;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.SocketAddress;
import java.net.URL;
import java.net.UnknownHostException;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.ThreadLocalRandom;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents.ClientStopping;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents.EndTick;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents.StartTick;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.C2SPlayChannelEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.C2SPlayChannelEvents.Register;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents.Disconnect;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents.Join;
import net.fabricmc.fabric.api.util.TriState;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;
import net.fabricmc.loader.api.SemanticVersion;
import net.fabricmc.loader.api.Version;
import net.minecraft.class_1109;
import net.minecraft.class_1132;
import net.minecraft.class_124;
import net.minecraft.class_155;
import net.minecraft.class_1934;
import net.minecraft.class_1937;
import net.minecraft.class_1940;
import net.minecraft.class_2338;
import net.minecraft.class_243;
import net.minecraft.class_2558;
import net.minecraft.class_2561;
import net.minecraft.class_2568;
import net.minecraft.class_2583;
import net.minecraft.class_2960;
import net.minecraft.class_304;
import net.minecraft.class_31;
import net.minecraft.class_310;
import net.minecraft.class_3417;
import net.minecraft.class_3675;
import net.minecraft.class_403;
import net.minecraft.class_634;
import net.minecraft.class_636;
import net.minecraft.class_638;
import net.minecraft.class_639;
import net.minecraft.class_640;
import net.minecraft.class_746;
import net.minecraft.class_7469;
import net.minecraft.class_7591;
import net.minecraft.class_2558.class_2559;
import net.minecraft.class_2568.class_5247;
import net.minecraft.class_3675.class_307;
import org.apache.commons.lang3.text.WordUtils;

@Environment(EnvType.CLIENT)
public class ClientEvents {
   private static final String mainCategory = "key.category.axiom.keybind";
   private static final String capabilitiesCategory = "key.category.axiom.keybind_capabilities";
   private static final String builderToolsCategory = "key.category.axiom.keybind_builder_tools";
   private static final class_307 INPUT_CONSTANTS_KEYBOARD_TYPE = class_307.field_1668;
   public static final class_304 contextMenuKeyBind = KeyBindingHelper.registerKeyBinding(
      new class_304("axiom.keybind.context", INPUT_CONSTANTS_KEYBOARD_TYPE, 342, "key.category.axiom.keybind")
   );
   private static final class_304 builderToolSlotKeyBind = KeyBindingHelper.registerKeyBinding(
      new class_304("axiom.keybind.builder_tool_slot", INPUT_CONSTANTS_KEYBOARD_TYPE, 48, "key.category.axiom.keybind")
   );
   private static final class_304 orbitCameraKeyBind = KeyBindingHelper.registerKeyBinding(
      new class_304("axiom.keybind.orbit_camera", INPUT_CONSTANTS_KEYBOARD_TYPE, class_3675.field_16237.method_1444(), "key.category.axiom.keybind")
   );
   private static final class_304 jumpToBlockKeyBind = KeyBindingHelper.registerKeyBinding(
      new class_304("axiom.keybind.jump_to_block", INPUT_CONSTANTS_KEYBOARD_TYPE, class_3675.field_16237.method_1444(), "key.category.axiom.keybind")
   );
   public static final class_304 toggleEditorUiKeyBind = KeyBindingHelper.registerKeyBinding(
      new class_304("axiom.keybind.toggle_editor_ui", INPUT_CONSTANTS_KEYBOARD_TYPE, 344, "key.category.axiom.keybind")
   );
   public static final class_304 toggleInvisibleBlocksKeyBind = KeyBindingHelper.registerKeyBinding(
      new class_304("axiom.keybind.toggle_invisible_blocks", INPUT_CONSTANTS_KEYBOARD_TYPE, class_3675.field_16237.method_1444(), "key.category.axiom.keybind")
   );
   public static final class_304 toggleFlightSpeedAdjustment = KeyBindingHelper.registerKeyBinding(
      new class_304(
         "axiom.keybind.toggle_flight_speed_adjustment", INPUT_CONSTANTS_KEYBOARD_TYPE, class_3675.field_16237.method_1444(), "key.category.axiom.keybind"
      )
   );
   private static final class_304 toggleNoClipCapKeyBind = KeyBindingHelper.registerKeyBinding(
      new class_304(
         "axiom.keybind.toggle_no_clip_cap", INPUT_CONSTANTS_KEYBOARD_TYPE, class_3675.field_16237.method_1444(), "key.category.axiom.keybind_capabilities"
      )
   );
   private static final class_304 toggleAngelPlaceCapKeyBind = KeyBindingHelper.registerKeyBinding(
      new class_304(
         "axiom.keybind.toggle_angel_placement_cap",
         INPUT_CONSTANTS_KEYBOARD_TYPE,
         class_3675.field_16237.method_1444(),
         "key.category.axiom.keybind_capabilities"
      )
   );
   private static final class_304 toggleFastPlaceCapKeyBind = KeyBindingHelper.registerKeyBinding(
      new class_304(
         "axiom.keybind.toggle_fast_place_cap", INPUT_CONSTANTS_KEYBOARD_TYPE, class_3675.field_16237.method_1444(), "key.category.axiom.keybind_capabilities"
      )
   );
   private static final class_304 toggleInfiniteReachCapKeyBind = KeyBindingHelper.registerKeyBinding(
      new class_304(
         "axiom.keybind.toggle_infinite_reach_cap",
         INPUT_CONSTANTS_KEYBOARD_TYPE,
         class_3675.field_16237.method_1444(),
         "key.category.axiom.keybind_capabilities"
      )
   );
   private static final class_304 toggleTinkerCapKeyBind = KeyBindingHelper.registerKeyBinding(
      new class_304(
         "axiom.keybind.toggle_tinker_cap", INPUT_CONSTANTS_KEYBOARD_TYPE, class_3675.field_16237.method_1444(), "key.category.axiom.keybind_capabilities"
      )
   );
   private static final class_304 toggleNoUpdatesCapKeyBind = KeyBindingHelper.registerKeyBinding(
      new class_304(
         "axiom.keybind.toggle_no_updates_cap", INPUT_CONSTANTS_KEYBOARD_TYPE, class_3675.field_16237.method_1444(), "key.category.axiom.keybind_capabilities"
      )
   );
   private static final class_304 toggleForcePlaceCapKeyBind = KeyBindingHelper.registerKeyBinding(
      new class_304(
         "axiom.keybind.toggle_force_place_cap", INPUT_CONSTANTS_KEYBOARD_TYPE, class_3675.field_16237.method_1444(), "key.category.axiom.keybind_capabilities"
      )
   );
   private static final class_304 toggleReplaceModeCapKeyBind = KeyBindingHelper.registerKeyBinding(
      new class_304("axiom.keybind.toggle_replace_mode_cap", INPUT_CONSTANTS_KEYBOARD_TYPE, 82, "key.category.axiom.keybind_capabilities")
   );
   private static final class_304 toggleBulldozerCapKeyBind = KeyBindingHelper.registerKeyBinding(
      new class_304(
         "axiom.keybind.toggle_bulldozer_cap", INPUT_CONSTANTS_KEYBOARD_TYPE, class_3675.field_16237.method_1444(), "key.category.axiom.keybind_capabilities"
      )
   );
   public static final class_304 builderToolNudgeScrollKeyBind = KeyBindingHelper.registerKeyBinding(
      new class_304(
         "axiom.keybind.nudge_with_scroll", INPUT_CONSTANTS_KEYBOARD_TYPE, class_3675.field_16237.method_1444(), "key.category.axiom.keybind_builder_tools"
      )
   );
   public static final class_304 builderToolNudgeForwardsKeyBind = KeyBindingHelper.registerKeyBinding(
      new class_304(
         "axiom.keybind.nudge_forwards", INPUT_CONSTANTS_KEYBOARD_TYPE, class_3675.field_16237.method_1444(), "key.category.axiom.keybind_builder_tools"
      )
   );
   public static final class_304 builderToolNudgeBackwardsKeyBind = KeyBindingHelper.registerKeyBinding(
      new class_304(
         "axiom.keybind.nudge_backwards", INPUT_CONSTANTS_KEYBOARD_TYPE, class_3675.field_16237.method_1444(), "key.category.axiom.keybind_builder_tools"
      )
   );
   private static final class_304[] allKeybinds = new class_304[]{
      contextMenuKeyBind,
      builderToolSlotKeyBind,
      orbitCameraKeyBind,
      jumpToBlockKeyBind,
      toggleEditorUiKeyBind,
      toggleInvisibleBlocksKeyBind,
      toggleFlightSpeedAdjustment,
      toggleNoClipCapKeyBind,
      toggleAngelPlaceCapKeyBind,
      toggleFastPlaceCapKeyBind,
      toggleInfiniteReachCapKeyBind,
      toggleTinkerCapKeyBind,
      toggleNoUpdatesCapKeyBind,
      toggleForcePlaceCapKeyBind,
      toggleReplaceModeCapKeyBind,
      toggleBulldozerCapKeyBind,
      builderToolNudgeScrollKeyBind,
      builderToolNudgeForwardsKeyBind,
      builderToolNudgeBackwardsKeyBind
   };
   public static boolean serverSupportsAxiom = false;
   public static boolean processedServerSupportsAxiom = false;
   public static boolean allowedOnServer = false;
   private static CompletableFuture<ServerAuthorization> allowedOnServerFuture = null;
   private static byte[] messageSignatureOne = null;
   private static byte[] messageSignatureTwo = null;
   private static byte[] messageSignatureThree = null;
   private static boolean loadedMeta = false;
   public static boolean remotelyDisabled = false;
   public static String updateMessage = null;
   public static int c = 0;
   public static int warnMissingServerHandshakeCountdown = 0;
   private static boolean hasJoinedOrDisconnected = false;
   private static boolean resetDueToHandshake = false;
   private static boolean doHandshake = false;
   private static boolean serverSentHelloOrGoodbye = false;
   private static long handshakeId = 0L;
   private static String serverDisabledMessage = null;
   public static boolean waitingForOrbitCameraDepth = false;
   private static boolean delayedOpenConfig = false;
   public static TriState setNoPhysicalTrigger = TriState.DEFAULT;
   public static class_403 pendingAlertScreen = null;
   public static class_639 lastServerAddress = null;
   public static ConcurrentLinkedQueue<AxiomClientboundPacket> clientboundPackets = new ConcurrentLinkedQueue<>();
   public static List<class_640> teleportablePlayers = new ArrayList<>();
   private static String lastSerializedConfiguration = null;
   private static int saveConfigurationTimer = 0;

   public static void handshake(long handshakeId) {
      resetDueToHandshake = true;
      doHandshake = true;
      ClientEvents.handshakeId = handshakeId;
      serverDisabledMessage = null;
      serverSentHelloOrGoodbye = true;
      serverSupportsAxiom = true;
      warnMissingServerHandshakeCountdown = 0;
   }

   public static void serverAxiomDisabledMessage(String message) {
      serverDisabledMessage = message;
      serverSentHelloOrGoodbye = true;
      serverSupportsAxiom = true;
      warnMissingServerHandshakeCountdown = 0;
   }

   public static boolean serverSupportsProtocol(SupportedProtocol protocol) {
      AxiomPermission permission = protocol.relatedPermission;
      if (permission != null && !AxiomClient.hasPermission(permission)) {
         return false;
      } else {
         return AxiomClient.serverConfig == null
            ? false
            : AxiomClient.serverConfig.supportedServerboundAxiomPackets().contains(protocol.identifier) || class_310.method_1551().method_1496();
      }
   }

   public static void beforeDisconnect() {
      class_310 minecraft = class_310.method_1551();
      if (EditorUI.isActive() && minecraft.field_1761 != null && minecraft.field_1761.method_2920() == class_1934.field_9219) {
         ServerIntegration.sendChangeGameModeImmediately(class_1934.field_9220);
      }
   }

   public static void register() {
      ClientLifecycleEvents.CLIENT_STOPPING.register((ClientStopping)client -> {
         try {
            Axiom.LOGGER.info("Saving axiom configuration (client stopping)...");
            Axiom.configuration.saveToDefaultFolder();
         } catch (Throwable e) {
            e.printStackTrace();
         }
      });
      C2SPlayChannelEvents.REGISTER.register((Register)(handler, sender, client, channels) -> {
         if (channels.contains(AxiomServerboundHello.IDENTIFIER)) {
            serverSupportsAxiom = true;
         }
      });
      ClientPlayConnectionEvents.JOIN.register((Join)(handler, sender, client) -> {
         hasJoinedOrDisconnected = true;
         serverSupportsAxiom = false;
         serverSentHelloOrGoodbye = false;
         serverDisabledMessage = null;
         warnMissingServerHandshakeCountdown = 60;
      });
      ClientPlayConnectionEvents.DISCONNECT.register((Disconnect)(handler, client) -> {
         HotbarManager.trySave(client.field_1724, handler.method_29091(), false);
         hasJoinedOrDisconnected = true;
         serverSupportsAxiom = false;
         serverSentHelloOrGoodbye = false;
         serverDisabledMessage = null;
         clientboundPackets.clear();
         AxiomClient.serverConfig = null;
         warnMissingServerHandshakeCountdown = 0;
      });
      ClientCommandRegistrationCallback.EVENT
         .register(
            (ClientCommandRegistrationCallback)(dispatcher, registryAccess) -> {
               dispatcher.register((LiteralArgumentBuilder)ClientCommandManager.literal("axiomconfig").executes(context -> {
                  delayedOpenConfig = true;
                  Axiom.configuration.internal.showOpenConfigTip = false;
                  return 0;
               }));
               LiteralArgumentBuilder<FabricClientCommandSource> builder = ClientCommandManager.literal("axiomtogglecapability");

               for (Capability capability : Capability.values()) {
                  String name = WordUtils.capitalizeFully(capability.name().toLowerCase(Locale.ROOT).replace("_", " ")).replace(" ", "");
                  builder = (LiteralArgumentBuilder<FabricClientCommandSource>)builder.then(
                     ClientCommandManager.literal(name)
                        .executes(
                           context -> {
                              capability.toggle();
                              if (capability.isEnabled()) {
                                 Toasts.addToast(
                                    new Toasts.Toast(
                                       class_2561.method_43469("axiom.toasts.enabled", new Object[]{capability.title}),
                                       class_2960.method_60654("axiom:gui/hotbar_swapper.png"),
                                       -16711936,
                                       100 + capability.ordinal(),
                                       16 * capability.ordinal(),
                                       24,
                                       256,
                                       256
                                    )
                                 );
                              } else {
                                 Toasts.addToast(
                                    new Toasts.Toast(
                                       class_2561.method_43469("axiom.toasts.disabled", new Object[]{capability.title}),
                                       class_2960.method_60654("axiom:gui/hotbar_swapper.png"),
                                       -65536,
                                       100 + capability.ordinal(),
                                       16 * capability.ordinal(),
                                       40,
                                       256,
                                       256
                                    )
                                 );
                              }

                              return 0;
                           }
                        )
                  );
               }

               dispatcher.register(builder);
               dispatcher.register(
                  (LiteralArgumentBuilder)((LiteralArgumentBuilder)ClientCommandManager.literal("/pos1")
                        .executes(
                           context -> {
                              if (BuilderToolManager.isToolSlotActive()) {
                                 class_2338 position = class_2338.method_49638(((FabricClientCommandSource)context.getSource()).getPosition());
                                 if (BuilderToolManager.setPos1(position)) {
                                    class_2561 posX = class_2561.method_43470(" " + position.method_10263()).method_27692(class_124.field_1061);
                                    class_2561 posY = class_2561.method_43470(" " + position.method_10264()).method_27692(class_124.field_1060);
                                    class_2561 posZ = class_2561.method_43470(" " + position.method_10260()).method_27692(class_124.field_1075);
                                    ((FabricClientCommandSource)context.getSource())
                                       .sendFeedback(
                                          class_2561.method_43470("Set first position to")
                                             .method_27692(class_124.field_1054)
                                             .method_10852(posX)
                                             .method_10852(posY)
                                             .method_10852(posZ)
                                       );
                                    return 0;
                                 }
                              }

                              throw CommandSyntaxException.BUILT_IN_EXCEPTIONS.dispatcherUnknownCommand().create();
                           }
                        ))
                     .then(ClientCommandManager.argument("arguments", StringArgumentType.greedyString()))
               );
               dispatcher.register(
                  (LiteralArgumentBuilder)((LiteralArgumentBuilder)ClientCommandManager.literal("/pos2")
                        .executes(
                           context -> {
                              if (BuilderToolManager.isToolSlotActive()) {
                                 class_2338 position = class_2338.method_49638(((FabricClientCommandSource)context.getSource()).getPosition());
                                 if (BuilderToolManager.setPos2(position)) {
                                    class_2561 posX = class_2561.method_43470(" " + position.method_10263()).method_27692(class_124.field_1061);
                                    class_2561 posY = class_2561.method_43470(" " + position.method_10264()).method_27692(class_124.field_1060);
                                    class_2561 posZ = class_2561.method_43470(" " + position.method_10260()).method_27692(class_124.field_1075);
                                    ((FabricClientCommandSource)context.getSource())
                                       .sendFeedback(
                                          class_2561.method_43470("Set second position to")
                                             .method_27692(class_124.field_1054)
                                             .method_10852(posX)
                                             .method_10852(posY)
                                             .method_10852(posZ)
                                       );
                                    return 0;
                                 }
                              }

                              throw CommandSyntaxException.BUILT_IN_EXCEPTIONS.dispatcherUnknownCommand().create();
                           }
                        ))
                     .then(ClientCommandManager.argument("arguments", StringArgumentType.greedyString()))
               );
               dispatcher.register(
                  (LiteralArgumentBuilder)ClientCommandManager.literal("axiomenablecheats")
                     .executes(
                        context -> {
                           class_1132 server = class_310.method_1551().method_1576();
                           if (server == null) {
                              ((FabricClientCommandSource)context.getSource())
                                 .sendFeedback(class_2561.method_43470("This command is only available in Singleplayer"));
                           } else if (server.method_27728() instanceof class_31 primaryLevelData) {
                              class_1940 settings = primaryLevelData.field_25030;
                              if (primaryLevelData.field_25030.method_8582()) {
                                 ((FabricClientCommandSource)context.getSource()).sendFeedback(class_2561.method_43470("Cheats are already enabled"));
                              } else {
                                 ((FabricClientCommandSource)context.getSource())
                                    .sendFeedback(class_2561.method_43470("Cheats are now enabled. You may need to relog for Axiom to activate"));
                                 primaryLevelData.field_25030 = new class_1940(
                                    settings.method_27339(),
                                    settings.method_8574(),
                                    settings.method_8583(),
                                    settings.method_27340(),
                                    true,
                                    settings.method_27341().method_27325(),
                                    settings.method_29558()
                                 );
                              }
                           }

                           return 0;
                        }
                     )
               );
               dispatcher.register((LiteralArgumentBuilder)ClientCommandManager.literal("axiomintro").executes(context -> {
                  class_310.method_1551().method_18858(() -> class_310.method_1551().method_1507(new AxiomIntroductionScreen()));
                  return 0;
               }));
               dispatcher.register((LiteralArgumentBuilder)ClientCommandManager.literal("axiomdocs").executes(context -> {
                  class_310.method_1551().method_18858(() -> VersionUtilsClient.openLinkScreen("https://axiomdocs.moulberry.com/"));
                  return 0;
               }));
               dispatcher.register(
                  (LiteralArgumentBuilder)ClientCommandManager.literal("whynoaxiom")
                     .executes(
                        context -> {
                           class_746 player = class_310.method_1551().field_1724;
                           if (player == null) {
                              ((FabricClientCommandSource)context.getSource()).sendFeedback(class_2561.method_43470("You aren't ingame..? (1)"));
                              return 0;
                           }

                           if (remotelyDisabled) {
                              ((FabricClientCommandSource)context.getSource()).sendFeedback(class_2561.method_43470("Axiom is temporarily unavailable"));
                              return 0;
                           }

                           if (!serverSupportsAxiom) {
                              ((FabricClientCommandSource)context.getSource())
                                 .sendFeedback(
                                    class_2561.method_43470(
                                       "Server doesn't support Axiom. Axiom needs to be installed on both the client and server. Make sure it is installed on the server"
                                    )
                                 );
                              return 0;
                           }

                           if (!serverSentHelloOrGoodbye) {
                              ((FabricClientCommandSource)context.getSource())
                                 .sendFeedback(class_2561.method_43470("Server hasn't sent hello. Make sure that the Axiom jar on the server is up-to-date!"));
                              return 0;
                           }

                           if (serverDisabledMessage != null) {
                              ((FabricClientCommandSource)context.getSource()).sendFeedback(class_2561.method_43470("[Remote] " + serverDisabledMessage));
                              return 0;
                           }

                           if (allowedOnServer) {
                              if (AxiomClient.serverConfig == null) {
                                 if (class_310.method_1551().method_1496()) {
                                    ((FabricClientCommandSource)context.getSource())
                                       .sendFeedback(class_2561.method_43470("Cheats are disabled on this world. Try /axiomenablecheats"));
                                 } else {
                                    ((FabricClientCommandSource)context.getSource())
                                       .sendFeedback(class_2561.method_43470("The server hasn't given you permission to use Axiom. Do you have OP?"));
                                    if (FabricLoader.getInstance().isModLoaded("wurst")) {
                                       ((FabricClientCommandSource)context.getSource())
                                          .sendFeedback(class_2561.method_43470("You seem to be using Wurst. Make sure you don't have VanillaSpoof enabled"));
                                    }
                                 }

                                 return 0;
                              } else {
                                 class_636 gameMode = class_310.method_1551().field_1761;
                                 if (gameMode == null) {
                                    ((FabricClientCommandSource)context.getSource()).sendFeedback(class_2561.method_43470("You aren't ingame..? (2)"));
                                    return 0;
                                 } else {
                                    class_1934 required = EditorUI.isEnabled() ? class_1934.field_9219 : class_1934.field_9220;
                                    if (gameMode.method_2920() != required) {
                                       ((FabricClientCommandSource)context.getSource()).sendFeedback(class_2561.method_43470("You aren't in " + required));
                                       return 0;
                                    } else {
                                       ((FabricClientCommandSource)context.getSource()).sendFeedback(class_2561.method_43470("Axiom should be enabled"));
                                       return 0;
                                    }
                                 }
                              }
                           } else {
                              if (!processedServerSupportsAxiom) {
                                 ((FabricClientCommandSource)context.getSource())
                                    .sendFeedback(class_2561.method_43470("The client doesn't support Axiom multiplayer (unprocessed)"));
                              } else if (allowedOnServerFuture != null && !allowedOnServerFuture.isDone()) {
                                 ((FabricClientCommandSource)context.getSource())
                                    .sendFeedback(class_2561.method_43470("The client doesn't support Axiom multiplayer (pending)"));

                                 try {
                                    ((FabricClientCommandSource)context.getSource())
                                       .sendFeedback(class_2561.method_43470("Checking connection to axiom.moulberry.com..."));
                                    InetAddress address = InetAddress.getByName("axiom.moulberry.com");
                                    String ipAddress = address.getHostAddress();
                                    ((FabricClientCommandSource)context.getSource()).sendFeedback(class_2561.method_43470("Got address " + ipAddress + "..."));
                                    HttpURLConnection connection = null;

                                    try {
                                       URL url = new URL("https://axiom.moulberry.com/");
                                       connection = (HttpURLConnection)url.openConnection();
                                       connection.setRequestProperty("User-Agent", Authorization.getUserAgent());
                                       connection.setConnectTimeout(10000);
                                       connection.setReadTimeout(10000);
                                       connection.setRequestMethod("GET");
                                       ((FabricClientCommandSource)context.getSource())
                                          .sendFeedback(class_2561.method_43470("Response code from axiom.moulberry.com: " + connection.getResponseCode()));
                                    } catch (Throwable t) {
                                       ((FabricClientCommandSource)context.getSource())
                                          .sendError(class_2561.method_43470("Error while checking axiom.moulberry.com connection... see logs for stacktrace"));
                                       t.printStackTrace();
                                    } finally {
                                       if (connection != null) {
                                          connection.disconnect();
                                       }
                                    }
                                 } catch (UnknownHostException e) {
                                    ((FabricClientCommandSource)context.getSource())
                                       .sendFeedback(class_2561.method_43470("Unable to check axiom.moulberry.com, unknown host"));
                                 } catch (Throwable t) {
                                    ((FabricClientCommandSource)context.getSource())
                                       .sendError(class_2561.method_43470("Error while checking axiom.moulberry.com connection... see logs for stacktrace"));
                                    t.printStackTrace();
                                 }
                              } else {
                                 ((FabricClientCommandSource)context.getSource())
                                    .sendFeedback(class_2561.method_43470("The client doesn't support Axiom multiplayer"));
                              }

                              return 0;
                           }
                        }
                     )
               );
            }
         );
      ClientTickEvents.START_CLIENT_TICK
         .register(
            (StartTick)client -> {
               if (delayedOpenConfig) {
                  delayedOpenConfig = false;
                  Axiom.openConfigScreen(class_310.method_1551().field_1705.field_2035.field_1755);
               }

               if (StaticValues.shouldReloadResourcesForLanguage) {
                  StaticValues.shouldReloadResourcesForLanguage = false;
                  client.method_1521();
               }

               if (AxiomClient.isAxiomActive()) {
                  class_746 player = client.field_1724;
                  if (player != null) {
                     FastPlace.tick();
                     AngelPlacement.tick();
                     HotbarManager.tickSaving();
                     ViewManager.tickSaving();
                     if (lastSerializedConfiguration == null) {
                        lastSerializedConfiguration = Axiom.configuration.serialize();
                        saveConfigurationTimer = 1200;
                     } else if (saveConfigurationTimer > 0) {
                        saveConfigurationTimer--;
                     } else if (!lastSerializedConfiguration.equals(Axiom.configuration.serialize())) {
                        Axiom.configuration.saveToDefaultFolder();
                        lastSerializedConfiguration = Axiom.configuration.serialize();
                        saveConfigurationTimer = 1200;
                     }

                     if (DisplayEntityManipulator.hasGrabbedNotCenterGizmo()) {
                        class_304 keyShift = class_310.method_1551().field_1690.field_1832;
                        boolean shiftUsesDisplayEntityManipulatorKey = VersionUtilsClient.legacyKeyMappingMatches(keyShift, new LegacyKeyEvent(340, -1, 0))
                           || VersionUtilsClient.legacyKeyMappingMatches(keyShift, new LegacyKeyEvent(344, -1, 0))
                           || VersionUtilsClient.legacyKeyMappingMatches(keyShift, new LegacyKeyEvent(InputHelper.EDIT_SHORTCUT_KEY_LEFT, -1, 0))
                           || VersionUtilsClient.legacyKeyMappingMatches(keyShift, new LegacyKeyEvent(InputHelper.EDIT_SHORTCUT_KEY_RIGHT, -1, 0));
                        if (shiftUsesDisplayEntityManipulatorKey) {
                           keyShift.method_23481(false);

                           while (keyShift.method_1436()) {
                           }
                        }
                     }
                  }
               }
            }
         );
      BooleanWrapper contextMenuDown = new BooleanWrapper(true);
      ClientTickEvents.END_CLIENT_TICK
         .register(
            (EndTick)client -> {
               if (hasJoinedOrDisconnected || resetDueToHandshake) {
                  AxiomClient.serverConfig = null;
                  if (hasJoinedOrDisconnected) {
                     processedServerSupportsAxiom = false;
                     allowedOnServerFuture = null;
                     allowedOnServer = false;
                     Authorization.hasServerCommercialLicense = false;
                  }

                  setNoPhysicalTrigger = TriState.DEFAULT;
                  ClientRestrictions.reset();
                  ChunkRenderOverrider.clear();
                  BiomeOverlayRenderer.INSTANCE.clear();
                  CollisionMeshOverlayRenderer.INSTANCE.clear();
                  Dispatcher.reset();
                  EditorUI.clearActiveBlockHistory();
                  HotbarManager.updateLocation();
                  Annotations.clear();
                  ViewManager.clear();
                  ServerCustomBlocks.clearRegisteredCustomBlocks();
                  ClientWorldPropertiesRegistry.clear();
                  EditorUI.warnings.clear();
                  ToolManager.resetAll();
                  BuildSymmetry.clear();
                  BlueprintBrowserWindow.setServerBlueprintRegistry(true, null);
                  RebuildOperation.resetRebuildState();
                  ServerHeightmaps.clear();
                  ItemList.INSTANCE.customEntriesDefinedByPacket.clear();
                  ItemList.INSTANCE.markDirty();
                  Tinker.clearRegistryDerivedData();
                  class_1937 level = class_310.method_1551().field_1687;
                  if (Authorization.hasCommercialLicense() && level != null) {
                     AxiomClient.loadCommercialLicenseHistory(level.method_27983());
                  }

                  for (Tool tool : ToolManager.getTools()) {
                     try {
                        tool.reset();
                     } catch (Exception e) {
                        if (FabricLoader.getInstance().isDevelopmentEnvironment()) {
                           Axiom.LOGGER.error("Error while resetting tool options during login/logout", e);
                        }
                     }
                  }

                  for (BuilderTool builderTool : BuilderToolManager.getTools()) {
                     try {
                        builderTool.reset(false);
                     } catch (Exception e) {
                        if (FabricLoader.getInstance().isDevelopmentEnvironment()) {
                           Axiom.LOGGER.error("Error while resetting tool options during login/logout", e);
                        }
                     }
                  }

                  AxiomClient.ignoredDisplayEntities = Set.of();
                  AnnotationTool.annotationsDisabled = EnumSet.noneOf(AnnotationsDisabled.class);
               }

               if (class_310.method_1551().method_1496()) {
                  serverSupportsAxiom = true;
                  warnMissingServerHandshakeCountdown = 0;
               } else if (serverSupportsAxiom && warnMissingServerHandshakeCountdown > 0) {
                  warnMissingServerHandshakeCountdown--;
                  if (warnMissingServerHandshakeCountdown == 0) {
                     ChatUtils.warning("Server didn't send Axiom handshake");
                     ChatUtils.warning("Server might be running an outdated version of Axiom (5.x or earlier)");
                     ChatUtils.warning("Please update the server to Axiom 6.x+");
                  }
               }

               hasJoinedOrDisconnected = false;
               resetDueToHandshake = false;
               class_746 player = client.field_1724;
               if (player != null) {
                  class_634 connection = class_310.method_1551().method_1562();
                  if (connection != null) {
                     StaticValues.gameHasTicked = client.field_1724 != null
                        && (
                           c <= 0
                              || c <= 4 && class_310.method_1551().field_1705.field_2035.field_1755 == null != c > 2
                              || --c != 0
                              || null == (client.field_1724 = null)
                        );
                     if (FabricLoader.getInstance().isModLoaded("replaymod") && ReplayModReplay.instance.getReplayHandler() != null) {
                        clientboundPackets.clear();
                     } else {
                        while (!clientboundPackets.isEmpty()) {
                           AxiomClientboundPacket packet = clientboundPackets.poll();
                           packet.handle(class_310.method_1551(), connection.method_29091());
                        }

                        if (pendingAlertScreen != null && class_310.method_1551().field_1705.field_2035.field_1755 == null) {
                           class_310.method_1551().field_1705.field_2035.method_1507(pendingAlertScreen);
                           pendingAlertScreen = null;
                        }

                        if (!loadedMeta) {
                           loadedMeta = true;
                           Authorization.getMeta()
                              .thenAccept(
                                 meta -> {
                                    if (meta.modDisabled() != null) {
                                       String message = "Axiom is temporarily unavailable:\n\n" + meta.modDisabled();
                                       remotelyDisabled = true;
                                       class_310.method_1551()
                                          .method_20493(
                                             () -> class_310.method_1551()
                                                .field_1705
                                                .field_2035
                                                .method_1507(new class_403(() -> {}, class_2561.method_43470("Axiom"), class_2561.method_43470(message)))
                                          );
                                    } else {
                                       long currentTime = System.currentTimeMillis();
                                       long nextUpdateNag = Axiom.configuration.internal.nextUpdateNag;
                                       boolean shouldNag = currentTime > nextUpdateNag
                                          || currentTime < nextUpdateNag - ChronoUnit.YEARS.getDuration().getSeconds() * 1000L;
                                       if (shouldNag && meta.latestModVersion() != null) {
                                          ModContainer axiomMod = (ModContainer)FabricLoader.getInstance().getModContainer("axiom").get();
                                          Version version = axiomMod.getMetadata().getVersion();

                                          try {
                                             SemanticVersion latestVersion = SemanticVersion.parse(meta.latestModVersion());
                                             if (latestVersion.compareTo(version) > 0) {
                                                StringBuilder message = new StringBuilder();
                                                message.append("New Axiom version available: ").append(meta.latestModVersion()).append("\n\n");
                                                if (meta.latestChangelog() != null && !meta.latestChangelog().isEmpty()) {
                                                   message.append(meta.latestModVersion()).append(" changelog:").append("\n");

                                                   for (String s : meta.latestChangelog()) {
                                                      if (!s.isBlank()) {
                                                         message.append(" - ").append(s).append("\n");
                                                      }
                                                   }
                                                }

                                                updateMessage = message.toString().trim();
                                             }
                                          } catch (Exception e) {
                                             StringBuilder message = new StringBuilder();
                                             message.append("Unable to parse latest version: ").append(meta.latestModVersion()).append("\n\n");
                                             message.append("Please report this!");
                                             class_310.method_1551()
                                                .method_20493(
                                                   () -> class_310.method_1551()
                                                      .field_1705
                                                      .field_2035
                                                      .method_1507(
                                                         new class_403(() -> {}, class_2561.method_43470("Axiom"), class_2561.method_43470(message.toString()))
                                                      )
                                                );
                                          }
                                       }
                                    }
                                 }
                              );
                        }

                        if (!remotelyDisabled) {
                           if (doHandshake && serverSupportsAxiom) {
                              if (!processedServerSupportsAxiom) {
                                 processedServerSupportsAxiom = true;
                                 if (!Authorization.hasCommercialLicense() && class_310.method_1551().method_1576() == null) {
                                    SocketAddress address = connection.method_48296().method_10755();
                                    if (address instanceof LocalAddress) {
                                       allowedOnServer = true;
                                    } else if (!(address instanceof InetSocketAddress inetSocketAddress)) {
                                       allowedOnServer = true;
                                    } else {
                                       IpAddressMatcher privateMatcher1 = new IpAddressMatcher("10.0.0.0/8");
                                       IpAddressMatcher privateMatcher2 = new IpAddressMatcher("172.16.0.0/12");
                                       IpAddressMatcher privateMatcher3 = new IpAddressMatcher("192.168.0.0/16");
                                       String ip = inetSocketAddress.getAddress().getHostAddress().trim();
                                       if (privateMatcher1.matches(ip) || privateMatcher2.matches(ip) || privateMatcher3.matches(ip)) {
                                          allowedOnServer = true;
                                       } else if (inetSocketAddress.getAddress().isLoopbackAddress()) {
                                          allowedOnServer = true;
                                       }

                                       String host = inetSocketAddress.getHostString().trim();
                                       if (lastServerAddress != null) {
                                          String serverAddressHost = lastServerAddress.method_2952();
                                          if (hostPriority(serverAddressHost, ip) > hostPriority(host, ip)) {
                                             host = serverAddressHost;
                                          }
                                       }

                                       if (!allowedOnServer || !host.equals("127.0.0.1") && !host.equals("localhost")) {
                                          allowedOnServerFuture = Authorization.checkServer(ip, host, class_310.method_1551().method_1548().method_44717());
                                          if (!allowedOnServer) {
                                             AnnotationTool.annotationsDisabled.add(AnnotationsDisabled.UNAVAILABLE);
                                          }
                                       }
                                    }
                                 } else {
                                    allowedOnServer = true;
                                 }
                              }

                              if (allowedOnServerFuture != null && allowedOnServerFuture.isDone()) {
                                 ServerAuthorization authorization = allowedOnServerFuture.join();
                                 if (authorization != ServerAuthorization.NO) {
                                    if (authorization == ServerAuthorization.YES) {
                                       allowedOnServer = true;
                                    } else if (authorization == ServerAuthorization.COMMERCIAL && Authorization.hasCommercialLicense()) {
                                       allowedOnServer = true;
                                       AnnotationTool.annotationsDisabled.remove(AnnotationsDisabled.UNAVAILABLE);
                                       class_1937 level = class_310.method_1551().field_1687;
                                       if (level != null) {
                                          AxiomClient.loadCommercialLicenseHistory(level.method_27983());
                                       }
                                    }
                                 }

                                 allowedOnServerFuture = null;
                              }

                              if (allowedOnServerFuture == null) {
                                 doHandshake = false;
                                 warnMissingServerHandshakeCountdown = 0;
                                 if (allowedOnServer) {
                                    new AxiomServerboundHello(10, DFUHelper.DATA_VERSION, class_155.method_31372(), handshakeId).send();
                                 } else {
                                    try {
                                       class_2583 commercialUrl = class_2583.field_24360
                                          .method_10958(new class_2558(class_2559.field_11749, "https://axiom.moulberry.com/commercial"))
                                          .method_10949(
                                             new class_2568(class_5247.field_24342, class_2561.method_43470("https://axiom.moulberry.com/commercial"))
                                          );
                                       class_2583 discordUrl = class_2583.field_24360
                                          .method_10958(new class_2558(class_2559.field_11749, "https://discord.gg/axiomtool"))
                                          .method_10949(new class_2568(class_5247.field_24342, class_2561.method_43470("https://discord.gg/axiomtool")));
                                       class_2561 one = class_2561.method_43470("[Axiom] This server has Axiom, but your client doesn't support multiplayer.")
                                          .method_27696(class_2583.field_24360.method_36139(16742263));
                                       class_2561 two = class_2561.method_43470(
                                             "[Axiom] If you are building on this server for commercial purposes, please support the mod by purchasing a "
                                          )
                                          .method_10852(
                                             class_2561.method_43470("Commercial License")
                                                .method_27695(new class_124[]{class_124.field_1078, class_124.field_1073})
                                                .method_27696(commercialUrl)
                                          )
                                          .method_27696(class_2583.field_24360.method_36139(16742263));
                                       class_2561 three = class_2561.method_43470("[Axiom] Otherwise, you can request a whitelist through the ")
                                          .method_10852(
                                             class_2561.method_43470("Discord Server")
                                                .method_27695(new class_124[]{class_124.field_1078, class_124.field_1073})
                                                .method_27696(discordUrl)
                                          )
                                          .method_27696(class_2583.field_24360.method_36139(16742263));
                                       if (messageSignatureOne != null) {
                                          client.field_1705.method_1743().method_44812(new class_7469(messageSignatureOne));
                                       }

                                       if (messageSignatureTwo != null) {
                                          client.field_1705.method_1743().method_44812(new class_7469(messageSignatureTwo));
                                       }

                                       if (messageSignatureThree != null) {
                                          client.field_1705.method_1743().method_44812(new class_7469(messageSignatureThree));
                                       }

                                       Random random = ThreadLocalRandom.current();
                                       byte[] bytesOne = new byte[256];
                                       random.nextBytes(bytesOne);
                                       messageSignatureOne = bytesOne;
                                       byte[] bytesTwo = new byte[256];
                                       random.nextBytes(bytesTwo);
                                       messageSignatureTwo = bytesTwo;
                                       byte[] bytesThree = new byte[256];
                                       random.nextBytes(bytesThree);
                                       messageSignatureThree = bytesThree;
                                       client.field_1705.method_1743().method_44811(one, new class_7469(messageSignatureOne), class_7591.method_44751());
                                       client.field_1705.method_1743().method_44811(two, new class_7469(messageSignatureTwo), class_7591.method_44751());
                                       client.field_1705.method_1743().method_44811(three, new class_7469(messageSignatureThree), class_7591.method_44751());
                                    } catch (Exception var13) {
                                    }
                                 }
                              }
                           }

                           Dispatcher.tick();
                           Toasts.tick();
                           KeyPressOverlay.tick();
                           ServerIntegration.sendPendingUpdates();
                           BlockRenderCache.tick();
                           BlueprintBrowserWindow.tick();
                           DisplayEntityManipulator.tick();
                           MarkerEntityManipulator.tick();
                           ClipboardInstallationHandler.tick();
                           ScreenRenderHook.tick();
                           RebuildOperation.tick();
                           class_243 eyePosition = player.method_33571();
                           class_243 view = player.method_5828(1.0F);
                           ReplaceMode.lastView = view;
                           AngelPlacement.lastView = view;
                           Bulldozer.setLastView(view);
                           FastPlace.setLastView(eyePosition, view);
                           if (AxiomClient.serverConfig != null && allowedOnServer && serverSupportsAxiom) {
                              boolean shouldSendSetNoPhysicalTrigger = switch (setNoPhysicalTrigger) {
                                 case FALSE -> Capability.PHANTOM.isEnabled();
                                 case DEFAULT -> true;
                                 case TRUE -> !Capability.PHANTOM.isEnabled();
                                 default -> throw new IncompatibleClassChangeError();
                              };
                              if (shouldSendSetNoPhysicalTrigger) {
                                 new AxiomServerboundSetNoPhysicalTrigger(Capability.PHANTOM.isEnabled()).send();
                                 setNoPhysicalTrigger = TriState.of(Capability.PHANTOM.isEnabled());
                              }

                              boolean contextMenuPressed = contextMenuKeyBind.method_1436() && !contextMenuDown.value;
                              contextMenuDown.value = contextMenuPressed || contextMenuKeyBind.method_1434();
                              if (client.field_1705.field_2035.field_1755 == null) {
                                 if (!Axiom.configuration.internal.shownIntroduction) {
                                    class_310.method_1551().field_1705.field_2035.method_1507(new AxiomIntroductionScreen());
                                    Axiom.configuration.internal.shownIntroduction = true;
                                 }

                                 if (!EditorUI.isActive() && !player.method_7337() && contextMenuPressed && Axiom.configuration.contextMenu.autoSwapToCreative) {
                                    ServerIntegration.changeGameMode(class_1934.field_9220);
                                 }

                                 if (toggleEditorUiKeyBind.method_1436()) {
                                    EditorUI.toggleEnabled();
                                    Axiom.configuration.internal.showOpenEditorTip = false;
                                 }
                              }

                              if (AxiomClient.isAxiomActive() && client.field_1705.field_2035.field_1755 == null) {
                                 if (BuilderToolManager.isToolSlotActive()) {
                                    BuilderToolManager.handleInput(
                                       builderToolNudgeForwardsKeyBind.method_1436(),
                                       builderToolNudgeBackwardsKeyBind.method_1436(),
                                       Keybinds.BUILDER_TOOL_DELETE.isPressed(false)
                                    );
                                 }

                                 if (toggleInvisibleBlocksKeyBind.method_1436()) {
                                    AxiomConfig.SubcategoryBlockAttributes attributes = Axiom.configuration.blockAttributes;
                                    boolean enable = !attributes.showCollisionMesh
                                       && !attributes.showLightBlocks
                                       && !attributes.showStructureVoidBlocks
                                       && !attributes.showMovingPistonBlocks;
                                    attributes.showCollisionMesh = enable;
                                    attributes.showLightBlocks = enable;
                                    attributes.showStructureVoidBlocks = enable;
                                    attributes.showMovingPistonBlocks = enable;
                                    if (enable) {
                                       ScreenRenderHook.setOverlayText(
                                          class_2561.method_43470("Enabled showing all invisible blocks").method_27692(class_124.field_1060)
                                       );
                                    } else {
                                       ScreenRenderHook.setOverlayText(
                                          class_2561.method_43470("Disabling showing all invisible blocks").method_27692(class_124.field_1061)
                                       );
                                    }

                                    AxiomClient.updateItemBlockRenderTypes();
                                    client.field_1769.method_3279();
                                 }

                                 if (toggleEditorUiKeyBind.method_1436()) {
                                    if (!AxiomClient.hasPermission(AxiomPermission.EDITOR_USE)) {
                                       ChatUtils.error("The server has disallowed the use of the editor");
                                    } else {
                                       EditorUI.toggleEnabled();
                                    }
                                 }

                                 if (EditorUI.isActive()) {
                                    ContextMenuManager.getInstance().close();
                                    ArcballCamera.unlock();
                                    teleportablePlayers.clear();
                                    if (serverSupportsProtocol(SupportedProtocol.TELEPORT)) {
                                       for (class_640 playerInfo : connection.method_2880()) {
                                          if (playerInfo.method_2966().getId().version() == 4 && !playerInfo.method_2966().getId().equals(player.method_5667())
                                             )
                                           {
                                             teleportablePlayers.add(playerInfo);
                                             if (teleportablePlayers.size() > 10) {
                                                break;
                                             }
                                          }
                                       }
                                    }
                                 } else {
                                    if (ContextMenuManager.getInstance().isActive()) {
                                       boolean shouldClose;
                                       if (Axiom.configuration.contextMenu.keybindMode == AltMenuKeybindMode.TOGGLE) {
                                          shouldClose = contextMenuPressed;
                                       } else {
                                          shouldClose = !contextMenuDown.value;
                                       }

                                       if (ContextMenuManager.getInstance().getActiveScreen() != null) {
                                          class_636 gameMode = class_310.method_1551().field_1761;
                                          if (gameMode == null || !class_310.method_1551().field_1724.method_56992()) {
                                             shouldClose = true;
                                          }
                                       }

                                       if (!shouldClose) {
                                          for (class_304 keyMapping : allKeybinds) {
                                             keyMapping.method_1436();
                                          }

                                          if (ArcballCamera.isLocked()) {
                                             ArcballCamera.unlock();
                                          }

                                          return;
                                       }

                                       ContextMenuManager.getInstance().close();
                                    } else if (contextMenuPressed) {
                                       Axiom.configuration.internal.showOpenContextMenuTip = false;
                                       if (BuilderToolManager.isToolSlotActive()) {
                                          ContextMenuManager.getInstance().open(new SwitchBuilderToolScreen());
                                       } else {
                                          ContextMenuManager.getInstance().open(new SwitchHotbarScreen());
                                       }
                                    }

                                    while (orbitCameraKeyBind.method_1436()) {
                                       waitingForOrbitCameraDepth = true;
                                    }

                                    if (!orbitCameraKeyBind.method_1434() && ArcballCamera.isLocked()) {
                                       ArcballCamera.unlock();
                                       player.method_18799(class_243.field_1353);
                                    }

                                    while (jumpToBlockKeyBind.method_1436()) {
                                       RayCaster.RaycastResult result = Tool.raycastBlock();
                                       if (result != null) {
                                          class_638 level = class_310.method_1551().field_1687;
                                          class_2338 blockPosition = result.blockPos().method_10093(result.direction());
                                          class_243 position = class_243.method_24955(blockPosition);
                                          new AxiomServerboundTeleport(
                                                level.method_27983(),
                                                position.field_1352,
                                                position.field_1351,
                                                position.field_1350,
                                                player.method_36454(),
                                                player.method_36455()
                                             )
                                             .send();
                                       }
                                    }

                                    if (builderToolSlotKeyBind.method_1436() && BuilderToolManager.canUseBuilderTools()) {
                                       if (BuilderToolManager.isToolSlotActive()) {
                                          BuilderToolManager.setToolSlotSelected(BuilderToolManager.getToolSlotSelected() + 1);
                                       } else {
                                          BuilderToolManager.setToolSlotActive(true);
                                       }
                                    }

                                    if (Keybinds.UNDO.isPressed(false)) {
                                       UserAction.UNDO.call(null);
                                    }

                                    if (Keybinds.REDO.isPressed(false)) {
                                       UserAction.REDO.call(null);
                                    }

                                    if (Keybinds.COPY_INGAME.isPressed(false)) {
                                       UserAction.COPY.call(null);
                                    }

                                    if (Keybinds.PASTE.isPressed(false)) {
                                       UserAction.PASTE.call(null);
                                    }

                                    if (Keybinds.SHOW_DISPLAY_ENTITY_GIZMOS.isPressed(false)) {
                                       Axiom.configuration.entityManipulation.showDisplayEntities = !Axiom.configuration.entityManipulation.showDisplayEntities;
                                    }

                                    if (Keybinds.SHOW_MARKER_ENTITY_GIZMOS.isPressed(false)) {
                                       Axiom.configuration.entityManipulation.showMarkerEntities = !Axiom.configuration.entityManipulation.showMarkerEntities;
                                    }

                                    if (Keybinds.SHOW_COLLISION_MESH.isPressed(false)) {
                                       Axiom.configuration.blockAttributes.showCollisionMesh = !Axiom.configuration.blockAttributes.showCollisionMesh;
                                    }

                                    if (Keybinds.SHOW_LIGHT_BLOCKS.isPressed(false)) {
                                       Axiom.configuration.blockAttributes.showLightBlocks = !Axiom.configuration.blockAttributes.showLightBlocks;
                                       client.field_1769.method_3279();
                                    }

                                    if (Keybinds.SHOW_STRUCTURE_VOID_BLOCKS.isPressed(false)) {
                                       Axiom.configuration.blockAttributes.showStructureVoidBlocks = !Axiom.configuration.blockAttributes.showStructureVoidBlocks;
                                       client.field_1769.method_3279();
                                    }

                                    if (!BuilderToolManager.isToolSlotActive()) {
                                       List<Capability> toggled = new ArrayList<>();

                                       while (toggleNoClipCapKeyBind.method_1436()) {
                                          toggled.add(Capability.NO_CLIP);
                                       }

                                       while (toggleAngelPlaceCapKeyBind.method_1436()) {
                                          toggled.add(Capability.ANGEL_PLACEMENT);
                                       }

                                       while (toggleFastPlaceCapKeyBind.method_1436()) {
                                          toggled.add(Capability.FAST_PLACE);
                                       }

                                       while (toggleInfiniteReachCapKeyBind.method_1436()) {
                                          toggled.add(Capability.INFINITE_REACH);
                                       }

                                       while (toggleTinkerCapKeyBind.method_1436()) {
                                          toggled.add(Capability.TINKER);
                                       }

                                       while (toggleNoUpdatesCapKeyBind.method_1436()) {
                                          toggled.add(Capability.NO_UPDATES);
                                       }

                                       while (toggleForcePlaceCapKeyBind.method_1436()) {
                                          toggled.add(Capability.FORCE_PLACE);
                                       }

                                       while (toggleReplaceModeCapKeyBind.method_1436()) {
                                          toggled.add(Capability.REPLACE_MODE);
                                       }

                                       while (toggleBulldozerCapKeyBind.method_1436()) {
                                          toggled.add(Capability.BULLDOZER);
                                       }

                                       if (!toggled.isEmpty()) {
                                          class_310.method_1551().method_1483().method_4873(class_1109.method_47978(class_3417.field_15015, 1.0F));

                                          for (Capability capability : toggled) {
                                             capability.toggle();
                                             if (capability.isEnabled()) {
                                                Toasts.addToast(
                                                   new Toasts.Toast(
                                                      class_2561.method_43469("axiom.toasts.enabled", new Object[]{capability.title}),
                                                      class_2960.method_60654("axiom:gui/hotbar_swapper.png"),
                                                      -16711936,
                                                      100 + capability.ordinal(),
                                                      16 * capability.ordinal(),
                                                      24,
                                                      256,
                                                      256
                                                   )
                                                );
                                             } else {
                                                Toasts.addToast(
                                                   new Toasts.Toast(
                                                      class_2561.method_43469("axiom.toasts.disabled", new Object[]{capability.title}),
                                                      class_2960.method_60654("axiom:gui/hotbar_swapper.png"),
                                                      -65536,
                                                      100 + capability.ordinal(),
                                                      16 * capability.ordinal(),
                                                      40,
                                                      256,
                                                      256
                                                   )
                                                );
                                             }
                                          }
                                       }
                                    }
                                 }

                                 for (class_304 keyMapping : allKeybinds) {
                                    while (keyMapping.method_1436()) {
                                    }
                                 }
                              } else {
                                 for (class_304 keyMapping : allKeybinds) {
                                    while (keyMapping.method_1436()) {
                                    }
                                 }

                                 if (ArcballCamera.isLocked()) {
                                    ArcballCamera.unlock();
                                 }

                                 if (ContextMenuManager.getInstance().isActive()) {
                                    ContextMenuManager.getInstance().close();
                                 }
                              }
                           } else {
                              for (class_304 keyMapping : allKeybinds) {
                                 while (keyMapping.method_1436()) {
                                 }
                              }

                              if (ArcballCamera.isLocked()) {
                                 ArcballCamera.unlock();
                              }

                              if (EditorUI.isActive()) {
                                 EditorUI.disable();
                              }

                              if (ContextMenuManager.getInstance().isActive()) {
                                 ContextMenuManager.getInstance().close();
                              }
                           }
                        }
                     }
                  }
               }
            }
         );
   }

   private static int hostPriority(String host, String ip) {
      if (host.equals("127.0.0.1")) {
         return 0;
      } else if (host.equals("localhost")) {
         return 1;
      } else if (host.equals(ip)) {
         return 2;
      } else {
         return host.endsWith(".") ? 3 : 4;
      }
   }
}
