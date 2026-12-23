package com.github.rinorsi.cadeditor.client.screen.model.category.entity.player;

import com.github.rinorsi.cadeditor.client.ClientCache;
import com.github.rinorsi.cadeditor.client.ModScreenHandler;
import com.github.rinorsi.cadeditor.client.screen.model.EntityEditorModel;
import com.github.rinorsi.cadeditor.client.screen.model.category.entity.EntityCategoryModel;
import com.github.rinorsi.cadeditor.client.screen.model.entry.EntryModel;
import com.github.rinorsi.cadeditor.client.screen.model.entry.item.PotionEffectEntryModel;
import com.github.rinorsi.cadeditor.common.ModTexts;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

public class EntityPlayerStatusEffectsCategoryModel extends EntityCategoryModel {
   private static final String EFFECTS_TAG = "ActiveEffects";

   public EntityPlayerStatusEffectsCategoryModel(EntityEditorModel editor) {
      super(Component.translatable("cadeditor.gui.player_effects"), editor);
   }

   @Override
   protected void setupEntries() {
      for (Tag element : this.ensurePlayerTag().getList("ActiveEffects", 10)) {
         if (element instanceof CompoundTag compound) {
            this.getEntries().add(this.createEffectEntry(compound));
         }
      }
   }

   @Override
   public int getEntryListStart() {
      return 0;
   }

   @Override
   public EntryModel createNewListEntry() {
      return this.createEffectEntry(new CompoundTag());
   }

   @Override
   protected boolean canAddEntryInList() {
      return true;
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
      super.apply();
      ListTag list = new ListTag();

      for (EntryModel entry : this.getEntries()) {
         if (entry instanceof PotionEffectEntryModel effect) {
            String id = effect.getValue();
            if (id != null && !id.isBlank()) {
               list.add(effect.toCompoundTag());
            }
         }
      }

      CompoundTag data = this.ensurePlayerTag();
      if (list.isEmpty()) {
         data.remove("ActiveEffects");
      } else {
         data.put("ActiveEffects", list);
      }

      this.getContext().setTag(data);
   }

   private PotionEffectEntryModel createEffectEntry(CompoundTag tag) {
      String id = "";
      int amplifier = 0;
      int duration = 200;
      boolean ambient = false;
      boolean showParticles = true;
      boolean showIcon = true;
      if (tag != null) {
         if (tag.contains("id", 8)) {
            id = tag.getString("id");
         } else if (tag.contains("Id", 1)) {
            id = Integer.toString(Byte.toUnsignedInt(tag.getByte("Id")));
         }

         amplifier = tag.contains("amplifier", 3) ? tag.getInt("amplifier") : tag.getInt("Amplifier");
         if (tag.contains("duration", 3)) {
            duration = Math.max(1, tag.getInt("duration"));
         } else if (tag.contains("Duration", 3)) {
            duration = Math.max(1, tag.getInt("Duration"));
         }

         ambient = tag.contains("ambient", 1) ? tag.getBoolean("ambient") : tag.getBoolean("Ambient");
         showParticles = !tag.contains("show_particles", 1) || tag.getBoolean("show_particles");
         if (tag.contains("ShowParticles", 1)) {
            showParticles = tag.getBoolean("ShowParticles");
         }

         showIcon = !tag.contains("show_icon", 1) || tag.getBoolean("show_icon");
         if (tag.contains("ShowIcon", 1)) {
            showIcon = tag.getBoolean("ShowIcon");
         }
      }

      return new PotionEffectEntryModel(this, id, Math.max(0, amplifier), Math.max(1, duration), ambient, showParticles, showIcon, updated -> {});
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
               entry = this.createEffectEntry(new CompoundTag());
               entry.setValue(id.toString());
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

   private CompoundTag ensurePlayerTag() {
      CompoundTag data = this.getData();
      if (data == null) {
         data = new CompoundTag();
         this.getContext().setTag(data);
      }

      return data;
   }
}
