package com.github.rinorsi.cadeditor.client.screen.model.entry.entity;

import com.github.franckyi.databindings.api.BooleanProperty;
import com.github.franckyi.databindings.api.IntegerProperty;
import com.github.franckyi.databindings.api.ObjectProperty;
import com.github.rinorsi.cadeditor.client.ClientUtil;
import com.github.rinorsi.cadeditor.client.screen.model.category.entity.EntityCategoryModel;
import com.github.rinorsi.cadeditor.client.screen.model.entry.EntryModel;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.ItemStack;

public class VillagerTradeEntryModel extends EntryModel {
   private static final Set<String> KNOWN_KEYS = Set.of(
      "buy", "buyB", "sell", "maxUses", "uses", "demand", "specialPrice", "priceMultiplier", "rewardExp", "xp"
   );
   private final ObjectProperty<ItemStack> primaryItemProperty;
   private final ObjectProperty<ItemStack> secondaryItemProperty;
   private final ObjectProperty<ItemStack> resultItemProperty;
   private final IntegerProperty maxUsesProperty;
   private final IntegerProperty usesProperty;
   private final IntegerProperty demandProperty;
   private final IntegerProperty specialPriceProperty;
   private final ObjectProperty<Float> priceMultiplierProperty;
   private final BooleanProperty rewardExpProperty;
   private final IntegerProperty xpProperty;
   private ItemStack defaultPrimaryItem;
   private ItemStack defaultSecondaryItem;
   private ItemStack defaultResultItem;
   private int defaultMaxUses;
   private int defaultUses;
   private int defaultDemand;
   private int defaultSpecialPrice;
   private float defaultPriceMultiplier;
   private boolean defaultRewardExp;
   private int defaultXp;
   private final CompoundTag originalTag;
   private boolean editorFieldsValid = true;

   public VillagerTradeEntryModel(EntityCategoryModel category, CompoundTag tag) {
      super(category);
      CompoundTag source = tag == null ? new CompoundTag() : tag.copy();
      this.primaryItemProperty = ObjectProperty.create(readItem(source, "buy"));
      this.secondaryItemProperty = ObjectProperty.create(readItem(source, "buyB"));
      this.resultItemProperty = ObjectProperty.create(readItem(source, "sell"));
      this.maxUsesProperty = IntegerProperty.create(source.contains("maxUses", 3) ? source.getInt("maxUses") : 12);
      this.usesProperty = IntegerProperty.create(source.contains("uses", 3) ? source.getInt("uses") : 0);
      this.demandProperty = IntegerProperty.create(source.contains("demand", 3) ? source.getInt("demand") : 0);
      this.specialPriceProperty = IntegerProperty.create(source.contains("specialPrice", 3) ? source.getInt("specialPrice") : 0);
      this.priceMultiplierProperty = ObjectProperty.create(source.contains("priceMultiplier", 5) ? source.getFloat("priceMultiplier") : 0.05F);
      this.rewardExpProperty = BooleanProperty.create(!source.contains("rewardExp", 1) || source.getBoolean("rewardExp"));
      this.xpProperty = IntegerProperty.create(source.contains("xp", 3) ? source.getInt("xp") : 0);
      this.originalTag = source;
      this.captureDefaults();
      this.setupListeners();
   }

   private void setupListeners() {
      this.primaryItemProperty.addListener(value -> this.updateValidity());
      this.resultItemProperty.addListener(value -> this.updateValidity());
      this.maxUsesProperty.addListener(value -> this.updateValidity());
      this.usesProperty.addListener(value -> this.updateValidity());
      this.priceMultiplierProperty.addListener(value -> this.updateValidity());
      this.updateValidity();
   }

   private static ItemStack readItem(CompoundTag tag, String key) {
      return !tag.contains(key, 10) ? ItemStack.EMPTY : ItemStack.parseOptional(ClientUtil.registryAccess(), tag.getCompound(key));
   }

