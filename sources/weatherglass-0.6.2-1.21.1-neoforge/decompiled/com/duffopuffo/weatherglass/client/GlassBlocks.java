package com.duffopuffo.weatherglass.client;

import com.duffopuffo.weatherglass.WeatherGlass;
import com.duffopuffo.weatherglass.WeatherGlassConfig;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.toasts.SystemToast;
import net.minecraft.client.gui.components.toasts.SystemToast.SystemToastId;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.ClickEvent.Action;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.level.block.state.BlockState;

public final class GlassBlocks {
   public static final TagKey<Block> GLASS_BLOCKS = TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("c", "glass_blocks"));
   public static final TagKey<Block> GLASS_PANES = TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("c", "glass_panes"));
   public static Function<String, String> modNames = id -> id;
   private static final SystemToastId TOAST = new SystemToastId(10000L);
   private static Set<Block> blocks;
   private static final Map<Block, Boolean> NAMED = new ConcurrentHashMap<>();
   private static final Map<Block, String> MOD = new ConcurrentHashMap<>();
   private static final Set<Block> WRAPPED = ConcurrentHashMap.newKeySet();
   private static volatile GlassBlocks.Choices choices;
   private static Object checkedLevel;
   private static int inLevel;
   private static boolean toasted;

   private GlassBlocks() {
   }

   private static Block stained(DyeColor color, String suffix) {
      return (Block)BuiltInRegistries.BLOCK.get(ResourceLocation.withDefaultNamespace(color.getName() + suffix));
   }

   public static Set<Block> all() {
      if (blocks == null) {
         blocks = Stream.concat(
               Stream.of(Blocks.GLASS, Blocks.TINTED_GLASS, Blocks.GLASS_PANE),
               Arrays.stream(DyeColor.values()).flatMap(color -> Stream.of(stained(color, "_stained_glass"), stained(color, "_stained_glass_pane")))
            )
            .collect(Collectors.toUnmodifiableSet());
      }

      return blocks;
   }

   public static boolean is(BlockState state) {
      Block block = state.getBlock();
      if (all().contains(block)) {
         return true;
      } else {
         WeatherGlassConfig config = WeatherGlassConfig.get();
         if (!config.glassMods) {
            return false;
         } else {
            GlassBlocks.Choices c = choices();
            GlassBlocks.ModState mod = c.state(modOf(block));
            if (mod == GlassBlocks.ModState.OFF || c.off().contains(block)) {
               return false;
            } else {
               return c.on().contains(block) ? fits(state) : mod == GlassBlocks.ModState.AUTO && auto(state);
            }
         }
      }
   }

   public static boolean auto(BlockState state) {
      Block block = state.getBlock();
      if (!named(block)) {
         return false;
      } else {
         return block instanceof IronBarsBlock ? true : whole(state) && (state.is(GLASS_BLOCKS) || !state.canOcclude());
      }
   }

   public static boolean fits(BlockState state) {
      return state.getBlock() instanceof IronBarsBlock || whole(state);
   }

   public static boolean isPane(BlockState state) {
      return state.getBlock() instanceof IronBarsBlock;
   }

   public static String modOf(Block block) {
      return MOD.computeIfAbsent(block, b -> BuiltInRegistries.BLOCK.getKey(b).getNamespace());
   }

   public static GlassBlocks.ModState modState(String mod) {
      return choices().state(mod);
   }

   public static boolean listed(Block block) {
      if (!all().contains(block) && !"minecraft".equals(modOf(block))) {
         BlockState state = block.defaultBlockState();
         return !fits(state) ? false : isPane(state) || !state.canOcclude() || named(block) || state.is(GLASS_BLOCKS);
      } else {
         return false;
      }
   }

   public static Map<String, Integer> modsWithGlass() {
      Map<String, Integer> out = new TreeMap<>();

      for (Block block : BuiltInRegistries.BLOCK) {
         if (listed(block) && auto(block.defaultBlockState())) {
            out.merge(modOf(block), 1, Integer::sum);
         }
      }

      return out;
   }

   public static boolean candidate(BlockState state) {
      Block block = state.getBlock();
      if (!all().contains(block) && !named(block)) {
         GlassBlocks.Choices c = choices();
         return c.on().contains(block) || c.seen().contains(block);
      } else {
         return true;
      }
   }

   public static void startWrapping() {
      WRAPPED.clear();
   }

   public static void wrapped(Block block) {
      WRAPPED.add(block);
   }

   public static boolean isWrapped(Block block) {
      return WRAPPED.contains(block);
   }

   public static void applyChanges(Minecraft mc) {
      for (Block block : BuiltInRegistries.BLOCK) {
         if (!WRAPPED.contains(block) && !all().contains(block) && is(block.defaultBlockState())) {
            mc.reloadResourcePacks();
            return;
         }
      }

      if (mc.level != null) {
         mc.levelRenderer.allChanged();
      }
   }

   public static void setModState(String mod, GlassBlocks.ModState state) {
      WeatherGlassConfig config = WeatherGlassConfig.get();
      config.glassModsAuto = with(config.glassModsAuto, mod, state == GlassBlocks.ModState.AUTO);
      config.glassModsChosen = with(config.glassModsChosen, mod, state == GlassBlocks.ModState.CHOSEN);
      config.glassModsOff = with(config.glassModsOff, mod, state == GlassBlocks.ModState.OFF);
      config.save();
   }

   private static List<String> with(List<String> list, String id, boolean in) {
      List<String> out = new ArrayList<>(list);
      out.remove(id);
      if (in) {
         out.add(id);
         out.sort(null);
      }

      return List.copyOf(out);
   }

   public static int noteUnwrapped() {
      WeatherGlassConfig config = WeatherGlassConfig.get();
      Set<String> seen = new HashSet<>(config.glassSeen);
      int added = 0;

      for (Block block : BuiltInRegistries.BLOCK) {
         if (!WRAPPED.contains(block) && !all().contains(block) && is(block.defaultBlockState()) && seen.add(BuiltInRegistries.BLOCK.getKey(block).toString())) {
            added++;
         }
      }

      if (added > 0) {
         config.glassSeen = List.copyOf(seen);
         config.save();
      }

      return added;
   }

   public static void tick(Minecraft mc) {
      if (!toasted && mc.screen instanceof TitleScreen) {
         toasted = true;
         List<String> fresh = newMods();
         if (!fresh.isEmpty()) {
            toast(mc, fresh);
            WeatherGlass.LOG.info("Other mods' glass found, off until turned on: {}", fresh);
         }
      }

      if (mc.level != checkedLevel) {
         checkedLevel = mc.level;
         inLevel = 0;
      } else if (mc.level != null && ++inLevel == 40) {
         List<String> fresh = newMods();
         if (!fresh.isEmpty() && WeatherGlassConfig.get().glassMods) {
            announce(mc, fresh);
            WeatherGlassConfig config = WeatherGlassConfig.get();
            List<String> off = new ArrayList<>(config.glassModsOff);
            off.addAll(fresh);
            off.sort(null);
            config.glassModsOff = List.copyOf(off);
            config.save();
         }

         int found = noteUnwrapped();
         if (found > 0) {
            mc.gui
               .getChat()
               .addMessage(prefix().append(Component.translatable("weatherglass.glass.found", new Object[]{found}).withStyle(ChatFormatting.WHITE)));
         }
      }
   }

   public static void toast(Minecraft mc, List<String> mods) {
      SystemToast.addOrUpdate(
         mc.getToasts(),
         TOAST,
         Component.translatable("weatherglass.glass.toast.title"),
         Component.translatable("weatherglass.glass.toast", new Object[]{names(mods)})
      );
   }

   public static void announce(Minecraft mc, List<String> mods) {
      MutableComponent line = prefix().append(Component.translatable("weatherglass.glass.found_mods").withStyle(ChatFormatting.WHITE));

      for (String mod : mods) {
         line.append(Component.literal("\n  " + modNames.apply(mod) + " ").withStyle(ChatFormatting.WHITE))
            .append(link("weatherglass.glass.turn_on", "/weatherglass glass on " + mod, ChatFormatting.GREEN));
      }

      line.append(Component.literal("\n  ")).append(link("weatherglass.glass.open", "/weatherglass glass", ChatFormatting.AQUA));
      mc.gui.getChat().addMessage(line);
   }

   private static List<String> newMods() {
      GlassBlocks.Choices c = choices();
      List<String> out = new ArrayList<>();

      for (String mod : modsWithGlass().keySet()) {
         if (!c.known(mod)) {
            out.add(mod);
         }
      }

      return out;
   }

   private static String names(List<String> mods) {
      return mods.stream().map(modNames).collect(Collectors.joining(", "));
   }

   public static MutableComponent prefix() {
      return Component.literal("[Weather Glass] ").withStyle(ChatFormatting.GREEN);
   }

   private static MutableComponent link(String key, String command, ChatFormatting colour) {
      return Component.literal("[")
         .append(Component.translatable(key))
         .append("]")
         .withStyle(
            style -> style.withColor(colour)
               .withClickEvent(new ClickEvent(Action.RUN_COMMAND, command))
               .withHoverEvent(new HoverEvent(net.minecraft.network.chat.HoverEvent.Action.SHOW_TEXT, Component.literal(command)))
         );
   }

   private static GlassBlocks.Choices choices() {
      WeatherGlassConfig config = WeatherGlassConfig.get();
      GlassBlocks.Choices c = choices;
      if (c == null
         || c.onIds() != config.glassOn
         || c.offIds() != config.glassOff
         || c.seenIds() != config.glassSeen
         || c.autoIds() != config.glassModsAuto
         || c.chosenIds() != config.glassModsChosen
         || c.modsOffIds() != config.glassModsOff) {
         c = new GlassBlocks.Choices(
            config.glassOn,
            config.glassOff,
            config.glassSeen,
            config.glassModsAuto,
            config.glassModsChosen,
            config.glassModsOff,
            resolve(config.glassOn),
            resolve(config.glassOff),
            resolve(config.glassSeen),
            Set.copyOf(config.glassModsAuto),
            Set.copyOf(config.glassModsChosen),
            Set.copyOf(config.glassModsOff)
         );
         choices = c;
      }

      return c;
   }

   private static Set<Block> resolve(List<String> ids) {
      Set<Block> out = new HashSet<>();

      for (String id : ids) {
         ResourceLocation name = ResourceLocation.tryParse(id);
         if (name != null) {
            BuiltInRegistries.BLOCK.getOptional(name).ifPresent(out::add);
         }
      }

      return Set.copyOf(out);
   }

   private static boolean whole(BlockState state) {
      return state.isCollisionShapeFullBlock(EmptyBlockGetter.INSTANCE, BlockPos.ZERO);
   }

   private static boolean named(Block block) {
      return NAMED.computeIfAbsent(block, b -> BuiltInRegistries.BLOCK.getKey(b).getPath().contains("glass"));
   }

   private record Choices(
      List<String> onIds,
      List<String> offIds,
      List<String> seenIds,
      List<String> autoIds,
      List<String> chosenIds,
      List<String> modsOffIds,
      Set<Block> on,
      Set<Block> off,
      Set<Block> seen,
      Set<String> auto,
      Set<String> chosen,
      Set<String> modsOff
   ) {
      GlassBlocks.ModState state(String mod) {
         return this.auto.contains(mod) ? GlassBlocks.ModState.AUTO : (this.chosen.contains(mod) ? GlassBlocks.ModState.CHOSEN : GlassBlocks.ModState.OFF);
      }

      boolean known(String mod) {
         return this.auto.contains(mod) || this.chosen.contains(mod) || this.modsOff.contains(mod);
      }
   }

   public enum ModState {
      AUTO,
      CHOSEN,
      OFF;
   }
}
