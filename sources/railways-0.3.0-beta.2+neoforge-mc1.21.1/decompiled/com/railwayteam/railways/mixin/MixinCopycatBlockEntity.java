package com.railwayteam.railways.mixin;

import com.railwayteam.railways.mixin_interfaces.CopycatDuck;
import com.simibubi.create.content.decoration.copycat.CopycatBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(CopycatBlockEntity.class)
public abstract class MixinCopycatBlockEntity implements CopycatDuck {
   @Override
   public void railways$setMaterialSimple(BlockState state) {
   }
}
