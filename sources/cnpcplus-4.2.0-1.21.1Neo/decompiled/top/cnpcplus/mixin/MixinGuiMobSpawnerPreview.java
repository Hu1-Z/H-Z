package top.cnpcplus.mixin;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.nbt.CompoundTag;
import noppes.npcs.client.gui.GuiNpcMobSpawner;
import noppes.npcs.client.gui.util.GuiNPCInterface;
import noppes.npcs.shared.client.gui.components.GuiCustomScrollNop;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import top.cnpcplus.clone.client.ClonePreview;
import top.cnpcplus.clone.client.ClonePreviewHost;

@Mixin(value = GuiNpcMobSpawner.class, remap = false)
public abstract class MixinGuiMobSpawnerPreview extends GuiNPCInterface implements ClonePreviewHost {
   @Shadow
   private GuiCustomScrollNop scroll;
   @Shadow
   private int activeTab;
   @Shadow
   private static int showingClones;
   @Unique
   private ClonePreview cnpcplus$preview;

   @Override
   public ClonePreview cnpcplus$clonePreview() {
      return this.cnpcplus$preview;
   }

   @Inject(method = "init", at = @At("TAIL"), require = 1)
   private void cnpcplus$init(CallbackInfo ci) {
      if (this.cnpcplus$preview == null) {
         this.cnpcplus$preview = new ClonePreview();
      } else {
         this.cnpcplus$preview.clear();
      }
   }

   public void render(GuiGraphics g, int mx, int my, float partial) {
      super.render(g, mx, my, partial);
      if (this.cnpcplus$preview != null) {
         if (this.hasSubGui()) {
            this.cnpcplus$preview.clear();
         } else {
            this.cnpcplus$preview.select(showingClones, this.activeTab, showingClones != 1 && this.scroll != null ? this.scroll.getSelected() : null);
            this.cnpcplus$preview.render(this, g, this.guiLeft + 171, this.guiTop + 128, 80, 85);
         }
      }
   }

   @Inject(method = "save", at = @At("HEAD"), require = 1)
   private void cnpcplus$close(CallbackInfo ci) {
      if (this.cnpcplus$preview != null) {
         this.cnpcplus$preview.clear();
      }
   }

   public void removed() {
      if (this.cnpcplus$preview != null) {
         this.cnpcplus$preview.clear();
      }

      super.removed();
   }

   @Inject(method = "setGuiData", at = @At("HEAD"), cancellable = true, require = 1)
   private void cnpcplus$listTab(CompoundTag data, CallbackInfo ci) {
      if (showingClones != 2 || data == null || data.getInt("CNPCPlusCloneListTab") != this.activeTab) {
         ci.cancel();
      } else if (this.scroll != null) {
         this.scroll.clearSelection();
      }
   }
}
