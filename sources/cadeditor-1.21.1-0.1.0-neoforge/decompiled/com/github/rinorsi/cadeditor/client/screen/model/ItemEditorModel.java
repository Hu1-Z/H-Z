package com.github.rinorsi.cadeditor.client.screen.model;

import com.github.rinorsi.cadeditor.client.ClientUtil;
import com.github.rinorsi.cadeditor.client.context.ItemEditorContext;
import com.github.rinorsi.cadeditor.client.debug.DebugLog;
import com.github.rinorsi.cadeditor.client.screen.model.category.CategoryModel;
import com.github.rinorsi.cadeditor.client.screen.model.category.EditorCategoryModel;
import com.github.rinorsi.cadeditor.client.screen.model.category.item.FoodComponentState;
import com.github.rinorsi.cadeditor.client.screen.model.category.item.ItemAttributeModifiersCategoryModel;
import com.github.rinorsi.cadeditor.client.screen.model.category.item.ItemBannerPatternCategoryModel;
import com.github.rinorsi.cadeditor.client.screen.model.category.item.ItemBlockListCategoryModel;
import com.github.rinorsi.cadeditor.client.screen.model.category.item.ItemBucketEntityCategoryModel;
import com.github.rinorsi.cadeditor.client.screen.model.category.item.ItemBundleContentsCategoryModel;
import com.github.rinorsi.cadeditor.client.screen.model.category.item.ItemContainerGridCategoryModel;
import com.github.rinorsi.cadeditor.client.screen.model.category.item.ItemContainerLootCategoryModel;
import com.github.rinorsi.cadeditor.client.screen.model.category.item.ItemCrossbowCategoryModel;
import com.github.rinorsi.cadeditor.client.screen.model.category.item.ItemCustomDataCategoryModel;
import com.github.rinorsi.cadeditor.client.screen.model.category.item.ItemDisplayCategoryModel;
import com.github.rinorsi.cadeditor.client.screen.model.category.item.ItemDyeableCategoryModel;
import com.github.rinorsi.cadeditor.client.screen.model.category.item.ItemEnchantmentsCategoryModel;
import com.github.rinorsi.cadeditor.client.screen.model.category.item.ItemFireworkStarCategoryModel;
import com.github.rinorsi.cadeditor.client.screen.model.category.item.ItemFireworksCategoryModel;
import com.github.rinorsi.cadeditor.client.screen.model.category.item.ItemFoodEffectsCategoryModel;
import com.github.rinorsi.cadeditor.client.screen.model.category.item.ItemFoodPropertiesCategoryModel;
import com.github.rinorsi.cadeditor.client.screen.model.category.item.ItemGeneralCategoryModel;
import com.github.rinorsi.cadeditor.client.screen.model.category.item.ItemHideFlagsCategoryModel;
import com.github.rinorsi.cadeditor.client.screen.model.category.item.ItemInstrumentCategoryModel;
import com.github.rinorsi.cadeditor.client.screen.model.category.item.ItemLodestoneCategoryModel;
import com.github.rinorsi.cadeditor.client.screen.model.category.item.ItemMapCategoryModel;
import com.github.rinorsi.cadeditor.client.screen.model.category.item.ItemMapDecorationsCategoryModel;
import com.github.rinorsi.cadeditor.client.screen.model.category.item.ItemOminousBottleCategoryModel;
import com.github.rinorsi.cadeditor.client.screen.model.category.item.ItemPotDecorationsCategoryModel;
import com.github.rinorsi.cadeditor.client.screen.model.category.item.ItemPotionEffectsCategoryModel;
import com.github.rinorsi.cadeditor.client.screen.model.category.item.ItemProfileCategoryModel;
import com.github.rinorsi.cadeditor.client.screen.model.category.item.ItemSpawnEggCategoryModel;
import com.github.rinorsi.cadeditor.client.screen.model.category.item.ItemSuspiciousStewEffectsCategoryModel;
import com.github.rinorsi.cadeditor.client.screen.model.category.item.ItemToolCategoryModel;
import com.github.rinorsi.cadeditor.client.screen.model.category.item.ItemTrimCategoryModel;
import com.github.rinorsi.cadeditor.client.screen.model.category.item.ItemWritableBookPagesCategoryModel;
import com.github.rinorsi.cadeditor.client.util.CompatFood;
import com.github.rinorsi.cadeditor.common.ModTexts;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.food.FoodProperties.PossibleEffect;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.BannerItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CompassItem;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.DiggerItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.MapItem;
import net.minecraft.world.item.MobBucketItem;
import net.minecraft.world.item.PotionItem;
import net.minecraft.world.item.ShieldItem;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.item.TippedArrowItem;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.DropperBlock;
import net.minecraft.world.level.block.HopperBlock;
import net.minecraft.world.level.block.ShulkerBoxBlock;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class ItemEditorModel extends StandardEditorModel {
   private static final Logger LOGGER = LogManager.getLogger();
   private static final String KEY_COMPONENTS = "components";
   private static final String KEY_LEGACY_TAG = "tag";
   private static final String TOMBSTONE_PREFIX = "!";
   private static final String FOOD_COMPONENT_KEY = "minecraft:food";
   private static final Set<String> DELETE_IF_ABSENT_KEYS = Set.of(
      "minecraft:hide_tooltip",
      "minecraft:hide_additional_tooltip",
      "minecraft:tooltip_display",
      "minecraft:enchantment_glint_override",
      "minecraft:custom_name"
   );
   private static final int MIN_NUTRITION = 0;
   private static final int MAX_DURATION_TICKS = 72000;
   private static final int MAX_AMPLIFIER = 255;
   private static final float MIN_EAT_SECONDS = 0.05F;
   private final FoodComponentState foodState = new FoodComponentState();
   private boolean desiredFoodEnabled;
   private ItemGeneralCategoryModel generalCategory;
   private ItemFoodPropertiesCategoryModel foodPropertiesCategory;
   private ItemFoodEffectsCategoryModel foodEffectsCategory;

   public ItemEditorModel(ItemEditorContext context) {
      super(context);
   }

   public ItemEditorContext getContext() {
      return (ItemEditorContext)super.getContext();
   }

   @Override
   public void initalize() {
      super.initalize();
      this.getCategories().forEach(category -> category.initalize());
   }

   @Override
   protected void setupCategories() {
      this.generalCategory = new ItemGeneralCategoryModel(this);
      this.getCategories().add(this.generalCategory);
      this.getCategories().add(new ItemDisplayCategoryModel(this));
      this.getCategories().add(new ItemEnchantmentsCategoryModel(this));
      ItemStack stack = this.getContext().getItemStack();
      Item item = stack.getItem();
      this.getCategories().add(new ItemAttributeModifiersCategoryModel(this));
      this.getCategories().add(new ItemHideFlagsCategoryModel(this));
      if (stack.is(ItemTags.DYEABLE) || stack.has(DataComponents.DYED_COLOR)) {
         this.getCategories().add(new ItemDyeableCategoryModel(this));
      }

      if (item instanceof SpawnEggItem spawnEgg) {
         this.getCategories().add(new ItemSpawnEggCategoryModel(this, spawnEgg));
      }

      if (stack.has(DataComponents.TOOL) || item instanceof DiggerItem) {
         this.getCategories().add(new ItemToolCategoryModel(this));
      }

      if (item instanceof MapItem
         || stack.has(DataComponents.MAP_ID)
         || stack.has(DataComponents.MAP_COLOR)
         || stack.has(DataComponents.MAP_DECORATIONS)
         || stack.has(DataComponents.MAP_POST_PROCESSING)) {
         this.getCategories().add(new ItemMapCategoryModel(this));
         this.getCategories().add(new ItemMapDecorationsCategoryModel(this));
      }

      if (item instanceof CrossbowItem || stack.has(DataComponents.CHARGED_PROJECTILES)) {
         this.getCategories().add(new ItemCrossbowCategoryModel(this));
      }

      if (stack.has(DataComponents.BUNDLE_CONTENTS) || item == Items.BUNDLE) {
         this.getCategories().add(new ItemBundleContentsCategoryModel(this));
      }

      if (item instanceof CompassItem || stack.has(DataComponents.LODESTONE_TRACKER)) {
         this.getCategories().add(new ItemLodestoneCategoryModel(this));
      }

      if (item == Items.SUSPICIOUS_STEW) {
         this.getCategories().add(new ItemSuspiciousStewEffectsCategoryModel(this));
      }

      if (item == Items.PLAYER_HEAD) {
         this.getCategories().add(new ItemProfileCategoryModel(this));
      }

      boolean isContainerBlockItem = false;
      if (item instanceof BlockItem bi) {
         Block block = bi.getBlock();
         isContainerBlockItem = block instanceof ShulkerBoxBlock
            || block instanceof ChestBlock
            || block instanceof BarrelBlock
            || block instanceof DispenserBlock
            || block instanceof DropperBlock
            || block instanceof HopperBlock;
      }

      if (stack.has(DataComponents.CONTAINER) || isContainerBlockItem) {
         this.getCategories().add(new ItemContainerGridCategoryModel(this));
         if (stack.has(DataComponents.CONTAINER_LOOT) || isContainerBlockItem) {
            this.getCategories().add(new ItemContainerLootCategoryModel(this));
         }
      }

      if (stack.has(DataComponents.TRIM) || item instanceof ArmorItem) {
         this.getCategories().add(new ItemTrimCategoryModel(this));
      }

      if (stack.has(DataComponents.BANNER_PATTERNS) || stack.has(DataComponents.BASE_COLOR) || item instanceof BannerItem || item instanceof ShieldItem) {
         this.getCategories().add(new ItemBannerPatternCategoryModel(this));
      }

      if (stack.has(DataComponents.BUCKET_ENTITY_DATA) || item instanceof MobBucketItem) {
         this.getCategories().add(new ItemBucketEntityCategoryModel(this));
      }

      if (stack.has(DataComponents.INSTRUMENT) || item == Items.GOAT_HORN) {
         this.getCategories().add(new ItemInstrumentCategoryModel(this));
      }

      if (stack.has(DataComponents.POT_DECORATIONS) || item == Items.DECORATED_POT) {
         this.getCategories().add(new ItemPotDecorationsCategoryModel(this));
      }

      if (stack.has(DataComponents.FIREWORK_EXPLOSION) || item == Items.FIREWORK_STAR) {
         this.getCategories().add(new ItemFireworkStarCategoryModel(this));
      }

      if (stack.has(DataComponents.FIREWORKS) || item == Items.FIREWORK_ROCKET) {
         this.getCategories().add(new ItemFireworksCategoryModel(this));
      }

      if (stack.has(DataComponents.OMINOUS_BOTTLE_AMPLIFIER) || item == Items.OMINOUS_BOTTLE) {
         this.getCategories().add(new ItemOminousBottleCategoryModel(this));
      }

      if (stack.has(DataComponents.CUSTOM_DATA)) {
         this.getCategories().add(new ItemCustomDataCategoryModel(this));
      }

      if (item == Items.WRITABLE_BOOK) {
         this.getCategories().add(new ItemWritableBookPagesCategoryModel(this));
      }

      this.getCategories().add(new ItemBlockListCategoryModel(ModTexts.CAN_DESTROY, this, "CanDestroy"));
      this.foodState.loadFrom(stack);
      this.desiredFoodEnabled = this.foodState.isEnabled();
      if (item instanceof PotionItem || item instanceof TippedArrowItem) {
         this.getCategories().add(new ItemPotionEffectsCategoryModel(this));
      }

      if (this.desiredFoodEnabled) {
         this.attachFoodCategories();
      }

      if (item instanceof BlockItem) {
         this.getCategories().add(new ItemBlockListCategoryModel(ModTexts.CAN_PLACE_ON, this, "CanPlaceOn"));
      }
   }

   @Override
   public void apply() {
      ItemEditorContext context = this.getContext();
      super.apply();
      this.applyFoodComponent();
      CompoundTag stagedLegacy = copyLegacyPayload(context.getTag());
      Provider registryAccess = this.getRegistryAccess();
      if (context.getItemStack().save(registryAccess, new CompoundTag()) instanceof CompoundTag compound) {
         if (stagedLegacy != null && !stagedLegacy.isEmpty()) {
            compound.put("tag", stagedLegacy);
         } else {
            compound.remove("tag");
         }

         context.setTag(compound);
         ItemStack parsed = ItemStack.parseOptional(registryAccess, compound);
         context.setItemStack(parsed.isEmpty() ? context.getItemStack().copy() : parsed);
      }
   }

   public FoodComponentState getFoodState() {
      return this.foodState;
   }

   public void enableFoodComponent() {
      if (!this.desiredFoodEnabled) {
         this.foodState.prepareForInitialEnable(this.getContext().getItemStack());
         this.desiredFoodEnabled = true;
         this.applyFoodComponent();
         this.attachFoodCategories();
         if (this.generalCategory != null) {
            this.generalCategory.syncFoodToggle();
         }
      }
   }

   public void disableFoodComponent() {
      if (this.desiredFoodEnabled) {
         this.desiredFoodEnabled = false;
         this.applyFoodComponent();
         this.detachFoodCategories();
         if (this.generalCategory != null) {
            this.generalCategory.syncFoodToggle();
         }
      }
   }

   public void applyFoodComponent() {
      ItemStack stack = this.getContext().getItemStack();
      if (this.desiredFoodEnabled) {
         this.writeFoodComponent(stack);
      } else {
         stack.remove(DataComponents.FOOD);
         this.foodState.updateOriginalUsingConvertsTo(Optional.empty());
         DebugLog.infoKey("cadeditor.debug.food.removed", this.describeStackForLogs(stack));
      }

      this.syncContextSnapshot(stack);
   }

   private void writeFoodComponent(ItemStack stack) {
      try {
         FoodProperties properties = this.buildSafeFoodProperties();
         stack.set(DataComponents.FOOD, properties);
         DebugLog.infoKey(
            "cadeditor.debug.food.applied",
            this.describeStackForLogs(stack),
            properties.nutrition(),
            properties.saturation(),
            properties.canAlwaysEat(),
            properties.eatSeconds(),
            properties.effects()
         );
      } catch (Throwable t) {
         LOGGER.error("Building FoodProperties failed, fallback to no-effects. Cause: {}", t.toString());
         FoodProperties safe = new FoodProperties(
            Math.max(0, this.foodState.getNutrition()),
            Math.max(0.0F, this.foodState.getSaturation()),
            this.foodState.isAlwaysEat(),
            Math.max(0.05F, this.foodState.getEatSeconds()),
            this.foodState.resolveUsingConvertsTo(),
            List.of()
         );
         stack.set(DataComponents.FOOD, safe);
      }
   }

   private FoodProperties buildSafeFoodProperties() {
      int nutrition = Math.max(0, this.foodState.getNutrition());
      if (nutrition != this.foodState.getNutrition()) {
         this.foodState.setNutrition(nutrition);
      }

      float saturation = Math.max(0.0F, this.foodState.getSaturation());
      float eatSeconds = Math.max(0.05F, this.foodState.getEatSeconds());
      Optional<ItemStack> convertsTo = this.foodState.resolveUsingConvertsTo();
      List<PossibleEffect> effects = this.sanitizeEffects(this.foodState.copyEffectsForComponent());
      FoodProperties props = new FoodProperties(nutrition, saturation, this.foodState.isAlwaysEat(), eatSeconds, convertsTo, effects);
      this.foodState.updateOriginalUsingConvertsTo(convertsTo);
      return props;
   }

   private List<PossibleEffect> sanitizeEffects(List<PossibleEffect> raw) {
      if (raw != null && !raw.isEmpty()) {
         List<PossibleEffect> out = new ArrayList<>(raw.size());

         for (PossibleEffect pe : raw) {
            try {
               if (pe != null) {
                  float p = pe.probability();
                  if (p > 0.0F) {
                     if (p > 1.0F) {
                        p = 1.0F;
                     }

                     MobEffectInstance inst = pe.effect();
                     if (inst != null) {
                        Holder<MobEffect> effHolder = inst.getEffect();
                        if (effHolder != null) {
                           int dur = Math.max(1, Math.min(inst.getDuration(), 72000));
                           int amp = Math.max(0, Math.min(inst.getAmplifier(), 255));
                           boolean ambient = inst.isAmbient();
                           boolean showParticles = inst.isVisible();
                           boolean showIcon = inst.showIcon();
                           MobEffectInstance rebuilt = new MobEffectInstance(effHolder, dur, amp, ambient, showParticles, showIcon);
                           CompatFood.makePossibleEffect(rebuilt, p).ifPresent(out::add);
                        }
                     }
                  }
               }
            } catch (Throwable t) {
               LOGGER.warn("Skip invalid food effect {} due to {}", String.valueOf(pe), t.toString());
            }
         }

         return out.isEmpty() ? List.of() : List.copyOf(out);
      } else {
         return List.of();
      }
   }

   public void handleStackReplaced(ItemStack newStack) {
      ItemStack stack = newStack == null ? ItemStack.EMPTY : newStack.copy();
      this.syncContextSnapshot(stack);
      this.desiredFoodEnabled = this.foodState.isEnabled();
      CategoryModel previousSelection = this.getSelectedCategory();
      Class<?> previousCategoryClass = previousSelection == null ? null : previousSelection.getClass();
      this.getCategories().clear();
      this.setupCategories();
      this.getCategories().forEach(categoryx -> categoryx.initalize());
      if (!this.getCategories().isEmpty()) {
         EditorCategoryModel toSelect = this.getCategories().get(0);
         if (previousCategoryClass != null) {
            for (EditorCategoryModel category : this.getCategories()) {
               if (category.getClass() == previousCategoryClass) {
                  toSelect = category;
                  break;
               }
            }
         }

         this.setSelectedCategory(toSelect);
      }

      if (this.generalCategory != null) {
         this.generalCategory.syncFoodToggle();
      }
   }

   private void attachFoodCategories() {
      this.detachFoodCategories();
      this.foodPropertiesCategory = new ItemFoodPropertiesCategoryModel(this);
      this.foodEffectsCategory = new ItemFoodEffectsCategoryModel(this);
      int insertIndex = this.findFoodInsertIndex();
      this.getCategories().add(insertIndex, this.foodPropertiesCategory);
      this.getCategories().add(insertIndex + 1, this.foodEffectsCategory);
      this.foodPropertiesCategory.initalize();
      this.foodEffectsCategory.initalize();
   }

   private void detachFoodCategories() {
      boolean wasSelected = this.getSelectedCategory() == this.foodPropertiesCategory || this.getSelectedCategory() == this.foodEffectsCategory;
      if (this.foodPropertiesCategory != null) {
         this.getCategories().remove(this.foodPropertiesCategory);
      }

      if (this.foodEffectsCategory != null) {
         this.getCategories().remove(this.foodEffectsCategory);
      }

      if (wasSelected && !this.getCategories().isEmpty()) {
         this.setSelectedCategory(this.getCategories().get(0));
      }

      this.foodPropertiesCategory = null;
      this.foodEffectsCategory = null;
   }

   private int findFoodInsertIndex() {
      for (int i = 0; i < this.getCategories().size(); i++) {
         if (this.getCategories().get(i).getName().equals(ModTexts.CAN_PLACE_ON)) {
            return i;
         }
      }

      return this.getCategories().size();
   }

   private void syncContextSnapshot(ItemStack stack) {
      ItemEditorContext context = this.getContext();
      Provider registryAccess = this.getRegistryAccess();
      if (stack.save(registryAccess, new CompoundTag()) instanceof CompoundTag compound) {
         if (!this.desiredFoodEnabled) {
            ensureComponentsTag(compound).put("!minecraft:food", new CompoundTag());
         }

         CompoundTag oldRoot = context.getTag();
         CompoundTag legacy = copyLegacyPayload(oldRoot);
         if (legacy != null && !legacy.isEmpty()) {
            compound.put("tag", legacy);
         } else {
            compound.remove("tag");
         }

         Set<String> doNotCopyBack = this.desiredFoodEnabled ? Collections.emptySet() : Set.of("minecraft:food");
         CompoundTag var11 = mergeComponentsPreservingUnknown(oldRoot, compound, doNotCopyBack);
         if (this.desiredFoodEnabled && !hasComponent(var11, "minecraft:food")) {
            ensureComponentsTag(var11).put("minecraft:food", this.buildMinimalFoodNbt());
         }

         context.setTag(var11);
         ItemStack parsed = ItemStack.parseOptional(registryAccess, var11);
         if (!parsed.isEmpty()) {
            if (this.desiredFoodEnabled && parsed.get(DataComponents.FOOD) == null) {
               this.writeFoodComponent(parsed);
            } else if (!this.desiredFoodEnabled && parsed.get(DataComponents.FOOD) != null) {
               parsed.remove(DataComponents.FOOD);
            }

            context.setItemStack(parsed);
            this.foodState.loadFrom(parsed.copy());
            this.foodState.setEnabled(this.desiredFoodEnabled);
         } else {
            ItemStack fallback = stack.copy();
            if (this.desiredFoodEnabled && fallback.get(DataComponents.FOOD) == null) {
               this.writeFoodComponent(fallback);
            } else if (!this.desiredFoodEnabled && fallback.get(DataComponents.FOOD) != null) {
               fallback.remove(DataComponents.FOOD);
            }

            context.setItemStack(fallback);
            this.foodState.loadFrom(fallback);
            this.foodState.setEnabled(this.desiredFoodEnabled);
         }
      }
   }

   private CompoundTag buildMinimalFoodNbt() {
      CompoundTag food = new CompoundTag();
      int nutrition = Math.max(0, this.foodState.getNutrition());
      if (nutrition != this.foodState.getNutrition()) {
         this.foodState.setNutrition(nutrition);
      }

      food.putInt("nutrition", nutrition);
      food.putFloat("saturation", Math.max(0.0F, this.foodState.getSaturation()));
      if (this.foodState.isAlwaysEat()) {
         food.putBoolean("can_always_eat", true);
      }

      float eatSeconds = Math.max(0.05F, this.foodState.getEatSeconds());
      if (eatSeconds != 1.6F) {
         food.putFloat("eat_seconds", eatSeconds);
      }

      return food;
   }

   private static CompoundTag mergeComponentsPreservingUnknown(CompoundTag oldRoot, CompoundTag newRoot, Set<String> keysNotToCopy) {
      CompoundTag merged = newRoot.copy();
      if (!merged.contains("components", 10)) {
         if (oldRoot != null && oldRoot.contains("components", 10)) {
            merged.put("components", oldRoot.getCompound("components").copy());
         }

         return merged;
      } else {
         CompoundTag newComps = merged.getCompound("components");
         if (oldRoot != null && oldRoot.contains("components", 10)) {
            CompoundTag oldComps = oldRoot.getCompound("components");

            for (String oldKey : oldComps.getAllKeys()) {
               if (!oldKey.startsWith("!") && (keysNotToCopy == null || !keysNotToCopy.contains(oldKey))) {
                  boolean explicitlyRemoved = newComps.contains("!" + oldKey);
                  boolean explicitlySet = newComps.contains(oldKey);
                  if (!explicitlyRemoved && !explicitlySet) {
                     Tag oldVal = oldComps.get(oldKey);
                     boolean isUnitLike = oldVal instanceof CompoundTag c && c.isEmpty();
                     boolean respectDeletion = isUnitLike || DELETE_IF_ABSENT_KEYS.contains(oldKey);
                     if (!respectDeletion) {
                        newComps.put(oldKey, oldVal.copy());
                     }
                  }
               }
            }
         }

         return merged;
      }
   }

   protected Provider getRegistryAccess() {
      return ClientUtil.registryAccess();
   }

   private String describeStackForLogs(ItemStack stack) {
      if (stack.isEmpty()) {
         return "<empty>";
      }

      ResourceLocation id = BuiltInRegistries.ITEM.getKey(stack.getItem());
      return id + " tag=" + this.stackTagForLogs(stack);
   }

   private String stackTagForLogs(ItemStack stack) {
      if (stack.isEmpty()) {
         return "<empty>";
      } else if (stack.save(this.getRegistryAccess(), new CompoundTag()) instanceof CompoundTag compound) {
         Set<String> doNotCopyBack = this.desiredFoodEnabled ? Collections.emptySet() : Set.of("minecraft:food");
         CompoundTag merged = mergeComponentsPreservingUnknown(this.getContext().getTag(), compound.copy(), doNotCopyBack);
         return merged.toString();
      } else {
         return "<empty>";
      }
   }

   private static CompoundTag copyLegacyPayload(CompoundTag container) {
      if (container != null && container.contains("tag", 10)) {
         CompoundTag legacy = container.getCompound("tag");
         return legacy.isEmpty() ? null : legacy.copy();
      } else {
         return null;
      }
   }

   private static boolean hasComponent(CompoundTag root, String key) {
      return root != null && root.contains("components", 10) && root.getCompound("components").contains(key);
   }

   private static CompoundTag ensureComponentsTag(CompoundTag root) {
      if (!root.contains("components", 10)) {
         root.put("components", new CompoundTag());
      }

      return root.getCompound("components");
   }
}
