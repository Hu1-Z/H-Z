package top.cnpcplus.mixin;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.TreeMap;
import java.util.Map.Entry;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import noppes.npcs.client.gui.roles.GuiNpcSpawner;
import noppes.npcs.client.gui.util.GuiNPCInterface2;
import noppes.npcs.controllers.data.CloneSpawnData;
import noppes.npcs.entity.EntityNPCInterface;
import noppes.npcs.packets.Packets;
import noppes.npcs.packets.server.SPacketCloneList;
import noppes.npcs.packets.server.SPacketNpcJobSpawnerSet;
import noppes.npcs.roles.JobSpawner;
import noppes.npcs.shared.client.gui.components.GuiButtonNop;
import noppes.npcs.shared.client.gui.components.GuiCustomScrollNop;
import noppes.npcs.shared.client.gui.components.GuiLabel;
import noppes.npcs.shared.client.gui.listeners.IGuiData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import top.cnpcplus.clone.client.ClonePreview;
import top.cnpcplus.clone.client.ClonePreviewHost;

@Mixin(value = GuiNpcSpawner.class, remap = false)
public abstract class MixinGuiNpcSpawnerLists extends GuiNPCInterface2 implements IGuiData, ClonePreviewHost {
   @Unique
   private ClonePreview cnpcplus$preview;
   @Unique
   private ClonePreview cnpcplus$candidatePreview;
   @Unique
   private int cnpcplus$previewLeft;
   @Unique
   private int cnpcplus$previewRight;
   @Unique
   private int cnpcplus$previewY;
   @Unique
   private int cnpcplus$previewHeight;
   @Shadow
   private JobSpawner job;
   @Unique
   private int cnpcplus$tab;

   protected MixinGuiNpcSpawnerLists(EntityNPCInterface npc) {
      super(npc);
   }

   @Override
   public ClonePreview cnpcplus$clonePreview() {
      return this.cnpcplus$preview;
   }

   @Override
   public void cnpcplus$receivePreview(int tab, String name, long request, byte[] bytes) {
      if (this.cnpcplus$preview != null) {
         this.cnpcplus$preview.receive(tab, name, request, bytes);
      }

      if (this.cnpcplus$candidatePreview != null) {
         this.cnpcplus$candidatePreview.receive(tab, name, request, bytes);
      }
   }

   @Inject(method = "init", at = @At("HEAD"), require = 1)
   private void cnpcplus$fitPage(CallbackInfo ci) {
      this.imageWidth = Math.min(620, this.width - 16);
   }

   @Unique
   private int cnpcplus$tab() {
      return this.cnpcplus$tab >= 1 && this.cnpcplus$tab <= 9 ? this.cnpcplus$tab : 1;
   }

   @Inject(method = "init", at = @At("TAIL"), require = 1, remap = false)
   private void cnpcplus$buildLists(CallbackInfo ci) {
      GuiNpcSpawner self = (GuiNpcSpawner)this;
      if (this.cnpcplus$preview == null) {
         this.cnpcplus$preview = new ClonePreview();
      } else {
         this.cnpcplus$preview.clear();
      }

      if (this.cnpcplus$candidatePreview == null) {
         this.cnpcplus$candidatePreview = new ClonePreview(1);
      } else {
         this.cnpcplus$candidatePreview.clear();
      }

      for (int i = 0; i < 6; i++) {
         GuiButtonNop title = self.getButton(i);
         if (title != null) {
            title.visible = false;
            title.active = false;
         }

         GuiButtonNop del = self.getButton(20 + i);
         if (del != null) {
            del.visible = false;
            del.active = false;
         }

         self.wrapper.labels.remove(i);
      }

      int tab = this.cnpcplus$tab();
      int tabWidth = (this.imageWidth - 8) / 9;

      for (int t = 1; t <= 9; t++) {
         String text = (t == tab ? "▶ " : "") + t;
         self.addButton(new GuiButtonNop(self, 29 + t, self.guiLeft + 4 + (t - 1) * tabWidth, self.guiTop + 4, tabWidth - 2, 20, text));
      }

      int column = (this.imageWidth - 44) / 2;
      int middle = self.guiLeft + column + 10;
      int rightX = middle + 30;
      boolean compact = this.imageWidth < 400;
      int listWidth = compact ? column : column - 68;
      int listY = self.guiTop + (compact ? 88 : 40);
      int listHeight = compact ? 53 : 101;
      this.cnpcplus$previewLeft = self.guiLeft + 4 + (compact ? (column - 64) / 2 : listWidth + 4);
      this.cnpcplus$previewRight = rightX + (compact ? (column - 64) / 2 : listWidth + 4);
      this.cnpcplus$previewY = self.guiTop + 40;
      this.cnpcplus$previewHeight = compact ? 44 : 101;
      self.addLabel(new GuiLabel(13, "cnpcplus.spawner.candidates", self.guiLeft + 4, self.guiTop + 30));
      self.addLabel(new GuiLabel(14, "cnpcplus.spawner.assigned", rightX, self.guiTop + 30));
      GuiCustomScrollNop left = new GuiCustomScrollNop(self, 0);
      left.setSize(listWidth, listHeight);
      left.guiLeft = self.guiLeft + 4;
      left.guiTop = listY;
      self.addScroll(left);
      GuiCustomScrollNop right = new GuiCustomScrollNop(self, 1);
      right.setSize(listWidth, listHeight);
      right.guiLeft = rightX;
      right.guiTop = listY;
      self.addScroll(right);
      self.addButton(new GuiButtonNop(self, 40, middle, self.guiTop + 46, 24, 20, ">"));
      self.addButton(new GuiButtonNop(self, 41, middle, self.guiTop + 70, 24, 20, "<"));
      self.addButton(new GuiButtonNop(self, 42, middle, self.guiTop + 94, 24, 20, "↑"));
      self.addButton(new GuiButtonNop(self, 43, middle, self.guiTop + 118, 24, 20, "↓"));
      if (compact) {
         self.getLabel(11).setX(self.guiLeft + 160);
         self.getLabel(11).setMessage(Component.translatable("cnpcplus.spawner.recall"));
         self.getButton(11).setX(self.guiLeft + this.imageWidth - 44);
      }

      this.cnpcplus$refreshRight(self, null);
      Packets.sendServer(new SPacketCloneList(tab));
   }

