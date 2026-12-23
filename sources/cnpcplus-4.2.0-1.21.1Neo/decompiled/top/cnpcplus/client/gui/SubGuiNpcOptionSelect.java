package top.cnpcplus.client.gui;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import noppes.npcs.entity.EntityNPCInterface;
import noppes.npcs.shared.client.gui.components.GuiBasic;
import noppes.npcs.shared.client.gui.components.GuiButtonNop;
import noppes.npcs.shared.client.gui.components.GuiCustomScrollNop;
import noppes.npcs.shared.client.gui.components.GuiSliderNop;
import noppes.npcs.shared.client.gui.listeners.ICustomScrollListener;
import noppes.npcs.shared.client.gui.listeners.IGuiInterface;
import noppes.npcs.shared.client.gui.listeners.ISliderListener;
import top.cnpcplus.mixin.GuiButtonOptionsAccess;
import top.cnpcplus.text.client.PlayerTextPreview;
import top.cnpcplus.wand.WandTools;

public final class SubGuiNpcOptionSelect extends GuiBasic implements ICustomScrollListener, ISliderListener {
   private final IGuiInterface parent;
   private final GuiButtonNop original;
   private final String titleKey;
   private final String[] options;
   private final int[] animations;
   private final EntityNPCInterface preview;
   private final List<Integer> visible = new ArrayList<>();
   private GuiCustomScrollNop list;
   private int pending;
   private int listWidth;
   private int previewRotation = 150;
   private String search = "";

   public SubGuiNpcOptionSelect(IGuiInterface parent, GuiButtonNop original, String titleKey, EntityNPCInterface npc, int[] animations) {
      this.parent = parent;
      this.original = original;
      this.titleKey = titleKey;
      this.animations = animations;
      this.options = (String[])((GuiButtonOptionsAccess)original).cnpcplus$options().clone();
      this.pending = original.getValue();
      if (npc == null) {
         this.preview = null;
      } else {
         CompoundTag snapshot = npc.writeSpawnData();
         snapshot.putString("CNPCPlusPreviewType", BuiltInRegistries.ENTITY_TYPE.getKey(npc.getType()).toString());
         this.preview = PlayerTextPreview.npc(snapshot);
      }

      this.setBackground("menubg.png");
   }

   public void init() {
      this.imageWidth = Math.min(390, this.width - 12);
      this.imageHeight = Math.min(236, this.height - 12);
      super.init();
      this.listWidth = (this.imageWidth - 32) / 2;
      this.addTextField(new bin.cnpcplus.script.client.NativeSearchField(0, this, this.guiLeft + 12, this.guiTop + 32, this.listWidth, this.search));
      this.addWidget(this.getTextField(0));
      this.getTextField(0).setResponder(value -> {
         this.search = value;
         this.filter();
      });
      this.list = new GuiCustomScrollNop(this, 0);
      this.list.disabledSearch();
      this.list.setSize(this.listWidth, this.imageHeight - 94);
      this.list.guiLeft = this.guiLeft + 12;
      this.list.guiTop = this.guiTop + 56;
      this.addScroll(this.list);
      if (this.animations != null) {
         this.addSlider(
            new GuiSliderNop(
               this,
               2,
               this.guiLeft + this.listWidth + 22,
               this.guiTop + this.imageHeight - 60,
               this.imageWidth - this.listWidth - 34,
               20,
               this.previewRotation / 360.0F
            )
         );
      }

      this.addButton(new GuiButtonNop(this, 0, this.guiLeft + this.imageWidth - 152, this.guiTop + this.imageHeight - 28, 68, 20, "gui.done"));
      this.addButton(new GuiButtonNop(this, 1, this.guiLeft + this.imageWidth - 80, this.guiTop + this.imageHeight - 28, 68, 20, "gui.cancel"));
      this.filter();
   }

   private void filter() {
      this.visible.clear();
      List<String> labels = new ArrayList<>();

      for (int i = 0; i < this.options.length; i++) {
         String label = I18n.get(this.options[i], new Object[0]);
         if (WandTools.matches(this.search, label) || WandTools.matches(this.search, this.options[i])) {
            this.visible.add(i);
            labels.add(label);
         }
      }

      this.list.setUnsortedList(labels);
      this.list.setSelectedIndex(this.visible.indexOf(this.pending));
      this.getButton(0).setEnabled(this.visible.contains(this.pending));
   }

