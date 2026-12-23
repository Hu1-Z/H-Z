package com.github.rinorsi.cadeditor.client.screen.model.category.item;

import com.github.rinorsi.cadeditor.client.screen.model.ItemEditorModel;
import com.github.rinorsi.cadeditor.client.screen.model.entry.BooleanEntryModel;
import com.github.rinorsi.cadeditor.client.screen.model.entry.EnumEntryModel;
import com.github.rinorsi.cadeditor.client.screen.model.entry.StringEntryModel;
import com.github.rinorsi.cadeditor.common.ModTexts;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.TagParser;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;

public class ItemBucketEntityCategoryModel extends ItemEditorCategoryModel {
   private boolean advancedMode;
   private String snbtData = "";
   private ItemBucketEntityCategoryModel.AxolotlVariant axolotlVariant = ItemBucketEntityCategoryModel.AxolotlVariant.LEUCISTIC;
   private ItemBucketEntityCategoryModel.TropicalPattern tropicalPattern = ItemBucketEntityCategoryModel.TropicalPattern.KOB;
   private DyeColor tropicalBodyColor = DyeColor.WHITE;
   private DyeColor tropicalPatternColor = DyeColor.ORANGE;
   private BooleanEntryModel advancedToggleEntry;
   private EnumEntryModel<ItemBucketEntityCategoryModel.AxolotlVariant> axolotlEntry;
   private EnumEntryModel<ItemBucketEntityCategoryModel.TropicalPattern> tropicalPatternEntry;
   private EnumEntryModel<DyeColor> tropicalBodyEntry;
   private EnumEntryModel<DyeColor> tropicalPatternEntryColor;
   private StringEntryModel snbtEntry;

   public ItemBucketEntityCategoryModel(ItemEditorModel editor) {
      super(ModTexts.BUCKET_ENTITY, editor);
   }

   @Override
   protected void setupEntries() {
      ItemStack stack = this.getParent().getContext().getItemStack();
      Item item = stack.getItem();
      CustomData data = (CustomData)stack.get(DataComponents.BUCKET_ENTITY_DATA);
      this.snbtData = data != null ? data.copyTag().toString() : "";
      this.advancedMode = false;
      this.advancedToggleEntry = new BooleanEntryModel(
         this, ModTexts.BUCKET_USE_ADVANCED, this.advancedMode, value -> this.advancedMode = value != null && value
      );
      this.getEntries().add(this.advancedToggleEntry);
      if (item == Items.AXOLOTL_BUCKET) {
         if (!this.advancedMode && data != null && data.copyTag().contains("Variant")) {
            this.axolotlVariant = ItemBucketEntityCategoryModel.AxolotlVariant.byId(data.copyTag().getInt("Variant"));
         }

         this.axolotlEntry = new EnumEntryModel<>(
            this,
            ModTexts.BUCKET_AXOLOTL_VARIANT,
            ItemBucketEntityCategoryModel.AxolotlVariant.values(),
            this.axolotlVariant,
            value -> this.axolotlVariant = value == null ? ItemBucketEntityCategoryModel.AxolotlVariant.LEUCISTIC : value
         );
         this.getEntries().add(this.axolotlEntry);
      } else if (item == Items.TROPICAL_FISH_BUCKET) {
         if (!this.advancedMode && data != null && data.copyTag().contains("BucketVariantTag")) {
            int encoded = data.copyTag().getInt("BucketVariantTag");
            this.tropicalPattern = ItemBucketEntityCategoryModel.TropicalPattern.byId(encoded >> 8 & 0xFF);
            this.tropicalBodyColor = DyeColor.byId(encoded >> 4 & 15);
            this.tropicalPatternColor = DyeColor.byId(encoded & 15);
         }

         this.tropicalPatternEntry = new EnumEntryModel<>(
            this,
            ModTexts.BUCKET_TROPICAL_PATTERN,
            ItemBucketEntityCategoryModel.TropicalPattern.values(),
            this.tropicalPattern,
            value -> this.tropicalPattern = value == null ? ItemBucketEntityCategoryModel.TropicalPattern.KOB : value
         );
         this.tropicalBodyEntry = new EnumEntryModel<>(
            this,
            ModTexts.BUCKET_TROPICAL_BODY_COLOR,
            DyeColor.values(),
            this.tropicalBodyColor,
            value -> this.tropicalBodyColor = value == null ? DyeColor.WHITE : value
         );
         this.tropicalPatternEntryColor = new EnumEntryModel<>(
            this,
            ModTexts.BUCKET_TROPICAL_PATTERN_COLOR,
            DyeColor.values(),
            this.tropicalPatternColor,
            value -> this.tropicalPatternColor = value == null ? DyeColor.ORANGE : value
         );
         this.getEntries().add(this.tropicalPatternEntry);
         this.getEntries().add(this.tropicalBodyEntry);
         this.getEntries().add(this.tropicalPatternEntryColor);
      }

      this.snbtEntry = new StringEntryModel(this, ModTexts.BUCKET_ENTITY_DATA, this.snbtData, value -> this.snbtData = value == null ? "" : value.trim());
      this.getEntries().add(this.snbtEntry);
   }

