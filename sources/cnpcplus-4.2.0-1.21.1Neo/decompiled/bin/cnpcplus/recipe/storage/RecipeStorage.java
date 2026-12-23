package bin.cnpcplus.recipe.storage;

import bin.cnpcplus.CnpcPlus;
import bin.cnpcplus.recipe.id.RecipeIds;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.util.HashMap;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.resources.ResourceLocation;
import noppes.npcs.CustomNpcs;
import noppes.npcs.controllers.RecipeController;
import noppes.npcs.controllers.data.RecipeCarpentry;
import top.cnpcplus.craftingview.RecipeDiskWrites;

public final class RecipeStorage {
   public static final RecipeStorage INSTANCE = new RecipeStorage();
   private static final String NBT_SYNC = "CnpcPlusSyncId";

   private RecipeStorage() {
   }

   public void loadAll(Provider provider, RecipeController controller) {
      RecipeIds.INSTANCE.clear();
      File saveDir = CustomNpcs.getLevelSaveDirectory();
      if (saveDir == null) {
         controller.globalRecipes = new HashMap();
         controller.anvilRecipes = new HashMap();
      } else {
         try {
            File file = new File(saveDir, "recipes.dat");
            if (file.exists()) {
               this.loadFile(provider, controller, file);
            } else {
               File old = new File(saveDir, "recipes.dat_old");
               if (old.exists()) {
                  this.loadFile(provider, controller, old);
               } else {
                  controller.globalRecipes = new HashMap();
                  controller.anvilRecipes = new HashMap();
               }
            }
         } catch (Exception e) {
            CnpcPlus.LOGGER.error("[RecipeStorage] load failed", e);

            try {
               File old = new File(saveDir, "recipes.dat_old");
               if (old.exists()) {
                  this.loadFile(provider, controller, old);
                  return;
               }
            } catch (Exception e2) {
               CnpcPlus.LOGGER.error("[RecipeStorage] load _old failed", e2);
            }

            controller.globalRecipes = new HashMap();
            controller.anvilRecipes = new HashMap();
         }
      }
   }

   private void loadFile(Provider provider, RecipeController controller, File file) throws Exception {
      InputStream in = new FileInputStream(file);

      CompoundTag root;
      try {
         root = NbtIo.readCompressed(in, NbtAccounter.unlimitedHeap());
      } catch (Throwable var15) {
         try {
            in.close();
         } catch (Throwable var14) {
            var15.addSuppressed(var14);
         }

         throw var15;
      }

      in.close();
      if (root == null) {
         controller.globalRecipes = new HashMap();
         controller.anvilRecipes = new HashMap();
      } else {
         RecipeIds.INSTANCE.setNextSyncFloor(root.getInt("LastId"));
         HashMap<ResourceLocation, RecipeCarpentry> global = new HashMap<>();
         HashMap<ResourceLocation, RecipeCarpentry> anvil = new HashMap<>();
         ListTag list = root.getList("Data", 10);

         for (int i = 0; i < list.size(); i++) {
            CompoundTag tag = list.getCompound(i);
            RecipeCarpentry recipe = RecipeCarpentry.load(tag, provider);
            recipe.name = tag.getString("Name");
            if (recipe.name == null || recipe.name.isEmpty()) {
               recipe.name = "recipe_" + i;
            }

            int preferred = tag.contains("CnpcPlusSyncId") ? tag.getInt("CnpcPlusSyncId") : -1;
            int syncId = RecipeIds.INSTANCE.register(recipe, preferred);
            ResourceLocation loc = RecipeIds.INSTANCE.locationOf(syncId);
            if (recipe.isGlobal) {
               global.put(loc, recipe);
            } else {
               anvil.put(loc, recipe);
            }
         }

         controller.globalRecipes = global;
         controller.anvilRecipes = anvil;
         controller.nextId = Math.max(controller.nextId, RecipeIds.INSTANCE.peekNextSyncId());
      }
   }

   public void saveAll(Provider provider, RecipeController controller) {
      if (provider != null) {
         File saveDir = CustomNpcs.getLevelSaveDirectory();
         if (saveDir != null) {
            try {
               ListTag list = new ListTag();

               for (RecipeCarpentry recipe : controller.globalRecipes.values()) {
                  if (recipe != null && recipe.savesRecipe) {
                     list.add(this.writeRecipeTag(recipe, provider));
                  }
               }

               for (RecipeCarpentry recipe : controller.anvilRecipes.values()) {
                  if (recipe != null && recipe.savesRecipe) {
                     list.add(this.writeRecipeTag(recipe, provider));
                  }
               }

               CompoundTag root = new CompoundTag();
               root.put("Data", list);
               root.putInt("LastId", Math.max(controller.nextId, RecipeIds.INSTANCE.peekNextSyncId()));
               root.putInt("Version", 1);
               RecipeDiskWrites.save(new File(saveDir, "recipes.dat").toPath(), root, true);
            } catch (Exception e) {
               CnpcPlus.LOGGER.error("[RecipeStorage] save failed", e);
            }
         }
      }
   }

   CompoundTag writeRecipeTag(RecipeCarpentry recipe, Provider provider) {
      CompoundTag tag = recipe.writeNBT(provider);
      if (recipe.name != null) {
         tag.putString("Name", recipe.name);
      }

      Integer sync = RecipeIds.INSTANCE.syncIdOfRecipe(recipe);
      if (sync != null) {
         tag.putInt("CnpcPlusSyncId", sync);
      }

      return tag;
   }
}
