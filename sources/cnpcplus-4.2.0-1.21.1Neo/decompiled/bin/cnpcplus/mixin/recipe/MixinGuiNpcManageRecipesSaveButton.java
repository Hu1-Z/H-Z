package bin.cnpcplus.mixin.recipe;

import bin.cnpcplus.CnpcPlus;
import bin.cnpcplus.recipe.RecipeCarpentryOffsetAccessor;
import java.util.HashMap;
import java.util.Map;
import java.util.Vector;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import noppes.npcs.client.gui.SubGuiNpcAvailability;
import noppes.npcs.client.gui.global.GuiNpcManageRecipes;
import noppes.npcs.containers.ContainerManageRecipes;
import noppes.npcs.controllers.data.Availability;
import noppes.npcs.controllers.data.RecipeCarpentry;
import noppes.npcs.packets.Packets;
import noppes.npcs.packets.server.SPacketRecipeGet;
import noppes.npcs.packets.server.SPacketRecipeSave;
import noppes.npcs.shared.client.gui.components.GuiButtonNop;
import noppes.npcs.shared.client.gui.components.GuiCustomScrollNop;
import noppes.npcs.shared.client.gui.components.GuiTextFieldNop;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GuiNpcManageRecipes.class)
public class MixinGuiNpcManageRecipesSaveButton {
   @Shadow(remap = false)
   private String selected;
   @Shadow(remap = false)
   private GuiCustomScrollNop scroll;
   @Shadow(remap = false)
   private Map data;
   @Shadow(remap = false)
   private ContainerManageRecipes container;
   @Unique
   private int cnpcplus$pendingRecipe;

   @Inject(method = "init", at = @At("RETURN"), remap = false)
   private void cnpcplusAddSaveButton(CallbackInfo ci) {
      GuiNpcManageRecipes self = (GuiNpcManageRecipes)this;
      if (self.getButton(2) == null) {
         self.addButton(new GuiButtonNop(self, 2, self.guiLeft + 306, self.guiTop + 104, 84, 20, "gui.save"));
      }

      if (self.getButton(9) == null) {
         self.addButton(new GuiButtonNop(self, 9, self.guiLeft + 306, self.guiTop + 128, 84, 20, "availability.options"));
      }

      this.cnpcplusRefresh(self);
   }

   @Inject(method = "buttonEvent", at = @At("HEAD"), cancellable = true, remap = false)
   private void cnpcplusButtons(GuiButtonNop button, CallbackInfo ci) {
      if (button != null) {
         GuiNpcManageRecipes self = (GuiNpcManageRecipes)this;
         if (button.id == 10) {
            if (this.cnpcplus$pendingRecipe == 0) {
               ((RecipeCarpentryOffsetAccessor)this.container.recipe).cnpcplus$setShapeless(button.getValue() == 1);
            }

            ci.cancel();
         } else if (button.id == 2) {
            try {
               this.cnpcplusSaveCurrent(self, true);
            } catch (Throwable t) {
               CnpcPlus.LOGGER.error("[GUI] save button failed", t);
            }

            ci.cancel();
         } else if (button.id == 9) {
            try {
               if (this.container != null && this.container.recipe != null) {
                  GuiTextFieldNop.unfocus();
                  RecipeCarpentry cr = this.container.recipe;
                  self.setSubGui(new SubGuiNpcAvailability(cr.availability));
               }
            } catch (Throwable t) {
               CnpcPlus.LOGGER.error("[GUI] condition button failed", t);
            }

            ci.cancel();
         } else {
            if (button.id == 3) {
               try {
                  if (this.cnpcplusShouldSaveBeforeAdd()) {
                     this.cnpcplusSaveCurrent(self, false);
                  }

                  this.cnpcplusCreateNewRecipe(self);
               } catch (Throwable t) {
                  CnpcPlus.LOGGER.error("[GUI] add button failed", t);
               }

               ci.cancel();
            }

            if (button.id == 4 && this.data.containsKey(this.scroll.getSelected())) {
               this.selected = null;
               this.cnpcplus$pendingRecipe = 0;
               this.cnpcplusRefresh(self);
            }
         }
      }
   }

