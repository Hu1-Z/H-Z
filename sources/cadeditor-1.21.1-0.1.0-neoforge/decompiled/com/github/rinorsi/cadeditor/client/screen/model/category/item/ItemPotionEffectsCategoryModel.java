package com.github.rinorsi.cadeditor.client.screen.model.category.item;

import com.github.rinorsi.cadeditor.client.ClientCache;
import com.github.rinorsi.cadeditor.client.ClientUtil;
import com.github.rinorsi.cadeditor.client.ModScreenHandler;
import com.github.rinorsi.cadeditor.client.screen.model.ItemEditorModel;
import com.github.rinorsi.cadeditor.client.screen.model.entry.EntryModel;
import com.github.rinorsi.cadeditor.client.screen.model.entry.item.PotionEffectEntryModel;
import com.github.rinorsi.cadeditor.client.screen.model.entry.item.PotionSelectionEntryModel;
import com.github.rinorsi.cadeditor.common.ModTexts;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import net.minecraft.core.Holder;
import net.minecraft.core.Holder.Reference;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.core.HolderLookup.RegistryLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionContents;

public class ItemPotionEffectsCategoryModel extends ItemEditorCategoryModel {
   private List<CompoundTag> collectedCustomEffects;
   private List<CompoundTag> collectedBaseEffects;
   private List<CompoundTag> originalBaseEffectTags = List.of();
   private int originalBaseEntryCount;
   private int currentBaseEntryCount;
   private boolean baseEffectsModified;

   public ItemPotionEffectsCategoryModel(ItemEditorModel editor) {
      super(ModTexts.POTION_EFFECTS, editor);
   }

   @Override
   protected void setupEntries() {
      ItemStack stack = this.getParent().getContext().getItemStack();
      PotionContents contents = (PotionContents)stack.get(DataComponents.POTION_CONTENTS);
      String potionId = "";
      int customColor = Integer.MIN_VALUE;
      this.originalBaseEffectTags = List.of();
      this.originalBaseEntryCount = 0;
      if (contents != null) {
         potionId = contents.potion().flatMap(h -> h.unwrapKey().map(k -> Optional.of(k.location().toString())).orElse(Optional.empty())).orElse("");
         customColor = contents.customColor().orElse(Integer.MIN_VALUE);
         this.originalBaseEffectTags = this.resolveBasePotionEffects(potionId);
         this.originalBaseEntryCount = this.originalBaseEffectTags.size();
         this.originalBaseEffectTags.forEach(tag -> this.getEntries().add(this.createPotionEffectEntry(tag, true)));
         contents.customEffects().forEach(e -> this.getEntries().add(this.createPotionEffectEntry(toTag(e), false)));
      } else {
         potionId = this.getTag().getString("Potion");
         customColor = this.getCustomPotionColor();
         this.originalBaseEffectTags = this.resolveBasePotionEffects(potionId);
         this.originalBaseEntryCount = this.originalBaseEffectTags.size();
         this.originalBaseEffectTags.forEach(tag -> this.getEntries().add(this.createPotionEffectEntry(tag, true)));
         this.getTag()
            .getList("custom_potion_effects", 10)
            .stream()
            .map(CompoundTag.class::cast)
            .map(t -> this.createPotionEffectEntry(t, false))
            .forEach(this.getEntries()::add);
      }

      this.getEntries()
         .add(
            0,
            new PotionSelectionEntryModel(
               this, ModTexts.DEFAULT_POTION, potionId, customColor, p -> this.getOrCreateTag().putString("Potion", p), this::setCustomPotionColor
            )
         );
   }

   @Override
   public int getEntryListStart() {
      return 1;
   }

   @Override
   public EntryModel createNewListEntry() {
      return this.createPotionEffectEntry(null, false);
   }

