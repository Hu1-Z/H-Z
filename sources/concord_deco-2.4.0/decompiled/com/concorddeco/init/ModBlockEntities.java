package com.concorddeco.init;

import com.concorddeco.block.FieldKitchenBlock;
import com.concorddeco.block.PeriscopePartBlock;
import com.concorddeco.block.WirePostBlock;
import com.concorddeco.block.entity.BoxBlockEntity;
import com.concorddeco.block.entity.FieldKitchenBlockEntity;
import com.concorddeco.block.entity.PeriscopeBlockEntity;
import com.concorddeco.block.entity.PeriscopePartBlockEntity;
import com.concorddeco.block.entity.WirePostBlockEntity;
import com.concorddeco.platform.Reg;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.BlockEntityType.Builder;

public final class ModBlockEntities {
   public static final Reg<BlockEntityType<BoxBlockEntity>> BOX = ModRegistries.BLOCK_ENTITIES
      .register("box", () -> Builder.of(BoxBlockEntity::new, containerBlocks()).build(null));
   public static final Reg<BlockEntityType<WirePostBlockEntity>> WIRE_POST = ModRegistries.BLOCK_ENTITIES
      .register(
         "wire_post",
         () -> Builder.of(
               WirePostBlockEntity::new, DecoBlock.all().stream().map(DecoBlock::get).filter(block -> block instanceof WirePostBlock).toArray(Block[]::new)
            )
            .build(null)
      );
   public static final Reg<BlockEntityType<PeriscopeBlockEntity>> PERISCOPE = ModRegistries.BLOCK_ENTITIES
      .register("periscope", () -> Builder.of(PeriscopeBlockEntity::new, periscopeParts(PeriscopePartBlock.Part.OCULUS)).build(null));
   public static final Reg<BlockEntityType<PeriscopePartBlockEntity>> PERISCOPE_PART = ModRegistries.BLOCK_ENTITIES
      .register(
         "periscope_part",
         () -> Builder.of(PeriscopePartBlockEntity::new, periscopeParts(PeriscopePartBlock.Part.TUBE, PeriscopePartBlock.Part.VISOR)).build(null)
      );
   public static final Reg<BlockEntityType<FieldKitchenBlockEntity>> FIELD_KITCHEN = ModRegistries.BLOCK_ENTITIES
      .register(
         "field_kitchen",
         () -> Builder.of(
               FieldKitchenBlockEntity::new,
               DecoBlock.all().stream().map(DecoBlock::get).filter(block -> block instanceof FieldKitchenBlock).toArray(Block[]::new)
            )
            .build(null)
      );

   private ModBlockEntities() {
   }

   private static Block[] containerBlocks() {
      return DecoBlock.all().stream().filter(DecoBlock::isContainer).map(DecoBlock::get).toArray(Block[]::new);
   }

   private static Block[] periscopeParts(PeriscopePartBlock.Part... parts) {
      Set<PeriscopePartBlock.Part> wanted = EnumSet.noneOf(PeriscopePartBlock.Part.class);
      wanted.addAll(List.of(parts));
      return DecoBlock.all()
         .stream()
         .map(DecoBlock::get)
         .filter(block -> block instanceof PeriscopePartBlock part && wanted.contains(part.part()))
         .toArray(Block[]::new);
   }

   static void bootstrap() {
   }
}
