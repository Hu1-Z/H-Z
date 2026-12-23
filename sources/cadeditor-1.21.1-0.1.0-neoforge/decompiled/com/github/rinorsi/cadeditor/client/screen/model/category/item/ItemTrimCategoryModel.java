package com.github.rinorsi.cadeditor.client.screen.model.category.item;

import com.github.rinorsi.cadeditor.client.ClientUtil;
import com.github.rinorsi.cadeditor.client.screen.model.ItemEditorModel;
import com.github.rinorsi.cadeditor.client.screen.model.entry.BooleanEntryModel;
import com.github.rinorsi.cadeditor.client.screen.model.entry.item.TrimMaterialSelectionEntryModel;
import com.github.rinorsi.cadeditor.client.screen.model.entry.item.TrimPatternSelectionEntryModel;
import com.github.rinorsi.cadeditor.common.ModTexts;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.core.Holder.Reference;
import net.minecraft.core.HolderLookup.RegistryLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.armortrim.ArmorTrim;
import net.minecraft.world.item.armortrim.TrimMaterial;
import net.minecraft.world.item.armortrim.TrimPattern;

public class ItemTrimCategoryModel extends ItemEditorCategoryModel {
   private String patternId = "";
   private String materialId = "";
   private boolean showInTooltip = true;
   private TrimPatternSelectionEntryModel patternEntry;
   private TrimMaterialSelectionEntryModel materialEntry;

   public ItemTrimCategoryModel(ItemEditorModel editor) {
      super(ModTexts.TRIM, editor);
   }

   @Override
   protected void setupEntries() {
      ItemStack stack = this.getParent().getContext().getItemStack();
      ArmorTrim trim = (ArmorTrim)stack.get(DataComponents.TRIM);
      if (trim != null) {
         this.patternId = trim.pattern().unwrapKey().map(ResourceKey::location).<String>map(ResourceLocation::toString).orElse("");
         this.materialId = trim.material().unwrapKey().map(ResourceKey::location).<String>map(ResourceLocation::toString).orElse("");
         this.showInTooltip = !trim.withTooltip(false).equals(trim);
      } else {
         this.showInTooltip = true;
      }

      this.patternEntry = new TrimPatternSelectionEntryModel(this, this.patternId, value -> this.patternId = value == null ? "" : value.trim());
      this.materialEntry = new TrimMaterialSelectionEntryModel(this, this.materialId, value -> this.materialId = value == null ? "" : value.trim());
      this.patternEntry.setPlaceholder("minecraft:coast");
      this.materialEntry.setPlaceholder("minecraft:diamond");
      this.getEntries().add(this.patternEntry);
      this.getEntries().add(this.materialEntry);
      this.getEntries().add(new BooleanEntryModel(this, ModTexts.TRIM_SHOW_TOOLTIP, this.showInTooltip, value -> this.showInTooltip = value == null || value));
   }

   @Override
   public void apply() {
      super.apply();
      ItemStack stack = this.getParent().getContext().getItemStack();
      RegistryLookup<TrimPattern> patternLookup = (RegistryLookup<TrimPattern>)ClientUtil.registryAccess().lookup(Registries.TRIM_PATTERN).orElse(null);
      RegistryLookup<TrimMaterial> materialLookup = (RegistryLookup<TrimMaterial>)ClientUtil.registryAccess().lookup(Registries.TRIM_MATERIAL).orElse(null);
      Optional<Reference<TrimPattern>> patternHolder = this.resolvePattern(patternLookup, this.patternId);
      Optional<Reference<TrimMaterial>> materialHolder = this.resolveMaterial(materialLookup, this.materialId);
      if (!patternHolder.isEmpty() && !materialHolder.isEmpty()) {
         this.patternEntry.setValid(true);
         this.materialEntry.setValid(true);
         ArmorTrim trim = new ArmorTrim((Holder)materialHolder.get(), (Holder)patternHolder.get(), this.showInTooltip);
         stack.set(DataComponents.TRIM, trim);
         CompoundTag data = this.getData();
         if (data != null && data.contains("components")) {
            CompoundTag components = data.getCompound("components");
            components.remove("minecraft:trim");
            if (components.isEmpty()) {
               data.remove("components");
            }
         }
      } else {
         this.patternEntry.setValid(patternHolder.isPresent());
         this.materialEntry.setValid(materialHolder.isPresent());
      }
   }

   private Optional<Reference<TrimPattern>> resolvePattern(RegistryLookup<TrimPattern> lookup, String id) {
      if (lookup == null) {
         return Optional.empty();
      }

      ResourceLocation rl = id.isBlank() ? null : ResourceLocation.tryParse(id);
      return rl == null ? Optional.empty() : lookup.get(ResourceKey.create(Registries.TRIM_PATTERN, rl));
   }

   private Optional<Reference<TrimMaterial>> resolveMaterial(RegistryLookup<TrimMaterial> lookup, String id) {
      if (lookup == null) {
         return Optional.empty();
      }

      ResourceLocation rl = id.isBlank() ? null : ResourceLocation.tryParse(id);
      return rl == null ? Optional.empty() : lookup.get(ResourceKey.create(Registries.TRIM_MATERIAL, rl));
   }
}
