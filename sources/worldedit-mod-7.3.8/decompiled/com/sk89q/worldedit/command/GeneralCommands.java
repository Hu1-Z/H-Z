package com.sk89q.worldedit.command;

import com.google.common.base.Preconditions;
import com.google.common.collect.ImmutableList;
import com.sk89q.worldedit.EditSession;
import com.sk89q.worldedit.LocalConfiguration;
import com.sk89q.worldedit.LocalSession;
import com.sk89q.worldedit.WorldEdit;
import com.sk89q.worldedit.WorldEditException;
import com.sk89q.worldedit.command.util.CommandPermissions;
import com.sk89q.worldedit.command.util.CommandPermissionsConditionGenerator;
import com.sk89q.worldedit.command.util.HookMode;
import com.sk89q.worldedit.command.util.WorldEditAsyncCommandBuilder;
import com.sk89q.worldedit.entity.Player;
import com.sk89q.worldedit.extension.platform.Actor;
import com.sk89q.worldedit.extension.platform.Capability;
import com.sk89q.worldedit.extension.platform.Locatable;
import com.sk89q.worldedit.function.mask.Mask;
import com.sk89q.worldedit.internal.annotation.Offset;
import com.sk89q.worldedit.internal.command.CommandRegistrationHandler;
import com.sk89q.worldedit.internal.command.CommandUtil;
import com.sk89q.worldedit.internal.cui.ServerCUIHandler;
import com.sk89q.worldedit.math.BlockVector3;
import com.sk89q.worldedit.session.Placement;
import com.sk89q.worldedit.session.PlacementType;
import com.sk89q.worldedit.util.SideEffect;
import com.sk89q.worldedit.util.SideEffectSet;
import com.sk89q.worldedit.util.auth.AuthorizationException;
import com.sk89q.worldedit.util.formatting.component.PaginationBox;
import com.sk89q.worldedit.util.formatting.component.SideEffectBox;
import com.sk89q.worldedit.util.formatting.text.Component;
import com.sk89q.worldedit.util.formatting.text.TextComponent;
import com.sk89q.worldedit.util.formatting.text.TranslatableComponent;
import com.sk89q.worldedit.util.formatting.text.format.TextColor;
import com.sk89q.worldedit.world.World;
import com.sk89q.worldedit.world.item.ItemType;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.Callable;
import java.util.stream.Collectors;
import org.enginehub.piston.Command;
import org.enginehub.piston.CommandManager;
import org.enginehub.piston.CommandManagerService;
import org.enginehub.piston.CommandParameters;
import org.enginehub.piston.annotation.CommandContainer;
import org.enginehub.piston.annotation.param.Arg;
import org.enginehub.piston.annotation.param.ArgFlag;
import org.enginehub.piston.annotation.param.Switch;

@CommandContainer(superTypes = CommandPermissionsConditionGenerator.Registration.class)
public class GeneralCommands {
   private final WorldEdit worldEdit;

   public static void register(
      CommandRegistrationHandler registration, CommandManager commandManager, CommandManagerService commandManagerService, WorldEdit worldEdit
   ) {
      CommandManager collect = commandManagerService.newCommandManager();
      registration.register(collect, GeneralCommandsRegistration.builder(), new GeneralCommands(worldEdit));

      for (Command command : collect.getAllCommands().collect(Collectors.toSet())) {
         if (command.getName().equals("/fast")) {
            commandManager.register(
               CommandUtil.deprecate(command, "//fast duplicates //perf and will be removed in WorldEdit 8", GeneralCommands::replaceFastForPerf)
            );
         } else {
            commandManager.register(command);
         }
      }
   }

   private static Component replaceFastForPerf(Command oldCmd, CommandParameters oldParams) {
      if (oldParams.getMetadata() == null) {
         return CommandUtil.createNewCommandReplacementText("//perf");
      }

      ImmutableList<String> args = oldParams.getMetadata().getArguments();
      if (args.isEmpty()) {
         return TextComponent.of("There is not yet a replacement for //fast with no arguments");
      }

      String arg0 = ((String)args.get(0)).toLowerCase(Locale.ENGLISH);
      String flipped;
      switch (arg0) {
         case "on":
            flipped = "off";
            break;
         case "off":
            flipped = "on";
            break;
         default:
            return TextComponent.of("There is no replacement for //fast " + arg0);
      }

      return CommandUtil.createNewCommandReplacementText("//perf " + flipped);
   }

   public GeneralCommands(WorldEdit worldEdit) {
      Preconditions.checkNotNull(worldEdit);
      this.worldEdit = worldEdit;
   }

