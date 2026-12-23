package top.cnpcplus.mixin;

import java.util.Objects;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import noppes.npcs.client.gui.SubGuiNpcAvailability;
import noppes.npcs.client.gui.advanced.GuiNPCMarks;
import noppes.npcs.client.gui.util.GuiNPCInterface2;
import noppes.npcs.controllers.data.MarkData;
import noppes.npcs.controllers.data.MarkData.Mark;
import noppes.npcs.entity.EntityNPCInterface;
import noppes.npcs.shared.client.gui.components.GuiButtonBiDirectional;
import noppes.npcs.shared.client.gui.components.GuiButtonNop;
import org.joml.Quaternionf;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import top.cnpcplus.client.gui.SafeEntityPreview;
import top.cnpcplus.client.gui.SubGuiColorWheel;
import top.cnpcplus.marks.MarkRotation;
import top.cnpcplus.marks.client.MarkTypes;
import top.cnpcplus.text.client.PlayerTextPreview;

@Mixin(value = GuiNPCMarks.class, remap = false)
public abstract class MixinGuiNPCMarks extends GuiNPCInterface2 {
   @Shadow
   private MarkData data;
   @Shadow
   private Mark selectedMark;
   @Unique
   private int cnpcplus$page;
   @Unique
   private EntityNPCInterface cnpcplus$preview;

   protected MixinGuiNPCMarks(EntityNPCInterface npc) {
      super(npc);
   }

   @Inject(method = "<init>", at = @At("RETURN"), require = 1)
   private void cnpcplus$draft(EntityNPCInterface npc, CallbackInfo ci) {
      CompoundTag saved = this.data.getNBT();
      this.data = new MarkData();
      ((MarkDataAccess)this.data).cnpcplus$entity(npc);
      this.data.setNBT(saved);
      if (!this.data.marks.isEmpty()) {
         this.selectedMark = (Mark)this.data.marks.get(0);
      }
   }

   @Inject(method = "init", at = @At("HEAD"), cancellable = true, require = 1)
   private void cnpcplus$rows(CallbackInfo ci) {
      super.init();
      this.cnpcplus$page = Math.max(0, Math.min(this.cnpcplus$page, Math.max(0, (this.data.marks.size() - 1) / 4)));

      for (int row = 0; row < 4 && this.cnpcplus$page * 4 + row < this.data.marks.size(); row++) {
         Mark mark = (Mark)this.data.marks.get(this.cnpcplus$page * 4 + row);
         int y = this.guiTop + 8 + row * 38;
         int id = row * 10;
         int type = mark.type >= 0 && mark.type < MarkTypes.NAMES.length ? mark.type : 0;
         this.addButton(new GuiButtonBiDirectional(this, id + 1, this.guiLeft + 6, y, 90, 18, MarkTypes.NAMES, type));
         this.addButton(new GuiButtonNop(this, id + 2, this.guiLeft + 98, y, 49, 18, String.format("%06X", mark.color & 16777215)));
         this.getButton(id + 2).setFGColor(mark.color & 16777215);
         this.addButton(new GuiButtonNop(this, id + 3, this.guiLeft + 149, y, 91, 18, "availability.options"));
         this.addButton(new GuiButtonNop(this, id + 4, this.guiLeft + 242, y, 26, 18, "X"));
         MarkRotation rotation = (MarkRotation)mark;
         this.addButton(
            new GuiButtonNop(
               this,
               id + 5,
               this.guiLeft + 6,
               y + 19,
               91,
               18,
               new String[]{"cnpcplus.mark.horizontalOff", "cnpcplus.mark.horizontalOn"},
               rotation.cnpcplus$horizontal() ? 1 : 0
            )
         );
         this.addButton(
            new GuiButtonNop(
               this,
               id + 6,
               this.guiLeft + 99,
               y + 19,
               91,
               18,
               new String[]{"cnpcplus.mark.verticalOff", "cnpcplus.mark.verticalOn"},
               rotation.cnpcplus$vertical() ? 1 : 0
            )
         );
         this.addButton(new GuiButtonNop(this, id + 7, this.guiLeft + 192, y + 19, 76, 18, "cnpcplus.text.preview"));
      }

      this.addButton(new GuiButtonNop(this, 700, this.guiLeft + 6, this.guiTop + 169, 60, 20, "gui.add"));
      this.addButton(new GuiButtonNop(this, 701, this.guiLeft + 72, this.guiTop + 169, 24, 20, "<", this.cnpcplus$page > 0));
      this.addButton(new GuiButtonNop(this, 702, this.guiLeft + 244, this.guiTop + 169, 24, 20, ">", (this.cnpcplus$page + 1) * 4L < this.data.marks.size()));
      this.cnpcplus$refreshPreview();
      ci.cancel();
   }