   private ItemStack sanitize(ItemStack stack) {
      if (stack != null && !stack.isEmpty()) {
         ItemStack copy = stack.copy();
         if (copy.getCount() <= 0) {
            copy.setCount(1);
         }

         return copy;
      } else {
         return ItemStack.EMPTY;
      }
   }

   public ObjectProperty<ItemStack> primaryItemProperty() {
      return this.primaryItemProperty;
   }

   public ItemStack getPrimaryItem() {
      ItemStack stack = this.primaryItemProperty.getValue();
      return stack == null ? ItemStack.EMPTY : stack;
   }

   public void setPrimaryItem(ItemStack stack) {
      ItemStack sanitized = this.sanitize(stack);
      if (!ItemStack.matches(sanitized, this.getPrimaryItem())) {
         this.primaryItemProperty.setValue(sanitized);
      }
   }

   public ObjectProperty<ItemStack> secondaryItemProperty() {
      return this.secondaryItemProperty;
   }

   public ItemStack getSecondaryItem() {
      ItemStack stack = this.secondaryItemProperty.getValue();
      return stack == null ? ItemStack.EMPTY : stack;
   }

   public void setSecondaryItem(ItemStack stack) {
      ItemStack sanitized = this.sanitize(stack);
      if (!ItemStack.matches(sanitized, this.getSecondaryItem())) {
         this.secondaryItemProperty.setValue(sanitized);
      }
   }

   public ObjectProperty<ItemStack> resultItemProperty() {
      return this.resultItemProperty;
   }

   public ItemStack getResultItem() {
      ItemStack stack = this.resultItemProperty.getValue();
      return stack == null ? ItemStack.EMPTY : stack;
   }

   public void setResultItem(ItemStack stack) {
      ItemStack sanitized = this.sanitize(stack);
      if (!ItemStack.matches(sanitized, this.getResultItem())) {
         this.resultItemProperty.setValue(sanitized);
      }
   }

   public IntegerProperty maxUsesProperty() {
      return this.maxUsesProperty;
   }

   public int getMaxUses() {
      return this.maxUsesProperty.getValue();
   }

   public void setMaxUses(int value) {
      this.maxUsesProperty.setValue(Math.max(1, value));
   }

   public IntegerProperty usesProperty() {
      return this.usesProperty;
   }

   public int getUses() {
      return this.usesProperty.getValue();
   }

   public void setUses(int value) {
      this.usesProperty.setValue(Math.max(0, value));
   }

   public IntegerProperty demandProperty() {
      return this.demandProperty;
   }

   public int getDemand() {
      return this.demandProperty.getValue();
   }

   public void setDemand(int value) {
      this.demandProperty.setValue(value);
   }

   public IntegerProperty specialPriceProperty() {
      return this.specialPriceProperty;
   }

   public int getSpecialPrice() {
      return this.specialPriceProperty.getValue();
   }

   public void setSpecialPrice(int value) {
      this.specialPriceProperty.setValue(value);
   }

   public ObjectProperty<Float> priceMultiplierProperty() {
      return this.priceMultiplierProperty;
   }

   public float getPriceMultiplier() {
      Float value = this.priceMultiplierProperty.getValue();
      return value == null ? 0.05F : value;
   }

   public void setPriceMultiplier(float value) {
      float sanitized = Float.isFinite(value) ? value : 0.05F;
      this.priceMultiplierProperty.setValue(sanitized);
   }

   public BooleanProperty rewardExpProperty() {
      return this.rewardExpProperty;
   }

   public boolean isRewardExp() {
      return this.rewardExpProperty.getValue();
   }

   public void setRewardExp(boolean value) {
      this.rewardExpProperty.setValue(value);
   }

   public IntegerProperty xpProperty() {
      return this.xpProperty;
   }

   public int getXp() {
      return this.xpProperty.getValue();
   }

   public void setXp(int value) {
      this.xpProperty.setValue(Math.max(0, value));
   }