   @org.enginehub.piston.annotation.Command(name = "/limit", desc = "Modify block change limit")
   @CommandPermissions("worldedit.limit")
   public void limit(Actor actor, LocalSession session, @Arg(desc = "The limit to set", def = "") Integer limit) {
      LocalConfiguration config = this.worldEdit.getConfiguration();
      boolean mayDisable = actor.hasPermission("worldedit.limit.unrestricted");
      limit = limit == null ? config.defaultChangeLimit : Math.max(-1, limit);
      if (!mayDisable && config.maxChangeLimit > -1 && limit > config.maxChangeLimit) {
         actor.printError(TranslatableComponent.of("worldedit.limit.too-high", TextComponent.of(config.maxChangeLimit)));
      } else {
         session.setBlockChangeLimit(limit);
         Component component = TextComponent.empty().append(TranslatableComponent.of("worldedit.limit.set", TextComponent.of(limit)));
         if (limit != config.defaultChangeLimit) {
            component.append(TextComponent.space()).append(TranslatableComponent.of("worldedit.limit.return-to-default", TextColor.GRAY));
         }

         actor.printInfo(component);
      }
   }

   @org.enginehub.piston.annotation.Command(name = "/timeout", desc = "Modify evaluation timeout time.")
   @CommandPermissions("worldedit.timeout")
   public void timeout(Actor actor, LocalSession session, @Arg(desc = "The timeout time to set", def = "") Integer limit) {
      LocalConfiguration config = this.worldEdit.getConfiguration();
      boolean mayDisable = actor.hasPermission("worldedit.timeout.unrestricted");
      limit = limit == null ? config.calculationTimeout : Math.max(-1, limit);
      if (!mayDisable && config.maxCalculationTimeout > -1 && limit > config.maxCalculationTimeout) {
         actor.printError(TranslatableComponent.of("worldedit.timeout.too-high", TextComponent.of(config.maxCalculationTimeout)));
      } else {
         session.setTimeout(limit);
         Component component = TextComponent.empty().append(TranslatableComponent.of("worldedit.timeout.set", TextComponent.of(limit)));
         if (limit != config.calculationTimeout) {
            component.append(TranslatableComponent.of("worldedit.timeout.return-to-default", TextColor.GRAY));
         }

         actor.printInfo(component);
      }
   }

   @org.enginehub.piston.annotation.Command(name = "/fast", desc = "Toggle fast mode")
   @CommandPermissions("worldedit.fast")
   void fast(Actor actor, LocalSession session, @Arg(desc = "The new fast mode state", def = "") Boolean fastMode) {
      boolean hasFastMode = session.hasFastMode();
      if (fastMode != null && fastMode == hasFastMode) {
         actor.printError(TranslatableComponent.of(fastMode ? "worldedit.fast.enabled.already" : "worldedit.fast.disabled.already"));
      } else {
         if (hasFastMode) {
            session.setFastMode(false);
            actor.printInfo(TranslatableComponent.of("worldedit.fast.disabled"));
         } else {
            session.setFastMode(true);
            actor.printInfo(TranslatableComponent.of("worldedit.fast.enabled"));
         }
      }
   }

   @org.enginehub.piston.annotation.Command(
      name = "/perf",
      desc = "Toggle side effects for performance",
      descFooter = "Note that this command is GOING to change in the future. Do not depend on the exact format of this command yet."
   )
   @CommandPermissions("worldedit.perf")
   void perf(
      Actor actor,
      LocalSession session,
      @Arg(desc = "The side effect", def = "") SideEffect sideEffect,
      @Arg(desc = "The new side effect state", def = "") SideEffect.State newState,
      @Switch(name = 'h', desc = "Show the info box") boolean showInfoBox
   ) throws WorldEditException {
      if (sideEffect != null) {
         SideEffect.State currentState = session.getSideEffectSet().getState(sideEffect);
         if (newState != null && newState == currentState) {
            if (!showInfoBox) {
               actor.printError(
                  TranslatableComponent.of(
                     "worldedit.perf.sideeffect.already-set",
                     TranslatableComponent.of(sideEffect.getDisplayName()),
                     TranslatableComponent.of(newState.getDisplayName())
                  )
               );
            }

            return;
         }

         if (newState != null) {
            session.setSideEffectSet(session.getSideEffectSet().with(sideEffect, newState));
            if (!showInfoBox) {
               actor.printInfo(
                  TranslatableComponent.of(
                     "worldedit.perf.sideeffect.set",
                     TranslatableComponent.of(sideEffect.getDisplayName()),
                     TranslatableComponent.of(newState.getDisplayName())
                  )
               );
            }
         } else {
            actor.printInfo(
               TranslatableComponent.of(
                  "worldedit.perf.sideeffect.get",
                  TranslatableComponent.of(sideEffect.getDisplayName()),
                  TranslatableComponent.of(currentState.getDisplayName())
               )
            );
         }
      } else if (newState != null) {
         SideEffectSet applier = session.getSideEffectSet();

         for (SideEffect sideEffectEntry : WorldEdit.getInstance().getPlatformManager().getSupportedSideEffects()) {
            if (sideEffectEntry.isExposed()) {
               applier = applier.with(sideEffectEntry, newState);
            }
         }

         session.setSideEffectSet(applier);
         if (!showInfoBox) {
            actor.printInfo(TranslatableComponent.of("worldedit.perf.sideeffect.set-all", TranslatableComponent.of(newState.getDisplayName())));
         }
      }

      if (sideEffect == null || showInfoBox) {
         SideEffectBox sideEffectBox = new SideEffectBox(session.getSideEffectSet());
         actor.print(sideEffectBox.create(1));
      }
   }

