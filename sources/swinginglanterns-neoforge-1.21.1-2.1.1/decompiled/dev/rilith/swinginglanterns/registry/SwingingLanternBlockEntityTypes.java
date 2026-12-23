package dev.rilith.swinginglanterns.registry;

import dev.rilith.swinginglanterns.blockentity.SwingingLanternBlockEntity;
import java.util.ArrayList;
import java.util.Objects;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;

public final class SwingingLanternBlockEntityTypes {
   public static BlockEntityType<SwingingLanternBlockEntity> LANTERN;

   private SwingingLanternBlockEntityTypes() {
   }

   public static void init() {
      if (LANTERN == null) {
         LANTERN = SwingingLanternBlockEntityTypeFactory.register(ResourceLocation.fromNamespaceAndPath("swinginglanterns", "lantern"), lanternBlocks());
      }
   }

   public static void setLantern(BlockEntityType<SwingingLanternBlockEntity> lantern) {
      LANTERN = Objects.requireNonNull(lantern, "lantern");
   }

   public static Block[] lanternBlocks() {
      ArrayList<Block> blocks = new ArrayList<>();
      blocks.add(Blocks.LANTERN);
      blocks.add(Blocks.SOUL_LANTERN);
      CopperLanternCompat.collect(blocks);
      return blocks.toArray(Block[]::new);
   }
}
