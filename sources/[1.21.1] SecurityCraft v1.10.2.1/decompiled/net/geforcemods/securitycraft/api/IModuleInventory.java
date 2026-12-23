package net.geforcemods.securitycraft.api;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;
import net.geforcemods.securitycraft.SCContent;
import net.geforcemods.securitycraft.components.ListModuleData;
import net.geforcemods.securitycraft.items.ModuleItem;
import net.geforcemods.securitycraft.misc.ModuleType;
import net.geforcemods.securitycraft.util.PlayerUtils;
import net.geforcemods.securitycraft.util.Utils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.items.IItemHandlerModifiable;

public interface IModuleInventory extends IItemHandlerModifiable {
   NonNullList<ItemStack> getInventory();

   ModuleType[] acceptedModules();

   boolean isModuleEnabled(ModuleType var1);

   void toggleModuleState(ModuleType var1, boolean var2);

   Level myLevel();

   BlockPos myPos();

   default int getMaxNumberOfModules() {
      return this.acceptedModules().length;
   }

   default void onModuleInserted(ItemStack stack, ModuleType module, boolean toggled) {
      this.toggleModuleState(module, true);
      if (this instanceof BlockEntity be && !be.getLevel().isClientSide) {
         be.setChanged();
         be.getLevel().sendBlockUpdated(be.getBlockPos(), be.getBlockState(), be.getBlockState(), 3);
      }
   }

   default void onModuleRemoved(ItemStack stack, ModuleType module, boolean toggled) {
      this.toggleModuleState(module, false);
      if (this instanceof BlockEntity be && !be.getLevel().isClientSide) {
         be.setChanged();
         be.getLevel().sendBlockUpdated(be.getBlockPos(), be.getBlockState(), be.getBlockState(), 3);
      }
   }

   default boolean enableHack() {
      return false;
   }

   default int fixSlotId(int id) {
      return id >= 100 ? id - 100 : id;
   }

   default void dropAllModules() {
      for (ItemStack module : this.getInventory()) {
         if (module.getItem() instanceof ModuleItem) {
            if (this instanceof LinkableBlockEntity be) {
               be.propagate(new ILinkedAction.ModuleRemoved(((ModuleItem)module.getItem()).getModuleType(), false), be);
            }

            Block.popResource(this.myLevel(), this.myPos(), module);
         }
      }

      this.getInventory().clear();
   }

   default int getSlots() {
      return this.acceptedModules().length;
   }

   default ItemStack getStackInSlot(int slot) {
      return this.getModuleInSlot(slot);
   }

   default ItemStack getModuleInSlot(int slot) {
      slot = this.fixSlotId(slot);
      return slot >= 0 && slot < this.getSlots() ? (ItemStack)this.getInventory().get(slot) : ItemStack.EMPTY;
   }

   default ItemStack extractItem(int slot, int amount, boolean simulate) {
      slot = this.fixSlotId(slot);
      ItemStack stack = this.getModuleInSlot(slot).copy();
      if (stack.isEmpty()) {
         return ItemStack.EMPTY;
      }

      if (!simulate) {
         this.getInventory().set(slot, ItemStack.EMPTY);
         if (stack.getItem() instanceof ModuleItem module) {
            this.onModuleRemoved(stack, module.getModuleType(), false);
            if (this instanceof LinkableBlockEntity be) {
               be.propagate(new ILinkedAction.ModuleRemoved(((ModuleItem)stack.getItem()).getModuleType(), false), be);
            }
         }

         return stack;
      } else {
         return stack.copy();
      }
   }

   default ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
      slot = this.fixSlotId(slot);
      if (!this.getModuleInSlot(slot).isEmpty()) {
         return stack;
      }

      int returnSize = 0;
      if (stack.getCount() > 1) {
         returnSize = stack.getCount() - 1;
      }

      if (!simulate) {
         ItemStack copy = stack.copy();
         copy.setCount(1);
         this.getInventory().set(slot, copy);
         if (stack.getItem() instanceof ModuleItem module) {
            this.onModuleInserted(stack, module.getModuleType(), false);
            if (this instanceof LinkableBlockEntity be) {
               be.propagate(new ILinkedAction.ModuleInserted(copy, (ModuleItem)copy.getItem(), false), be);
            }
         }
      }