   @Inject(method = "save", at = @At("HEAD"), cancellable = true, remap = false)
   private void cnpcplusSave(CallbackInfo ci) {
      try {
         if (this.cnpcplusHasMeaningfulRecipe() || this.cnpcplusCurrentSyncId() > 0) {
            this.cnpcplusSaveCurrent((GuiNpcManageRecipes)this, false);
         }
      } catch (Throwable t) {
         CnpcPlus.LOGGER.error("[GUI] save() failed", t);
      }

      ci.cancel();
   }

   private void cnpcplusCreateNewRecipe(GuiNpcManageRecipes self) {
      this.cnpcplusEnsureMutableData();
      String name = I18n.get("gui.new", new Object[0]);
      if (name == null || name.isEmpty()) {
         name = "New";
      }

      String base = name;
      int n = 0;

      while (this.data.containsKey(name)) {
         name = base + "_" + ++n;
         if (n > 1000) {
            name = base + "_" + System.currentTimeMillis();
            break;
         }
      }

      RecipeCarpentry recipe = new RecipeCarpentry(name);
      recipe.isGlobal = this.container != null && this.container.width == 3;
      this.selected = name;
      this.cnpcplus$pendingRecipe = -1;
      this.data.put(name, -1);
      if (this.scroll != null) {
         try {
            this.scroll.setSelected(name);
         } catch (Throwable var7) {
         }
      }

      CompoundTag nbt = recipe.writeNBT(self.player.registryAccess());
      nbt.putString("Name", name);
      Packets.sendServer(new SPacketRecipeSave(nbt));
      this.cnpcplusRefresh(self);
   }

   private void cnpcplusSaveCurrent(GuiNpcManageRecipes self, boolean forceUnfocus) {
      if (this.container != null && this.cnpcplus$pendingRecipe == 0 && this.cnpcplusCurrentSyncId() > 0) {
         if (forceUnfocus && self.getTextField(0) != null) {
            try {
               self.getTextField(0).unFocused();
            } catch (Throwable var7) {
            }
         }

         this.container.saveRecipe();
         RecipeCarpentry recipe = this.container.recipe;
         if (recipe != null) {
            if (self.getTextField(0) != null) {
               String typed = self.getTextField(0).getValue();
               if (typed != null && !typed.isEmpty()) {
                  recipe.name = typed;
               }
            }

            if (recipe.name == null || recipe.name.isEmpty()) {
               recipe.name = this.selected != null && !this.selected.isEmpty() ? this.selected : "unnamed";
            }

            if (recipe.availability != null) {
               CompoundTag availTag = new CompoundTag();
               recipe.availability.save(self.player.registryAccess(), availTag);
               Availability fresh = new Availability();
               fresh.load(self.player.registryAccess(), availTag);
               recipe.availability = fresh;
            }

            CompoundTag nbt = recipe.writeNBT(self.player.registryAccess());
            nbt.putString("Name", recipe.name);
            int syncId = this.cnpcplusCurrentSyncId();
            if (syncId <= 0 && this.data != null) {
               Object byName = this.data.get(recipe.name);
               if (byName instanceof Integer && (Integer)byName > 0) {
                  syncId = (Integer)byName;
               }
            }

            if (syncId > 0) {
               nbt.putInt("CnpcPlusSyncId", syncId);
            }

            Packets.sendServer(new SPacketRecipeSave(nbt));
            this.cnpcplusEnsureMutableData();
            if (syncId > 0) {
               this.data.put(recipe.name, syncId);
            }

            this.selected = recipe.name;
         }
      }
   }

   private boolean cnpcplusShouldSaveBeforeAdd() {
      return this.cnpcplusCurrentSyncId() > 0 ? true : this.cnpcplusHasMeaningfulRecipe();
   }

   private boolean cnpcplusHasMeaningfulRecipe() {
      if (this.container == null) {
         return false;
      }

      try {
         ItemStack result = this.container.getSlot(0) != null ? this.container.getSlot(0).getItem() : ItemStack.EMPTY;
         if (result != null && !result.isEmpty()) {
            return true;
         }

         int size = this.container.size;

         for (int i = 1; i <= size; i++) {
            if (this.container.getSlot(i) != null) {
               ItemStack s = this.container.getSlot(i).getItem();
               if (s != null && !s.isEmpty()) {
                  return true;
               }
            }
         }
      } catch (Throwable var5) {
      }

      return this.selected != null && !this.selected.isEmpty() && !"unnamed".equals(this.selected) && !I18n.get("gui.new", new Object[0]).equals(this.selected)
         ? this.cnpcplusCurrentSyncId() > 0
         : false;
   }

