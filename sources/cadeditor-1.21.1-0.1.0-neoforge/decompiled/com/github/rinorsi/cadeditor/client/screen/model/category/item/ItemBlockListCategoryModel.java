package com.github.rinorsi.cadeditor.client.screen.model.category.item;

import com.github.rinorsi.cadeditor.client.ClientUtil;
import com.github.rinorsi.cadeditor.client.screen.model.ItemEditorModel;
import com.github.rinorsi.cadeditor.client.screen.model.entry.BlockSelectionEntryModel;
import com.github.rinorsi.cadeditor.client.screen.model.entry.EntryModel;
import com.github.rinorsi.cadeditor.common.ModTexts;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.advancements.critereon.BlockPredicate;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Holder.Reference;
import net.minecraft.core.HolderLookup.RegistryLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.AdventureModePredicate;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;

public class ItemBlockListCategoryModel extends ItemEditorCategoryModel {
   private final String tagName;
   private ListTag newBlocks;

   public ItemBlockListCategoryModel(Component name, ItemEditorModel editor, String tagName) {
      super(name, editor);
      this.tagName = tagName;
   }

   @Override
   protected void setupEntries() {
      ListTag nbtList = this.getTag().getList(this.tagName, 8);
      if (!nbtList.isEmpty()) {
         nbtList.stream().<String>map(Tag::getAsString).map(this::createBlockEntry).forEach(this.getEntries()::add);
      } else {
         CompoundTag data = this.getData();
         if (data.contains("components", 10)) {
            CompoundTag components = data.getCompound("components");
            String key = "CanDestroy".equals(this.tagName) ? "minecraft:can_break" : "minecraft:can_place_on";
            if (components.contains(key, 10)) {
               CompoundTag comp = components.getCompound(key);
               if (comp.contains("predicates", 9)) {
                  for (Tag predicateTag : comp.getList("predicates", 10)) {
                     if (predicateTag instanceof CompoundTag predicate && predicate.contains("blocks")) {
                        this.readComponentBlocks(predicate.get("blocks"));
                     }
                  }
               }
            }
         }
      }
   }

   @Override
   public int getEntryListStart() {
      return 0;
   }

   @Override
   public EntryModel createNewListEntry() {
      return this.createBlockEntry("");
   }

   private EntryModel createBlockEntry(String id) {
      return new BlockSelectionEntryModel(this, null, id, this::addBlock);
   }

   @Override
   protected MutableComponent getAddListEntryButtonTooltip() {
      return ModTexts.BLOCK;
   }

   @Override
   public void apply() {
      this.newBlocks = new ListTag();
      super.apply();
      if (!this.newBlocks.isEmpty()) {
         this.getOrCreateTag().put(this.tagName, this.newBlocks);
      } else if (this.getOrCreateTag().contains(this.tagName)) {
         this.getOrCreateTag().remove(this.tagName);
      }

      ItemStack stack = this.getParent().getContext().getItemStack();
      List<BlockPredicate> predicates = new ArrayList<>();
      Optional<RegistryLookup<Block>> lookupOpt = ClientUtil.registryAccess().lookup(Registries.BLOCK);
      if (lookupOpt.isPresent()) {
         RegistryLookup<Block> lookup = lookupOpt.get();

         for (Tag t : this.newBlocks) {
            if (t instanceof StringTag s) {
               ResourceLocation rl = ResourceLocation.tryParse(s.getAsString());
               if (rl != null) {
                  ResourceKey<Block> key = ResourceKey.create(Registries.BLOCK, rl);
                  Optional<Reference<Block>> holder = lookup.get(key);
                  holder.ifPresent(h -> predicates.add(new BlockPredicate(Optional.of(HolderSet.direct(new Holder[]{h})), Optional.empty(), Optional.empty())));
               }
            }
         }
      }

      AdventureModePredicate predicate = predicates.isEmpty() ? null : new AdventureModePredicate(predicates, true);
      boolean isDestroy = "CanDestroy".equals(this.tagName);
      if (predicate != null) {
         if (isDestroy) {
            stack.set(DataComponents.CAN_BREAK, predicate);
         } else {
            stack.set(DataComponents.CAN_PLACE_ON, predicate);
         }
      } else if (isDestroy) {
         stack.remove(DataComponents.CAN_BREAK);
      } else {
         stack.remove(DataComponents.CAN_PLACE_ON);
      }
   }

   private void addBlock(String id) {
      if (id != null) {
         String trimmed = id.trim();
         if (!trimmed.isEmpty()) {
            this.newBlocks.add(StringTag.valueOf(trimmed));
         }
      }
   }

   private void readComponentBlocks(Tag blocksTag) {
      if (blocksTag != null) {
         if (blocksTag instanceof StringTag stringTag) {
            this.addComponentBlock(stringTag.getAsString());
         } else if (!(blocksTag instanceof ListTag)) {
            if (blocksTag instanceof CompoundTag compoundTag) {
               if (compoundTag.contains("id", 8)) {
                  this.addComponentBlock(compoundTag.getString("id"));
               }

               if (compoundTag.contains("tag", 8)) {
                  this.addComponentBlock("#" + compoundTag.getString("tag"));
               }

               if (compoundTag.contains("blocks")) {
                  this.readComponentBlocks(compoundTag.get("blocks"));
               }
            }
         } else {
            for (Tag element : (ListTag)blocksTag) {
               this.readComponentBlocks(element);
            }
         }
      }
   }

   private void addComponentBlock(String id) {
      if (id != null && !id.isEmpty()) {
         this.getEntries().add(this.createBlockEntry(id));
      }
   }
}