   @org.enginehub.piston.annotation.Command(name = "/reorder", desc = "Sets the reorder mode of WorldEdit")
   @CommandPermissions("worldedit.reorder")
   @Deprecated
   public void reorderMode(Actor actor, LocalSession session, @Arg(desc = "The reorder mode", def = "") EditSession.ReorderMode reorderMode) {
      if (reorderMode == null) {
         actor.printInfo(TranslatableComponent.of("worldedit.reorder.current", TextComponent.of(session.getReorderMode().getDisplayName())));
      } else {
         session.setReorderMode(reorderMode);
         actor.printInfo(TranslatableComponent.of("worldedit.reorder.set", TextComponent.of(session.getReorderMode().getDisplayName())));
      }
   }

   @org.enginehub.piston.annotation.Command(name = "/drawsel", desc = "Toggle drawing the current selection")
   @CommandPermissions("worldedit.drawsel")
   public void drawSelection(Player player, LocalSession session, @Arg(desc = "The new draw selection state", def = "") Boolean drawSelection) throws WorldEditException {
      if (!WorldEdit.getInstance().getConfiguration().serverSideCUI) {
         throw new AuthorizationException(TranslatableComponent.of("worldedit.error.disabled"));
      }

      boolean useServerCui = session.shouldUseServerCUI();
      if (drawSelection != null && drawSelection == useServerCui) {
         player.printError(TranslatableComponent.of("worldedit.drawsel." + (useServerCui ? "enabled" : "disabled") + ".already"));
      } else {
         if (useServerCui) {
            session.setUseServerCUI(false);
            session.updateServerCUI(player);
            player.printInfo(TranslatableComponent.of("worldedit.drawsel.disabled"));
         } else {
            session.setUseServerCUI(true);
            session.updateServerCUI(player);
            int maxSize = ServerCUIHandler.getMaxServerCuiSize();
            player.printInfo(
               TranslatableComponent.of("worldedit.drawsel.enabled", TextComponent.of(maxSize), TextComponent.of(maxSize), TextComponent.of(maxSize))
            );
         }
      }
   }

   @org.enginehub.piston.annotation.Command(name = "/world", desc = "Sets the world override")
   @CommandPermissions("worldedit.world")
   public void world(Actor actor, LocalSession session, @Arg(desc = "The world override", def = "") World world) {
      session.setWorldOverride(world);
      if (world == null) {
         actor.printInfo(TranslatableComponent.of("worldedit.world.remove"));
      } else {
         actor.printInfo(TranslatableComponent.of("worldedit.world.set", TextComponent.of(world.id())));
      }
   }

   @org.enginehub.piston.annotation.Command(
      name = "/watchdog",
      desc = "Changes watchdog hook state.",
      descFooter = "This is dependent on platform implementation. Not all platforms support watchdog hooks, or contain a watchdog."
   )
   @CommandPermissions("worldedit.watchdog")
   public void watchdog(Actor actor, LocalSession session, @Arg(desc = "The mode to set the watchdog hook to", def = "") HookMode hookMode) {
      if (WorldEdit.getInstance().getPlatformManager().queryCapability(Capability.GAME_HOOKS).getWatchdog() == null) {
         actor.printError(TranslatableComponent.of("worldedit.watchdog.no-hook"));
      } else {
         boolean previousMode = session.isTickingWatchdog();
         if (hookMode != null && hookMode == HookMode.ACTIVE == previousMode) {
            actor.printError(TranslatableComponent.of(previousMode ? "worldedit.watchdog.active.already" : "worldedit.watchdog.inactive.already"));
         } else {
            session.setTickingWatchdog(!previousMode);
            actor.printInfo(TranslatableComponent.of(previousMode ? "worldedit.watchdog.inactive" : "worldedit.watchdog.active"));
         }
      }
   }

