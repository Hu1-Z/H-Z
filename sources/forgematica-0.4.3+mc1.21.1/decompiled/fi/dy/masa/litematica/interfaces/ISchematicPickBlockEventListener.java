package fi.dy.masa.litematica.interfaces;

import fi.dy.masa.litematica.schematic.pickblock.SchematicPickBlockEventResult;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public interface ISchematicPickBlockEventListener {
   Supplier<String> getName();

   void onSchematicPickBlockCancelled(Supplier<String> var1);

   SchematicPickBlockEventResult onSchematicPickBlockStart(boolean var1);

   SchematicPickBlockEventResult onSchematicPickBlockPreGather(Level var1, BlockPos var2, BlockState var3);

   SchematicPickBlockEventResult onSchematicPickBlockPrePick(Level var1, BlockPos var2, BlockState var3, ItemStack var4);

   void onSchematicPickBlockSuccess();
}