   public void scrollClicked(double x, double y, int button, GuiCustomScrollNop scroll) {
      int index = this.list.getSelectedIndex();
      if (index >= 0) {
         this.pending = this.visible.get(index);
      }

      this.getButton(0).setEnabled(index >= 0);
   }

   public void scrollDoubleClicked(String selected, GuiCustomScrollNop scroll) {
      this.scrollClicked(0.0, 0.0, 0, scroll);
   }

   public void buttonEvent(GuiButtonNop button) {
      if (button.id == 0 && this.visible.contains(this.pending)) {
         this.original.setDisplay(this.pending);
         this.parent.buttonEvent(this.original);
      }

      this.close();
   }

   public boolean mouseClicked(double x, double y, int button) {
      boolean handled = super.mouseClicked(x, y, button);
      if (this.getTextField(0).isFocused()) {
         this.setFocused(this.getTextField(0));
         this.setDragging(button == 0);
      }

      return handled;
   }

   public void mouseDragged(GuiSliderNop slider) {
      this.previewRotation = Math.round(slider.sliderValue * 360.0F);
      slider.setString(I18n.get("cnpcplus.select.rotation", new Object[]{this.previewRotation}));
   }

   public void mousePressed(GuiSliderNop slider) {
   }

   public void mouseReleased(GuiSliderNop slider) {
   }

   public void render(GuiGraphics g, int x, int y, float partial) {
      super.render(g, x, y, partial);
      g.drawString(this.font, I18n.get(this.titleKey, new Object[0]), this.guiLeft + 12, this.guiTop + 10, 2105376, false);
      g.drawString(
         this.font,
         this.font
            .plainSubstrByWidth(
               I18n.get("cnpcplus.select.current", new Object[]{I18n.get(this.options[this.original.getValue()], new Object[0])}), this.imageWidth - 24
            ),
         this.guiLeft + 12,
         this.guiTop + 22,
         6842472,
         false
      );
      int px = this.guiLeft + this.listWidth + 22;
      int py = this.guiTop + 32;
      int pw = this.imageWidth - this.listWidth - 34;
      int ph = this.imageHeight - (this.animations == null ? 70 : 98);
      g.fill(px - 1, py - 1, px + pw + 1, py + ph + 1, -5988983);
      g.fill(px, py, px + pw, py + ph, -13354176);
      g.drawCenteredString(this.font, I18n.get(this.options[this.pending], new Object[0]), px + pw / 2, py + 8, -1120044);
      boolean rendered = false;
      if (this.animations != null && this.preview != null) {
         this.preview.currentAnimation = this.animations[this.pending];
         this.preview.ais.animationType = this.animations[this.pending];
         g.fill(px + 12, py + ph - 15, px + pw - 12, py + ph - 13, -2239046);
         g.enableScissor(px + 1, py + 24, px + pw - 1, py + ph - 16);

         try {
            rendered = SafeEntityPreview.nativeDisplay(
               g, this.preview, pw / 2, ph - 20, Math.min((ph - 40) / 72.0F, pw / 75.0F), this.previewRotation, 0, 0, px, py, false, false
            );
         } finally {
            g.disableScissor();
         }
      } else if (this.animations == null) {
         g.drawWordWrap(this.font, Component.translatable("cnpcplus.loot.description." + this.pending), px + 10, py + 32, pw - 20, -1120044);
      }

      if (this.animations != null && !rendered) {
         g.drawWordWrap(this.font, Component.translatable("cnpcplus.select.previewUnavailable"), px + 10, py + 32, pw - 20, -1120044);
      }

      g.drawString(
         this.font,
         this.font.plainSubstrByWidth(I18n.get("cnpcplus.select.confirmHint", new Object[0]), this.imageWidth - 176),
         this.guiLeft + 12,
         this.guiTop + this.imageHeight - 23,
         6842472,
         false
      );
   }

   public void tick() {
      super.tick();
      if (this.preview != null) {
         this.preview.tickCount++;
         this.preview.walkAnimation.update(this.original.id == 12 ? 0.6F : 0.0F, 1.0F);
      }
   }
}
