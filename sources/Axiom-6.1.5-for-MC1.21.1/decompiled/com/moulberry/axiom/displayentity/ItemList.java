package com.moulberry.axiom.displayentity;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import com.moulberry.axiom.Axiom;
import com.moulberry.axiom.collections.JoinedList;
import com.moulberry.axiom.i18n.AxiomI18n;
import com.moulberry.axiom.utils.ItemStackDataHelper;
import java.io.BufferedReader;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import net.fabricmc.fabric.api.event.lifecycle.v1.CommonLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.CommonLifecycleEvents.TagsLoaded;
import net.minecraft.class_124;
import net.minecraft.class_1799;
import net.minecraft.class_2561;
import net.minecraft.class_2583;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_3298;
import net.minecraft.class_3300;
import net.minecraft.class_3518;
import net.minecraft.class_4590;
import net.minecraft.class_746;
import net.minecraft.class_7706;
import net.minecraft.class_7923;
import net.minecraft.class_8104;
import org.jetbrains.annotations.Nullable;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public class ItemList {
   public static ItemList INSTANCE = new ItemList();
   public List<ItemList.Entry> customEntriesDefinedByPacket = new ArrayList<>();
   private String lastSearch = "";
   private boolean lastOnlyCustomModels = false;
   private List<ItemList.Entry> searchedItems;
   private final List<ItemList.Entry> itemsStartsWith = new ArrayList<>();
   private final List<ItemList.Entry> itemsContains = new ArrayList<>();
   private List<ItemList.Entry> itemsAll;
   private List<ItemList.Entry> itemsAllLengthSorted;
   private List<ItemList.Entry> itemsCustom;
   private List<ItemList.Entry> itemsCustomLengthSorted;
   private boolean isDirty = false;

   private ItemList() {
      this.searchedItems = this.itemsAll = List.of();
      this.itemsAllLengthSorted = List.of();
      CommonLifecycleEvents.TAGS_LOADED.register((TagsLoaded)(registries, client) -> {
         if (client) {
            this.isDirty = true;
         }
      });
   }

   public void markDirty() {
      this.isDirty = true;
   }

   private void reload() {
      this.isDirty = false;
      ArrayList<ItemList.Entry> itemsAll = new ArrayList<>();
      ArrayList<ItemList.Entry> itemsCustom = new ArrayList<>();
      ArrayList<ItemList.Entry> itemsCustomImportant = new ArrayList<>();
      class_746 player = class_310.method_1551().field_1724;
      if (player != null) {
         class_7706.method_47330(
            player.field_3944.method_45735(),
            player.method_7338() && (Boolean)class_310.method_1551().field_1690.method_47395().method_41753(),
            player.method_37908().method_30349()
         );
      }

      class_3300 resourceManager = class_310.method_1551().method_1478();
      Vector3f defaultTranslation = new Vector3f();
      Quaternionf defaultLeftRotation = new Quaternionf();
      Vector3f defaultScale = new Vector3f(1.0F, 1.0F, 1.0F);
      Quaternionf defaultRightRotation = new Quaternionf();
      HashSet<String> registeredModels = new HashSet<>();
      boolean loggedError = false;

      for (class_1799 stack : class_7706.method_47344().method_45414()) {
         if (!stack.method_7960()) {
            class_2960 location = class_7923.field_41178.method_10221(stack.method_7909());
            String name = AxiomI18n.get(stack.method_7909().method_7876());
            ItemList.Entry defaultItemEntry = new ItemList.Entry(stack, location, createSearchKey(name), null, null);
            itemsAll.add(defaultItemEntry);
            List<class_3298> resourceStack = resourceManager.method_14489(
               class_2960.method_60655(location.method_12836(), "models/item/" + location.method_12832() + ".json")
            );
            Gson gson = new Gson();

            for (class_3298 resource : resourceStack) {
               try (BufferedReader bufferedReader = resource.method_43039()) {
                  JsonObject object = (JsonObject)class_3518.method_15276(gson, bufferedReader, JsonObject.class);
                  registerAdditionalCustomModelsLegacy(
                     stack,
                     object,
                     registeredModels,
                     defaultTranslation,
                     defaultLeftRotation,
                     defaultScale,
                     defaultRightRotation,
                     location,
                     itemsCustomImportant,
                     itemsCustom
                  );
               } catch (Exception e) {
                  if (!loggedError) {
                     Axiom.LOGGER.error("Error finding custom model data in resourcepack", e);
                     loggedError = true;
                  }
               }
            }
         }
      }

      itemsCustom.addAll(0, itemsCustomImportant);
      itemsCustom.addAll(0, this.customEntriesDefinedByPacket);
      itemsAll.addAll(0, itemsCustom);
      this.searchedItems = this.itemsAll = Collections.unmodifiableList(itemsAll);
      this.itemsCustom = Collections.unmodifiableList(itemsCustom);
      ArrayList<ItemList.Entry> itemsAllLengthSorted = new ArrayList<>(itemsAll);
      itemsAllLengthSorted.sort(Comparator.comparingInt(entry -> entry.location.method_12832().length()));
      this.itemsAllLengthSorted = Collections.unmodifiableList(itemsAllLengthSorted);
      ArrayList<ItemList.Entry> itemsCustomLengthSorted = new ArrayList<>(itemsCustom);
      itemsCustomLengthSorted.sort(Comparator.comparingInt(entry -> entry.location.method_12832().length()));
      this.itemsCustomLengthSorted = Collections.unmodifiableList(itemsCustomLengthSorted);
      this.lastSearch = "";
      this.lastOnlyCustomModels = false;
   }

   private static void registerAdditionalCustomModelsLegacy(
      class_1799 stack,
      JsonObject object,
      HashSet<String> registeredModels,
      Vector3f defaultTranslation,
      Quaternionf defaultLeftRotation,
      Vector3f defaultScale,
      Quaternionf defaultRightRotation,
      class_2960 location,
      ArrayList<ItemList.Entry> itemsCustomImportant,
      ArrayList<ItemList.Entry> itemsCustom
   ) {
      JsonArray overrides = object.getAsJsonArray("overrides");
      if (overrides != null) {
         for (JsonElement override : overrides) {
            try {
               JsonObject overrideObj = override.getAsJsonObject();
               JsonObject predicate = overrideObj.getAsJsonObject("predicate");
               JsonElement customModelData = predicate.get("custom_model_data");
               if (customModelData != null) {
                  int customModelDataInt = customModelData.getAsInt();
                  class_1799 customStack = stack.method_7972();
                  String model = overrideObj.get("model").getAsString();
                  if (!(overrideObj.get("axiom:hide") instanceof JsonPrimitive jsonPrimitive && jsonPrimitive.getAsBoolean()) && registeredModels.add(model)) {
                     ItemStackDataHelper.setCustomModelData(customStack, customModelDataInt);
                     ItemStackDataHelper.setHoverName(
                        customStack, class_2561.method_43470(model).method_10862(class_2583.field_24360.method_10978(false).method_10977(class_124.field_1054))
                     );
                     class_4590 defaultItemDisplayTransformation = null;
                     if (overrideObj.get("axiom:default_transform") instanceof JsonObject defaultTransform) {
                        Vector3f translation = defaultTranslation;
                        Quaternionf leftRotation = defaultLeftRotation;
                        Vector3f scale = defaultScale;
                        Quaternionf rightRotation = defaultRightRotation;
                        if (defaultTransform.get("translation") instanceof JsonArray jsonArray && jsonArray.size() == 3) {
                           translation = new Vector3f(jsonArray.get(0).getAsFloat(), jsonArray.get(1).getAsFloat(), jsonArray.get(2).getAsFloat());
                        }

                        if (defaultTransform.get("left_rotation") instanceof JsonArray jsonArray && jsonArray.size() == 4) {
                           leftRotation = new Quaternionf(
                              jsonArray.get(0).getAsFloat(), jsonArray.get(1).getAsFloat(), jsonArray.get(2).getAsFloat(), jsonArray.get(3).getAsFloat()
                           );
                        }

                        if (defaultTransform.get("scale") instanceof JsonArray jsonArray && jsonArray.size() == 3) {
                           scale = new Vector3f(jsonArray.get(0).getAsFloat(), jsonArray.get(1).getAsFloat(), jsonArray.get(2).getAsFloat());
                        }

                        if (defaultTransform.get("right_rotation") instanceof JsonArray jsonArray && jsonArray.size() == 4) {
                           rightRotation = new Quaternionf(
                              jsonArray.get(0).getAsFloat(), jsonArray.get(1).getAsFloat(), jsonArray.get(2).getAsFloat(), jsonArray.get(3).getAsFloat()
                           );
                        }

                        defaultItemDisplayTransformation = new class_4590(
                           new Vector3f(translation), new Quaternionf(leftRotation), new Vector3f(scale), new Quaternionf(rightRotation)
                        );
                     }

                     class_8104 defaultItemDisplayBrightness = null;
                     if (overrideObj.get("axiom:default_brightness") instanceof JsonObject jsonObject) {
                        defaultItemDisplayBrightness = new class_8104(jsonObject.get("block").getAsInt(), jsonObject.get("sky").getAsInt());
                     }

                     String searchKey = createSearchKey(model);
                     if (searchKey.isEmpty()) {
                        searchKey = createSearchKey(AxiomI18n.get(stack.method_7909().method_7876()));
                     }

                     ItemList.Entry entry = new ItemList.Entry(customStack, location, searchKey, defaultItemDisplayTransformation, defaultItemDisplayBrightness);
                     if (overrideObj.get("axiom:important") instanceof JsonPrimitive jsonPrimitive && jsonPrimitive.getAsBoolean()) {
                        itemsCustomImportant.add(entry);
                     } else {
                        itemsCustom.add(entry);
                     }
                  }
               }
            } catch (Exception var27) {
            }
         }
      }
   }

   public static String createSearchKey(String string) {
      StringBuilder searchKey = new StringBuilder();

      for (char c : string.toLowerCase(Locale.ROOT).toCharArray()) {
         if (!Character.isWhitespace(c)) {
            searchKey.append(c);
         }
      }

      return searchKey.toString();
   }

   public void search(String search, boolean onlyCustomModels) {
      if (this.isDirty) {
         this.reload();
      }

      search = createSearchKey(search);
      if (!search.equals(this.lastSearch) || this.lastOnlyCustomModels != onlyCustomModels) {
         if (search.isBlank()) {
            if (onlyCustomModels) {
               this.searchedItems = this.itemsCustom;
            } else {
               this.searchedItems = this.itemsAll;
            }

            this.lastOnlyCustomModels = onlyCustomModels;
            this.lastSearch = search;
         } else {
            if (this.searchedItems instanceof JoinedList && search.startsWith(this.lastSearch) && this.lastOnlyCustomModels == onlyCustomModels) {
               String searchF = search;
               this.itemsContains.removeIf(entryx -> !entryx.searchKey.contains(searchF));
               this.itemsStartsWith.removeIf(entryx -> {
                  if (entryx.searchKey.startsWith(searchF)) {
                     return false;
                  }

                  if (entryx.searchKey.contains(searchF)) {
                     this.itemsContains.add(entryx);
                  }

                  return true;
               });
            } else {
               this.itemsStartsWith.clear();
               this.itemsContains.clear();

               for (ItemList.Entry entry : onlyCustomModels ? this.itemsCustomLengthSorted : this.itemsAllLengthSorted) {
                  if (entry.searchKey.startsWith(search)) {
                     this.itemsStartsWith.add(entry);
                  } else if (entry.searchKey.contains(search)) {
                     this.itemsContains.add(entry);
                  }
               }

               this.searchedItems = new JoinedList<>(this.itemsStartsWith, this.itemsContains);
            }

            this.lastSearch = search;
            this.lastOnlyCustomModels = onlyCustomModels;
         }
      }
   }

   public String getLastSearch() {
      return this.lastSearch;
   }

   public List<ItemList.Entry> getItems() {
      if (this.isDirty) {
         this.reload();
      }

      return this.searchedItems;
   }

   public record Entry(
      class_1799 itemStack,
      class_2960 location,
      String searchKey,
      @Nullable class_4590 defaultItemDisplayTransformation,
      @Nullable class_8104 defaultItemDisplayBrightness
   ) {
   }
}
