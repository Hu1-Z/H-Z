package bin.cnpcplus.recipe.id;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.atomic.AtomicInteger;
import net.minecraft.resources.ResourceLocation;
import noppes.npcs.controllers.data.RecipeCarpentry;

public final class RecipeIds {
   public static final RecipeIds INSTANCE = new RecipeIds();
   private final Map<Integer, ResourceLocation> bySyncId = new HashMap<>();
   private final Map<ResourceLocation, Integer> byLocation = new HashMap<>();
   private final Map<String, Integer> byNameLower = new HashMap<>();
   private final Map<Integer, RecipeCarpentry> bySyncRecipe = new HashMap<>();
   private final AtomicInteger nextSyncId = new AtomicInteger(1);

   private RecipeIds() {
   }

   public void clear() {
      this.bySyncId.clear();
      this.byLocation.clear();
      this.byNameLower.clear();
      this.bySyncRecipe.clear();
      this.nextSyncId.set(1);
   }

   public ResourceLocation locationOf(int syncId) {
      return ResourceLocation.fromNamespaceAndPath("customnpcs", "recipe/id_" + syncId);
   }

   public ResourceLocation locationOf(RecipeCarpentry recipe) {
      Integer sync = this.syncIdOfRecipe(recipe);
      return sync == null ? ResourceLocation.fromNamespaceAndPath("customnpcs", "recipe/tmp_" + System.identityHashCode(recipe)) : this.locationOf(sync);
   }

   public Integer syncIdOfRecipe(RecipeCarpentry recipe) {
      if (recipe == null) {
         return null;
      }

      for (Entry<Integer, RecipeCarpentry> e : this.bySyncRecipe.entrySet()) {
         if (e.getValue() == recipe) {
            return e.getKey();
         }
      }

      return null;
   }

   public int register(RecipeCarpentry recipe) {
      Integer existing = this.syncIdOfRecipe(recipe);
      if (existing != null) {
         return this.rebind(existing, recipe);
      }

      if (recipe.name != null) {
         Integer byName = this.byNameLower.get(recipe.name.toLowerCase(Locale.ROOT));
         if (byName != null) {
            return this.rebind(byName, recipe);
         }
      }

      int syncId = this.nextSyncId.getAndIncrement();
      return this.rebind(syncId, recipe);
   }

   public int register(RecipeCarpentry recipe, int preferredSyncId) {
      if (preferredSyncId > 0) {
         this.setNextSyncFloor(preferredSyncId);
         return this.rebind(preferredSyncId, recipe);
      } else {
         return this.register(recipe);
      }
   }

   private int rebind(int syncId, RecipeCarpentry recipe) {
      RecipeCarpentry prev = this.bySyncRecipe.get(syncId);
      if (prev != null && prev.name != null) {
         this.byNameLower.remove(prev.name.toLowerCase(Locale.ROOT));
      }

      ResourceLocation oldLoc = this.bySyncId.get(syncId);
      if (oldLoc != null) {
         this.byLocation.remove(oldLoc);
      }

      ResourceLocation loc = this.locationOf(syncId);
      this.bySyncId.put(syncId, loc);
      this.byLocation.put(loc, syncId);
      this.bySyncRecipe.put(syncId, recipe);
      if (recipe.name != null) {
         this.byNameLower.put(recipe.name.toLowerCase(Locale.ROOT), syncId);
      }

      return syncId;
   }

   public void unregister(int syncId) {
      ResourceLocation loc = this.bySyncId.remove(syncId);
      RecipeCarpentry r = this.bySyncRecipe.remove(syncId);
      if (loc != null) {
         this.byLocation.remove(loc);
      }

      if (r != null && r.name != null) {
         this.byNameLower.remove(r.name.toLowerCase(Locale.ROOT));
      }
   }

   public RecipeCarpentry bySyncId(int syncId) {
      return this.bySyncRecipe.get(syncId);
   }

   public Integer syncIdByName(String name) {
      return name == null ? null : this.byNameLower.get(name.toLowerCase(Locale.ROOT));
   }

   public ResourceLocation locationBySyncId(int syncId) {
      return this.bySyncId.get(syncId);
   }

   public Map<String, Integer> scrollMapAnvil() {
      return this.scrollMap(false);
   }

   public Map<String, Integer> scrollMapGlobal() {
      return this.scrollMap(true);
   }

   private Map<String, Integer> scrollMap(boolean global) {
      Map<String, Integer> map = new HashMap<>();

      for (Entry<Integer, RecipeCarpentry> e : this.bySyncRecipe.entrySet()) {
         RecipeCarpentry r = e.getValue();
         if (r != null && r.name != null && r.isGlobal == global) {
            map.put(r.name, e.getKey());
         }
      }

      return map;
   }

   public void setNextSyncFloor(int lastId) {
      if (lastId >= this.nextSyncId.get()) {
         this.nextSyncId.set(lastId + 1);
      }
   }

   public int peekNextSyncId() {
      return this.nextSyncId.get();
   }
}