   @Inject(method = "buttonEvent", at = @At("HEAD"), cancellable = true)
   private void cnpcplus$buttonEvent(GuiButtonNop button, CallbackInfo ci) {
      GuiNpcSpawner self = (GuiNpcSpawner)this;
      int id = button.id;
      if (id >= 30 && id <= 38) {
         this.cnpcplus$tab = id - 29;
         self.init();
         ci.cancel();
      } else if (id == 40) {
         GuiCustomScrollNop left = self.getScroll(0);
         String name = left == null ? null : left.getSelected();
         if (name != null) {
            int slot = this.job.data.isEmpty() ? 1 : Collections.max(this.job.data.keySet()) + 1;
            int tab = this.cnpcplus$tab();
            this.job.setJobCompound(slot, tab, name);
            Packets.sendServer(new SPacketNpcJobSpawnerSet(tab, name, slot));
            GuiCustomScrollNop right = self.getScroll(1);
            this.cnpcplus$refreshRight(self, right == null ? null : right.getSelected());
         }

         ci.cancel();
      } else if (id == 41) {
         GuiCustomScrollNop right = self.getScroll(1);
         String selected = right == null ? null : right.getSelected();
         if (selected != null) {
            int key = this.cnpcplus$entryKey(selected);
            if (key > 0) {
               this.job.remove(key);
               this.cnpcplus$refreshRight(self, null);
            }
         }

         ci.cancel();
      } else {
         if (id == 42 || id == 43) {
            GuiCustomScrollNop right = self.getScroll(1);
            String selected = right == null ? null : right.getSelected();
            if (selected != null) {
               int from = this.cnpcplus$entryKey(selected);
               TreeMap<Integer, CloneSpawnData> sorted = new TreeMap<>(this.job.data);
               List<Integer> keys = new ArrayList<>(sorted.keySet());
               int index = keys.indexOf(from);
               int target = id == 42 ? index - 1 : index + 1;
               if (index >= 0 && target >= 0 && target < keys.size()) {
                  int fromKey = keys.get(index);
                  int toKey = keys.get(target);
                  CloneSpawnData moved = (CloneSpawnData)this.job.data.get(fromKey);
                  this.job.data.put(fromKey, (CloneSpawnData)this.job.data.get(toKey));
                  this.job.data.put(toKey, moved);
                  this.cnpcplus$refreshRight(self, toKey + ": " + moved.tab + ": " + moved.name);
               }
            }

            ci.cancel();
         }
      }
   }

   public void setGuiData(CompoundTag compound) {
      if (compound != null && compound.contains("List", 9) && compound.getInt("CNPCPlusCloneListTab") == this.cnpcplus$tab()) {
         GuiNpcSpawner self = (GuiNpcSpawner)this;
         GuiCustomScrollNop left = self.getScroll(0);
         if (left != null) {
            ListTag listTag = compound.getList("List", 8);
            List<String> names = new ArrayList<>();

            for (int i = 0; i < listTag.size(); i++) {
               names.add(listTag.getString(i));
            }

            left.setSelectedIndex(-1);
            left.setList(names);
         }
      }
   }

