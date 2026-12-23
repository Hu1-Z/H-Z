package fi.dy.masa.litematica.interfaces;

import fi.dy.masa.litematica.schematic.pickblock.SchematicPickBlockEventResult;
import net.minecraft.world.item.ItemStack;

public interface ISchematicPickBlockEventManager {
   void registerSchematicPickBlockEventListener(ISchematicPickBlockEventListener var1);

   SchematicPickBlockEventResult invokeRedirectPickBlockStack(ISchematicPickBlockEventListener var1, ItemStack var2);

   SchematicPickBlockEventResult invokeRedirectPickBlockSlotHandler(ISchematicPickBlockEventListener var1, ISchematicPickBlockSlotHandler var2);
}
