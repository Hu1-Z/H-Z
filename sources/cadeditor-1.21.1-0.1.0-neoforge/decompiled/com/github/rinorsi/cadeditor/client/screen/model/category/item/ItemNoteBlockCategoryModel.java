package com.github.rinorsi.cadeditor.client.screen.model.category.item;

import com.github.rinorsi.cadeditor.client.ClientUtil;
import com.github.rinorsi.cadeditor.client.screen.model.ItemEditorModel;
import com.github.rinorsi.cadeditor.client.screen.model.entry.item.SoundEventSelectionEntryModel;
import com.github.rinorsi.cadeditor.common.ModTexts;
import java.util.Optional;
import net.minecraft.core.Holder.Reference;
import net.minecraft.core.HolderLookup.RegistryLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.ItemStack;

public class ItemNoteBlockCategoryModel extends ItemEditorCategoryModel {
   private String soundId = "";
   private SoundEventSelectionEntryModel soundEntry;

   public ItemNoteBlockCategoryModel(ItemEditorModel editor) {
      super(ModTexts.NOTE_BLOCK_SOUND_CATEGORY, editor);
   }

   @Override
   protected void setupEntries() {
      ItemStack stack = this.getParent().getContext().getItemStack();
      ResourceLocation current = (ResourceLocation)stack.get(DataComponents.NOTE_BLOCK_SOUND);
      if (current != null) {
         this.soundId = current.toString();
      }

      String namespace = this.soundId.contains(":") ? this.soundId.substring(0, this.soundId.indexOf(58)) : "minecraft";
      this.soundEntry = new SoundEventSelectionEntryModel(
         this, ModTexts.NOTE_BLOCK_SOUND, this.soundId, value -> this.soundId = value == null ? "" : value.trim(), "namespace:" + namespace
      );
      this.getEntries().add(this.soundEntry);
   }

   @Override
   public void apply() {
      super.apply();
      ItemStack stack = this.getParent().getContext().getItemStack();
      if (this.soundId.isBlank()) {
         this.soundEntry.setValid(true);
         stack.remove(DataComponents.NOTE_BLOCK_SOUND);
      } else {
         ResourceLocation location = ClientUtil.parseResourceLocation(this.soundId);
         if (location == null) {
            this.soundEntry.setValid(false);
         } else {
            RegistryLookup<SoundEvent> lookup = (RegistryLookup<SoundEvent>)ClientUtil.registryAccess().lookup(Registries.SOUND_EVENT).orElse(null);
            if (lookup == null) {
               this.soundEntry.setValid(false);
            } else {
               Optional<Reference<SoundEvent>> holder = lookup.get(ResourceKey.create(Registries.SOUND_EVENT, location));
               if (holder.isEmpty()) {
                  this.soundEntry.setValid(false);
               } else {
                  this.soundEntry.setValid(true);
                  stack.set(DataComponents.NOTE_BLOCK_SOUND, location);
               }
            }
         }
      }
   }
}
