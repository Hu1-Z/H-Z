package com.github.rinorsi.cadeditor.client.screen.model.category.item;

import com.github.rinorsi.cadeditor.client.context.ItemEditorContext;
import com.github.rinorsi.cadeditor.client.screen.model.ItemEditorModel;
import com.github.rinorsi.cadeditor.client.screen.model.entry.BooleanEntryModel;
import com.github.rinorsi.cadeditor.client.screen.model.entry.IntegerEntryModel;
import com.github.rinorsi.cadeditor.client.screen.model.entry.ItemSelectionEntryModel;
import com.github.rinorsi.cadeditor.client.screen.model.entry.item.RaritySelectionEntryModel;
import com.github.rinorsi.cadeditor.common.ModTexts;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Unit;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.component.CustomModelData;
import net.minecraft.world.item.component.Unbreakable;

public class ItemGeneralCategoryModel extends ItemEditorCategoryModel {
   private BooleanEntryModel foodToggleEntry;

   public ItemGeneralCategoryModel(ItemEditorModel editor) {
      super(ModTexts.GENERAL, editor);
   }

   @Override
   protected void setupEntries() {
      ItemStack stack = this.getParent().getContext().getItemStack();
      String currentId = BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();
      int currentCount = stack.getCount();
      int currentDamage = stack.isDamageableItem() ? stack.getDamageValue() : 0;
      boolean isUnbreakable = stack.has(DataComponents.UNBREAKABLE);
      this.getEntries().add(new ItemSelectionEntryModel(this, ModTexts.ITEM_ID, currentId, this::setItemId));
      this.getEntries().add(new IntegerEntryModel(this, ModTexts.COUNT, currentCount, this::setCount));
      this.getEntries()
         .add(new IntegerEntryModel(this, ModTexts.MAX_STACK_SIZE, this.getMaxStackSizeValue(stack), this::setMaxStackSize, value -> value >= 0 && value <= 99));
      this.getEntries().add(new IntegerEntryModel(this, ModTexts.DAMAGE, currentDamage, this::setDamage));
      this.getEntries().add(new IntegerEntryModel(this, ModTexts.MAX_DAMAGE, this.getMaxDamageValue(stack), this::setMaxDamage, value -> value >= 0));
      this.getEntries().add(new BooleanEntryModel(this, ModTexts.UNBREAKABLE, isUnbreakable, this::setUnbreakable));
      this.getEntries().add(new RaritySelectionEntryModel(this, ModTexts.gui("rarity"), this.getRarityString(stack), this::setRarity));
      this.getEntries().add(new IntegerEntryModel(this, ModTexts.gui("custom_model_data"), this.getCustomModelData(stack), this::setCustomModelData));
      this.getEntries().add(new IntegerEntryModel(this, ModTexts.gui("repair_cost"), this.getRepairCost(stack), this::setRepairCost));
      this.getEntries().add(new BooleanEntryModel(this, ModTexts.gui("glint_override"), this.getGlintOverride(stack), this::setGlintOverride));
      this.getEntries().add(new BooleanEntryModel(this, ModTexts.FIRE_RESISTANT, stack.has(DataComponents.FIRE_RESISTANT), this::setFireResistant));
      this.getEntries()
         .add(new BooleanEntryModel(this, ModTexts.INTANGIBLE_PROJECTILE, stack.has(DataComponents.INTANGIBLE_PROJECTILE), this::setIntangibleProjectile));
      this.foodToggleEntry = new BooleanEntryModel(this, ModTexts.gui("food_enabled"), this.getParent().getFoodState().isEnabled(), this::setFoodEnabled);
      this.getEntries().add(this.foodToggleEntry);
   }

   private void setDamage(int value) {
      ItemStack stack = this.getParent().getContext().getItemStack();
      if (!stack.isDamageableItem()) {
         if (value > 0) {
            stack.set(DataComponents.DAMAGE, value);
         } else {
            stack.remove(DataComponents.DAMAGE);
         }
      } else {
         int max = stack.getMaxDamage();
         int clamped = Math.max(0, Math.min(value, Math.max(0, max - 1)));
         stack.setDamageValue(clamped);
         if (clamped == 0) {
            stack.remove(DataComponents.DAMAGE);
         }
      }
   }

