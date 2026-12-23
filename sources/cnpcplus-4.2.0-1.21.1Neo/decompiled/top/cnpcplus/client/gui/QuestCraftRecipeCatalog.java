package top.cnpcplus.client.gui;

import bin.cnpcplus.craftingview.RecipeAccess;
import bin.cnpcplus.craftingview.RecipeView;
import bin.cnpcplus.craftingview.network.PacketCarpentryRequestList;
import bin.cnpcplus.smelting.SmeltingClientData;
import bin.cnpcplus.smelting.network.PacketSmeltingAction;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;
import top.cnpcplus.anvil.client.AnvilClientData;
import top.cnpcplus.anvil.network.PacketAnvilRequestList;
import top.cnpcplus.drop.client.DropClientData;
import top.cnpcplus.drop.network.PacketDropRequestList;
import top.cnpcplus.smithing.client.SmithingClientData;
import top.cnpcplus.smithing.network.PacketSmithingRequestList;
import top.cnpcplus.station.StationPacket;
import top.cnpcplus.station.StationRecipe;
import top.cnpcplus.station.StationRecipes;

final class QuestCraftRecipeCatalog {
   private QuestCraftRecipeCatalog() {
   }

   static void requestMissingLists() {
      if (Minecraft.getInstance().getConnection() != null) {
         if (RecipeAccess.getGlobalRecipes(true).isEmpty()) {
            PacketDistributor.sendToServer(new PacketCarpentryRequestList(true), new CustomPacketPayload[0]);
         }

         if (RecipeAccess.getAnvilRecipes(true).isEmpty()) {
            PacketDistributor.sendToServer(new PacketCarpentryRequestList(false), new CustomPacketPayload[0]);
         }

         if (AnvilClientData.get().isEmpty()) {
            PacketDistributor.sendToServer(new PacketAnvilRequestList(), new CustomPacketPayload[0]);
         }

         if (SmithingClientData.get().isEmpty()) {
            PacketDistributor.sendToServer(new PacketSmithingRequestList(), new CustomPacketPayload[0]);
         }

         if (DropClientData.get().isEmpty()) {
            PacketDistributor.sendToServer(new PacketDropRequestList(), new CustomPacketPayload[0]);
         }

         if (SmeltingClientData.get().isEmpty()) {
            PacketDistributor.sendToServer(new PacketSmeltingAction(3, -1, "", 200.0F, 0.0F, false, false, false, false), new CustomPacketPayload[0]);
         }

         for (int kind = 0; kind < StationRecipes.KINDS.length; kind++) {
            if (!StationRecipes.CLIENT.containsKey(kind)) {
               PacketDistributor.sendToServer(new StationPacket(5, kind, new CompoundTag()), new CustomPacketPayload[0]);
            }
         }
      }
   }

   static List<QuestCraftRecipe> recipes(String station) {
      ArrayList<QuestCraftRecipe> result = new ArrayList<>();
      switch (station) {
         case "workbench":
         case "carpentry":
            boolean global = station.equals("workbench");
            int columns = global ? 3 : 4;

            for (RecipeView recipe : global ? RecipeAccess.getGlobalRecipes(true) : RecipeAccess.getAnvilRecipes(true)) {
               ItemStack output = recipe.getRecipeOutput();
               if (output != null && !output.isEmpty()) {
                  ArrayList<ItemStack> inputs = new ArrayList<>(columns * columns);

                  for (int i = 0; i < columns * columns; i++) {
                     inputs.add(ItemStack.EMPTY);
                  }

                  for (int y = 0; y < recipe.recipeHeight; y++) {
                     for (int x = 0; x < recipe.recipeWidth; x++) {
                        int gridX = x + recipe.offsetX;
                        int gridY = y + recipe.offsetY;
                        inputs.set(gridY * columns + gridX, recipe.getCraftingItem(y * recipe.recipeWidth + x));
                     }
                  }

                  result.add(
                     new QuestCraftRecipe(
                        station,
                        recipe.id.toString(),
                        recipe.name != null && !recipe.name.isBlank() ? recipe.name : output.getHoverName().getString(),
                        output,
                        inputs,
                        columns,
                        columns
                     )
                  );
               }
            }
            break;
         case "anvil":
            AnvilClientData.get()
               .forEach(recipex -> add(result, station, Integer.toString(recipex.id), recipex.name, recipex.result, recipex.inputA, recipex.inputB));
            break;
         case "smithing":
            SmithingClientData.get()
               .forEach(
                  recipex -> add(result, station, Integer.toString(recipex.id), recipex.name, recipex.result, recipex.template, recipex.base, recipex.addition)
               );
            break;
         case "furnace":
         case "blast_furnace":
         case "smoker":
            SmeltingClientData.get()
               .forEach(
                  recipex -> {
                     boolean enabled = station.equals("furnace")
                        || station.equals("blast_furnace") && recipex.blastAllowed
                        || station.equals("smoker") && recipex.smokerAllowed;
                     if (enabled && recipex.output != null && !recipex.output.isEmpty()) {
                        result.add(
                           new QuestCraftRecipe(
                              station,
                              Integer.toString(recipex.id),
                              recipex.name != null && !recipex.name.isBlank() ? recipex.name : recipex.output.getHoverName().getString(),
                              recipex.output,
                              List.of(recipex.input, recipex.fuel),
                              1,
                              2,
                              List.of(recipex.output),
                              recipex.genericFuelAllowed
                           )
                        );
                     }
                  }
               );
            break;
         case "brewing":
            for (StationRecipe recipe : StationRecipes.CLIENT.getOrDefault(1, List.of())) {
               List<ItemStack> outputs = Arrays.asList(recipe.outputs);
               ItemStack firstOutput = outputs.stream().filter(outputx -> !outputx.isEmpty()).findFirst().orElse(ItemStack.EMPTY);
               if (!firstOutput.isEmpty()) {
                  String name = recipe.name != null && !recipe.name.isBlank() ? recipe.name : firstOutput.getHoverName().getString();
                  result.add(new QuestCraftRecipe(station, Integer.toString(recipe.id), name, outputs, Arrays.asList(recipe.inputs), 3, 2));
               }
            }
            break;
         case "grindstone":
         case "campfire":
            int kind = station.equals("grindstone") ? 0 : 2;

            for (StationRecipe recipe : StationRecipes.CLIENT.getOrDefault(kind, List.of())) {
               ItemStack output = recipe.outputs[0];
               if (!output.isEmpty()) {
                  add(result, station, Integer.toString(recipe.id), recipe.name, output, recipe.inputs);
               }
            }
            break;
         case "drop":
            DropClientData.get().forEach(recipex -> add(result, station, Integer.toString(recipex.id), recipex.name, recipex.result, recipex.inputs));
      }

      result.sort(Comparator.comparing(QuestCraftRecipe::name, String.CASE_INSENSITIVE_ORDER).thenComparing(QuestCraftRecipe::id));
      return result;
   }

   private static void add(List<QuestCraftRecipe> result, String station, String id, String name, ItemStack output, ItemStack... inputs) {
      if (output != null && !output.isEmpty()) {
         result.add(
            new QuestCraftRecipe(station, id, name != null && !name.isBlank() ? name : output.getHoverName().getString(), output, Arrays.asList(inputs))
         );
      }
   }
}
