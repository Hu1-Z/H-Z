package com.duffopuffo.weatherglass;

import com.duffopuffo.weatherglass.client.GlassBlocks;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.ContainerObjectSelectionList;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import org.jetbrains.annotations.Nullable;

public class GlassBlocksScreen extends Screen {
   @Nullable
   private final Screen parent;
   private final Map<String, List<Block>> byMod = new LinkedHashMap<>();
   private final Map<Block, GlassBlocksScreen.Choice> choices = new HashMap<>();
   private final Map<String, GlassBlocks.ModState> mods = new HashMap<>();
   private boolean all;
   private String filter = "";
   @Nullable
   public static volatile String devSearch;
   @Nullable
   private GlassBlocksScreen.BlockList list;

   public GlassBlocksScreen(@Nullable Screen parent) {
      super(Component.translatable("weatherglass.glass.title"));
      this.parent = parent;

      for (Block block : BuiltInRegistries.BLOCK
         .stream()
         .filter(GlassBlocks::listed)
         .sorted(
            Comparator.<Block, String>comparing(b -> GlassBlocks.modNames.apply(GlassBlocks.modOf(b)).toLowerCase(Locale.ROOT))
               .thenComparing(b -> b.getName().getString().toLowerCase(Locale.ROOT))
         )
         .toList()) {
         this.byMod.computeIfAbsent(GlassBlocks.modOf(block), mod -> new ArrayList<>()).add(block);
      }

      WeatherGlassConfig config = WeatherGlassConfig.get();
      this.all = config.glassMods;

      for (String mod : this.byMod.keySet()) {
         this.mods.put(mod, GlassBlocks.modState(mod));
      }

      for (String id : config.glassOn) {
         this.block(id, GlassBlocksScreen.Choice.YES);
      }

      for (String id : config.glassOff) {
         this.block(id, GlassBlocksScreen.Choice.NO);
      }
   }

   private void block(String id, GlassBlocksScreen.Choice choice) {
      ResourceLocation name = ResourceLocation.tryParse(id);
      if (name != null) {
         BuiltInRegistries.BLOCK.getOptional(name).ifPresent(block -> this.choices.put(block, choice));
      }
   }

