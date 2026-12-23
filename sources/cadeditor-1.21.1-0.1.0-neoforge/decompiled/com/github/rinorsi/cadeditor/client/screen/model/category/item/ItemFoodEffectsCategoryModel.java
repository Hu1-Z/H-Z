package com.github.rinorsi.cadeditor.client.screen.model.category.item;

import com.github.rinorsi.cadeditor.client.ClientCache;
import com.github.rinorsi.cadeditor.client.ClientUtil;
import com.github.rinorsi.cadeditor.client.ModScreenHandler;
import com.github.rinorsi.cadeditor.client.screen.model.ItemEditorModel;
import com.github.rinorsi.cadeditor.client.screen.model.entry.EntryModel;
import com.github.rinorsi.cadeditor.client.screen.model.entry.item.FoodEffectEntryModel;
import com.github.rinorsi.cadeditor.client.util.CompatFood;
import com.github.rinorsi.cadeditor.common.ModTexts;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup.RegistryLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties.PossibleEffect;

public class ItemFoodEffectsCategoryModel extends ItemEditorCategoryModel {
   private static final int MAX_DURATION_TICKS = 72000;
   private static final int MAX_AMPLIFIER = 255;
   private static final int DEFAULT_SELECTION_DURATION = 160;
   private static final float DEFAULT_SELECTION_PROBABILITY = 1.0F;
   private final FoodComponentState state;
   private List<PossibleEffect> stagedEffects = List.of();

   public ItemFoodEffectsCategoryModel(ItemEditorModel editor) {
      super(ModTexts.gui("food_effects"), editor);
      this.state = editor.getFoodState();
   }

   @Override
   protected void setupEntries() {
      this.state.getEffects().forEach(effect -> this.getEntries().add(this.createFoodEffectEntry(effect)));
   }

   @Override
   public int getEntryListStart() {
      return 0;
   }

   @Override
   public EntryModel createNewListEntry() {
      return this.createFoodEffectEntry(null);
   }

   @Override
   public void addEntryInList() {
      this.openEffectSelection();
   }

   @Override
   public int getEntryHeight() {
      return 50;
   }

   @Override
   protected MutableComponent getAddListEntryButtonTooltip() {
      return ModTexts.EFFECT;
   }

   @Override
   public void apply() {
      if (!this.state.isEnabled()) {
         this.stagedEffects = List.of();
      } else {
         this.stagedEffects = new ArrayList<>();
         super.apply();
         this.state.setEffects(this.stagedEffects);
         this.getParent().applyFoodComponent();
      }
   }

   private EntryModel createFoodEffectEntry(PossibleEffect effect) {
      if (effect != null) {
         MobEffectInstance instance = effect.effect();
         String id = instance.getEffect().unwrapKey().map(key -> key.location().toString()).orElse("minecraft:empty");
         return new FoodEffectEntryModel(
            this,
            id,
            instance.getAmplifier(),
            instance.getDuration(),
            instance.isAmbient(),
            instance.isVisible(),
            instance.showIcon(),
            effect.probability(),
            this::addFoodEffect
         );
      } else {
         String defaultId = MobEffects.MOVEMENT_SPEED.unwrapKey().map(key -> key.location().toString()).orElse("minecraft:movement_speed");
         return new FoodEffectEntryModel(this, defaultId, 0, 1, false, true, true, 1.0, this::addFoodEffect);
      }
   }

   private void addFoodEffect(String id, int amplifier, int duration, boolean ambient, boolean showParticles, boolean showIcon, float probability) {
      Optional<RegistryLookup<MobEffect>> registryOpt = ClientUtil.registryAccess().lookup(Registries.MOB_EFFECT);
      if (!registryOpt.isEmpty()) {
         ResourceLocation rl = ResourceLocation.tryParse(id);
         if (rl != null) {
            Holder<MobEffect> holder = (Holder<MobEffect>)registryOpt.get().get(ResourceKey.create(Registries.MOB_EFFECT, rl)).orElse(null);
            if (holder != null) {
               int clampedDuration = Math.max(1, Math.min(duration, 72000));
               int clampedAmplifier = Math.max(0, Math.min(amplifier, 255));
               MobEffectInstance instance = new MobEffectInstance(holder, clampedDuration, clampedAmplifier, ambient, showParticles, showIcon);
               List<PossibleEffect> list;
               if (this.stagedEffects instanceof ArrayList<PossibleEffect> existing) {
                  list = existing;
               } else {
                  list = new ArrayList<>();
                  this.stagedEffects = list;
               }

               CompatFood.makePossibleEffect(instance, probability).ifPresent(list::add);
            }
         }
      }
   }

   private void openEffectSelection() {
      Set<ResourceLocation> selected = this.collectEffectIds();
      ModScreenHandler.openListSelectionScreen(
         ModTexts.EFFECTS.copy(), "", ClientCache.getEffectSelectionItems(), value -> {}, true, this::applySelectedEffects, selected
      );
   }

   private void applySelectedEffects(List<ResourceLocation> selections) {
      Map<ResourceLocation, FoodEffectEntryModel> existing = new LinkedHashMap<>();

      for (EntryModel entry : this.getEntries()) {
         if (entry instanceof FoodEffectEntryModel effect) {
            ResourceLocation id = ResourceLocation.tryParse(effect.getValue());
            if (id != null) {
               existing.putIfAbsent(id, effect);
            }
         }
      }

      List<FoodEffectEntryModel> desired = new ArrayList<>();
      if (selections != null) {
         for (ResourceLocation id : selections) {
            FoodEffectEntryModel entry = existing.remove(id);
            if (entry == null) {
               entry = (FoodEffectEntryModel)this.createFoodEffectEntry(null);
               entry.setValue(id.toString());
               entry.setDuration(160);
               entry.setUseSeconds(true);
               entry.setProbability(1.0);
               entry.setAmplifier(0);
               entry.setAmbient(false);
               entry.setShowParticles(true);
               entry.setShowIcon(true);
            }

            desired.add(entry);
         }
      }

      this.replaceEffectEntries(desired);
   }

   private void replaceEffectEntries(List<FoodEffectEntryModel> entries) {
      int start = this.getEntryListStart();
      int endExclusive = this.getEntries().size() - (this.canAddEntryInList() ? 1 : 0);

      for (int i = endExclusive - 1; i >= start; i--) {
         this.getEntries().remove(i);
      }

      this.getEntries().addAll(start, entries);
      this.updateEntryListIndexes();
   }

   private Set<ResourceLocation> collectEffectIds() {
      Set<ResourceLocation> ids = new LinkedHashSet<>();

      for (EntryModel entry : this.getEntries()) {
         if (entry instanceof FoodEffectEntryModel effect) {
            ResourceLocation id = ResourceLocation.tryParse(effect.getValue());
            if (id != null) {
               ids.add(id);
            }
         }
      }

      return ids;
   }
}