   @org.enginehub.piston.annotation.Command(name = "gmask", aliases = "/gmask", desc = "Set the global mask")
   @CommandPermissions("worldedit.global-mask")
   public void gmask(Actor actor, LocalSession session, @Arg(desc = "The mask to set", def = "") Mask mask) {
      if (mask == null) {
         session.setMask(null);
         actor.printInfo(TranslatableComponent.of("worldedit.gmask.disabled"));
      } else {
         session.setMask(mask);
         actor.printInfo(TranslatableComponent.of("worldedit.gmask.set"));
      }
   }

   private static void placementImpl(Actor actor, LocalSession session, Placement placement) {
      if (!placement.canBeUsedBy(actor)) {
         actor.printError(TranslatableComponent.of("worldedit.toggleplace.not-locatable"));
      } else {
         session.setPlacement(placement);
         actor.printInfo(placement.getInfo());
      }
   }

   @org.enginehub.piston.annotation.Command(name = "toggleplace", aliases = "/toggleplace", desc = "Switch between your position and pos1 for placement")
   public void togglePlace(Actor actor, LocalSession session) {
      if (session.getPlacement().placementType() == PlacementType.POS1) {
         placementImpl(actor, session, new Placement(PlacementType.PLAYER, BlockVector3.ZERO));
      } else {
         placementImpl(actor, session, new Placement(PlacementType.POS1, BlockVector3.ZERO));
      }
   }

   @org.enginehub.piston.annotation.Command(name = "placement", aliases = "/placement", desc = "Select which placement to use")
   @CommandPermissions("worldedit.placement")
   public void placement(
      Actor actor,
      LocalSession session,
      @Arg(desc = "Which placement type to use") PlacementType placementType,
      @Arg(desc = "number of times to apply the offset", def = "1") int multiplier,
      @Offset @Arg(desc = "How much to offset from it placement to use", def = "0,0,0") BlockVector3 offset
   ) {
      offset = offset.multiply(multiplier);
      if (placementType == PlacementType.HERE) {
         if (!placementType.canBeUsedBy(actor)) {
            actor.printError(TranslatableComponent.of("worldedit.toggleplace.not-locatable"));
            return;
         }

         placementType = PlacementType.WORLD;
         offset = offset.add(((Locatable)actor).getBlockLocation().toVector().toBlockPoint());
      }

      placementImpl(actor, session, new Placement(placementType, offset));
   }

   @org.enginehub.piston.annotation.Command(name = "searchitem", aliases = {"/searchitem", "/l", "/search"}, desc = "Search for an item")
   @CommandPermissions("worldedit.searchitem")
   public void searchItem(
      Actor actor,
      @Switch(name = 'b', desc = "Only search for blocks") boolean blocksOnly,
      @Switch(name = 'i', desc = "Only search for items") boolean itemsOnly,
      @ArgFlag(name = 'p', desc = "Page of results to return", def = "1") int page,
      @Arg(desc = "Search query", variable = true) List<String> query
   ) {
      String search = String.join(" ", query);
      if (search.length() <= 2) {
         actor.printError(TranslatableComponent.of("worldedit.searchitem.too-short"));
      } else if (blocksOnly && itemsOnly) {
         actor.printError(TranslatableComponent.of("worldedit.searchitem.either-b-or-i"));
      } else {
         WorldEditAsyncCommandBuilder.createAndSendMessage(
            actor, new GeneralCommands.ItemSearcher(search, blocksOnly, itemsOnly, page), TranslatableComponent.of("worldedit.searchitem.searching")
         );
      }
   }

   private static class ItemSearcher implements Callable<Component> {
      private final boolean blocksOnly;
      private final boolean itemsOnly;
      private final String search;
      private final int page;

      ItemSearcher(String search, boolean blocksOnly, boolean itemsOnly, int page) {
         this.blocksOnly = blocksOnly;
         this.itemsOnly = itemsOnly;
         this.search = search;
         this.page = page;
      }

      public Component call() throws Exception {
         String command = "/searchitem " + (this.blocksOnly ? "-b " : "") + (this.itemsOnly ? "-i " : "") + "-p %page% " + this.search;
         Map<String, Component> results = new TreeMap<>();
         String idMatch = this.search.replace(' ', '_');
         String nameMatch = this.search.toLowerCase(Locale.ROOT);

         for (ItemType searchType : ItemType.REGISTRY) {
            if ((!this.blocksOnly || searchType.hasBlockType()) && (!this.itemsOnly || !searchType.hasBlockType())) {
               String id = searchType.id();
               if (id.contains(idMatch)) {
                  Component name = searchType.getRichName();
                  results.put(id, TextComponent.builder().append(name).append(" (" + id + ")").build());
               }
            }
         }

         List<Component> list = new ArrayList<>(results.values());
         return PaginationBox.fromComponents("Search results for '" + this.search + "'", command, list).create(this.page);
      }
   }
}