   @Override
   public void addEntryInList() {
      this.openCustomEffectSelection();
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
      this.collectedCustomEffects = new ArrayList<>();
      this.collectedBaseEffects = new ArrayList<>();
      this.baseEffectsModified = false;
      this.currentBaseEntryCount = 0;
      super.apply();
      if (this.currentBaseEntryCount != this.originalBaseEntryCount) {
         this.baseEffectsModified = true;
      } else if (!this.baseEffectsModified && !tagsEqual(this.collectedBaseEffects, this.originalBaseEffectTags)) {
         this.baseEffectsModified = true;
      }

      ItemStack stack = this.getParent().getContext().getItemStack();
      Provider registry = ClientUtil.registryAccess();
      Optional<RegistryLookup<Potion>> potionLookupOpt = registry.lookup(Registries.POTION);
      Optional<RegistryLookup<MobEffect>> effectLookupOpt = registry.lookup(Registries.MOB_EFFECT);
      List<MobEffectInstance> effects = new ArrayList<>();
      List<CompoundTag> effectiveEffects = new ArrayList<>(this.collectedCustomEffects);
      if (this.baseEffectsModified) {
         effectiveEffects.addAll(this.collectedBaseEffects);
      }

      if (effectLookupOpt.isPresent()) {
         RegistryLookup<MobEffect> effectLookup = effectLookupOpt.get();

         for (CompoundTag c : effectiveEffects) {
            String id = c.getString("id");
            ResourceLocation rl = ResourceLocation.tryParse(id);
            if (rl != null) {
               Optional<Reference<MobEffect>> holderOpt = effectLookup.get(ResourceKey.create(Registries.MOB_EFFECT, rl));
               if (!holderOpt.isEmpty()) {
                  int amplifier = c.getInt("amplifier");
                  int duration = c.contains("duration", 3) ? c.getInt("duration") : 1;
                  boolean ambient = c.getBoolean("ambient");
                  boolean showParticles = !c.contains("show_particles", 1) || c.getBoolean("show_particles");
                  boolean showIcon = c.contains("show_icon", 1) && c.getBoolean("show_icon");
                  effects.add(new MobEffectInstance((Holder)holderOpt.get(), duration, amplifier, ambient, showParticles, showIcon));
               }
            }
         }
      }

      String potionStr = this.getOrCreateTag().getString("Potion");
      if (this.baseEffectsModified && !potionStr.isEmpty()) {
         potionStr = "";
         this.getOrCreateTag().putString("Potion", potionStr);
         if (!this.getEntries().isEmpty() && this.getEntries().get(0) instanceof PotionSelectionEntryModel selection) {
            selection.setValue(potionStr);
            selection.apply();
         }
      }

      int customColor = this.getCustomPotionColor();
      PotionContents contents = null;
      if (potionLookupOpt.isPresent()) {
         RegistryLookup<Potion> potionLookup = potionLookupOpt.get();
         ResourceLocation rl = potionStr.isEmpty() ? ResourceLocation.parse("minecraft:empty") : ResourceLocation.tryParse(potionStr);
         Optional<Holder<Potion>> pot = Optional.empty();
         if (!this.baseEffectsModified && rl != null) {
            Optional<Reference<Potion>> potHolder = potionLookup.get(ResourceKey.create(Registries.POTION, rl));
            if (potHolder.isPresent()) {
               pot = Optional.of((Holder<Potion>)potHolder.get());
            }
         }

         contents = new PotionContents(pot, customColor != Integer.MIN_VALUE ? Optional.of(customColor) : Optional.empty(), effects);
      }

      if (contents != null) {
         stack.set(DataComponents.POTION_CONTENTS, contents);
      } else {
         stack.remove(DataComponents.POTION_CONTENTS);
      }

      if (this.getData().contains("tag", 10)) {
         CompoundTag tag = this.getTag();
         tag.remove("Potion");
         tag.remove("CustomPotionColor");
         tag.remove("custom_potion_effects");
      }
   }

   private int getCustomPotionColor() {
      return this.getTag().contains("CustomPotionColor", 3) ? this.getTag().getInt("CustomPotionColor") : Integer.MIN_VALUE;
   }

   private void setCustomPotionColor(int color) {
      if (color != Integer.MIN_VALUE) {
         this.getOrCreateTag().putInt("CustomPotionColor", color);
      } else {
         this.getOrCreateTag().remove("CustomPotionColor");
      }
   }

   private EntryModel createPotionEffectEntry(CompoundTag tag, boolean baseEffect) {
      if (tag != null) {
         String id = tag.getString("id");
         int amplifier = tag.getInt("amplifier");
         int duration = tag.contains("duration", 3) ? tag.getInt("duration") : 1;
         boolean ambient = tag.getBoolean("ambient");
         boolean showParticles = !tag.contains("show_particles", 1) || tag.getBoolean("show_particles");
         boolean showIcon = tag.getBoolean("show_icon");
         return new PotionEffectEntryModel(this, id, amplifier, duration, ambient, showParticles, showIcon, this::collectPotionEffect, baseEffect, tag);
      } else {
         String defaultId = MobEffects.MOVEMENT_SPEED.unwrapKey().map(key -> key.location().toString()).orElse("minecraft:movement_speed");
         return new PotionEffectEntryModel(this, defaultId, 0, 1, false, true, true, this::collectPotionEffect);
      }
   }

