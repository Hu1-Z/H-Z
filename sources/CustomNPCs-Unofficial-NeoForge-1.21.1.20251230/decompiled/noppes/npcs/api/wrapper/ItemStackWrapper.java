package noppes.npcs.api.wrapper;

import com.google.gson.JsonParseException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.component.PatchedDataComponentMap;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.NumericTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Component.Serializer;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Equipable;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.WritableBookItem;
import net.minecraft.world.item.WrittenBookItem;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.item.component.ItemAttributeModifiers.Entry;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.item.enchantment.ItemEnchantments.Mutable;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import noppes.npcs.ItemStackEmptyWrapper;
import noppes.npcs.NBTTags;
import noppes.npcs.NoppesUtilPlayer;
import noppes.npcs.api.CustomNPCsException;
import noppes.npcs.api.INbt;
import noppes.npcs.api.NpcAPI;
import noppes.npcs.api.entity.IMob;
import noppes.npcs.api.entity.data.IData;
import noppes.npcs.api.item.IItemStack;
import noppes.npcs.items.ItemDataComponents;
import noppes.npcs.items.ItemScripted;

public class ItemStackWrapper implements IItemStack {
   private Map<String, Object> tempData = new HashMap<>();
   private static Map<Integer, ItemStackWrapper> dataMap = new HashMap<>();
   private static final EquipmentSlot[] VALID_EQUIPMENT_SLOTS = new EquipmentSlot[]{
      EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET
   };
   public ItemStack item;
   private CompoundTag storedData = new CompoundTag();
   public static ItemStackWrapper AIR = new ItemStackEmptyWrapper();
   private final IData tempdata = new IData() {
      @Override
      public void put(String key, Object value) {
         ItemStackWrapper.this.tempData.put(key, value);
      }

      @Override
      public Object get(String key) {
         return ItemStackWrapper.this.tempData.get(key);
      }

      @Override
      public void remove(String key) {
         ItemStackWrapper.this.tempData.remove(key);
      }

      @Override
      public boolean has(String key) {
         return ItemStackWrapper.this.tempData.containsKey(key);
      }

      @Override
      public void clear() {
         ItemStackWrapper.this.tempData.clear();
      }

      @Override
      public String[] getKeys() {
         return ItemStackWrapper.this.tempData.keySet().toArray(new String[ItemStackWrapper.this.tempData.size()]);
      }
   };
   private final IData storeddata = new IData() {
      @Override
      public void put(String key, Object value) {
         boolean changed = false;
         if (value instanceof Number) {
            ItemStackWrapper.this.storedData.putDouble(key, ((Number)value).doubleValue());
            changed = true;
         } else if (value instanceof String) {
            ItemStackWrapper.this.storedData.putString(key, (String)value);
            changed = true;
         }

         if (changed) {
            ItemStackWrapper.this.item.set(ItemDataComponents.STORED_DATA, CustomData.of(ItemStackWrapper.this.storedData));
         }
      }

      @Override
      public Object get(String key) {
         if (!ItemStackWrapper.this.storedData.contains(key)) {
            return null;
         }

         Tag base = ItemStackWrapper.this.storedData.get(key);
         return base instanceof NumericTag ? ((NumericTag)base).getAsDouble() : base.getAsString();
      }

      @Override
      public void remove(String key) {
         ItemStackWrapper.this.storedData.remove(key);
      }

      @Override
      public boolean has(String key) {
         return ItemStackWrapper.this.storedData.contains(key);
      }

      @Override
      public void clear() {
         ItemStackWrapper.this.storedData = new CompoundTag();
      }

      @Override
      public String[] getKeys() {
         return ItemStackWrapper.this.storedData.getAllKeys().toArray(new String[ItemStackWrapper.this.storedData.getAllKeys().size()]);
      }
   };
   private static final ResourceLocation key = new ResourceLocation("customnpcs", "itemscripteddata");