   @Unique
   private void cnpcplus$refreshRight(GuiNpcSpawner self, String keepSelected) {
      GuiCustomScrollNop right = self.getScroll(1);
      if (right != null) {
         List<String> items = new ArrayList<>();

         for (Entry<Integer, CloneSpawnData> entry : new TreeMap(this.job.data).entrySet()) {
            CloneSpawnData sd = entry.getValue();
            items.add(entry.getKey() + ": " + sd.tab + ": " + sd.name);
         }

         right.setSelectedIndex(-1);
         right.setUnsortedList(new ArrayList());
         right.setUnsortedList(items);
         if (keepSelected != null) {
            right.setSelected(keepSelected);
         }
      }
   }

   @Unique
   private int cnpcplus$entryKey(String entry) {
      int colon = entry.indexOf(58);
      if (colon <= 0) {
         return -1;
      }

      try {
         return Integer.parseInt(entry.substring(0, colon).trim());
      } catch (NumberFormatException e) {
         return -1;
      }
   }

   public void render(GuiGraphics g, int mx, int my, float partial) {
      boolean background = this.drawDefaultBackground;
      if (background) {
         this.renderBackground(g, mx, my, partial);
      }

      g.fill(this.guiLeft, this.guiTop, this.guiLeft + this.imageWidth, this.guiTop + 214, -3750202);
      this.drawDefaultBackground = false;
      super.render(g, mx, my, partial);
      this.drawDefaultBackground = background;
      if (!this.hasSubGui()) {
         g.fill(this.guiLeft + 2, this.guiTop + 214, this.guiLeft + this.imageWidth - 2, this.guiTop + 217, -11184811);
      }

      if (this.cnpcplus$preview != null) {
         if (this.hasSubGui()) {
            this.cnpcplus$clearPreviews();
         } else {
            GuiCustomScrollNop left = this.getScroll(0);
            this.cnpcplus$candidatePreview.select(2, this.cnpcplus$tab(), left == null ? null : left.getSelected());
            this.cnpcplus$candidatePreview.render(this, g, this.cnpcplus$previewLeft, this.cnpcplus$previewY, 64, this.cnpcplus$previewHeight);
            GuiCustomScrollNop right = this.getScroll(1);
            String selected = right == null ? null : right.getSelected();
            CloneSpawnData data = selected == null ? null : (CloneSpawnData)this.job.data.get(this.cnpcplus$entryKey(selected));
            this.cnpcplus$preview.select(2, data == null ? 1 : data.tab, data == null ? null : data.name);
            this.cnpcplus$preview.render(this, g, this.cnpcplus$previewRight, this.cnpcplus$previewY, 64, this.cnpcplus$previewHeight);

            for (GuiCustomScrollNop list : new GuiCustomScrollNop[]{left, right}) {
               if (list != null
                  && list.getSelected() != null
                  && mx >= list.guiLeft
                  && mx < list.guiLeft + list.getWidth()
                  && my >= list.guiTop + 22
                  && my < list.guiTop + list.getHeight()) {
                  List<FormattedCharSequence> lines = this.font.split(Component.literal(list.getSelected()), this.imageWidth - 24);
                  int textWidth = 0;

                  for (FormattedCharSequence line : lines) {
                     textWidth = Math.max(textWidth, this.font.width(line));
                  }

                  int boxHeight = lines.size() * 9 + 8;
                  int boxX = Math.max(this.guiLeft + 4, Math.min(mx + 8, this.guiLeft + this.imageWidth - 12 - textWidth));
                  int boxY = Math.max(this.guiTop + 16, Math.min(my + 12, this.guiTop + 214 - boxHeight - 4));
                  g.pose().pushPose();
                  g.pose().translate(0.0F, 0.0F, 400.0F);
                  g.fill(boxX, boxY, boxX + textWidth + 8, boxY + boxHeight, -14671840);

                  for (int i = 0; i < lines.size(); i++) {
                     g.drawString(this.font, lines.get(i), boxX + 4, boxY + 4 + i * 9, -1, false);
                  }

                  g.pose().popPose();
               }
            }
         }
      }
   }

   @Inject(method = "save", at = @At("HEAD"), require = 1)
   private void cnpcplus$closePreview(CallbackInfo ci) {
      this.cnpcplus$clearPreviews();
   }

   @Unique
   private void cnpcplus$clearPreviews() {
      if (this.cnpcplus$preview != null) {
         this.cnpcplus$preview.clear();
      }

      if (this.cnpcplus$candidatePreview != null) {
         this.cnpcplus$candidatePreview.clear();
      }
   }

   public void removed() {
      this.cnpcplus$clearPreviews();
      super.removed();
   }
}