   private void collectPotionEffect(PotionEffectEntryModel entry) {
      CompoundTag tag = entry.toCompoundTag();
      if (entry.isBaseEffect()) {
         this.currentBaseEntryCount++;
         this.collectedBaseEffects.add(tag.copy());
         if (entry.isModifiedFromOriginal()) {
            this.baseEffectsModified = true;
         }
      } else {
         this.collectedCustomEffects.add(tag.copy());
      }
   }

   private List<CompoundTag> resolveBasePotionEffects(String potionId) {
      if (potionId != null && !potionId.isEmpty()) {
         Optional<RegistryLookup<Potion>> lookupOpt = ClientUtil.registryAccess().lookup(Registries.POTION);
         if (lookupOpt.isEmpty()) {
            return List.of();
         }

         ResourceLocation rl = ResourceLocation.tryParse(potionId);
         if (rl == null) {
            return List.of();
         }

         Optional<Reference<Potion>> holderOpt = lookupOpt.get().get(ResourceKey.create(Registries.POTION, rl));
         if (holderOpt.isEmpty()) {
            return List.of();
         }

         List<CompoundTag> result = new ArrayList<>();
         ((Potion)holderOpt.get().value()).getEffects().forEach(effect -> result.add(toTag(effect)));
         return List.copyOf(result);
      } else {
         return List.of();
      }
   }

   private static boolean tagsEqual(List<CompoundTag> a, List<CompoundTag> b) {
      if (a.size() != b.size()) {
         return false;
      }

      for (int i = 0; i < a.size(); i++) {
         if (!Objects.equals(a.get(i), b.get(i))) {
            return false;
         }
      }

      return true;
   }

   private static CompoundTag toTag(MobEffectInstance e) {
      CompoundTag tag = new CompoundTag();
      String id = e.getEffect().unwrapKey().map(k -> k.location().toString()).orElse("");
      tag.putString("id", id);
      tag.putInt("amplifier", e.getAmplifier());
      tag.putInt("duration", e.getDuration());
      tag.putBoolean("ambient", e.isAmbient());
      tag.putBoolean("show_particles", e.isVisible());
      tag.putBoolean("show_icon", e.showIcon());
      return tag;
   }

   private void openCustomEffectSelection() {
      Set<ResourceLocation> current = this.collectCustomEffectIds();
      ModScreenHandler.openListSelectionScreen(
         ModTexts.EFFECTS.copy(), "", ClientCache.getEffectSelectionItems(), value -> {}, true, this::applyCustomSelection, current
      );
   }

   private void applyCustomSelection(List<ResourceLocation> selected) {
      Map<ResourceLocation, PotionEffectEntryModel> existing = new LinkedHashMap<>();

      for (EntryModel entry : this.getEntries()) {
         if (entry instanceof PotionEffectEntryModel effect && !effect.isBaseEffect()) {
            ResourceLocation id = ResourceLocation.tryParse(effect.getValue());
            if (id != null) {
               existing.putIfAbsent(id, effect);
            }
         }
      }

      List<PotionEffectEntryModel> desired = new ArrayList<>();
      if (selected != null) {
         for (ResourceLocation id : selected) {
            PotionEffectEntryModel entry = existing.remove(id);
            if (entry == null) {
               entry = (PotionEffectEntryModel)this.createPotionEffectEntry(null, false);
               entry.setValue(id.toString());
            }

            desired.add(entry);
         }
      }

      this.replaceCustomEffectEntries(desired);
   }

   private void replaceCustomEffectEntries(List<PotionEffectEntryModel> customEntries) {
      int insertionIndex;
      for (insertionIndex = this.getEntryListStart(); insertionIndex < this.getEntries().size(); insertionIndex++) {
         EntryModel model = this.getEntries().get(insertionIndex);
         if (!(model instanceof PotionEffectEntryModel effect) || !effect.isBaseEffect()) {
            break;
         }
      }

      int endExclusive = this.getEntries().size() - (this.canAddEntryInList() ? 1 : 0);

      for (int i = endExclusive - 1; i >= insertionIndex; i--) {
         this.getEntries().remove(i);
      }

      this.getEntries().addAll(insertionIndex, customEntries);
      this.updateEntryListIndexes();
   }

   private Set<ResourceLocation> collectCustomEffectIds() {
      Set<ResourceLocation> ids = new LinkedHashSet<>();

      for (EntryModel entry : this.getEntries()) {
         if (entry instanceof PotionEffectEntryModel effect && !effect.isBaseEffect()) {
            ResourceLocation id = ResourceLocation.tryParse(effect.getValue());
            if (id != null) {
               ids.add(id);
            }
         }
      }

      return ids;
   }
}