   public ItemStackWrapper(ItemStack item) {
      this.item = item;
      if (item != null && item.has(ItemDataComponents.STORED_DATA)) {
         this.storedData = ((CustomData)item.get(ItemDataComponents.STORED_DATA)).getUnsafe();
      }
   }

   @Override
   public IData getTempdata() {
      return this.tempdata;
   }

   @Override
   public IData getStoreddata() {
      return this.storeddata;
   }

   @Override
   public int getStackSize() {
      return this.item.getCount();
   }

   @Override
   public void setStackSize(int size) {
      if (size > this.getMaxStackSize()) {
         throw new CustomNPCsException("Can't set the stacksize bigger than MaxStacksize");
      }

      this.item.setCount(size);
   }

   @Override
   public void setAttribute(String name, double value) {
      this.setAttribute(name, value, -1);
   }

   @Override
   public void setAttribute(String name, double value, int slot) {
      if (slot >= -1 && slot <= 5) {
         ItemAttributeModifiers modifiers = (ItemAttributeModifiers)this.item.getOrDefault(DataComponents.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.EMPTY);
         List<Entry> nbttaglist = modifiers.modifiers();
         List<Entry> newList = new ArrayList<>();

         for (Entry entry : nbttaglist) {
            if (!entry.modifier().id().toString().equals(name)) {
               newList.add(entry);
            }
         }

         if (value != 0.0) {
            AttributeModifier modifier = new AttributeModifier(ResourceLocation.tryParse(name), value, Operation.ADD_VALUE);
            EquipmentSlotGroup group;
            if (slot >= 0) {
               group = EquipmentSlotGroup.bySlot(EquipmentSlot.values()[slot]);
            } else {
               group = EquipmentSlotGroup.ANY;
            }

            newList.add(new Entry(Holder.direct((Attribute)BuiltInRegistries.ATTRIBUTE.get(ResourceLocation.tryParse(name))), modifier, group));
         }

         this.item.set(DataComponents.ATTRIBUTE_MODIFIERS, new ItemAttributeModifiers(newList, modifiers.showInTooltip()));
      } else {
         throw new CustomNPCsException("Slot has to be between -1 and 5, given was: " + slot);
      }
   }

   @Override
   public double getAttribute(String name) {
      ItemAttributeModifiers modifiers = (ItemAttributeModifiers)this.item.getOrDefault(DataComponents.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.EMPTY);

      for (Entry entry : modifiers.modifiers()) {
         if (entry.modifier().id().toString().equals(name)) {
            return entry.modifier().amount();
         }
      }

      return 0.0;
   }

   @Override
   public boolean hasAttribute(String name) {
      ItemAttributeModifiers modifiers = (ItemAttributeModifiers)this.item.getOrDefault(DataComponents.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.EMPTY);

      for (Entry entry : modifiers.modifiers()) {
         if (entry.modifier().id().toString().equals(name)) {
            return true;
         }
      }

      return false;
   }

   @Override
   public void addEnchantment(String id, int strenght) {
      Enchantment ench = (Enchantment)NBTTags.access.compositeAccess().registryOrThrow(Registries.ENCHANTMENT).get(ResourceLocation.tryParse(id));
      if (ench == null) {
         throw new CustomNPCsException("Unknown enchant id:" + id);
      }

      this.item.enchant(Holder.direct(ench), strenght);
   }

   @Override
   public boolean isEnchanted() {
      return this.item.isEnchanted();
   }

   @Override
   public boolean hasEnchant(String id) {
      Enchantment ench = (Enchantment)NBTTags.access.compositeAccess().registryOrThrow(Registries.ENCHANTMENT).get(ResourceLocation.tryParse(id));
      if (ench == null) {
         throw new CustomNPCsException("Unknown enchant id:" + id);
      }

      if (!this.isEnchanted()) {
         return false;
      }

      ItemEnchantments enchantments = (ItemEnchantments)this.item.getOrDefault(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY);
      return enchantments.getLevel(Holder.direct(ench)) > 0;
   }

