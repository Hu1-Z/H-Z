package net.geforcemods.securitycraft.api;

import net.geforcemods.securitycraft.items.ModuleItem;
import net.geforcemods.securitycraft.misc.ModuleType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.properties.Property;

public sealed interface ILinkedAction
   permits ILinkedAction.OptionChanged,
   ILinkedAction.ModuleInserted,
   ILinkedAction.ModuleRemoved,
   ILinkedAction.OwnerChanged,
   ILinkedAction.StateChanged {
   record ModuleInserted(ItemStack stack, ModuleItem module, boolean wasModuleToggled) implements ILinkedAction {
   }

   record ModuleRemoved(ModuleType moduleType, boolean wasModuleToggled) implements ILinkedAction {
   }

   record OptionChanged<T>(Option<T> option) implements ILinkedAction {
   }

   record OwnerChanged(Owner newOwner) implements ILinkedAction {
   }

   record StateChanged<T extends Comparable<T>>(Property<T> property, T oldValue, T newValue) implements ILinkedAction {
   }
}
