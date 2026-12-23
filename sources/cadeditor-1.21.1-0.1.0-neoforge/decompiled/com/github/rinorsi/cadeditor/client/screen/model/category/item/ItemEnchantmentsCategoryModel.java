package com.github.rinorsi.cadeditor.client.screen.model.category.item;

import com.github.rinorsi.cadeditor.client.ClientUtil;
import com.github.rinorsi.cadeditor.client.screen.model.ItemEditorModel;
import com.github.rinorsi.cadeditor.client.screen.model.entry.EntryModel;
import com.github.rinorsi.cadeditor.client.screen.model.entry.ValueEntryModel;
import com.github.rinorsi.cadeditor.client.screen.model.entry.item.EnchantmentEntryModel;
import com.github.rinorsi.cadeditor.common.ModTexts;
import it.unimi.dsi.fastutil.objects.Object2IntMap.Entry;
import java.util.HashSet;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup.RegistryLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.item.enchantment.ItemEnchantments.Mutable;

public class ItemEnchantmentsCategoryModel extends ItemEditorCategoryModel {
   private ListTag newEnch;
   private boolean editingStored;

   public ItemEnchantmentsCategoryModel(ItemEditorModel editor) {
      super(ModTexts.ENCHANTMENTS, editor);
   }

   @Override
   protected void setupEntries() {
      ItemStack stack = this.getStack();
      ItemEnchantments ench = (ItemEnchantments)stack.get(DataComponents.ENCHANTMENTS);
      ItemEnchantments stored = (ItemEnchantments)stack.get(DataComponents.STORED_ENCHANTMENTS);
      this.editingStored = this.shouldEditStored(stack, ench, stored);
      boolean any = false;
      ItemEnchantments target = this.editingStored ? stored : ench;
      if (target != null && !target.isEmpty()) {
         any = true;
         target.entrySet().stream().map(this::createEnchantment).forEach(this.getEntries()::add);
      }

      if (!any && this.getData().contains("tag", 10)) {
         String legacyKey = this.editingStored ? "StoredEnchantments" : "Enchantments";
         CompoundTag legacy = this.getTag();
         if (legacy.contains(legacyKey, 9)) {
            legacy.getList(legacyKey, 10).stream().map(CompoundTag.class::cast).map(this::createEnchantment).forEach(this.getEntries()::add);
            any = true;
         }
      }
   }

   @Override
   public int getEntryListStart() {
      return 0;
   }

   @Override
   protected MutableComponent getAddListEntryButtonTooltip() {
      return ModTexts.ENCHANTMENTS;
   }

   @Override
   public EntryModel createNewListEntry() {
      return this.createEnchantment("", 0);
   }

   private EnchantmentEntryModel createEnchantment(Entry<Holder<Enchantment>> entry) {
      Holder<Enchantment> holder = (Holder<Enchantment>)entry.getKey();
      String id = holder.unwrapKey().map(key -> key.location().toString()).orElse("");
      return this.createEnchantment(id, entry.getIntValue());
   }

   private EnchantmentEntryModel createEnchantment(CompoundTag tag) {
      return this.createEnchantment(tag.getString("id"), tag.getInt("lvl"));
   }

   private EnchantmentEntryModel createEnchantment(String id, int level) {
      return new EnchantmentEntryModel(this, id, level, this::addEnchantment);
   }

   public Set<ResourceLocation> getExistingEnchantmentIds() {
      Set<ResourceLocation> set = new HashSet<>();
      this.getEntries()
         .stream()
         .filter(EnchantmentEntryModel.class::isInstance)
         .map(EnchantmentEntryModel.class::cast)
         .map(ValueEntryModel::getValue)
         .map(this::normalizeId)
         .filter(Objects::nonNull)
         .forEach(set::add);
      return set;
   }

   public void addEnchantmentEntryIfAbsent(String id, int level) {
      ResourceLocation rl = this.normalizeId(id);
      if (rl != null && !this.getExistingEnchantmentIds().contains(rl)) {
         EnchantmentEntryModel entry = this.createEnchantment(rl.toString(), level);
         int insertIndex = this.canAddEntryInList() ? Math.max(this.getEntries().size() - 1, this.getEntryListStart()) : this.getEntries().size();
         this.getEntries().add(insertIndex, entry);
         this.updateEntryListIndexes();
      }
   }

   private ResourceLocation normalizeId(String id) {
      String value = id.contains(":") ? id : "minecraft:" + id;
      return ResourceLocation.tryParse(value);
   }

   private void addEnchantment(String id, int lvl) {
      CompoundTag tag = new CompoundTag();
      tag.putString("id", id);
      tag.putInt("lvl", lvl);
      this.newEnch.add(tag);
   }

   @Override
   public void apply() {
      this.newEnch = new ListTag();
      super.apply();
      ItemStack stack = this.getStack();
      Optional<RegistryLookup<Enchantment>> lookupOpt = ClientUtil.registryAccess().lookup(Registries.ENCHANTMENT);
      if (lookupOpt.isPresent()) {
         RegistryLookup<Enchantment> lookup = lookupOpt.get();
         Mutable mutable = new Mutable(ItemEnchantments.EMPTY);

         for (Tag tag : this.newEnch) {
            if (tag instanceof CompoundTag compoundTag) {
               String id = compoundTag.getString("id");
               int lvl = compoundTag.getInt("lvl");
               if (lvl > 0) {
                  ResourceLocation rl = ResourceLocation.tryParse(id);
                  if (rl != null) {
                     ResourceKey<Enchantment> key = ResourceKey.create(Registries.ENCHANTMENT, rl);
                     lookup.get(key).ifPresent(holder -> mutable.set(holder, lvl));
                  }
               }
            }
         }

         ItemEnchantments result = mutable.toImmutable();
         if (this.editingStored) {
            if (result.isEmpty()) {
               stack.remove(DataComponents.STORED_ENCHANTMENTS);
            } else {
               stack.set(DataComponents.STORED_ENCHANTMENTS, result);
            }
         } else {
            EnchantmentHelper.setEnchantments(stack, result);
         }

         this.clearLegacyEnchantments();
      } else if (!this.newEnch.isEmpty()) {
         this.getOrCreateTag().put(this.editingStored ? "StoredEnchantments" : "Enchantments", this.newEnch);
      } else if (this.getData().contains("tag", 10)) {
         String legacyKey = this.editingStored ? "StoredEnchantments" : "Enchantments";
         if (this.getTag().contains(legacyKey)) {
            this.getTag().remove(legacyKey);
         }
      }
   }

   private ItemStack getStack() {
      return this.getParent().getContext().getItemStack();
   }

   private void clearLegacyEnchantments() {
      if (this.getData().contains("tag", 10)) {
         CompoundTag tag = this.getTag();
         String legacyKey = this.editingStored ? "StoredEnchantments" : "Enchantments";
         if (tag.contains(legacyKey)) {
            tag.remove(legacyKey);
         }
      }
   }

   private boolean shouldEditStored(ItemStack stack, ItemEnchantments ench, ItemEnchantments stored) {
      if (stack.is(Items.ENCHANTED_BOOK)) {
         return true;
      }

      if (stored != null && !stored.isEmpty()) {
         return ench == null || ench.isEmpty();
      }

      if (this.getData().contains("tag", 10)) {
         CompoundTag tag = this.getTag();
         if (tag.contains("StoredEnchantments", 9) && !tag.getList("StoredEnchantments", 10).isEmpty()) {
            return true;
         }
      }

      return false;
   }
}
