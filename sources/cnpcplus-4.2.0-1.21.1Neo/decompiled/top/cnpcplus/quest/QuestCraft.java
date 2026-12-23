package top.cnpcplus.quest;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import noppes.npcs.api.CustomNPCsException;
import noppes.npcs.api.handler.data.IQuestObjective;
import noppes.npcs.controllers.data.PlayerData;
import noppes.npcs.controllers.data.QuestData;
import noppes.npcs.quests.QuestItem;

public final class QuestCraft extends QuestItem {
   public final int[] required = new int[9];
   public final String[] stations = new String[9];
   public final String[] recipeIds = new String[9];
   public final String[] recipeNames = new String[9];
   public final ItemStack[] outputs = new ItemStack[9];

   public QuestCraft() {
      Arrays.fill(this.required, 1);
      Arrays.fill(this.stations, "");
      Arrays.fill(this.recipeIds, "");
      Arrays.fill(this.recipeNames, "");
      Arrays.fill(this.outputs, ItemStack.EMPTY);
   }

   public boolean configured(int slot) {
      return slot >= 0
         && slot < 9
         && CraftStation.byKey(this.stations[slot]) != null
         && !this.recipeIds[slot].isEmpty()
         && !this.outputs[slot].isEmpty()
         && this.required[slot] > 0;
   }

   public void setRecipe(int slot, String station, String recipeId, String name, ItemStack output) {
      if (slot >= 0 && slot < 9 && CraftStation.byKey(station) != null && recipeId != null && !recipeId.isBlank()) {
         this.stations[slot] = station;
         this.recipeIds[slot] = recipeId;
         this.recipeNames[slot] = name == null ? "" : name;
         this.outputs[slot] = output == null ? ItemStack.EMPTY : output.copy();
      }
   }

   public void clearRecipe(int slot) {
      if (slot >= 0 && slot < 9) {
         this.stations[slot] = "";
         this.recipeIds[slot] = "";
         this.recipeNames[slot] = "";
         this.outputs[slot] = ItemStack.EMPTY;
      }
   }

   public String recipeName(int slot) {
      return this.recipeNames[slot].isBlank() ? this.recipeIds[slot] : this.recipeNames[slot];
   }

   public static boolean matchesRecipe(String expectedStation, String expectedId, String actualStation, String actualId) {
      return expectedStation != null && expectedStation.equals(actualStation) && expectedId != null && expectedId.equals(actualId);
   }

   public static QuestCraft.RecipeReference furnaceRecipe(String id) {
      if (id == null) {
         return null;
      }

      String[][] prefixes = new String[][]{{"cnpcplus:smelting/", "furnace"}, {"cnpcplus:blasting/", "blast_furnace"}, {"cnpcplus:smoking/", "smoker"}};

      for (String[] prefix : prefixes) {
         if (id.startsWith(prefix[0])) {
            String recipeId = id.substring(prefix[0].length());
            return recipeId.matches("\\d+") ? new QuestCraft.RecipeReference(prefix[1], recipeId) : null;
         }
      }

      return null;
   }

   public static boolean isWorkbenchGrid(int size) {
      return size == 9;
   }

   public static int takeBrewRecipe(int[] recipes, long[] batches, int slot, boolean outputEmpty) {
      if (slot >= 0 && slot < recipes.length && slot < batches.length && recipes[slot] >= 0 && batches[slot] >= 0L) {
         int recipe = recipes[slot];
         if (outputEmpty) {
            recipes[slot] = -1;
            batches[slot] = -1L;
         }

         return recipe;
      } else {
         return -1;
      }
   }

   public int[] progress(QuestData data) {
      return data.extraData.getIntArray("CNPCPlusCraftProgress");
   }

   public void addProgress(QuestData data, int slot, int amount) {
      int[] values = Arrays.copyOf(this.progress(data), 9);
      values[slot] = capProgress(values[slot], this.required[slot], amount);
      data.extraData.putIntArray("CNPCPlusCraftProgress", values);
   }

   public static int capProgress(int current, int required, int amount) {
      return (int)Math.min(Math.max(0, required), Math.max(0L, current) + Math.max(0L, amount));
   }

   public static int producedItems(int completions, int outputPerCompletion) {
      return completions > 0 && outputPerCompletion > 0 ? (int)Math.min(2147483647L, (long)completions * outputPerCompletion) : 0;
   }

   public static ItemStack previewStack(ItemStack stack, int count) {
      ItemStack preview = stack.copy();
      if (!preview.isEmpty()) {
         preview.setCount(Math.max(1, count));
      }

      return preview;
   }

