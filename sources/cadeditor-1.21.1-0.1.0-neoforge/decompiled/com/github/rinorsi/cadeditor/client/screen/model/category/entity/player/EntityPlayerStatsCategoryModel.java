package com.github.rinorsi.cadeditor.client.screen.model.category.entity.player;

import com.github.rinorsi.cadeditor.client.screen.model.EntityEditorModel;
import com.github.rinorsi.cadeditor.client.screen.model.category.entity.EntityCategoryModel;
import com.github.rinorsi.cadeditor.client.screen.model.entry.BooleanEntryModel;
import com.github.rinorsi.cadeditor.client.screen.model.entry.FloatEntryModel;
import com.github.rinorsi.cadeditor.client.screen.model.entry.IntegerEntryModel;
import com.github.rinorsi.cadeditor.mixin.FoodDataAccessor;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodData;

public class EntityPlayerStatsCategoryModel extends EntityCategoryModel {
   private static final String XP_LEVEL_TAG = "XpLevel";
   private static final String XP_TOTAL_TAG = "XpTotal";
   private static final String XP_PROGRESS_TAG = "XpP";
   private static final String FOOD_LEVEL_TAG = "foodLevel";
   private static final String FOOD_SATURATION_TAG = "foodSaturationLevel";
   private static final String FOOD_EXHAUSTION_TAG = "foodExhaustionLevel";
   private static final String ABSORPTION_TAG = "AbsorptionAmount";
   private static final String SLEEPING_TAG = "Sleeping";
   private int xpLevel;
   private int xpTotal;
   private float xpProgress;
   private int foodLevel;
   private float foodSaturation;
   private float foodExhaustion;
   private float absorption;
   private boolean sleeping;

   public EntityPlayerStatsCategoryModel(EntityEditorModel editor) {
      super(Component.translatable("cadeditor.gui.player_stats"), editor);
   }

   @Override
   protected void setupEntries() {
      CompoundTag data = this.ensurePlayerTag();
      this.xpLevel = data.getInt("XpLevel");
      this.xpTotal = data.getInt("XpTotal");
      this.xpProgress = data.contains("XpP") ? data.getFloat("XpP") : 0.0F;
      this.foodLevel = data.contains("foodLevel") ? data.getInt("foodLevel") : 20;
      this.foodSaturation = data.contains("foodSaturationLevel") ? data.getFloat("foodSaturationLevel") : 5.0F;
      this.foodExhaustion = data.contains("foodExhaustionLevel") ? data.getFloat("foodExhaustionLevel") : 0.0F;
      this.absorption = data.contains("AbsorptionAmount") ? data.getFloat("AbsorptionAmount") : 0.0F;
      this.sleeping = data.getBoolean("Sleeping");
      this.getEntries()
         .add(new IntegerEntryModel(this, Component.translatable("cadeditor.gui.xp_level"), this.xpLevel, value -> this.xpLevel = Math.max(0, value)));
      this.getEntries()
         .add(new IntegerEntryModel(this, Component.translatable("cadeditor.gui.xp_total"), this.xpTotal, value -> this.xpTotal = Math.max(0, value)));
      this.getEntries()
         .add(
            new FloatEntryModel(this, Component.translatable("cadeditor.gui.xp_progress"), this.xpProgress, value -> this.xpProgress = clamp(value, 0.0F, 1.0F))
         );
      this.getEntries()
         .add(new IntegerEntryModel(this, Component.translatable("cadeditor.gui.food_level"), this.foodLevel, value -> this.foodLevel = clampInt(value, 0, 20)));
      this.getEntries()
         .add(
            new FloatEntryModel(
               this, Component.translatable("cadeditor.gui.food_saturation"), this.foodSaturation, value -> this.foodSaturation = Math.max(0.0F, value)
            )
         );
      this.getEntries()
         .add(
            new FloatEntryModel(
               this, Component.translatable("cadeditor.gui.food_exhaustion"), this.foodExhaustion, value -> this.foodExhaustion = Math.max(0.0F, value)
            )
         );
      this.getEntries()
         .add(new FloatEntryModel(this, Component.translatable("cadeditor.gui.absorption"), this.absorption, value -> this.absorption = Math.max(0.0F, value)));
      this.getEntries().add(new BooleanEntryModel(this, Component.translatable("cadeditor.gui.sleeping"), this.sleeping, value -> this.sleeping = value));
   }

   @Override
   public void apply() {
      super.apply();
      CompoundTag data = this.ensurePlayerTag();
      data.putInt("XpLevel", Math.max(0, this.xpLevel));
      data.putInt("XpTotal", Math.max(0, this.xpTotal));
      data.putFloat("XpP", clamp(this.xpProgress, 0.0F, 1.0F));
      data.putInt("foodLevel", clampInt(this.foodLevel, 0, 20));
      data.putFloat("foodSaturationLevel", Math.max(0.0F, this.foodSaturation));
      data.putFloat("foodExhaustionLevel", Math.max(0.0F, this.foodExhaustion));
      if (this.absorption > 0.0F) {
         data.putFloat("AbsorptionAmount", this.absorption);
      } else {
         data.remove("AbsorptionAmount");
      }

      data.putBoolean("Sleeping", this.sleeping);
      this.syncPlayerInstance();
   }

   private void syncPlayerInstance() {
      Player player = this.getEntity() instanceof Player p ? p : null;
      if (player != null) {
         player.experienceLevel = Math.max(0, this.xpLevel);
         player.totalExperience = Math.max(0, this.xpTotal);
         player.experienceProgress = clamp(this.xpProgress, 0.0F, 1.0F);
         FoodData foodData = player.getFoodData();
         int clampedFood = clampInt(this.foodLevel, 0, 20);
         float clampedSaturation = Math.max(0.0F, this.foodSaturation);
         float clampedExhaustion = Math.max(0.0F, this.foodExhaustion);
         foodData.setFoodLevel(clampedFood);
         foodData.setSaturation(clampedSaturation);
         if (foodData instanceof FoodDataAccessor accessor) {
            accessor.cadeditor$setExhaustionLevel(clampedExhaustion);
         } else {
            CompoundTag foodSyncTag = new CompoundTag();
            foodSyncTag.putInt("foodLevel", clampedFood);
            foodSyncTag.putFloat("foodSaturationLevel", clampedSaturation);
            foodSyncTag.putFloat("foodExhaustionLevel", clampedExhaustion);
            foodData.readAdditionalSaveData(foodSyncTag);
         }

         player.setAbsorptionAmount(Math.max(0.0F, this.absorption));
         if (this.sleeping) {
            player.setSleepingPos(player.blockPosition());
         } else {
            player.stopSleeping();
         }
      }
   }

   private static float clamp(float value, float min, float max) {
      return Math.max(min, Math.min(max, value));
   }

   private static int clampInt(int value, int min, int max) {
      return Math.max(min, Math.min(max, value));
   }

   private CompoundTag ensurePlayerTag() {
      CompoundTag data = this.getData();
      if (data == null) {
         data = new CompoundTag();
         this.getContext().setTag(data);
      }

      return data;
   }
}
