package bin.cnpcplus.mixin.category;

import bin.cnpcplus.category.CategoryDirFix;
import java.io.File;
import java.util.Map.Entry;
import net.minecraft.core.HolderLookup.Provider;
import noppes.npcs.controllers.QuestController;
import noppes.npcs.controllers.data.QuestCategory;
import noppes.npcs.packets.Packets;
import noppes.npcs.packets.client.PacketSyncRemove;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = QuestController.class, remap = false)
public abstract class MixinQuestControllerCategoryDir {
   @Shadow
   private native File getDir();

   @Inject(method = "saveCategory(Lnet/minecraft/core/HolderLookup$Provider;Lnoppes/npcs/controllers/data/QuestCategory;)V", at = @At("RETURN"), require = 1)
   private void cnpcplus$syncDir(Provider lookupProvider, QuestCategory category, CallbackInfo ci) {
      if (category != null) {
         String finalTitle = CategoryDirFix.syncDir(this, this.getDir(), category.id, category.title);
         if (!finalTitle.equals(category.title)) {
            category.title = finalTitle;
            QuestCategory inMap = (QuestCategory)((QuestController)this).categories.get(category.id);
            if (inMap != null && inMap != category) {
               inMap.title = finalTitle;
            }
         }
      }
   }

   @Inject(method = "removeCategory(I)V", at = @At("HEAD"), cancellable = true, require = 1)
   private void cnpcplus$removeCategory(int categoryId, CallbackInfo ci) {
      QuestController self = (QuestController)this;
      QuestCategory cat = (QuestCategory)self.categories.get(categoryId);
      if (cat != null) {
         String dirName = CategoryDirFix.remembered(this, categoryId);
         if (dirName == null) {
            dirName = cat.title;
         }

         if (CategoryDirFix.deleteDir(new File(this.getDir(), dirName))) {
            for (int questId : cat.quests.keySet()) {
               self.quests.remove(questId);
            }

            self.categories.remove(categoryId);
            CategoryDirFix.forget(this, categoryId);
            Packets.sendAll(new PacketSyncRemove(categoryId, 3));
            ci.cancel();
         }
      }
   }

   @Inject(method = "load(Lnet/minecraft/core/HolderLookup$Provider;)V", at = @At("HEAD"), require = 1)
   private void cnpcplus$clearDirNames(Provider lookupProvider, CallbackInfo ci) {
      CategoryDirFix.forgetAll(this);
   }

   @Inject(method = "load(Lnet/minecraft/core/HolderLookup$Provider;)V", at = @At("RETURN"), require = 1)
   private void cnpcplus$bindIds(Provider lookupProvider, CallbackInfo ci) {
      QuestController self = (QuestController)this;
      CategoryDirFix.forgetAll(this);

      for (Entry<Integer, QuestCategory> e : self.categories.entrySet()) {
         CategoryDirFix.remember(this, e.getKey(), e.getValue().title);
      }
   }
}