   public void readAdditionalSaveData(Provider registries, CompoundTag tag) {
      super.readAdditionalSaveData(registries, tag);
      Arrays.fill(this.required, 1);
      Arrays.fill(this.stations, "");
      Arrays.fill(this.recipeIds, "");
      Arrays.fill(this.recipeNames, "");
      Arrays.fill(this.outputs, ItemStack.EMPTY);
      ListTag list = tag.getList("CNPCPlusCraftRecipes", 10);

      for (int i = 0; i < list.size(); i++) {
         CompoundTag row = list.getCompound(i);
         int slot = row.getInt("Slot");
         if (slot >= 0 && slot < 9) {
            String station = row.getString("Station");
            String recipeId = row.getString("RecipeId");
            if (CraftStation.byKey(station) != null && !recipeId.isBlank()) {
               this.required[slot] = Math.max(1, row.getInt("Required"));
               this.setRecipe(slot, station, recipeId, row.getString("Name"), ItemStack.parseOptional(registries, row.getCompound("Output")));
            }
         }
      }
   }

   public void addAdditionalSaveData(Provider registries, CompoundTag tag) {
      super.addAdditionalSaveData(registries, tag);
      ListTag list = new ListTag();

      for (int i = 0; i < 9; i++) {
         if (this.configured(i)) {
            CompoundTag row = new CompoundTag();
            row.putInt("Slot", i);
            row.putInt("Required", this.required[i]);
            row.putString("Station", this.stations[i]);
            row.putString("RecipeId", this.recipeIds[i]);
            row.putString("Name", this.recipeNames[i]);
            row.put("Output", this.outputs[i].save(registries));
            list.add(row);
         }
      }

      tag.put("CNPCPlusCraftRecipes", list);
   }

   public boolean isCompleted(Player player) {
      QuestData data = (QuestData)PlayerData.get(player).questData.activeQuests.get(this.questId);
      if (data == null) {
         return false;
      }

      int[] values = this.progress(data);
      boolean any = false;

      for (int i = 0; i < 9; i++) {
         if (this.configured(i)) {
            any = true;
            if ((i < values.length ? values[i] : 0) < this.required[i]) {
               return false;
            }
         }
      }

      return any;
   }

   public void handleComplete(Player player) {
   }

   public IQuestObjective[] getObjectives(Player player) {
      List<IQuestObjective> result = new ArrayList<>();

      for (int i = 0; i < 9; i++) {
         if (this.configured(i)) {
            result.add(new QuestCraft.CraftObjective(player, i));
         }
      }

      return result.toArray(IQuestObjective[]::new);
   }

   private final class CraftObjective implements IQuestObjective {
      private final Player player;
      private final int slot;

      private CraftObjective(Player player, int slot) {
         this.player = player;
         this.slot = slot;
      }

      private int current() {
         QuestData data = (QuestData)PlayerData.get(this.player).questData.activeQuests.get(QuestCraft.this.questId);
         int[] values = data == null ? new int[0] : QuestCraft.this.progress(data);
         return this.slot < values.length ? values[this.slot] : 0;
      }

      public int getProgress() {
         return this.current();
      }

      public void setProgress(int value) {
         if (value >= 0 && value <= QuestCraft.this.required[this.slot]) {
            QuestData data = (QuestData)PlayerData.get(this.player).questData.activeQuests.get(QuestCraft.this.questId);
            if (data != null) {
               int[] values = Arrays.copyOf(QuestCraft.this.progress(data), 9);
               if (values[this.slot] != value) {
                  values[this.slot] = value;
                  data.extraData.putIntArray("CNPCPlusCraftProgress", values);
                  PlayerData.get(this.player).questData.checkQuestCompletion(this.player, 6);
                  PlayerData.get(this.player).updateClient = true;
               }
            }
         } else {
            throw new CustomNPCsException("Progress has to be between 0 and " + QuestCraft.this.required[this.slot], new Object[0]);
         }
      }

      public int getMaxProgress() {
         return QuestCraft.this.required[this.slot];
      }

      public boolean isCompleted() {
         return this.current() >= QuestCraft.this.required[this.slot];
      }

      public String getText() {
         return this.getMCText().getString();
      }

      public Component getMCText() {
         CraftStation station = CraftStation.byKey(QuestCraft.this.stations[this.slot]);
         return station == null
            ? Component.translatable("cnpcplus.quest.craft.unset")
            : Component.translatable(
               "cnpcplus.quest.craft.objective",
               new Object[]{
                  Component.translatable(station.translationKey),
                  QuestCraft.this.outputs[this.slot].getHoverName(),
                  this.current(),
                  QuestCraft.this.required[this.slot]
               }
            );
      }
   }

   public record RecipeReference(String station, String id) {
   }
}
