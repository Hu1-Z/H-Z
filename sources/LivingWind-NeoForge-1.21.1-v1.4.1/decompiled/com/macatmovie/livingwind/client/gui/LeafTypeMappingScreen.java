package com.macatmovie.livingwind.client.gui;

import com.macatmovie.livingwind.client.LeafParticleTypes;
import com.macatmovie.livingwind.client.WindBlockTags;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;
import java.util.function.Consumer;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Block;

public class LeafTypeMappingScreen extends Screen {
   private static final int TOP = 69;
   private static final int ROW = 21;
   private static final int SCROLLBAR_WIDTH = 10;
   private static final int MIN_THUMB_HEIGHT = 18;
   private final Screen parent;
   private final Consumer<List<String>> save;
   private final Map<String, LeafParticleTypes.Type> entries = new LinkedHashMap<>();
   private final List<String> available = new ArrayList<>();
   private final List<String> displayed = new ArrayList<>();
   private EditBox search;
   private EditBox customId;
   private double scroll;
   private int left;
   private int widthPanel;
   private boolean draggingScrollbar;
   private double scrollbarDragOffset;

   public LeafTypeMappingScreen(Screen parent, List<? extends String> current, Consumer<List<String>> onSave) {
      super(Component.literal("Leaf Particle Types"));
      this.parent = parent;
      this.save = onSave;

      for (String entry : current) {
         if (LeafParticleTypes.validEntry(entry)) {
            int eq = entry.lastIndexOf(61);
            this.entries.put(entry.substring(0, eq).trim(), LeafParticleTypes.Type.valueOf(entry.substring(eq + 1).trim().toUpperCase(Locale.ROOT)));
         }
      }
   }