   @Override
   public void apply() {
      super.apply();
      ItemStack stack = this.getParent().getContext().getItemStack();
      Item item = stack.getItem();
      if (this.advancedMode) {
         if (this.snbtData.isBlank()) {
            stack.remove(DataComponents.BUCKET_ENTITY_DATA);
            this.snbtEntry.setValid(true);
         } else {
            try {
               CompoundTag tag = TagParser.parseTag(this.snbtData);
               stack.set(DataComponents.BUCKET_ENTITY_DATA, CustomData.of(tag));
               this.snbtEntry.setValid(true);
            } catch (Exception ex) {
               this.snbtEntry.setValid(false);
            }
         }
      } else {
         CompoundTag tag = new CompoundTag();
         if (item == Items.AXOLOTL_BUCKET) {
            tag.putInt("Variant", this.axolotlVariant.ordinal());
         } else if (item == Items.TROPICAL_FISH_BUCKET) {
            tag.putInt("BucketVariantTag", this.encodeTropicalVariant());
         }

         if (tag.isEmpty()) {
            stack.remove(DataComponents.BUCKET_ENTITY_DATA);
         } else {
            stack.set(DataComponents.BUCKET_ENTITY_DATA, CustomData.of(tag));
         }
      }
   }

   private int encodeTropicalVariant() {
      int patternId = this.tropicalPattern.getId() & 0xFF;
      int body = this.tropicalBodyColor.getId() & 15;
      int patternColor = this.tropicalPatternColor.getId() & 15;
      return patternId << 8 | body << 4 | patternColor;
   }

   public enum AxolotlVariant {
      LEUCISTIC,
      WILD,
      GOLD,
      CYAN,
      BLUE;

      public static ItemBucketEntityCategoryModel.AxolotlVariant byId(int id) {
         return id >= 0 && id < values().length ? values()[id] : LEUCISTIC;
      }
   }

   public enum TropicalPattern {
      KOB(0),
      SUNSTREAK(1),
      SNOOPER(2),
      DASHER(3),
      BRINELY(4),
      SPOTTY(5),
      FLOPPER(6),
      STRIPEY(7),
      GLITTER(8),
      BLOCKFISH(9),
      BETTY(10),
      CLAYFISH(11);

      private final int id;

      TropicalPattern(int id) {
         this.id = id;
      }

      public int getId() {
         return this.id;
      }

      public static ItemBucketEntityCategoryModel.TropicalPattern byId(int id) {
         for (ItemBucketEntityCategoryModel.TropicalPattern pattern : values()) {
            if (pattern.id == (id & 0xFF)) {
               return pattern;
            }
         }

         return KOB;
      }
   }
}