   private int cnpcplusCurrentSyncId() {
      if (this.data == null) {
         return -1;
      }

      if (this.selected != null) {
         Object v = this.data.get(this.selected);
         if (v instanceof Integer && (Integer)v > 0) {
            return (Integer)v;
         }
      }

      if (this.container != null && this.container.recipe != null && this.container.recipe.name != null) {
         Object v = this.data.get(this.container.recipe.name);
         if (v instanceof Integer && (Integer)v > 0) {
            return (Integer)v;
         }
      }

      return -1;
   }

   private void cnpcplusEnsureMutableData() {
      if (this.data == null) {
         this.data = new HashMap();
      } else if (!(this.data instanceof HashMap)) {
         this.data = new HashMap(this.data);
      }
   }

   @Inject(method = "unFocused", at = @At("HEAD"), cancellable = true, remap = false)
   private void cnpcplusUnFocused(GuiTextFieldNop field, CallbackInfo ci) {
      if (this.cnpcplus$pendingRecipe == 0 && this.container != null && this.container.recipe != null && field != null) {
         RecipeCarpentry recipe = this.container.recipe;
         String oldName = recipe.name;
         String newName = field.getValue();
         if (newName == null) {
            newName = "";
         }

         if (oldName != null && oldName.equals(newName)) {
            ci.cancel();
         } else {
            this.cnpcplusEnsureMutableData();
            Integer syncId = null;
            if (this.selected != null && this.data.get(this.selected) instanceof Integer) {
               syncId = (Integer)this.data.get(this.selected);
            } else if (oldName != null && this.data.get(oldName) instanceof Integer) {
               syncId = (Integer)this.data.get(oldName);
            }

            String tryName = newName;
            int guard = 0;

            while (this.data.containsKey(tryName)) {
               Object existing = this.data.get(tryName);
               if (syncId != null && syncId.equals(existing) || oldName != null && tryName.equals(oldName)) {
                  break;
               }

               tryName = newName + "_" + ++guard;
               if (guard > 1000) {
                  break;
               }
            }

            newName = tryName;
            field.setValue(newName);
            if (oldName != null) {
               this.data.remove(oldName);
            }

            recipe.name = newName;
            if (syncId != null && syncId > 0) {
               this.data.put(newName, syncId);
            } else {
               this.data.put(newName, -1);
            }

            this.selected = newName;
            if (this.scroll != null && oldName != null) {
               try {
                  this.scroll.replace(oldName, newName);
               } catch (Throwable t) {
                  try {
                     this.scroll.setSelected(newName);
                  } catch (Throwable var11) {
                  }
               }
            }

            ci.cancel();
         }
      } else {
         ci.cancel();
      }
   }

   @Inject(method = "scrollClicked", at = @At("HEAD"), cancellable = true, remap = false)
   private void cnpcplusScrollClicked(double i, double j, int k, GuiCustomScrollNop scroll, CallbackInfo ci) {
      GuiNpcManageRecipes self = (GuiNpcManageRecipes)this;
      String next = scroll.getSelected();
      if (this.data.get(next) instanceof Integer id
         && id > 0
         && id != this.cnpcplus$pendingRecipe
         && (this.cnpcplus$pendingRecipe != 0 || !next.equals(this.selected))) {
         this.cnpcplusSaveCurrent(self, true);
         this.cnpcplus$pendingRecipe = id;
         Packets.sendServer(new SPacketRecipeGet(id));
         this.cnpcplusRefresh(self);
         ci.cancel();
      } else {
         ci.cancel();
      }
   }

   @Inject(method = "setSelected", at = @At("RETURN"), remap = false)
   private void cnpcplusOnSetSelected(String selected, CallbackInfo ci) {
      this.cnpcplusRefresh((GuiNpcManageRecipes)this);
   }