   protected void init() {
      this.available.clear();

      for (ResourceLocation id : BuiltInRegistries.BLOCK.keySet()) {
         Block block = (Block)BuiltInRegistries.BLOCK.get(id);
         String path = id.getPath();
         if (block.defaultBlockState().is(BlockTags.LEAVES)
            || block.defaultBlockState().is(WindBlockTags.LEAF_EMITTERS)
            || path.endsWith("_leaves")
            || path.contains("_leaves_")
            || this.entries.containsKey(id.toString())) {
            this.available.add(id.toString());
         }
      }

      for (String id : this.entries.keySet()) {
         if (!this.available.contains(id)) {
            this.available.add(id);
         }
      }

      this.available.sort(Comparator.naturalOrder());
      this.left = Math.max(12, this.width / 2 - 215);
      this.widthPanel = Math.min(this.width - 24, 430);
      this.search = (EditBox)this.addRenderableWidget(new EditBox(this.font, this.left, 38, this.widthPanel, 20, Component.literal("Search leaf blocks")));
      this.search.setMaxLength(160);
      this.search.setHint(Component.literal("Search modid or leaf name..."));
      this.search.setResponder(v -> {
         this.scroll = 0.0;
         this.updateDisplayed();
      });
      this.customId = (EditBox)this.addRenderableWidget(
         new EditBox(this.font, this.left, this.height - 75, this.widthPanel, 20, Component.literal("Other leaf block ID"))
      );
      this.customId.setMaxLength(160);
      this.customId.setHint(Component.literal("Add a custom modid:leaf_block below"));
      this.addRenderableWidget(
         Button.builder(Component.literal("Add Conifer"), b -> this.addCustom(LeafParticleTypes.Type.CONIFER))
            .bounds(this.left, this.height - 49, this.widthPanel / 2 - 2, 20)
            .build()
      );
      this.addRenderableWidget(
         Button.builder(Component.literal("Add Broadleaf"), b -> this.addCustom(LeafParticleTypes.Type.BROADLEAF))
            .bounds(this.left + this.widthPanel / 2 + 2, this.height - 49, this.widthPanel / 2 - 2, 20)
            .build()
      );
      this.addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, b -> this.done()).bounds(this.width / 2 - 75, this.height - 25, 150, 20).build());
      this.updateDisplayed();
      this.setInitialFocus(this.search);
   }

   private void addCustom(LeafParticleTypes.Type type) {
      String raw = this.customId.getValue().trim().toLowerCase(Locale.ROOT);
      ResourceLocation id = ResourceLocation.tryParse(raw);
      if (id != null && BuiltInRegistries.BLOCK.containsKey(id)) {
         this.entries.put(id.toString(), type);
         if (!this.available.contains(id.toString())) {
            this.available.add(id.toString());
            this.available.sort(Comparator.naturalOrder());
         }

         this.search.setValue(id.toString());
         this.customId.setValue("");
         this.updateDisplayed();
      } else {
         this.customId.setHint(Component.literal("Unknown block ID — must be installed"));
      }
   }

   private void updateDisplayed() {
      this.displayed.clear();
      String q = this.search == null ? "" : this.search.getValue().trim().toLowerCase(Locale.ROOT);

      for (String id : this.available) {
         if (id.toLowerCase(Locale.ROOT).contains(q)) {
            this.displayed.add(id);
         }
      }

      this.scroll = Math.max(0.0, Math.min(this.scroll, this.maxScroll()));
   }

   private int listBottom() {
      return Math.max(90, this.height - 86);
   }

   private double maxScroll() {
      return Math.max(0, this.displayed.size() * 21 - (this.listBottom() - 69));
   }

   private int scrollbarX() {
      return this.left + this.widthPanel - 10;
   }

   private int trackHeight() {
      return this.listBottom() - 69;
   }

   private int thumbHeight() {
      int track = this.trackHeight();
      return this.maxScroll() <= 0.0 ? track : Math.min(track, Math.max(18, (int)Math.round((double)track * track / (this.displayed.size() * 21))));
   }

   private int thumbTop() {
      return this.maxScroll() <= 0.0 ? 69 : 69 + (int)Math.round(this.scroll / this.maxScroll() * (this.trackHeight() - this.thumbHeight()));
   }

   private void dragScrollbar(double mouseY) {
      int travel = this.trackHeight() - this.thumbHeight();
      this.scroll = travel <= 0 ? 0.0 : Math.max(0.0, Math.min(this.maxScroll(), (mouseY - 69.0 - this.scrollbarDragOffset) / travel * this.maxScroll()));
   }

   public boolean mouseScrolled(double x, double y, double amount) {
      return this.scrollList(x, y, amount);
   }

   public boolean mouseScrolled(double x, double y, double horizontalAmount, double verticalAmount) {
      return this.scrollList(x, y, verticalAmount);
   }

   private boolean scrollList(double x, double y, double amount) {
      if (x >= this.left && x < this.left + this.widthPanel && y >= 69.0 && y < this.listBottom()) {
         this.scroll = Math.max(0.0, Math.min(this.maxScroll(), this.scroll - amount * 21.0 * 3.0));
         return true;
      } else {
         return false;
      }
   }

   public boolean mouseClicked(double x, double y, int button) {
      if (button == 0 && x >= this.scrollbarX() && x < this.left + this.widthPanel && y >= 69.0 && y < this.listBottom()) {
         if (this.maxScroll() > 0.0) {
            int top = this.thumbTop();
            this.scrollbarDragOffset = y >= top && y < top + this.thumbHeight() ? y - top : this.thumbHeight() / 2.0;
            this.draggingScrollbar = true;
            this.dragScrollbar(y);
         }

         return true;
      } else {
         if (button == 0 && x >= this.left && x < this.scrollbarX() - 2 && y >= 69.0 && y < this.listBottom()) {
            int i = (int)((y - 69.0 + this.scroll) / 21.0);
            if (i >= 0 && i < this.displayed.size()) {
               String id = this.displayed.get(i);
               LeafParticleTypes.Type current = this.entries.get(id);
               if (current == null) {
                  this.entries.put(id, LeafParticleTypes.Type.CONIFER);
               } else if (current == LeafParticleTypes.Type.CONIFER) {
                  this.entries.put(id, LeafParticleTypes.Type.BROADLEAF);
               } else {
                  this.entries.remove(id);
               }

               return true;
            }
         }

         return super.mouseClicked(x, y, button);
      }
   }

   public boolean mouseDragged(double x, double y, int button, double deltaX, double deltaY) {
      if (button == 0 && this.draggingScrollbar) {
         this.dragScrollbar(y);
         return true;
      } else {
         return super.mouseDragged(x, y, button, deltaX, deltaY);
      }
   }

   public boolean mouseReleased(double x, double y, int button) {
      if (button == 0 && this.draggingScrollbar) {
         this.draggingScrollbar = false;
         return true;
      } else {
         return super.mouseReleased(x, y, button);
      }
   }

   private void done() {
      List<String> lines = new ArrayList<>();
      this.entries.entrySet().stream().sorted(Entry.comparingByKey()).forEach(e -> lines.add(e.getKey() + "=" + e.getValue().name()));
      this.save.accept(lines);
      this.minecraft.setScreen(this.parent);
   }

   public void onClose() {
      this.minecraft.setScreen(this.parent);
   }

   public void render(GuiGraphics g, int mx, int my, float partialTick) {
      super.render(g, mx, my, partialTick);
      g.drawCenteredString(this.font, this.title, this.width / 2, 12, 16777215);
      g.drawCenteredString(this.font, "Click a block to cycle: Auto / Conifer / Broadleaf", this.width / 2, 26, 12303291);
      int first = (int)(this.scroll / 21.0);
      int visible = Math.max(1, (this.listBottom() - 69) / 21 + 2);
      int rowRight = this.scrollbarX() - 2;
      g.enableScissor(this.left, 69, rowRight, this.listBottom());

      for (int i = first; i < Math.min(this.displayed.size(), first + visible); i++) {
         int y = 69 + i * 21 - (int)this.scroll;
         String id = this.displayed.get(i);
         LeafParticleTypes.Type selected = this.entries.get(id);
         ResourceLocation blockId = ResourceLocation.tryParse(id);
         LeafParticleTypes.Type automatic = blockId != null && BuiltInRegistries.BLOCK.containsKey(blockId)
            ? LeafParticleTypes.resolveAutomatic(((Block)BuiltInRegistries.BLOCK.get(blockId)).defaultBlockState())
            : null;
         String status = selected == null
            ? "Auto (" + (automatic == null ? "Unknown" : (automatic == LeafParticleTypes.Type.CONIFER ? "Conifer" : "Broadleaf")) + ")"
            : (selected == LeafParticleTypes.Type.CONIFER ? "Conifer*" : "Broadleaf*");
         int bg = selected == null ? 1613770800 : -2144125888;
         g.fill(this.left, y, rowRight, y + 21 - 2, bg);
         int statusX = rowRight - 8 - this.font.width(status);
         int nameSpace = Math.max(0, statusX - this.left - 15);
         g.drawString(this.font, this.font.plainSubstrByWidth(id, nameSpace), this.left + 6, y + 6, 16777215, false);
         g.drawString(
            this.font, status, statusX, y + 6, selected == null ? 11184810 : (selected == LeafParticleTypes.Type.CONIFER ? 10939120 : 11921059), false
         );
      }

      g.disableScissor();
      int barX = this.scrollbarX();
      g.fill(barX, 69, barX + 10, this.listBottom(), -1340071904);
      g.fill(barX + 1, 70, barX + 10 - 1, this.listBottom() - 1, -13027015);
      int thumbY = this.thumbTop();
      int thumbH = this.thumbHeight();
      int thumbColor = this.maxScroll() <= 0.0
         ? -10132123
         : (!this.draggingScrollbar && (mx < barX || mx >= barX + 10 || my < thumbY || my >= thumbY + thumbH) ? -5592406 : -2039584);
      g.fill(barX + 2, thumbY + 1, barX + 10 - 2, thumbY + thumbH - 1, thumbColor);
      g.drawCenteredString(this.font, this.displayed.size() + " blocks  |  * = manual override", this.width / 2, this.listBottom() + 2, 11184810);
   }
}