   protected void init() {
      if (devSearch != null) {
         this.filter = devSearch;
         devSearch = null;
      }

      ((CycleButton)this.addRenderableWidget(
            CycleButton.booleanBuilder(
                  CommonComponents.OPTION_ON.copy().withStyle(ChatFormatting.GREEN), CommonComponents.OPTION_OFF.copy().withStyle(ChatFormatting.RED)
               )
               .withInitialValue(this.all)
               .create(this.width / 2 - 100, 22, 200, 20, Component.translatable("weatherglass.glass.all"), (b, value) -> {
                  this.all = value;
                  this.refill();
               })
         ))
         .setTooltip(Tooltip.create(Component.translatable("weatherglass.glass.all.tooltip")));
      EditBox search = new EditBox(this.font, this.width / 2 - 100, 46, 200, 20, Component.translatable("weatherglass.glass.search"));
      search.setHint(Component.translatable("weatherglass.glass.search").withStyle(ChatFormatting.DARK_GRAY));
      search.setValue(this.filter);
      search.setResponder(text -> {
         this.filter = text;
         this.refill();
      });
      this.addRenderableWidget(search);
      this.list = new GlassBlocksScreen.BlockList(this.minecraft, this.width, this.height - 74 - 36, 74, 24);
      this.addRenderableWidget(this.list);
      this.refill();
      int bottom = this.height - 28;
      this.addRenderableWidget(Button.builder(Component.translatable("weatherglass.glass.all_auto"), button -> {
         this.choices.clear();
         this.refill();
      }).tooltip(Tooltip.create(Component.translatable("weatherglass.glass.all_auto.tooltip"))).bounds(this.width / 2 - 155, bottom, 150, 20).build());
      this.addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, button -> this.done()).bounds(this.width / 2 + 5, bottom, 150, 20).build());
   }

   private void refill() {
      if (this.list != null) {
         double scroll = this.list.getScrollAmount();
         String text = this.filter.trim().toLowerCase(Locale.ROOT);
         List<GlassBlocksScreen.Entry> rows = new ArrayList<>();
         this.byMod
            .forEach(
               (mod, blocks) -> {
                  boolean modMatches = text.isEmpty() || mod.contains(text) || GlassBlocks.modNames.apply(mod).toLowerCase(Locale.ROOT).contains(text);
                  List<GlassBlocksScreen.Entry> shown = new ArrayList<>();

                  for (Block block : blocks) {
                     if (modMatches
                        || block.getName().getString().toLowerCase(Locale.ROOT).contains(text)
                        || BuiltInRegistries.BLOCK.getKey(block).toString().contains(text)) {
                        shown.add(new GlassBlocksScreen.BlockRow(block, mod));
                     }
                  }

                  if (!shown.isEmpty()) {
                     rows.add(new GlassBlocksScreen.ModRow(mod, blocks.size()));
                     rows.addAll(shown);
                  }
               }
            );
         this.list.rows(rows);
         this.list.setScrollAmount(scroll);
      }
   }

   private void done() {
      WeatherGlassConfig config = WeatherGlassConfig.get();
      List<String> on = new ArrayList<>();
      List<String> off = new ArrayList<>();
      this.choices.forEach((block, choice) -> {
         String id = BuiltInRegistries.BLOCK.getKey(block).toString();
         if (choice == GlassBlocksScreen.Choice.YES) {
            on.add(id);
         } else if (choice == GlassBlocksScreen.Choice.NO) {
            off.add(id);
         }
      });
      on.sort(null);
      off.sort(null);
      boolean changed = !on.equals(config.glassOn) || !off.equals(config.glassOff) || this.all != config.glassMods;
      config.glassOn = List.copyOf(on);
      config.glassOff = List.copyOf(off);
      config.glassMods = this.all;

      for (Map.Entry<String, GlassBlocks.ModState> mod : this.mods.entrySet()) {
         if (mod.getValue() != GlassBlocks.modState(mod.getKey()) || !config.glassModsOff.contains(mod.getKey()) && mod.getValue() == GlassBlocks.ModState.OFF) {
            changed = true;
            GlassBlocks.setModState(mod.getKey(), mod.getValue());
         }
      }

      config.save();
      this.onClose();
      if (changed) {
         GlassBlocks.applyChanges(this.minecraft);
      }
   }

   public void render(GuiGraphics graphics, int mouseX, int mouseY, float a) {
      super.render(graphics, mouseX, mouseY, a);
      graphics.drawCenteredString(this.font, this.title, this.width / 2, 8, -1);
      if (this.byMod.isEmpty()) {
         graphics.drawCenteredString(this.font, Component.translatable("weatherglass.glass.none"), this.width / 2, this.height / 2, -6250336);
      }
   }

   public void onClose() {
      this.minecraft.setScreen(this.parent);
   }

   private static Component modLabel(GlassBlocks.ModState state) {
      return switch (state) {
         case AUTO -> Component.translatable("weatherglass.glass.mod.auto").withStyle(ChatFormatting.GREEN);
         case CHOSEN -> Component.translatable("weatherglass.glass.mod.chosen").withStyle(ChatFormatting.YELLOW);
         case OFF -> Component.translatable("weatherglass.glass.mod.off").withStyle(ChatFormatting.RED);
      };
   }

   private final class BlockList extends ContainerObjectSelectionList<GlassBlocksScreen.Entry> {
      BlockList(Minecraft minecraft, int width, int height, int y, int itemHeight) {
         super(minecraft, width, height, y, itemHeight);
      }

      public int getRowWidth() {
         return Math.min(380, this.width - 40);
      }

      void rows(List<GlassBlocksScreen.Entry> rows) {
         this.replaceEntries(rows);
      }
   }

   private final class BlockRow extends GlassBlocksScreen.Entry {
      private final ItemStack icon;
      private final Component name;
      private final Component about;
      private final CycleButton<GlassBlocksScreen.Choice> button;

      BlockRow(Block block, String mod) {
         this.icon = new ItemStack(block.asItem());
         this.name = block.getName();
         this.about = Component.translatable(GlassBlocks.isPane(block.defaultBlockState()) ? "weatherglass.glass.pane" : "weatherglass.glass.block");
         GlassBlocks.ModState state = GlassBlocksScreen.this.mods.getOrDefault(mod, GlassBlocks.ModState.OFF);
         boolean auto = state == GlassBlocks.ModState.AUTO && GlassBlocks.auto(block.defaultBlockState());
         this.button = CycleButton.builder(choice -> label(choice, auto))
            .withValues(new GlassBlocksScreen.Choice[]{GlassBlocksScreen.Choice.AUTO, GlassBlocksScreen.Choice.YES, GlassBlocksScreen.Choice.NO})
            .withInitialValue(GlassBlocksScreen.this.choices.getOrDefault(block, GlassBlocksScreen.Choice.AUTO))
            .displayOnlyValue()
            .create(0, 0, 96, 20, this.name, (b, choice) -> {
               if (choice == GlassBlocksScreen.Choice.AUTO) {
                  GlassBlocksScreen.this.choices.remove(block);
               } else {
                  GlassBlocksScreen.this.choices.put(block, choice);
               }
            });
         this.button.setTooltip(Tooltip.create(Component.translatable("weatherglass.glass.choice.tooltip")));
         this.button.active = GlassBlocksScreen.this.all && state != GlassBlocks.ModState.OFF;
      }

      private static Component label(GlassBlocksScreen.Choice choice, boolean auto) {
         return switch (choice) {
            case AUTO -> Component.translatable(
               "weatherglass.glass.auto",
               new Object[]{
                  Component.translatable(auto ? "weatherglass.glass.yes" : "weatherglass.glass.no").withStyle(auto ? ChatFormatting.GREEN : ChatFormatting.RED)
               }
            );
            case YES -> Component.translatable("weatherglass.glass.yes").withStyle(ChatFormatting.GREEN);
            case NO -> Component.translatable("weatherglass.glass.no").withStyle(ChatFormatting.RED);
         };
      }

      public void render(GuiGraphics graphics, int index, int top, int left, int width, int height, int mouseX, int mouseY, boolean hovering, float a) {
         int x = left + 12;
         int y = top;
         graphics.renderItem(this.icon, x, y + 2);
         graphics.drawString(GlassBlocksScreen.this.font, this.name, x + 22, y + 1, this.button.active ? -1 : -8355712);
         graphics.drawString(GlassBlocksScreen.this.font, this.about, x + 22, y + 11, -6645094);
         this.button.setX(left + width - 96);
         this.button.setY(y);
         this.button.render(graphics, mouseX, mouseY, a);
      }

      public List<? extends GuiEventListener> children() {
         return List.of(this.button);
      }

      public List<? extends NarratableEntry> narratables() {
         return List.of(this.button);
      }
   }

   private enum Choice {
      AUTO,
      YES,
      NO;
   }

   private abstract static class Entry extends net.minecraft.client.gui.components.ContainerObjectSelectionList.Entry<GlassBlocksScreen.Entry> {
   }

   private final class ModRow extends GlassBlocksScreen.Entry {
      private final Component name;
      private final CycleButton<GlassBlocks.ModState> button;

      ModRow(String mod, int count) {
         this.name = Component.literal(GlassBlocks.modNames.apply(mod))
            .withStyle(new ChatFormatting[]{ChatFormatting.BOLD, ChatFormatting.YELLOW})
            .append(Component.literal("  (" + count + ")").withStyle(ChatFormatting.GRAY));
         this.button = CycleButton.builder(GlassBlocksScreen::modLabel)
            .withValues(new GlassBlocks.ModState[]{GlassBlocks.ModState.AUTO, GlassBlocks.ModState.CHOSEN, GlassBlocks.ModState.OFF})
            .withInitialValue(GlassBlocksScreen.this.mods.getOrDefault(mod, GlassBlocks.ModState.OFF))
            .displayOnlyValue()
            .create(0, 0, 110, 20, Component.literal(GlassBlocks.modNames.apply(mod)), (b, state) -> {
               GlassBlocksScreen.this.mods.put(mod, state);
               GlassBlocksScreen.this.refill();
            });
         this.button.setTooltip(Tooltip.create(Component.translatable("weatherglass.glass.mod.tooltip")));
         this.button.active = GlassBlocksScreen.this.all;
      }

      public void render(GuiGraphics graphics, int index, int top, int left, int width, int height, int mouseX, int mouseY, boolean hovering, float a) {
         int y = top;
         graphics.drawString(GlassBlocksScreen.this.font, this.name, left, y + 6, -1);
         this.button.setX(left + width - 110);
         this.button.setY(y);
         this.button.render(graphics, mouseX, mouseY, a);
      }

      public List<? extends GuiEventListener> children() {
         return List.of(this.button);
      }

      public List<? extends NarratableEntry> narratables() {
         return List.of(this.button);
      }
   }
}