   @Inject(method = "buttonEvent", at = @At("HEAD"), cancellable = true, require = 1)
   private void cnpcplus$edit(GuiButtonNop button, CallbackInfo ci) {
      ci.cancel();
      if (button.id == 700) {
         MarkData var10003 = this.data;
         Objects.requireNonNull(this.data);
         this.selectedMark = new Mark(var10003);
         this.data.marks.add(this.selectedMark);
         this.cnpcplus$page = (this.data.marks.size() - 1) / 4;
         this.init();
      } else if (button.id != 701 && button.id != 702) {
         int index = this.cnpcplus$page * 4 + button.id / 10;
         if (button.id >= 1 && button.id <= 37 && index < this.data.marks.size()) {
            Mark mark = this.selectedMark = (Mark)this.data.marks.get(index);
            MarkRotation rotation = (MarkRotation)mark;
            switch (button.id % 10) {
               case 1:
                  mark.type = button.getValue();
                  break;
               case 2:
                  this.setSubGui(new SubGuiColorWheel(mark.color, color -> mark.color = color));
                  break;
               case 3:
                  this.setSubGui(new SubGuiNpcAvailability(mark.availability));
                  break;
               case 4:
                  this.data.marks.remove(index);
                  this.selectedMark = this.data.marks.isEmpty() ? null : (Mark)this.data.marks.get(Math.min(index, this.data.marks.size() - 1));
                  this.init();
                  break;
               case 5:
                  rotation.cnpcplus$rotation(button.getValue() == 1, rotation.cnpcplus$vertical());
                  break;
               case 6:
                  rotation.cnpcplus$rotation(rotation.cnpcplus$horizontal(), button.getValue() == 1);
            }

            this.cnpcplus$refreshPreview();
         }
      } else {
         this.cnpcplus$page = this.cnpcplus$page + (button.id == 701 ? -1 : 1);
         this.init();
      }
   }

   @Inject(method = "subGuiClosed", at = @At("HEAD"), cancellable = true, require = 1)
   private void cnpcplus$closeColor(Screen gui, CallbackInfo ci) {
      this.init();
      ci.cancel();
   }

   @Unique
   private void cnpcplus$refreshPreview() {
      if (this.cnpcplus$preview == null && this.npc != null) {
         CompoundTag display = this.npc.writeSpawnData().copy();
         display.putString("CNPCPlusPreviewType", BuiltInRegistries.ENTITY_TYPE.getKey(this.npc.getType()).toString());
         display.putBoolean("NoLivingAnimation", true);
         display.putInt("ShowName", 1);
         this.cnpcplus$preview = PlayerTextPreview.npc(display);
      }

      if (this.cnpcplus$preview != null) {
         CompoundTag tag = this.data.getNBT();
         ListTag list = new ListTag();
         int index = this.data.marks.indexOf(this.selectedMark);
         if (index >= 0) {
            CompoundTag mark = tag.getList("marks", 10).getCompound(index).copy();
            mark.put("availability", new CompoundTag());
            list.add(mark);
         }

         tag.put("marks", list);
         MarkData.get(this.cnpcplus$preview).setNBT(tag);
      }
   }

   public void render(GuiGraphics g, int mx, int my, float partial) {
      super.render(g, mx, my, partial);
      if (!this.hasSubGui()) {
         g.drawString(
            this.font,
            this.cnpcplus$page + 1 + "/" + Math.max(1L, (this.data.marks.size() + 3L) / 4L) + "  (" + this.data.marks.size() + ")",
            this.guiLeft + 103,
            this.guiTop + 175,
            2105376,
            false
         );
         g.fill(this.guiLeft + 276, this.guiTop + 7, this.guiLeft + 412, this.guiTop + 193, -16777216);
         if (this.cnpcplus$preview != null) {
            g.enableScissor(this.guiLeft + 277, this.guiTop + 8, this.guiLeft + 411, this.guiTop + 192);

            try {
               this.cnpcplus$preview.setYRot(180.0F);
               this.cnpcplus$preview.setXRot(0.0F);
               this.cnpcplus$preview.yBodyRot = this.cnpcplus$preview.yBodyRotO = this.cnpcplus$preview.yHeadRot = this.cnpcplus$preview.yHeadRotO = 180.0F;
               SafeEntityPreview.inventory(
                  g, this.guiLeft + 344, this.guiTop + 178, 36, new Quaternionf().rotateZ((float) Math.PI), new Quaternionf(), this.cnpcplus$preview
               );
            } finally {
               g.disableScissor();
            }
         }
      }
   }

   public void removed() {
      this.cnpcplus$preview = null;
      super.removed();
   }

   @Inject(method = "save", at = @At("HEAD"), require = 1)
   private void cnpcplus$releasePreview(CallbackInfo ci) {
      this.cnpcplus$preview = null;
   }
}
