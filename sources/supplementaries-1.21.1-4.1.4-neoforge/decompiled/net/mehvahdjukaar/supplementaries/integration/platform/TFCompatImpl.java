package net.mehvahdjukaar.supplementaries.integration.platform;

import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;
import twilightforest.block.HorizontalHollowLogBlock;

public class TFCompatImpl {
   public static final TagKey<Block> HORIZONTAL = TagKey.create(
      Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("twilightforest", "hollow_logs_horizontal")
   );
   private static final TagKey<Block> VERTICAL = TagKey.create(
      Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("twilightforest", "hollow_logs_vertical")
   );

   @Nullable
   public static BlockState tryRotateHollowLog(BlockState state, Direction face) {
      if (state.is(VERTICAL) && face.getAxis() != Axis.Y) {
         ResourceLocation newId = ((ResourceKey)state.getBlockHolder().unwrapKey().orElseThrow()).location().withPath(p -> p.replace("vertical", "horizontal"));
         Block newBlock = (Block)BuiltInRegistries.BLOCK.get(newId);
         return (BlockState)newBlock.withPropertiesOf(state).setValue(HorizontalHollowLogBlock.HORIZONTAL_AXIS, face.getClockWise().getAxis());
      } else if (state.is(HORIZONTAL) && state.getValue(HorizontalHollowLogBlock.HORIZONTAL_AXIS) != face.getAxis()) {
         ResourceLocation newId = ((ResourceKey)state.getBlockHolder().unwrapKey().orElseThrow()).location().withPath(p -> p.replace("horizontal", "vertical"));
         Block newBlock = (Block)BuiltInRegistries.BLOCK.get(newId);
         return newBlock.withPropertiesOf(state);
      } else {
         return null;
      }
   }
}
