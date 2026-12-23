package bin.cnpcplus.craftingview;

import bin.cnpcplus.recipe.RecipeCarpentryOffsetAccessor;
import bin.cnpcplus.recipe.id.RecipeIds;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import noppes.npcs.controllers.data.RecipeCarpentry;
import top.cnpcplus.client.gui.SubGuiQuestSettings;

public final class RecipeAccess {
   private static ClientPacketListener connection;
   private static final Map<ResourceLocation, RecipeCarpentry> globalRecipes = new HashMap<>();
   private static final Map<ResourceLocation, RecipeCarpentry> anvilRecipes = new HashMap<>();
   private static final Map<ResourceLocation, RecipeCarpentry> pendingGlobal = new HashMap<>();
   private static final Map<ResourceLocation, RecipeCarpentry> pendingAnvil = new HashMap<>();

   private RecipeAccess() {
   }

   private static void checkConnection() {
      ClientPacketListener current = Minecraft.getInstance().getConnection();
      if (connection != current) {
         connection = current;
         globalRecipes.clear();
         anvilRecipes.clear();
         pendingGlobal.clear();
         pendingAnvil.clear();
      }
   }

   public static void acceptList(int type, CompoundTag data, boolean end) {
      checkConnection();
      Map<ResourceLocation, RecipeCarpentry> pending = type == 6 ? pendingGlobal : pendingAnvil;
      ListTag list = data.getList("Data", 10);

      for (int i = 0; i < list.size(); i++) {
         CompoundTag tag = list.getCompound(i);
         int syncId = tag.getInt("CnpcPlusSyncId");
         if (syncId > 0) {
            RecipeCarpentry recipe = RecipeCarpentry.load(tag, connection.registryAccess());
            recipe.isGlobal = type == 6;
            pending.put(RecipeIds.INSTANCE.locationOf(syncId), recipe);
         }
      }

      if (end) {
         Map<ResourceLocation, RecipeCarpentry> recipes = type == 6 ? globalRecipes : anvilRecipes;
         recipes.clear();
         recipes.putAll(pending);
         pending.clear();
         SubGuiQuestSettings.refreshCraftRecipes();
      }
   }

   public static void acceptUpdate(ResourceLocation id, CompoundTag data) {
      checkConnection();
      globalRecipes.remove(id);
      anvilRecipes.remove(id);
      if (!data.isEmpty()) {
         RecipeCarpentry recipe = RecipeCarpentry.load(data, connection.registryAccess());
         (recipe.isGlobal ? globalRecipes : anvilRecipes).put(id, recipe);
      }

      SubGuiQuestSettings.refreshCraftRecipes();
   }

   private static boolean isAvailable(RecipeCarpentry r) {
      try {
         Player player = Minecraft.getInstance().player;
         return player != null && r.availability != null ? r.availability.isAvailable(player) : true;
      } catch (Throwable t) {
         return true;
      }
   }

   public static List<RecipeView> getAnvilRecipes() {
      return getAnvilRecipes(false);
   }

   public static List<RecipeView> getAnvilRecipes(boolean includeUnavailable) {
      List<RecipeView> list = new ArrayList<>();
      checkConnection();

      for (Entry<ResourceLocation, RecipeCarpentry> e : anvilRecipes.entrySet()) {
         RecipeCarpentry r = e.getValue();
         if (r != null && r.getResult() != null && !r.getResult().isEmpty() && (includeUnavailable || isAvailable(r))) {
            RecipeCarpentryOffsetAccessor off = (RecipeCarpentryOffsetAccessor)r;
            int ox = off.cnpcplusHasSavedOffset() ? off.cnpcplusGetOffsetX() : 0;
            int oy = off.cnpcplusHasSavedOffset() ? off.cnpcplusGetOffsetY() : 0;
            list.add(new RecipeView(e.getKey(), r, ox, oy));
         }
      }

      return list;
   }

   public static List<RecipeView> getGlobalRecipes() {
      return getGlobalRecipes(false);
   }

   public static List<RecipeView> getGlobalRecipes(boolean includeUnavailable) {
      List<RecipeView> list = new ArrayList<>();
      checkConnection();

      for (Entry<ResourceLocation, RecipeCarpentry> e : globalRecipes.entrySet()) {
         RecipeCarpentry r = e.getValue();
         if (r != null && r.isGlobal && r.getResult() != null && !r.getResult().isEmpty() && (includeUnavailable || isAvailable(r))) {
            RecipeCarpentryOffsetAccessor off = (RecipeCarpentryOffsetAccessor)r;
            int ox = off.cnpcplusHasSavedOffset() ? off.cnpcplusGetOffsetX() : 0;
            int oy = off.cnpcplusHasSavedOffset() ? off.cnpcplusGetOffsetY() : 0;
            list.add(new RecipeView(e.getKey(), r, ox, oy));
         }
      }

      return list;
   }

   public static RecipeCarpentry getAnvil(ResourceLocation id) {
      checkConnection();
      return anvilRecipes.get(id);
   }

   public static RecipeCarpentry getGlobal(ResourceLocation id) {
      checkConnection();
      return globalRecipes.get(id);
   }
}
