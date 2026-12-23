package com.github.rinorsi.cadeditor.client.screen.model.category.item;

import com.github.rinorsi.cadeditor.client.ClientCache;
import com.github.rinorsi.cadeditor.client.ClientUtil;
import com.github.rinorsi.cadeditor.client.ModScreenHandler;
import com.github.rinorsi.cadeditor.client.screen.model.ItemEditorModel;
import com.github.rinorsi.cadeditor.client.screen.model.entry.EntryModel;
import com.github.rinorsi.cadeditor.client.screen.model.entry.item.PotionEffectEntryModel;
import com.github.rinorsi.cadeditor.common.ModTexts;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import net.minecraft.core.Holder;
import net.minecraft.core.Holder.Reference;
import net.minecraft.core.HolderLookup.RegistryLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.SuspiciousStewEffects;
import net.minecraft.world.item.component.SuspiciousStewEffects.Entry;

public class ItemSuspiciousStewEffectsCategoryModel extends ItemEditorCategoryModel {
   private final List<Entry> stagedEffects = new ArrayList<>();

   public ItemSuspiciousStewEffectsCategoryModel(ItemEditorModel editor) {
      super(ModTexts.gui("suspicious_stew_effects"), editor);
   }

   @Override
   protected void setupEntries() {
      List<ItemSuspiciousStewEffectsCategoryModel.EffectData> effects = this.readEffects();
      if (effects.isEmpty()) {
         this.getEntries().add(this.createEffectEntry(null));
      } else {
         for (ItemSuspiciousStewEffectsCategoryModel.EffectData e : effects) {
            this.getEntries().add(this.createEffectEntry(e));
         }
      }
   }

   private List<ItemSuspiciousStewEffectsCategoryModel.EffectData> readEffects() {
      ItemStack stack = this.getParent().getContext().getItemStack();
      SuspiciousStewEffects component = (SuspiciousStewEffects)stack.get(DataComponents.SUSPICIOUS_STEW_EFFECTS);
      if (component != null) {
         List<ItemSuspiciousStewEffectsCategoryModel.EffectData> effects = new ArrayList<>();
         component.effects().forEach(entry -> {
            String idx = entry.effect().unwrapKey().map(key -> key.location().toString()).orElse("minecraft:empty");
            effects.add(new ItemSuspiciousStewEffectsCategoryModel.EffectData(idx, entry.duration()));
         });
         if (!effects.isEmpty()) {
            return effects;
         }
      }

      CompoundTag data = this.getData();
      if (data != null && data.contains("components", 10)) {
         CompoundTag comps = data.getCompound("components");
         if (!comps.contains("minecraft:suspicious_stew_effects", 9)) {
            return List.of();
         }

         ListTag list = comps.getList("minecraft:suspicious_stew_effects", 10);
         List<ItemSuspiciousStewEffectsCategoryModel.EffectData> out = new ArrayList<>(list.size());

         for (int i = 0; i < list.size(); i++) {
            CompoundTag c = list.getCompound(i);
            if (c.contains("id", 8)) {
               String id = c.getString("id");
               int duration = c.contains("duration", 3) ? c.getInt("duration") : 160;
               out.add(new ItemSuspiciousStewEffectsCategoryModel.EffectData(id, duration));
            }
         }

         return out;
      } else {
         return List.of();
      }
   }

   @Override
   public int getEntryListStart() {
      return 0;
   }

   @Override
   public EntryModel createNewListEntry() {
      return this.createEffectEntry(null);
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
   public void apply() {
      this.stagedEffects.clear();
      super.apply();
      ItemStack stack = this.getParent().getContext().getItemStack();
      if (this.stagedEffects.isEmpty()) {
         stack.remove(DataComponents.SUSPICIOUS_STEW_EFFECTS);
      } else {
         stack.set(DataComponents.SUSPICIOUS_STEW_EFFECTS, new SuspiciousStewEffects(List.copyOf(this.stagedEffects)));
      }
   }

   private EntryModel createEffectEntry(ItemSuspiciousStewEffectsCategoryModel.EffectData data) {
      if (data != null) {
         return new PotionEffectEntryModel(this, data.id(), 0, data.duration(), false, true, true, this::collectEffect);
      }

      String defaultId = MobEffects.MOVEMENT_SPEED.unwrapKey().map(key -> key.location().toString()).orElse("minecraft:movement_speed");
      return new PotionEffectEntryModel(this, defaultId, 0, 160, false, true, true, this::collectEffect);
   }

   private void collectEffect(PotionEffectEntryModel entry) {
      ResourceLocation rl = ResourceLocation.tryParse(entry.getValue());
      if (rl != null) {
         Optional<RegistryLookup<MobEffect>> lookupOpt = ClientUtil.registryAccess().lookup(Registries.MOB_EFFECT);
         if (!lookupOpt.isEmpty()) {
            Optional<Reference<MobEffect>> holder = lookupOpt.get().get(ResourceKey.create(Registries.MOB_EFFECT, rl));
            if (!holder.isEmpty()) {
               int duration = Math.max(1, entry.getDuration());
               this.stagedEffects.add(new Entry((Holder)holder.get(), duration));
            }
         }
      }
   }

   private void openEffectSelection() {
      Set<ResourceLocation> current = this.collectEffectIds();
      ModScreenHandler.openListSelectionScreen(
         ModTexts.EFFECTS.copy(), "", ClientCache.getEffectSelectionItems(), value -> {}, true, this::applySelectedEffects, current
      );
   }

   private void applySelectedEffects(List<ResourceLocation> selected) {
      Map<ResourceLocation, PotionEffectEntryModel> existing = new LinkedHashMap<>();

      for (EntryModel entry : this.getEntries()) {
         if (entry instanceof PotionEffectEntryModel effect) {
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
               entry = (PotionEffectEntryModel)this.createEffectEntry(new ItemSuspiciousStewEffectsCategoryModel.EffectData(id.toString(), 160));
            }

            desired.add(entry);
         }
      }

      this.replaceEffectEntries(desired);
   }

   private void replaceEffectEntries(List<PotionEffectEntryModel> entries) {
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
         if (entry instanceof PotionEffectEntryModel effect) {
            ResourceLocation id = ResourceLocation.tryParse(effect.getValue());
            if (id != null) {
               ids.add(id);
            }
         }
      }

      return ids;
   }

   private record EffectData(String id, int duration) {
   }
}