   private void setUnbreakable(boolean value) {
      ItemStack stack = this.getParent().getContext().getItemStack();
      if (value) {
         stack.set(DataComponents.UNBREAKABLE, new Unbreakable(true));
      } else {
         stack.remove(DataComponents.UNBREAKABLE);
      }
   }

   private int getMaxStackSizeValue(ItemStack stack) {
      Integer override = (Integer)stack.get(DataComponents.MAX_STACK_SIZE);
      return override != null ? override : stack.getItem().getDefaultMaxStackSize();
   }

   private void setMaxStackSize(int value) {
      ItemStack stack = this.getParent().getContext().getItemStack();
      int defaultMax = stack.getItem().getDefaultMaxStackSize();
      if (value <= 0) {
         stack.remove(DataComponents.MAX_STACK_SIZE);
      } else {
         int clamped = Math.max(1, Math.min(99, value));
         if (clamped == defaultMax) {
            stack.remove(DataComponents.MAX_STACK_SIZE);
         } else {
            stack.set(DataComponents.MAX_STACK_SIZE, clamped);
         }
      }

      int actualMax = stack.getMaxStackSize();
      if (stack.getCount() > actualMax) {
         stack.setCount(actualMax);
      }
   }

   private int getMaxDamageValue(ItemStack stack) {
      Integer override = (Integer)stack.get(DataComponents.MAX_DAMAGE);
      if (override != null) {
         return override;
      }

      Integer base = (Integer)stack.getItem().components().get(DataComponents.MAX_DAMAGE);
      return base != null ? base : 0;
   }

   private void setMaxDamage(int value) {
      ItemStack stack = this.getParent().getContext().getItemStack();
      int sanitized = Math.max(0, value);
      Integer base = (Integer)stack.getItem().components().get(DataComponents.MAX_DAMAGE);
      int baseValue = base != null ? base : 0;
      if (sanitized == 0) {
         stack.remove(DataComponents.MAX_DAMAGE);
      } else if (sanitized == baseValue) {
         stack.remove(DataComponents.MAX_DAMAGE);
      } else {
         stack.set(DataComponents.MAX_DAMAGE, sanitized);
      }

      int max = stack.getMaxDamage();
      if (max > 0) {
         int clamped = Math.max(0, Math.min(stack.getDamageValue(), Math.max(0, max - 1)));
         stack.setDamageValue(clamped);
      } else {
         stack.setDamageValue(0);
         stack.remove(DataComponents.DAMAGE);
      }
   }

   private void setCount(int value) {
      ItemStack stack = this.getParent().getContext().getItemStack();
      int sanitized = Math.max(1, Math.min(999, value));
      int defaultMax = stack.getItem().getDefaultMaxStackSize();
      Integer override = (Integer)stack.get(DataComponents.MAX_STACK_SIZE);
      int currentMax = stack.getMaxStackSize();
      if (sanitized > currentMax) {
         int newMax = Math.max(sanitized, defaultMax);
         newMax = Math.min(newMax, 999);
         stack.set(DataComponents.MAX_STACK_SIZE, newMax);
         currentMax = newMax;
      } else if (override != null && sanitized <= defaultMax) {
         stack.remove(DataComponents.MAX_STACK_SIZE);
         currentMax = stack.getMaxStackSize();
      }

      stack.setCount(Math.min(sanitized, currentMax));
   }

   private void setItemId(String id) {
      try {
         ResourceLocation rl = ResourceLocation.parse(id);
         Item item = (Item)BuiltInRegistries.ITEM.get(rl);
         if (item != null) {
            ItemStack old = this.getParent().getContext().getItemStack();
            int count = old.getCount();
            ItemStack repl = new ItemStack(item, count);
            this.getParent().handleStackReplaced(repl);
         }
      } catch (Exception var7) {
      }
   }

   private String getRarityString(ItemStack stack) {
      Rarity r = (Rarity)stack.get(DataComponents.RARITY);
      return r != null ? r.getSerializedName() : "common";
   }

