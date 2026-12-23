package com.railwayteam.railways.mixin;

import com.simibubi.create.content.equipment.toolbox.ToolboxInventory;
import java.util.List;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(value = ToolboxInventory.class, remap = false)
public interface AccessorToolboxInventory {
   @Accessor("filters")
   List<ItemStack> getFilters();
}