   public boolean hasSecondaryItem() {
      return !this.getSecondaryItem().isEmpty();
   }

   public boolean isTradeValid() {
      return this.isValid() && !this.getResultItem().isEmpty() && this.getMaxUses() >= this.getUses();
   }

   public CompoundTag toCompoundTag() {
      CompoundTag tag = new CompoundTag();
      if (this.originalTag != null) {
         for (String key : new HashSet(this.originalTag.getAllKeys())) {
            if (!KNOWN_KEYS.contains(key)) {
               Tag value = this.originalTag.get(key);
               if (value != null) {
                  tag.put(key, value.copy());
               }
            }
         }
      }

      tag.put("buy", this.createItemTag(this.getPrimaryItem()));
      if (this.hasSecondaryItem()) {
         tag.put("buyB", this.createItemTag(this.getSecondaryItem()));
      } else {
         tag.remove("buyB");
      }

      tag.put("sell", this.createItemTag(this.getResultItem()));
      tag.putInt("maxUses", Math.max(1, this.getMaxUses()));
      tag.putInt("uses", Math.max(0, this.getUses()));
      tag.putInt("demand", this.getDemand());
      tag.putInt("specialPrice", this.getSpecialPrice());
      tag.putFloat("priceMultiplier", this.getPriceMultiplier());
      tag.putBoolean("rewardExp", this.isRewardExp());
      tag.putInt("xp", Math.max(0, this.getXp()));
      return tag;
   }

   private CompoundTag createItemTag(ItemStack stack) {
      return stack.isEmpty() ? new CompoundTag() : (CompoundTag)stack.save(ClientUtil.registryAccess(), new CompoundTag());
   }

   @Override
   public void reset() {
      this.setPrimaryItem(this.defaultPrimaryItem);
      this.setSecondaryItem(this.defaultSecondaryItem);
      this.setResultItem(this.defaultResultItem);
      this.setMaxUses(this.defaultMaxUses);
      this.setUses(this.defaultUses);
      this.setDemand(this.defaultDemand);
      this.setSpecialPrice(this.defaultSpecialPrice);
      this.setPriceMultiplier(this.defaultPriceMultiplier);
      this.setRewardExp(this.defaultRewardExp);
      this.setXp(this.defaultXp);
      this.setValid(true);
      this.setEditorFieldsValid(true);
   }

   @Override
   public void apply() {
      this.captureDefaults();
      this.setValid(true);
   }

   private void captureDefaults() {
      this.defaultPrimaryItem = this.getPrimaryItem().copy();
      this.defaultSecondaryItem = this.getSecondaryItem().copy();
      this.defaultResultItem = this.getResultItem().copy();
      this.defaultMaxUses = this.getMaxUses();
      this.defaultUses = this.getUses();
      this.defaultDemand = this.getDemand();
      this.defaultSpecialPrice = this.getSpecialPrice();
      this.defaultPriceMultiplier = this.getPriceMultiplier();
      this.defaultRewardExp = this.isRewardExp();
      this.defaultXp = this.getXp();
   }

   private void updateValidity() {
      boolean valid = true;
      if (this.getResultItem().isEmpty()) {
         valid = false;
      }

      if (this.getMaxUses() < 1) {
         valid = false;
      }

      if (this.getUses() < 0 || this.getUses() > this.getMaxUses()) {
         valid = false;
      }

      Float multiplier = this.priceMultiplierProperty.getValue();
      if (multiplier == null || !Float.isFinite(multiplier)) {
         valid = false;
      }

      if (!this.editorFieldsValid) {
         valid = false;
      }

      this.setValid(valid);
   }

   public void setEditorFieldsValid(boolean value) {
      if (this.editorFieldsValid != value) {
         this.editorFieldsValid = value;
         this.updateValidity();
      }
   }

   @Override
   public EntryModel.Type getType() {
      return EntryModel.Type.VILLAGER_TRADE;
   }
}