   @Override
   public boolean removeEnchant(String id) {
      Enchantment ench = (Enchantment)NBTTags.access.compositeAccess().registryOrThrow(Registries.ENCHANTMENT).get(ResourceLocation.tryParse(id));
      if (ench == null) {
         throw new CustomNPCsException("Unknown enchant id:" + id);
      }

      if (!this.isEnchanted()) {
         return false;
      }

      ItemEnchantments enchantments = EnchantmentHelper.getEnchantmentsForCrafting(this.item);
      Mutable newList = new Mutable(ItemEnchantments.EMPTY);

      for (it.unimi.dsi.fastutil.objects.Object2IntMap.Entry<Holder<Enchantment>> entry : enchantments.entrySet()) {
         if (!((ResourceKey)((Holder)entry.getKey()).unwrapKey().get()).toString().equalsIgnoreCase(id)) {
            newList.set(Holder.direct((Enchantment)((Holder)entry.getKey()).value()), entry.getIntValue());
         }
      }

      if (enchantments.size() == newList.keySet().size()) {
         return false;
      }

      this.item.set(DataComponents.ENCHANTMENTS, newList.toImmutable());
      return true;
   }

   @Override
   public boolean isBlock() {
      Block block = Block.byItem(this.item.getItem());
      return block != null && block != Blocks.AIR;
   }

   @Override
   public boolean hasCustomName() {
      return this.item.has(DataComponents.CUSTOM_NAME);
   }

   @Override
   public void setCustomName(String name) {
      this.item.set(DataComponents.CUSTOM_NAME, Component.translatable(name));
   }

   @Override
   public String getDisplayName() {
      return this.item.getHoverName().getString();
   }

   @Override
   public String getItemName() {
      return this.item.getItem().getName(this.item).getString();
   }

   @Override
   public String getName() {
      return BuiltInRegistries.ITEM.getKey(this.item.getItem()).toString();
   }

   @Override
   public INbt getNbt() {
      if (this.item.getComponents() == DataComponentMap.EMPTY) {
         return NpcAPI.Instance().getINbt(new CompoundTag());
      }

      PatchedDataComponentMap data = (PatchedDataComponentMap)this.item.getComponents();
      return NpcAPI.Instance().getINbt((CompoundTag)DataComponentPatch.CODEC.encodeStart(NbtOps.INSTANCE, data.asPatch()).getOrThrow());
   }

   @Override
   public boolean hasNbt() {
      return !this.item.getComponents().isEmpty();
   }

   @Override
   public ItemStack getMCItemStack() {
      return this.item;
   }

   public static ItemStack MCItem(IItemStack item) {
      return item == null ? ItemStack.EMPTY : item.getMCItemStack();
   }

   @Override
   public void damageItem(int damage, IMob living) {
      if (living != null) {
         this.item.hurtAndBreak(damage, living == null ? null : living.getMCEntity(), EquipmentSlot.MAINHAND);
      } else if (this.item.isDamageableItem()) {
         if (this.item.getDamageValue() <= damage) {
            this.item.shrink(1);
            this.item.setDamageValue(0);
         } else {
            this.item.setDamageValue(this.item.getDamageValue() - damage);
         }
      }
   }

   @Override
   public boolean isBook() {
      return false;
   }

   @Override
   public int getFoodLevel() {
      return this.item.has(DataComponents.FOOD) ? ((FoodProperties)this.item.get(DataComponents.FOOD)).nutrition() : 0;
   }

   @Override
   public IItemStack copy() {
      return createNew(this.item.copy());
   }

   @Override
   public int getMaxStackSize() {
      return this.item.getMaxStackSize();
   }

   @Override
   public boolean isDamageable() {
      return this.item.isDamageableItem();
   }

   @Override
   public int getDamage() {
      return this.item.getDamageValue();
   }

   @Override
   public void setDamage(int value) {
      this.item.setDamageValue(value);
   }

   @Deprecated
   public int getItemDamage() {
      return this.item.getDamageValue();
   }

   @Deprecated
   public void setItemDamage(int value) {
      this.item.setDamageValue(value);
   }