   private void setRarity(String name) {
      ItemStack stack = this.getParent().getContext().getItemStack();

      try {
         String n = name == null ? "" : name.toLowerCase();
         int i = n.indexOf(58);
         if (i >= 0) {
            n = n.substring(i + 1);
         }
         Rarity r = switch (n) {
            case "uncommon" -> Rarity.UNCOMMON;
            case "rare" -> Rarity.RARE;
            case "epic" -> Rarity.EPIC;
            default -> Rarity.COMMON;
         };
         if (r == Rarity.COMMON) {
            stack.remove(DataComponents.RARITY);
         } else {
            stack.set(DataComponents.RARITY, r);
         }
      } catch (Exception var8) {
      }
   }

   private int getCustomModelData(ItemStack stack) {
      CustomModelData cmd = (CustomModelData)stack.get(DataComponents.CUSTOM_MODEL_DATA);
      return cmd != null ? cmd.value() : 0;
   }

   private void setCustomModelData(int value) {
      ItemStack stack = this.getParent().getContext().getItemStack();
      if (value > 0) {
         stack.set(DataComponents.CUSTOM_MODEL_DATA, new CustomModelData(value));
      } else {
         stack.remove(DataComponents.CUSTOM_MODEL_DATA);
      }
   }

   private int getRepairCost(ItemStack stack) {
      Integer v = (Integer)stack.get(DataComponents.REPAIR_COST);
      return v != null ? v : 0;
   }

   private void setRepairCost(int value) {
      ItemStack stack = this.getParent().getContext().getItemStack();
      if (value > 0) {
         stack.set(DataComponents.REPAIR_COST, value);
      } else {
         stack.remove(DataComponents.REPAIR_COST);
      }
   }

   private boolean getGlintOverride(ItemStack stack) {
      Boolean b = (Boolean)stack.get(DataComponents.ENCHANTMENT_GLINT_OVERRIDE);
      return b != null && b;
   }

   private void setGlintOverride(boolean value) {
      ItemStack stack = this.getParent().getContext().getItemStack();
      if (value) {
         stack.set(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true);
      } else {
         stack.remove(DataComponents.ENCHANTMENT_GLINT_OVERRIDE);
      }
   }

   private void setFireResistant(boolean value) {
      ItemStack stack = this.getParent().getContext().getItemStack();
      if (value) {
         stack.set(DataComponents.FIRE_RESISTANT, Unit.INSTANCE);
      } else {
         stack.remove(DataComponents.FIRE_RESISTANT);
      }
   }

   private void setIntangibleProjectile(boolean value) {
      ItemEditorModel parent = this.getParent();
      ItemStack stack = parent.getContext().getItemStack();
      if (value) {
         stack.set(DataComponents.INTANGIBLE_PROJECTILE, Unit.INSTANCE);
      } else {
         stack.remove(DataComponents.INTANGIBLE_PROJECTILE);
      }

      this.syncIntangibleProjectileComponent(parent, value);
   }

   private void syncIntangibleProjectileComponent(ItemEditorModel parent, boolean enabled) {
      ItemEditorContext context = parent.getContext();
      CompoundTag root = context.getTag();
      if (root != null) {
         CompoundTag components = root.getCompound("components");
         if (enabled) {
            if (!root.contains("components", 10)) {
               components = new CompoundTag();
               root.put("components", components);
            }

            components.put("minecraft:intangible_projectile", new CompoundTag());
            components.remove("!minecraft:intangible_projectile");
         } else if (root.contains("components", 10)) {
            components.remove("minecraft:intangible_projectile");
            components.remove("!minecraft:intangible_projectile");
            if (components.isEmpty()) {
               root.remove("components");
            }
         }

         context.setTag(root);
      }
   }

   private void setFoodEnabled(boolean value) {
      if (value) {
         this.getParent().enableFoodComponent();
      } else {
         this.getParent().disableFoodComponent();
      }
   }

   public void syncFoodToggle() {
      if (this.foodToggleEntry != null) {
         boolean enabled = this.getParent().getFoodState().isEnabled();
         this.foodToggleEntry.setValue(enabled);
         if (this.foodToggleEntry.valueChangedProperty().getValue()) {
            this.foodToggleEntry.apply();
         }
      }
   }
}
