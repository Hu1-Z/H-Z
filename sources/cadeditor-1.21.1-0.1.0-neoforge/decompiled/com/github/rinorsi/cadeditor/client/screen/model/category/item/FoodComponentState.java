package com.github.rinorsi.cadeditor.client.screen.model.category.item;

import com.github.rinorsi.cadeditor.client.debug.DebugLog;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.food.FoodProperties.PossibleEffect;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class FoodComponentState {
   private static final Logger LOGGER = LogManager.getLogger();
   private boolean enabled;
   private boolean hasEverBeenEnabled;
   private int nutrition = 4;
   private float saturation = 0.3F;
   private boolean alwaysEat;
   private float eatSeconds = 1.6F;
   private String usingConvertsToId = "";
   private Optional<ItemStack> originalUsingConvertsTo = Optional.empty();
   private Optional<ItemStack> customUsingConvertsTo = Optional.empty();
   private List<PossibleEffect> effects = new ArrayList<>();

   public void loadFrom(ItemStack stack) {
      FoodProperties properties = (FoodProperties)stack.get(DataComponents.FOOD);
      if (properties != null) {
         this.hasEverBeenEnabled = true;
         this.setEnabled(true);
         this.nutrition = properties.nutrition();
         this.saturation = properties.saturation();
         this.alwaysEat = properties.canAlwaysEat();
         this.eatSeconds = properties.eatSeconds();
         this.originalUsingConvertsTo = properties.usingConvertsTo().map(this::prepareConvertStack);
         this.customUsingConvertsTo = this.originalUsingConvertsTo.map(ItemStack::copy);
         this.usingConvertsToId = this.originalUsingConvertsTo
            .<Item>map(ItemStack::getItem)
            .map(item -> BuiltInRegistries.ITEM.getKey(item).toString())
            .orElse("");
         this.effects = new ArrayList<>(properties.effects());
         DebugLog.infoKey(
            "cadeditor.debug.food.loaded",
            this.describeStack(stack),
            this.usingConvertsToId,
            this.originalUsingConvertsTo.map(this::describeStack).orElse("<empty>")
         );
      } else {
         this.hasEverBeenEnabled = false;
         this.setEnabled(false);
         this.nutrition = 4;
         this.saturation = 0.3F;
         this.alwaysEat = false;
         this.eatSeconds = 1.6F;
         this.originalUsingConvertsTo = Optional.empty();
         this.usingConvertsToId = "";
         this.customUsingConvertsTo = Optional.empty();
         this.effects = new ArrayList<>();
         DebugLog.infoKey("cadeditor.debug.food.missing", this.describeStack(stack));
      }
   }

   public boolean isEnabled() {
      return this.enabled;
   }

   public void setEnabled(boolean enabled) {
      this.enabled = enabled;
      if (enabled) {
         this.hasEverBeenEnabled = true;
      }
   }

   public int getNutrition() {
      return this.nutrition;
   }

   public void setNutrition(int nutrition) {
      this.nutrition = Math.max(0, nutrition);
   }

   public float getSaturation() {
      return this.saturation;
   }

   public void setSaturation(float saturation) {
      this.saturation = Math.max(0.0F, saturation);
   }

   public boolean isAlwaysEat() {
      return this.alwaysEat;
   }

   public void setAlwaysEat(boolean alwaysEat) {
      this.alwaysEat = alwaysEat;
   }

   public float getEatSeconds() {
      return this.eatSeconds;
   }

   public void setEatSeconds(float eatSeconds) {
      this.eatSeconds = Math.max(0.1F, eatSeconds);
   }

   public String getUsingConvertsToId() {
      return this.usingConvertsToId;
   }

   public void setUsingConvertsToId(String usingConvertsToId) {
      this.usingConvertsToId = usingConvertsToId == null ? "" : usingConvertsToId.trim();
      if (this.usingConvertsToId.isBlank()) {
         this.customUsingConvertsTo = Optional.empty();
         this.originalUsingConvertsTo = Optional.empty();
      } else {
         this.customUsingConvertsTo = this.filterStackById(this.customUsingConvertsTo, this.usingConvertsToId);
         this.originalUsingConvertsTo = this.filterStackById(this.originalUsingConvertsTo, this.usingConvertsToId);
      }
   }

   public void prepareForInitialEnable(ItemStack stack) {
      if (!this.hasEverBeenEnabled) {
         this.setNutrition(0);
         this.setSaturation(0.0F);
         this.setAlwaysEat(true);
         this.setEatSeconds(1.6F);
         this.usingConvertsToId = "";
         this.originalUsingConvertsTo = Optional.empty();
         this.customUsingConvertsTo = Optional.empty();
         DebugLog.infoKey("cadeditor.debug.food.prepared", this.describeStack(stack));
      }
   }

   public List<PossibleEffect> getEffects() {
      return List.copyOf(this.effects);
   }

   public void setEffects(List<PossibleEffect> newEffects) {
      this.effects = new ArrayList<>(newEffects);
   }

   public Optional<ItemStack> resolveUsingConvertsTo() {
      if (this.usingConvertsToId.isBlank()) {
         DebugLog.infoKey("cadeditor.debug.food.convert_blank");
         return Optional.empty();
      }

      ResourceLocation rl = ResourceLocation.tryParse(this.usingConvertsToId);
      if (rl == null) {
         LOGGER.warn("Failed to parse using_converts_to id '{}'", this.usingConvertsToId);
         return Optional.empty();
      }

      Item item = (Item)BuiltInRegistries.ITEM.getOptional(rl).orElse(null);
      if (item == null) {
         LOGGER.warn("Unknown using_converts_to item id '{}'", this.usingConvertsToId);
         return Optional.empty();
      }

      Optional<ItemStack> customized = this.customUsingConvertsTo
         .filter(stack -> BuiltInRegistries.ITEM.getKey(stack.getItem()).equals(rl))
         .map(ItemStack::copy);
      if (customized.isPresent()) {
         DebugLog.infoKey("cadeditor.debug.food.convert_reuse", this.describeStack(customized.get()));
         return customized;
      }

      Optional<ItemStack> preserved = this.originalUsingConvertsTo
         .filter(stack -> BuiltInRegistries.ITEM.getKey(stack.getItem()).equals(rl))
         .map(ItemStack::copy);
      if (preserved.isPresent()) {
         DebugLog.infoKey("cadeditor.debug.food.convert_reuse", this.describeStack(preserved.get()));
         return preserved;
      }

      ItemStack result = item.getDefaultInstance();
      if (result.isEmpty()) {
         result = new ItemStack(item);
      }

      ItemStack prepared = this.prepareConvertStack(result);
      DebugLog.infoKey("cadeditor.debug.food.convert_new", this.usingConvertsToId, this.describeStack(prepared));
      return Optional.of(prepared);
   }

   public List<PossibleEffect> copyEffectsForComponent() {
      return this.effects.isEmpty() ? List.of() : List.copyOf(this.effects);
   }

   public void updateOriginalUsingConvertsTo(Optional<ItemStack> stack) {
      this.originalUsingConvertsTo = stack.filter(s -> !s.isEmpty()).map(this::prepareConvertStack);
      DebugLog.infoKey("cadeditor.debug.food.convert_update", this.originalUsingConvertsTo.map(this::describeStack).orElse("<empty>"));
   }

   public Optional<ItemStack> getUsingConvertsToPreview() {
      return this.customUsingConvertsTo
         .filter(stack -> !stack.isEmpty())
         .or(() -> this.originalUsingConvertsTo.filter(stack -> !stack.isEmpty()))
         .map(ItemStack::copy);
   }

   public Optional<ItemStack> getUsingConvertsToEditorStack() {
      return this.customUsingConvertsTo
         .filter(stack -> !stack.isEmpty())
         .or(() -> this.originalUsingConvertsTo.filter(stack -> !stack.isEmpty()))
         .map(this::prepareConvertStack)
         .map(ItemStack::copy);
   }

   public void useCustomUsingConvertsTo(ItemStack stack) {
      if (stack != null && !stack.isEmpty()) {
         ItemStack sanitized = this.prepareConvertStack(stack);
         this.customUsingConvertsTo = Optional.of(sanitized);
         ResourceLocation id = BuiltInRegistries.ITEM.getKey(sanitized.getItem());
         if (id != null) {
            this.usingConvertsToId = id.toString();
         } else {
            this.usingConvertsToId = "";
         }

         this.originalUsingConvertsTo = this.filterStackById(this.originalUsingConvertsTo, this.usingConvertsToId);
      } else {
         this.customUsingConvertsTo = Optional.empty();
         this.setUsingConvertsToId("");
      }
   }

   private ItemStack prepareConvertStack(ItemStack source) {
      if (source.isEmpty()) {
         return ItemStack.EMPTY;
      }

      ItemStack sanitized = source.copy();
      int count = Math.max(1, Math.min(64, sanitized.getCount()));
      sanitized.setCount(count);
      DebugLog.infoKey("cadeditor.debug.food.convert_sanitize", this.describeStack(sanitized));
      return sanitized;
   }

   private Optional<ItemStack> filterStackById(Optional<ItemStack> stack, String id) {
      return stack.isEmpty() ? Optional.empty() : stack.filter(s -> BuiltInRegistries.ITEM.getKey(s.getItem()).toString().equals(id));
   }

   private String describeStack(ItemStack stack) {
      if (stack.isEmpty()) {
         return "<empty>";
      }

      ResourceLocation id = BuiltInRegistries.ITEM.getKey(stack.getItem());
      StringBuilder builder = new StringBuilder(id.toString());
      builder.append(" x").append(stack.getCount());
      Component name = (Component)stack.get(DataComponents.CUSTOM_NAME);
      if (name != null) {
         builder.append(" name=\"").append(name.getString()).append("\"");
      }

      if (stack.get(DataComponents.FOOD) != null) {
         builder.append(" [has food]");
      }

      return builder.toString();
   }
}