   @Override
   public int getMaxDamage() {
      return this.item.getMaxDamage();
   }

   @Override
   public INbt getItemNbt() {
      CompoundTag compound = this.item.isEmpty() ? new CompoundTag() : (CompoundTag)this.item.save(NBTTags.getProvider());
      return NpcAPI.Instance().getINbt(compound);
   }

   @Override
   public double getAttackDamage() {
      ItemAttributeModifiers modifiers = (ItemAttributeModifiers)this.item.getOrDefault(DataComponents.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.EMPTY);
      double damage = 0.0;

      for (Entry entry : modifiers.modifiers()) {
         if (((Attribute)entry.attribute().value()).equals(Attributes.ATTACK_DAMAGE)) {
            damage = entry.modifier().amount();
         }
      }

      return damage;
   }

   @Override
   public boolean isEmpty() {
      return this.item.isEmpty();
   }

   @Override
   public int getType() {
      return this.item.getItem() instanceof SwordItem ? 4 : 0;
   }

   @Override
   public boolean isWearable() {
      return this.item.getItem() instanceof Equipable;
   }

   private static ItemStackWrapper createNew(ItemStack item) {
      if (item == null || item.isEmpty()) {
         return AIR;
      }

      if (item.getItem() instanceof ItemScripted) {
         return new ItemScriptedWrapper(item);
      }

      if (item.getItem() == Items.WRITTEN_BOOK
         || item.getItem() == Items.WRITABLE_BOOK
         || item.getItem() instanceof WritableBookItem
         || item.getItem() instanceof WrittenBookItem) {
         return new ItemBookWrapper(item);
      }

      if (item.getItem() instanceof ArmorItem) {
         return new ItemArmorWrapper(item);
      }

      Block block = Block.byItem(item.getItem());
      return block != Blocks.AIR ? new ItemBlockWrapper(item) : new ItemStackWrapper(item);
   }

   @Override
   public String[] getLore() {
      if (!this.item.has(DataComponents.LORE)) {
         return new String[0];
      }

      List<Component> lore = ((ItemLore)this.item.get(DataComponents.LORE)).lines();
      if (lore.isEmpty()) {
         return new String[0];
      }

      List<String> loreStr = new ArrayList<>();

      for (Component line : lore) {
         loreStr.add(line.getString());
      }

      return loreStr.toArray(new String[lore.size()]);
   }

   @Override
   public void setLore(String[] lore) {
      if (lore != null && lore.length != 0) {
         ItemLore itemLore = new ItemLore(new ArrayList());

         for (String s : lore) {
            try {
               Component comp = Serializer.fromJson(s, NBTTags.getProvider());
               if (comp != null) {
                  itemLore = itemLore.withLineAdded(comp);
               }
            } catch (JsonParseException jsonparseexception) {
               itemLore = itemLore.withLineAdded(Component.translatable(s));
            }
         }

         this.item.set(DataComponents.LORE, itemLore);
      } else {
         this.item.remove(DataComponents.LORE);
      }
   }

   public CompoundTag serializeNBT() {
      return this.getMCNbt();
   }

   public void deserializeNBT(CompoundTag nbt) {
      this.setMCNbt(nbt);
   }

   public CompoundTag getMCNbt() {
      CompoundTag compound = new CompoundTag();
      if (!this.storedData.isEmpty()) {
         compound.put("StoredData", this.storedData);
      }

      return compound;
   }

   public void setMCNbt(CompoundTag compound) {
      if (compound != null && compound.contains("StoredData")) {
         this.storedData = compound.getCompound("StoredData");
      } else {
         this.storedData = new CompoundTag();
      }
   }

   @Override
   public void removeNbt() {
      this.item.applyComponents(DataComponentMap.EMPTY);
   }

   @Override
   public boolean compare(IItemStack item, boolean ignoreNBT) {
      if (item == null) {
         item = AIR;
      }

      return NoppesUtilPlayer.compareItems(this.getMCItemStack(), item.getMCItemStack(), false, ignoreNBT);
   }
}
