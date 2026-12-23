package com.github.rinorsi.cadeditor.client.screen.model.category.item;

import com.github.rinorsi.cadeditor.client.ClientUtil;
import com.github.rinorsi.cadeditor.client.screen.model.ItemEditorModel;
import com.github.rinorsi.cadeditor.client.screen.model.entry.item.InstrumentSelectionEntryModel;
import com.github.rinorsi.cadeditor.common.ModTexts;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.core.Holder.Reference;
import net.minecraft.core.HolderLookup.RegistryLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Instrument;
import net.minecraft.world.item.ItemStack;

public class ItemInstrumentCategoryModel extends ItemEditorCategoryModel {
   private String instrumentId = "";
   private InstrumentSelectionEntryModel instrumentEntry;

   public ItemInstrumentCategoryModel(ItemEditorModel editor) {
      super(ModTexts.INSTRUMENT, editor);
   }

   @Override
   protected void setupEntries() {
      ItemStack stack = this.getParent().getContext().getItemStack();
      Holder<Instrument> instrument = (Holder<Instrument>)stack.get(DataComponents.INSTRUMENT);
      if (instrument != null) {
         this.instrumentId = instrument.unwrapKey().map(ResourceKey::location).<String>map(ResourceLocation::toString).orElse("");
      }

      this.instrumentEntry = new InstrumentSelectionEntryModel(this, this.instrumentId, value -> this.instrumentId = value == null ? "" : value.trim());
      this.getEntries().add(this.instrumentEntry);
   }

   @Override
   public void apply() {
      super.apply();
      ItemStack stack = this.getParent().getContext().getItemStack();
      RegistryLookup<Instrument> lookup = (RegistryLookup<Instrument>)ClientUtil.registryAccess().lookup(Registries.INSTRUMENT).orElse(null);
      if (lookup != null && !this.instrumentId.isBlank()) {
         ResourceLocation location = ResourceLocation.tryParse(this.instrumentId);
         if (location == null) {
            this.instrumentEntry.setValid(false);
         } else {
            Optional<Reference<Instrument>> instrumentHolder = lookup.get(ResourceKey.create(Registries.INSTRUMENT, location));
            if (instrumentHolder.isEmpty()) {
               this.instrumentEntry.setValid(false);
            } else {
               this.instrumentEntry.setValid(true);
               stack.set(DataComponents.INSTRUMENT, instrumentHolder.get());
            }
         }
      } else {
         this.instrumentEntry.setValid(true);
         stack.remove(DataComponents.INSTRUMENT);
      }
   }
}