   @Inject(method = "setData", at = @At("RETURN"), remap = false)
   private void cnpcplusOnSetData(Vector list, Map data, CallbackInfo ci) {
      GuiNpcManageRecipes self = (GuiNpcManageRecipes)this;
      if (data == null) {
         this.data = new HashMap();
      } else {
         this.data = new HashMap(data);
      }

      String name = this.selected;
      if ((name == null || name.isEmpty()) && this.scroll != null) {
         name = this.scroll.getSelected();
      }

      if (name != null && this.data.containsKey(name)) {
         this.selected = name;
         if (this.scroll != null) {
            try {
               this.scroll.setSelected(name);
            } catch (Throwable var9) {
            }
         }

         try {
            if (self.getTextField(0) != null) {
               self.getTextField(0).enabled = true;
            }

            if (self.getButton(5) != null) {
               self.getButton(5).setEnabled(true);
            }

            if (self.getButton(6) != null) {
               self.getButton(6).setEnabled(true);
            }

            if (self.getButton(3) != null) {
               self.getButton(3).setEnabled(true);
            }

            if (self.getButton(2) != null) {
               self.getButton(2).setEnabled(true);
            }
         } catch (Throwable var8) {
         }
      }

      try {
         if (self.getButton(3) != null) {
            self.getButton(3).setEnabled(true);
         }
      } catch (Throwable var7) {
      }

      this.cnpcplusRefresh(self);
   }

   @Inject(method = "setGuiData", at = @At("HEAD"), cancellable = true, remap = false)
   private void cnpcplus$ignorePreviousRecipe(CompoundTag compound, CallbackInfo ci) {
      int expected = this.cnpcplus$pendingRecipe > 0 ? this.cnpcplus$pendingRecipe : this.cnpcplusCurrentSyncId();
      if (this.cnpcplus$pendingRecipe == -1
         ? !compound.getString("Name").equals(this.selected)
         : this.selected == null && this.cnpcplus$pendingRecipe == 0 || expected <= 0 || compound.getInt("CnpcPlusSyncId") != expected) {
         ci.cancel();
      }
   }

   @Inject(method = "setGuiData", at = @At("RETURN"), remap = false)
   private void cnpcplusOnSetGuiData(CompoundTag compound, CallbackInfo ci) {
      this.cnpcplus$pendingRecipe = 0;
      GuiNpcManageRecipes self = (GuiNpcManageRecipes)this;
      if (compound != null && compound.contains("Name")) {
         String name = compound.getString("Name");
         if (name != null && !name.isEmpty()) {
            self.setSelected(name);
            this.cnpcplusEnsureMutableData();
            if (compound.contains("CnpcPlusSyncId")) {
               this.data.put(name, compound.getInt("CnpcPlusSyncId"));
            }
         }
      }

      try {
         if (self.getButton(3) != null) {
            self.getButton(3).setEnabled(true);
         }
      } catch (Throwable var5) {
      }

      this.cnpcplusRefresh(self);
   }

   private void cnpcplusRefresh(GuiNpcManageRecipes self) {
      if (this.container != null && this.container.recipe != null) {
         self.addButton(
            new GuiButtonNop(
               self,
               10,
               self.guiLeft + 306,
               self.guiTop + 150,
               84,
               20,
               new String[]{"cnpcplus.shapeless.off", "cnpcplus.shapeless.on"},
               ((RecipeCarpentryOffsetAccessor)this.container.recipe).cnpcplus$isShapeless() ? 1 : 0
            )
         );
      }

      try {
         boolean hasSel = this.cnpcplus$pendingRecipe == 0 && this.selected != null && !this.selected.isEmpty();
         int syncId = this.cnpcplusCurrentSyncId();
         GuiButtonNop save = self.getButton(2);
         if (save != null) {
            save.setEnabled(hasSel);
         }

         GuiButtonNop add = self.getButton(3);
         if (add != null) {
            add.setEnabled(this.cnpcplus$pendingRecipe == 0);
         }

         boolean canPersist = hasSel && syncId > 0;
         GuiButtonNop condition = self.getButton(9);
         if (condition != null) {
            condition.setEnabled(canPersist);
         }

         self.getButton(10).setEnabled(canPersist);
         self.getButton(10).setTooltip(Tooltip.create(Component.translatable("cnpcplus.shapeless.tooltip")));
         self.getTextField(0).enabled = canPersist;
         self.getButton(5).setEnabled(canPersist);
         self.getButton(6).setEnabled(canPersist);
      } catch (Throwable var8) {
      }
   }
}
