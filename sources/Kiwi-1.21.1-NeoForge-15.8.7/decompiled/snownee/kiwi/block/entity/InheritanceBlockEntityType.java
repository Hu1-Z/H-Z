package snownee.kiwi.block.entity;

import com.mojang.datafixers.types.Type;
import java.util.Set;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.BlockEntityType.BlockEntitySupplier;
import net.minecraft.world.level.block.state.BlockState;

public class InheritanceBlockEntityType<T extends BlockEntity> extends BlockEntityType<T> {
   private final Class<? extends Block> clazz;

   public InheritanceBlockEntityType(BlockEntitySupplier<? extends T> factory, Class<? extends Block> clazz, Type<?> datafixer) {
      super(factory::create, Set.of(), datafixer);
      this.clazz = clazz;
   }

   public boolean isValid(BlockState state) {
      return this.clazz.isInstance(state.getBlock());
   }
}