      if (returnSize != 0) {
         ItemStack toReturn = stack.copy();
         toReturn.setCount(returnSize);
         return toReturn;
      } else {
         return ItemStack.EMPTY;
      }
   }

   default void setStackInSlot(int slot, ItemStack stack) {
      slot = this.fixSlotId(slot);
      ItemStack previous = this.getModuleInSlot(slot);
      if (!ItemStack.matches(previous, stack)) {
         if (!previous.isEmpty()) {
            this.onModuleRemoved(previous, ((ModuleItem)previous.getItem()).getModuleType(), false);
            if (this instanceof LinkableBlockEntity be) {
               be.propagate(new ILinkedAction.ModuleRemoved(((ModuleItem)previous.getItem()).getModuleType(), false), be);
            }
         }

         this.getInventory().set(slot, stack);
         if (stack.getItem() instanceof ModuleItem module) {
            this.onModuleInserted(stack, module.getModuleType(), false);
            if (this instanceof LinkableBlockEntity be) {
               be.propagate(new ILinkedAction.ModuleInserted(stack, (ModuleItem)stack.getItem(), false), be);
            }
         }
      }
   }

   default int getSlotLimit(int slot) {
      return 1;
   }

   default boolean isItemValid(int slot, ItemStack stack) {
      slot = this.fixSlotId(slot);
      return this.getModuleInSlot(slot).isEmpty()
         && !stack.isEmpty()
         && stack.getItem() instanceof ModuleItem module
         && this.acceptsModule(module.getModuleType())
         && !this.hasModule(module.getModuleType());
   }

   default boolean acceptsModule(ModuleType type) {
      for (ModuleType module : this.acceptedModules()) {
         if (module == type) {
            return true;
         }
      }

      return false;
   }

   default List<ModuleType> getInsertedModules() {
      ArrayList<ModuleType> modules = new ArrayList<>();

      for (ItemStack stack : this.getInventory()) {
         if (!stack.isEmpty() && stack.getItem() instanceof ModuleItem module) {
            modules.add(module.getModuleType());
         }
      }

      return modules;
   }

   default ItemStack getModule(ModuleType module) {
      NonNullList<ItemStack> modules = this.getInventory();

      for (int i = 0; i < modules.size(); i++) {
         if (!((ItemStack)modules.get(i)).isEmpty()
            && ((ItemStack)modules.get(i)).getItem() instanceof ModuleItem moduleItem
            && moduleItem.getModuleType() == module) {
            return (ItemStack)modules.get(i);
         }
      }

      return ItemStack.EMPTY;
   }

   default void insertModule(ItemStack module, boolean toggled) {
      if (!module.isEmpty() && module.getItem() instanceof ModuleItem moduleItem) {
         NonNullList var8 = this.getInventory();
         if (!toggled) {
            for (int i = 0; i < var8.size(); i++) {
               if (!((ItemStack)var8.get(i)).isEmpty() && ((ItemStack)var8.get(i)).getItem() == moduleItem) {
                  return;
               }
            }
         }

         Predicate<ItemStack> predicate = toggled ? stack -> stack.getItem() == moduleItem : ItemStack::isEmpty;

         for (int i = 0; i < var8.size(); i++) {
            if (predicate.test((ItemStack)var8.get(i))) {
               ItemStack toInsert = module.copy();
               if (!toggled) {
                  var8.set(i, toInsert);
               }

               this.onModuleInserted(toInsert, moduleItem.getModuleType(), toggled);
               break;
            }
         }
      }
   }

   default void removeModule(ModuleType module, boolean toggled) {
      NonNullList<ItemStack> modules = this.getInventory();

      for (int i = 0; i < modules.size(); i++) {
         ItemStack moduleStack = (ItemStack)modules.get(i);
         if (!moduleStack.isEmpty() && moduleStack.getItem() instanceof ModuleItem moduleItem && moduleItem.getModuleType() == module) {
            if (!toggled) {
               modules.set(i, ItemStack.EMPTY);
            }

            this.onModuleRemoved(moduleStack, module, toggled);
         }
      }
   }

   @Deprecated
   default boolean hasModule(ModuleType module) {
      NonNullList<ItemStack> modules = this.getInventory();
      if (module == null) {
         for (int i = 0; i < modules.size(); i++) {
            if (((ItemStack)modules.get(i)).isEmpty()) {
               return true;
            }
         }
      } else {
         for (int i = 0; i < modules.size(); i++) {
            if (!((ItemStack)modules.get(i)).isEmpty()
               && ((ItemStack)modules.get(i)).getItem() instanceof ModuleItem moduleItem
               && moduleItem.getModuleType() == module) {
               return true;
            }
         }
      }

      return false;
   }

   default NonNullList<ItemStack> readModuleInventory(CompoundTag tag, Provider lookupProvider) {
      ListTag list = tag.getList("Modules", 10);
      NonNullList<ItemStack> modules = NonNullList.withSize(this.getMaxNumberOfModules(), ItemStack.EMPTY);

      for (int i = 0; i < list.size(); i++) {
         CompoundTag stackTag = list.getCompound(i);
         byte slot = stackTag.getByte("ModuleSlot");
         if (slot >= 0 && slot < modules.size()) {
            modules.set(slot, Utils.parseOptional(lookupProvider, stackTag));
         }
      }

      return modules;
   }

   default Map<ModuleType, Boolean> readModuleStates(CompoundTag tag) {
      EnumMap<ModuleType, Boolean> moduleStates = new EnumMap<>(ModuleType.class);
      List<ModuleType> acceptedModules = Arrays.asList(this.acceptedModules());

      for (ModuleType module : ModuleType.values()) {
         if (acceptedModules.contains(module)) {
            String key = module.name().toLowerCase() + "Enabled";
            if (tag.contains(key)) {
               moduleStates.put(module, tag.getBoolean(key));
            } else {
               moduleStates.put(module, this.hasModule(module));
            }
         } else {
            moduleStates.put(module, false);
         }
      }

      return moduleStates;
   }

   default CompoundTag writeModuleInventory(CompoundTag tag, Provider lookupProvider) {
      ListTag list = new ListTag();
      NonNullList<ItemStack> modules = this.getInventory();

      for (int i = 0; i < modules.size(); i++) {
         if (!((ItemStack)modules.get(i)).isEmpty()) {
            CompoundTag stackTag = new CompoundTag();
            stackTag.putByte("ModuleSlot", (byte)i);
            list.add(((ItemStack)modules.get(i)).save(lookupProvider, stackTag));
         }
      }

      tag.put("Modules", list);
      return tag;
   }

   default CompoundTag writeModuleStates(CompoundTag tag) {
      for (ModuleType module : this.acceptedModules()) {
         tag.putBoolean(module.name().toLowerCase() + "Enabled", this.isModuleEnabled(module));
      }

      return tag;
   }

   default boolean isAllowed(Entity entity) {
      String name;
      if (this instanceof IOwnable ownable && entity instanceof Player player && ownable.isOwnedBy(player, true)) {
         name = PlayerUtils.getNameFromPlayerOrMask(player);
      } else {
         name = entity.getName().getString();
      }

      return this.isAllowed(name);
   }

   default boolean isAllowed(String name) {
      if (!this.isModuleEnabled(ModuleType.ALLOWLIST)) {
         return false;
      }

      ListModuleData listModuleData = (ListModuleData)this.getModule(ModuleType.ALLOWLIST).get(SCContent.LIST_MODULE_DATA);
      return listModuleData != null
         && (listModuleData.affectEveryone() || listModuleData.isTeamOfPlayerOnList(this.myLevel(), name) || listModuleData.isPlayerOnList(name));
   }

   default boolean isDenied(Entity entity) {
      if (!this.isModuleEnabled(ModuleType.DENYLIST)) {
         return false;
      }

      ListModuleData listModuleData = (ListModuleData)this.getModule(ModuleType.DENYLIST).get(SCContent.LIST_MODULE_DATA);
      if (listModuleData != null) {
         if (listModuleData.affectEveryone()) {
            if (!(this instanceof IOwnable ownable)) {
               return true;
            }

            if (!(entity instanceof Player player)) {
               return true;
            }

            if (!ownable.isOwnedBy(player)) {
               return true;
            }
         }

         String name;
         if (this instanceof IOwnable ownable && entity instanceof Player player && ownable.isOwnedBy(player, true)) {
            name = PlayerUtils.getNameFromPlayerOrMask(player);
         } else {
            name = entity.getName().getString();
         }

         return listModuleData.isTeamOfPlayerOnList(this.myLevel(), name) || listModuleData.isPlayerOnList(name);
      } else {
         return false;
      }
   }

   default boolean shouldDropModules() {
      return true;
   }

   default String getModuleDescriptionId(String denotation, ModuleType module) {
      return module == ModuleType.DISGUISE ? "module.generic.disguise_module.description" : getBaseModuleDescriptionId(denotation, module);
   }

   static String getBaseModuleDescriptionId(String denotation, ModuleType module) {
      return "module." + denotation + "." + module.getTranslationKey().substring(5).replace("securitycraft.", "") + ".description";
   }
}
