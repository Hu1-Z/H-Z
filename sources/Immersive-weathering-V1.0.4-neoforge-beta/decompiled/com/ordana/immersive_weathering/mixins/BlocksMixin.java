package com.ordana.immersive_weathering.mixins;

import com.ordana.immersive_weathering.blocks.ModPropaguleBlock;
import com.ordana.immersive_weathering.blocks.cracked.Crackable;
import com.ordana.immersive_weathering.blocks.cracked.CrackableBlock;
import com.ordana.immersive_weathering.blocks.cracked.CrackableSlabBlock;
import com.ordana.immersive_weathering.blocks.cracked.CrackableStairsBlock;
import com.ordana.immersive_weathering.blocks.cracked.CrackableWallBlock;
import com.ordana.immersive_weathering.blocks.cracked.CrackedBlock;
import com.ordana.immersive_weathering.blocks.mossy.CrackableMossableBlock;
import com.ordana.immersive_weathering.blocks.mossy.CrackableMossableSlabBlock;
import com.ordana.immersive_weathering.blocks.mossy.CrackableMossableStairsBlock;
import com.ordana.immersive_weathering.blocks.mossy.CrackableMossableWallBlock;
import com.ordana.immersive_weathering.blocks.mossy.Mossable;
import com.ordana.immersive_weathering.blocks.mossy.MossableBlock;
import com.ordana.immersive_weathering.blocks.mossy.MossableSlabBlock;
import com.ordana.immersive_weathering.blocks.mossy.MossableStairsBlock;
import com.ordana.immersive_weathering.blocks.mossy.MossableWallBlock;
import com.ordana.immersive_weathering.blocks.mossy.MossyBlock;
import com.ordana.immersive_weathering.blocks.mossy.MossySlabBlock;
import com.ordana.immersive_weathering.blocks.mossy.MossyStairsBlock;
import com.ordana.immersive_weathering.blocks.mossy.MossyWallBlock;
import com.ordana.immersive_weathering.blocks.rusty.Rustable;
import com.ordana.immersive_weathering.blocks.rusty.RustableBarsBlock;
import com.ordana.immersive_weathering.blocks.rusty.RustableDoorBlock;
import com.ordana.immersive_weathering.blocks.rusty.RustableTrapdoorBlock;
import com.ordana.immersive_weathering.reg.ModItems;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.level.block.MangrovePropaguleBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.grower.TreeGrower;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.Slice;

@Mixin(Blocks.class)
public abstract class BlocksMixin {
   @Shadow
   @Final
   public static Block PRISMARINE_BRICKS;
   @Shadow
   @Final
   public static Block END_STONE_BRICKS;

   @Redirect(
      method = "<clinit>()V",
      at = @At(
         value = "NEW",
         target = "(Lnet/minecraft/world/level/block/grower/TreeGrower;Lnet/minecraft/world/level/block/state/BlockBehaviour$Properties;)Lnet/minecraft/world/level/block/MangrovePropaguleBlock;",
         ordinal = 0
      ),
      slice = @Slice(from = @At(value = "CONSTANT", args = "stringValue=mangrove_propagule"))
   )
   private static MangrovePropaguleBlock iw$mangrovePropagule(TreeGrower grower, Properties props) {
      return new ModPropaguleBlock(props);
   }

   @Redirect(
      method = "<clinit>()V",
      at = @At(
         value = "NEW",
         target = "(Lnet/minecraft/world/level/block/state/BlockBehaviour$Properties;)Lnet/minecraft/world/level/block/Block;",
         ordinal = 0
      ),
      slice = @Slice(from = @At(value = "CONSTANT", args = "stringValue=bricks"))
   )
   private static Block iw$bricks(Properties p) {
      return new CrackableMossableBlock(Mossable.MossLevel.UNAFFECTED, Crackable.CrackLevel.UNCRACKED, () -> Items.BRICK, p);
   }

   @Redirect(
      method = "<clinit>()V",
      at = @At(
         value = "NEW",
         target = "(Lnet/minecraft/world/level/block/state/BlockBehaviour$Properties;)Lnet/minecraft/world/level/block/SlabBlock;",
         ordinal = 0
      ),
      slice = @Slice(from = @At(value = "CONSTANT", args = "stringValue=brick_slab"))
   )
   private static SlabBlock iw$brickSlab(Properties p) {
      return new CrackableMossableSlabBlock(Mossable.MossLevel.UNAFFECTED, Crackable.CrackLevel.UNCRACKED, () -> Items.BRICK, p);
   }

   @Redirect(
      method = "<clinit>()V",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/world/level/block/Blocks;legacyStair(Lnet/minecraft/world/level/block/Block;)Lnet/minecraft/world/level/block/Block;",
         ordinal = 0
      ),
      slice = @Slice(from = @At(value = "CONSTANT", args = "stringValue=brick_stairs"))
   )
   private static Block iw$brickStairs(Block base) {
      return new CrackableMossableStairsBlock(
         Mossable.MossLevel.UNAFFECTED, Crackable.CrackLevel.UNCRACKED, () -> Items.BRICK, () -> Blocks.BRICKS, Properties.ofFullCopy(base)
      );
   }

   @Redirect(
      method = "<clinit>()V",
      at = @At(
         value = "NEW",
         target = "(Lnet/minecraft/world/level/block/state/BlockBehaviour$Properties;)Lnet/minecraft/world/level/block/WallBlock;",
         ordinal = 0
      ),
      slice = @Slice(from = @At(value = "CONSTANT", args = "stringValue=brick_wall"))
   )
   private static WallBlock iw$brickWall(Properties p) {
      return new CrackableMossableWallBlock(Mossable.MossLevel.UNAFFECTED, Crackable.CrackLevel.UNCRACKED, () -> Items.BRICK, p);
   }

   @Redirect(
      method = "<clinit>()V",
      at = @At(
         value = "NEW",
         target = "(Lnet/minecraft/world/level/block/state/BlockBehaviour$Properties;)Lnet/minecraft/world/level/block/Block;",
         ordinal = 0
      ),
      slice = @Slice(from = @At(value = "CONSTANT", args = "stringValue=stone"))
   )
   private static Block iw$stone(Properties p) {
      return new MossableBlock(Mossable.MossLevel.UNAFFECTED, p);
   }

   @Redirect(
      method = "<clinit>()V",
      at = @At(
         value = "NEW",
         target = "(Lnet/minecraft/world/level/block/state/BlockBehaviour$Properties;)Lnet/minecraft/world/level/block/SlabBlock;",
         ordinal = 0
      ),
      slice = @Slice(from = @At(value = "CONSTANT", args = "stringValue=stone_slab"))
   )
   private static SlabBlock iw$stoneSlab(Properties p) {
      return new MossableSlabBlock(Mossable.MossLevel.UNAFFECTED, p);
   }

   @Redirect(
      method = "<clinit>()V",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/world/level/block/Blocks;legacyStair(Lnet/minecraft/world/level/block/Block;)Lnet/minecraft/world/level/block/Block;",
         ordinal = 0
      ),
      slice = @Slice(from = @At(value = "CONSTANT", args = "stringValue=stone_stairs"))
   )
   private static Block iw$stoneStairs(Block base) {
      return new MossableStairsBlock(Mossable.MossLevel.UNAFFECTED, () -> Blocks.STONE, Properties.ofFullCopy(base));
   }

   @Redirect(
      method = "<clinit>()V",
      at = @At(
         value = "NEW",
         target = "(Lnet/minecraft/world/level/block/state/BlockBehaviour$Properties;)Lnet/minecraft/world/level/block/Block;",
         ordinal = 0
      ),
      slice = @Slice(from = @At(value = "CONSTANT", args = "stringValue=cobblestone"))
   )
   private static Block iw$cobblestone(Properties p) {
      return new MossableBlock(Mossable.MossLevel.UNAFFECTED, p);
   }

   @Redirect(
      method = "<clinit>()V",
      at = @At(
         value = "NEW",
         target = "(Lnet/minecraft/world/level/block/state/BlockBehaviour$Properties;)Lnet/minecraft/world/level/block/SlabBlock;",
         ordinal = 0
      ),
      slice = @Slice(from = @At(value = "CONSTANT", args = "stringValue=cobblestone_slab"))
   )
   private static SlabBlock iw$cobblestoneSlab(Properties p) {
      return new MossableSlabBlock(Mossable.MossLevel.UNAFFECTED, p);
   }

   @Redirect(
      method = "<clinit>()V",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/world/level/block/Blocks;legacyStair(Lnet/minecraft/world/level/block/Block;)Lnet/minecraft/world/level/block/Block;",
         ordinal = 0
      ),
      slice = @Slice(from = @At(value = "CONSTANT", args = "stringValue=cobblestone_stairs"))
   )
   private static Block iw$cobblestoneStairs(Block base) {
      return new MossableStairsBlock(Mossable.MossLevel.UNAFFECTED, () -> Blocks.COBBLESTONE, Properties.ofFullCopy(base));
   }

   @Redirect(
      method = "<clinit>()V",
      at = @At(
         value = "NEW",
         target = "(Lnet/minecraft/world/level/block/state/BlockBehaviour$Properties;)Lnet/minecraft/world/level/block/WallBlock;",
         ordinal = 0
      ),
      slice = @Slice(from = @At(value = "CONSTANT", args = "stringValue=cobblestone_wall"))
   )
   private static WallBlock iw$cobblestoneWall(Properties p) {
      return new MossableWallBlock(Mossable.MossLevel.UNAFFECTED, p);
   }

   @Redirect(
      method = "<clinit>()V",
      at = @At(
         value = "NEW",
         target = "(Lnet/minecraft/world/level/block/state/BlockBehaviour$Properties;)Lnet/minecraft/world/level/block/Block;",
         ordinal = 0
      ),
      slice = @Slice(from = @At(value = "CONSTANT", args = "stringValue=stone_bricks"))
   )
   private static Block iw$stoneBricks(Properties p) {
      return new CrackableMossableBlock(Mossable.MossLevel.UNAFFECTED, Crackable.CrackLevel.UNCRACKED, () -> ModItems.STONE_BRICK.get(), p);
   }

   @Redirect(
      method = "<clinit>()V",
      at = @At(
         value = "NEW",
         target = "(Lnet/minecraft/world/level/block/state/BlockBehaviour$Properties;)Lnet/minecraft/world/level/block/SlabBlock;",
         ordinal = 0
      ),
      slice = @Slice(from = @At(value = "CONSTANT", args = "stringValue=stone_brick_slab"))
   )
   private static SlabBlock iw$stoneBrickSlab(Properties p) {
      return new CrackableMossableSlabBlock(Mossable.MossLevel.UNAFFECTED, Crackable.CrackLevel.UNCRACKED, () -> ModItems.STONE_BRICK.get(), p);
   }

   @Redirect(
      method = "<clinit>()V",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/world/level/block/Blocks;legacyStair(Lnet/minecraft/world/level/block/Block;)Lnet/minecraft/world/level/block/Block;",
         ordinal = 0
      ),
      slice = @Slice(from = @At(value = "CONSTANT", args = "stringValue=stone_brick_stairs"))
   )
   private static Block iw$stoneBrickStairs(Block base) {
      return new CrackableMossableStairsBlock(
         Mossable.MossLevel.UNAFFECTED,
         Crackable.CrackLevel.UNCRACKED,
         () -> ModItems.STONE_BRICK.get(),
         () -> Blocks.STONE_BRICKS,
         Properties.ofFullCopy(base)
      );
   }

   @Redirect(
      method = "<clinit>()V",
      at = @At(
         value = "NEW",
         target = "(Lnet/minecraft/world/level/block/state/BlockBehaviour$Properties;)Lnet/minecraft/world/level/block/WallBlock;",
         ordinal = 0
      ),
      slice = @Slice(from = @At(value = "CONSTANT", args = "stringValue=stone_brick_wall"))
   )
   private static WallBlock iw$stoneBrickWall(Properties p) {
      return new CrackableMossableWallBlock(Mossable.MossLevel.UNAFFECTED, Crackable.CrackLevel.UNCRACKED, () -> ModItems.STONE_BRICK.get(), p);
   }

   @Redirect(
      method = "<clinit>()V",
      at = @At(
         value = "NEW",
         target = "(Lnet/minecraft/world/level/block/state/BlockBehaviour$Properties;)Lnet/minecraft/world/level/block/Block;",
         ordinal = 0
      ),
      slice = @Slice(from = @At(value = "CONSTANT", args = "stringValue=chiseled_stone_bricks"))
   )
   private static Block iw$chiseledStoneBricks(Properties p) {
      return new MossableBlock(Mossable.MossLevel.UNAFFECTED, p);
   }

   @Redirect(
      method = "<clinit>()V",
      at = @At(
         value = "NEW",
         target = "(Lnet/minecraft/world/level/block/state/BlockBehaviour$Properties;)Lnet/minecraft/world/level/block/Block;",
         ordinal = 0
      ),
      slice = @Slice(from = @At(value = "CONSTANT", args = "stringValue=mossy_stone_bricks"))
   )
   private static Block iw$mossyStoneBricks(Properties p) {
      return new MossyBlock(Mossable.MossLevel.MOSSY, p);
   }

   @Redirect(
      method = "<clinit>()V",
      at = @At(
         value = "NEW",
         target = "(Lnet/minecraft/world/level/block/state/BlockBehaviour$Properties;)Lnet/minecraft/world/level/block/SlabBlock;",
         ordinal = 0
      ),
      slice = @Slice(from = @At(value = "CONSTANT", args = "stringValue=mossy_stone_brick_slab"))
   )
   private static SlabBlock iw$mossyStoneBrickSlab(Properties p) {
      return new MossySlabBlock(Mossable.MossLevel.MOSSY, p);
   }

   @Redirect(
      method = "<clinit>()V",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/world/level/block/Blocks;legacyStair(Lnet/minecraft/world/level/block/Block;)Lnet/minecraft/world/level/block/Block;",
         ordinal = 0
      ),
      slice = @Slice(from = @At(value = "CONSTANT", args = "stringValue=mossy_stone_brick_stairs"))
   )
   private static Block iw$mossyStoneBrickStairs(Block base) {
      return new MossyStairsBlock(Mossable.MossLevel.MOSSY, () -> Blocks.MOSSY_STONE_BRICKS, Properties.ofFullCopy(base));
   }

   @Redirect(
      method = "<clinit>()V",
      at = @At(
         value = "NEW",
         target = "(Lnet/minecraft/world/level/block/state/BlockBehaviour$Properties;)Lnet/minecraft/world/level/block/WallBlock;",
         ordinal = 0
      ),
      slice = @Slice(from = @At(value = "CONSTANT", args = "stringValue=mossy_stone_brick_wall"))
   )
   private static WallBlock iw$mossyStoneBrickWall(Properties p) {
      return new MossyWallBlock(Mossable.MossLevel.MOSSY, p);
   }

   @Redirect(
      method = "<clinit>()V",
      at = @At(
         value = "NEW",
         target = "(Lnet/minecraft/world/level/block/state/BlockBehaviour$Properties;)Lnet/minecraft/world/level/block/Block;",
         ordinal = 0
      ),
      slice = @Slice(from = @At(value = "CONSTANT", args = "stringValue=mossy_cobblestone"))
   )
   private static Block iw$mossyCobblestone(Properties p) {
      return new MossyBlock(Mossable.MossLevel.MOSSY, p);
   }

   @Redirect(
      method = "<clinit>()V",
      at = @At(
         value = "NEW",
         target = "(Lnet/minecraft/world/level/block/state/BlockBehaviour$Properties;)Lnet/minecraft/world/level/block/SlabBlock;",
         ordinal = 0
      ),
      slice = @Slice(from = @At(value = "CONSTANT", args = "stringValue=mossy_cobblestone_slab"))
   )
   private static SlabBlock iw$mossyCobblestoneSlab(Properties p) {
      return new MossySlabBlock(Mossable.MossLevel.MOSSY, p);
   }

   @Redirect(
      method = "<clinit>()V",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/world/level/block/Blocks;legacyStair(Lnet/minecraft/world/level/block/Block;)Lnet/minecraft/world/level/block/Block;",
         ordinal = 0
      ),
      slice = @Slice(from = @At(value = "CONSTANT", args = "stringValue=mossy_cobblestone_stairs"))
   )
   private static Block iw$mossyCobblestoneStairs(Block base) {
      return new MossyStairsBlock(Mossable.MossLevel.MOSSY, () -> Blocks.MOSSY_COBBLESTONE, Properties.ofFullCopy(base));
   }

   @Redirect(
      method = "<clinit>()V",
      at = @At(
         value = "NEW",
         target = "(Lnet/minecraft/world/level/block/state/BlockBehaviour$Properties;)Lnet/minecraft/world/level/block/WallBlock;",
         ordinal = 0
      ),
      slice = @Slice(from = @At(value = "CONSTANT", args = "stringValue=mossy_cobblestone_wall"))
   )
   private static WallBlock iw$mossyCobblestoneWall(Properties p) {
      return new MossyWallBlock(Mossable.MossLevel.MOSSY, p);
   }

   @Redirect(
      method = "<clinit>()V",
      at = @At(
         value = "NEW",
         target = "(Lnet/minecraft/world/level/block/state/BlockBehaviour$Properties;)Lnet/minecraft/world/level/block/Block;",
         ordinal = 0
      ),
      slice = @Slice(from = @At(value = "CONSTANT", args = "stringValue=polished_blackstone_bricks"))
   )
   private static Block iw$polishedBlackstoneBricks(Properties p) {
      return new CrackableBlock(Crackable.CrackLevel.UNCRACKED, () -> ModItems.BLACKSTONE_BRICK.get(), p);
   }

   @Redirect(
      method = "<clinit>()V",
      at = @At(
         value = "NEW",
         target = "(Lnet/minecraft/world/level/block/state/BlockBehaviour$Properties;)Lnet/minecraft/world/level/block/SlabBlock;",
         ordinal = 0
      ),
      slice = @Slice(from = @At(value = "CONSTANT", args = "stringValue=polished_blackstone_brick_slab"))
   )
   private static SlabBlock iw$polishedBlackstoneBrickSlab(Properties p) {
      return new CrackableSlabBlock(Crackable.CrackLevel.UNCRACKED, () -> ModItems.BLACKSTONE_BRICK.get(), p);
   }

   @Redirect(
      method = "<clinit>()V",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/world/level/block/Blocks;legacyStair(Lnet/minecraft/world/level/block/Block;)Lnet/minecraft/world/level/block/Block;",
         ordinal = 0
      ),
      slice = @Slice(from = @At(value = "CONSTANT", args = "stringValue=polished_blackstone_brick_stairs"))
   )
   private static Block iw$polishedBlackstoneBrickStairs(Block base) {
      return new CrackableStairsBlock(
         Crackable.CrackLevel.UNCRACKED, () -> Blocks.POLISHED_BLACKSTONE_BRICKS, () -> ModItems.BLACKSTONE_BRICK.get(), Properties.ofFullCopy(base)
      );
   }

   @Redirect(
      method = "<clinit>()V",
      at = @At(
         value = "NEW",
         target = "(Lnet/minecraft/world/level/block/state/BlockBehaviour$Properties;)Lnet/minecraft/world/level/block/WallBlock;",
         ordinal = 0
      ),
      slice = @Slice(from = @At(value = "CONSTANT", args = "stringValue=polished_blackstone_brick_wall"))
   )
   private static WallBlock iw$polishedBlackstoneBrickWall(Properties p) {
      return new CrackableWallBlock(Crackable.CrackLevel.UNCRACKED, () -> ModItems.BLACKSTONE_BRICK.get(), p);
   }

   @Redirect(
      method = "<clinit>()V",
      at = @At(
         value = "NEW",
         target = "(Lnet/minecraft/world/level/block/state/BlockBehaviour$Properties;)Lnet/minecraft/world/level/block/Block;",
         ordinal = 0
      ),
      slice = @Slice(from = @At(value = "CONSTANT", args = "stringValue=cracked_polished_blackstone_bricks"))
   )
   private static Block iw$crackedPolishedBlackstoneBricks(Properties p) {
      return new CrackedBlock(Crackable.CrackLevel.CRACKED, () -> ModItems.BLACKSTONE_BRICK.get(), p);
   }

   @Redirect(
      method = "<clinit>()V",
      at = @At(
         value = "NEW",
         target = "(Lnet/minecraft/world/level/block/state/BlockBehaviour$Properties;)Lnet/minecraft/world/level/block/Block;",
         ordinal = 0
      ),
      slice = @Slice(from = @At(value = "CONSTANT", args = "stringValue=cracked_stone_bricks"))
   )
   private static Block iw$crackedStoneBricks(Properties p) {
      return new CrackedBlock(Crackable.CrackLevel.CRACKED, () -> ModItems.STONE_BRICK.get(), p);
   }

   @Redirect(
      method = "<clinit>()V",
      at = @At(
         value = "NEW",
         target = "(Lnet/minecraft/world/level/block/state/BlockBehaviour$Properties;)Lnet/minecraft/world/level/block/Block;",
         ordinal = 0
      ),
      slice = @Slice(from = @At(value = "CONSTANT", args = "stringValue=cracked_deepslate_bricks"))
   )
   private static Block iw$crackedDeepslateBricks(Properties p) {
      return new CrackedBlock(Crackable.CrackLevel.CRACKED, () -> ModItems.DEEPSLATE_BRICK.get(), p);
   }

   @Redirect(
      method = "<clinit>()V",
      at = @At(
         value = "NEW",
         target = "(Lnet/minecraft/world/level/block/state/BlockBehaviour$Properties;)Lnet/minecraft/world/level/block/Block;",
         ordinal = 0
      ),
      slice = @Slice(from = @At(value = "CONSTANT", args = "stringValue=cracked_deepslate_tiles"))
   )
   private static Block iw$crackedDeepslateTiles(Properties p) {
      return new CrackedBlock(Crackable.CrackLevel.CRACKED, () -> ModItems.DEEPSLATE_TILE.get(), p);
   }

   @Redirect(
      method = "<clinit>()V",
      at = @At(
         value = "NEW",
         target = "(Lnet/minecraft/world/level/block/state/BlockBehaviour$Properties;)Lnet/minecraft/world/level/block/Block;",
         ordinal = 0
      ),
      slice = @Slice(from = @At(value = "CONSTANT", args = "stringValue=deepslate_bricks"))
   )
   private static Block iw$deepslateBricks(Properties p) {
      return new CrackableBlock(Crackable.CrackLevel.UNCRACKED, () -> ModItems.DEEPSLATE_BRICK.get(), p);
   }

   @Redirect(
      method = "<clinit>()V",
      at = @At(
         value = "NEW",
         target = "(Lnet/minecraft/world/level/block/state/BlockBehaviour$Properties;)Lnet/minecraft/world/level/block/SlabBlock;",
         ordinal = 0
      ),
      slice = @Slice(from = @At(value = "CONSTANT", args = "stringValue=deepslate_brick_slab"))
   )
   private static SlabBlock iw$deepslateBrickSlab(Properties p) {
      return new CrackableSlabBlock(Crackable.CrackLevel.UNCRACKED, () -> ModItems.DEEPSLATE_BRICK.get(), p);
   }

   @Redirect(
      method = "<clinit>()V",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/world/level/block/Blocks;legacyStair(Lnet/minecraft/world/level/block/Block;)Lnet/minecraft/world/level/block/Block;",
         ordinal = 0
      ),
      slice = @Slice(from = @At(value = "CONSTANT", args = "stringValue=deepslate_brick_stairs"))
   )
   private static Block iw$deepslateBrickStairs(Block base) {
      return new CrackableStairsBlock(
         Crackable.CrackLevel.UNCRACKED, () -> Blocks.DEEPSLATE_BRICKS, () -> ModItems.DEEPSLATE_BRICK.get(), Properties.ofFullCopy(base)
      );
   }

   @Redirect(
      method = "<clinit>()V",
      at = @At(
         value = "NEW",
         target = "(Lnet/minecraft/world/level/block/state/BlockBehaviour$Properties;)Lnet/minecraft/world/level/block/WallBlock;",
         ordinal = 0
      ),
      slice = @Slice(from = @At(value = "CONSTANT", args = "stringValue=deepslate_brick_wall"))
   )
   private static WallBlock iw$deepslateBrickWall(Properties p) {
      return new CrackableWallBlock(Crackable.CrackLevel.UNCRACKED, () -> ModItems.DEEPSLATE_BRICK.get(), p);
   }

   @Redirect(
      method = "<clinit>()V",
      at = @At(
         value = "NEW",
         target = "(Lnet/minecraft/world/level/block/state/BlockBehaviour$Properties;)Lnet/minecraft/world/level/block/Block;",
         ordinal = 0
      ),
      slice = @Slice(from = @At(value = "CONSTANT", args = "stringValue=deepslate_tiles"))
   )
   private static Block iw$deepslateTiles(Properties p) {
      return new CrackableBlock(Crackable.CrackLevel.UNCRACKED, () -> ModItems.DEEPSLATE_TILE.get(), p);
   }

   @Redirect(
      method = "<clinit>()V",
      at = @At(
         value = "NEW",
         target = "(Lnet/minecraft/world/level/block/state/BlockBehaviour$Properties;)Lnet/minecraft/world/level/block/SlabBlock;",
         ordinal = 0
      ),
      slice = @Slice(from = @At(value = "CONSTANT", args = "stringValue=deepslate_tile_slab"))
   )
   private static SlabBlock iw$deepslateTileSlab(Properties p) {
      return new CrackableSlabBlock(Crackable.CrackLevel.UNCRACKED, () -> ModItems.DEEPSLATE_TILE.get(), p);
   }

   @Redirect(
      method = "<clinit>()V",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/world/level/block/Blocks;legacyStair(Lnet/minecraft/world/level/block/Block;)Lnet/minecraft/world/level/block/Block;",
         ordinal = 0
      ),
      slice = @Slice(from = @At(value = "CONSTANT", args = "stringValue=deepslate_tile_stairs"))
   )
   private static Block iw$deepslateTileStairs(Block base) {
      return new CrackableStairsBlock(
         Crackable.CrackLevel.UNCRACKED, () -> Blocks.DEEPSLATE_TILES, () -> ModItems.DEEPSLATE_TILE.get(), Properties.ofFullCopy(base)
      );
   }

   @Redirect(
      method = "<clinit>()V",
      at = @At(
         value = "NEW",
         target = "(Lnet/minecraft/world/level/block/state/BlockBehaviour$Properties;)Lnet/minecraft/world/level/block/WallBlock;",
         ordinal = 0
      ),
      slice = @Slice(from = @At(value = "CONSTANT", args = "stringValue=deepslate_tile_wall"))
   )
   private static WallBlock iw$deepslateTileWall(Properties p) {
      return new CrackableWallBlock(Crackable.CrackLevel.UNCRACKED, () -> ModItems.DEEPSLATE_TILE.get(), p);
   }

   @Redirect(
      method = "<clinit>()V",
      at = @At(
         value = "NEW",
         target = "(Lnet/minecraft/world/level/block/state/BlockBehaviour$Properties;)Lnet/minecraft/world/level/block/Block;",
         ordinal = 0
      ),
      slice = @Slice(from = @At(value = "CONSTANT", args = "stringValue=nether_bricks"))
   )
   private static Block iw$netherBricks(Properties p) {
      return new CrackableBlock(Crackable.CrackLevel.UNCRACKED, () -> Items.NETHER_BRICK, p);
   }

   @Redirect(
      method = "<clinit>()V",
      at = @At(
         value = "NEW",
         target = "(Lnet/minecraft/world/level/block/state/BlockBehaviour$Properties;)Lnet/minecraft/world/level/block/SlabBlock;",
         ordinal = 0
      ),
      slice = @Slice(from = @At(value = "CONSTANT", args = "stringValue=nether_brick_slab"))
   )
   private static SlabBlock iw$netherBrickSlab(Properties p) {
      return new CrackableSlabBlock(Crackable.CrackLevel.UNCRACKED, () -> Items.NETHER_BRICK, p);
   }

   @Redirect(
      method = "<clinit>()V",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/world/level/block/Blocks;legacyStair(Lnet/minecraft/world/level/block/Block;)Lnet/minecraft/world/level/block/Block;",
         ordinal = 0
      ),
      slice = @Slice(from = @At(value = "CONSTANT", args = "stringValue=nether_brick_stairs"))
   )
   private static Block iw$netherBrickStairs(Block base) {
      return new CrackableStairsBlock(Crackable.CrackLevel.UNCRACKED, () -> Blocks.NETHER_BRICKS, () -> Items.NETHER_BRICK, Properties.ofFullCopy(base));
   }

   @Redirect(
      method = "<clinit>()V",
      at = @At(
         value = "NEW",
         target = "(Lnet/minecraft/world/level/block/state/BlockBehaviour$Properties;)Lnet/minecraft/world/level/block/WallBlock;",
         ordinal = 0
      ),
      slice = @Slice(from = @At(value = "CONSTANT", args = "stringValue=nether_brick_wall"))
   )
   private static WallBlock iw$netherBrickWall(Properties p) {
      return new CrackableWallBlock(Crackable.CrackLevel.UNCRACKED, () -> Items.NETHER_BRICK, p);
   }

   @Redirect(
      method = "<clinit>()V",
      at = @At(
         value = "NEW",
         target = "(Lnet/minecraft/world/level/block/state/BlockBehaviour$Properties;)Lnet/minecraft/world/level/block/Block;",
         ordinal = 0
      ),
      slice = @Slice(from = @At(value = "CONSTANT", args = "stringValue=cracked_nether_bricks"))
   )
   private static Block iw$crackedNetherBricks(Properties p) {
      return new CrackedBlock(Crackable.CrackLevel.CRACKED, () -> Items.NETHER_BRICK, p);
   }

   @Redirect(
      method = "<clinit>()V",
      at = @At(
         value = "NEW",
         target = "(Lnet/minecraft/world/level/block/state/BlockBehaviour$Properties;)Lnet/minecraft/world/level/block/Block;",
         ordinal = 0
      ),
      slice = @Slice(from = @At(value = "CONSTANT", args = "stringValue=prismarine_bricks"))
   )
   private static Block iw$prismarineBricks(Properties p) {
      return new CrackableBlock(Crackable.CrackLevel.UNCRACKED, () -> ModItems.PRISMARINE_BRICK.get(), p);
   }

   @Redirect(
      method = "<clinit>()V",
      at = @At(
         value = "NEW",
         target = "(Lnet/minecraft/world/level/block/state/BlockBehaviour$Properties;)Lnet/minecraft/world/level/block/SlabBlock;",
         ordinal = 0
      ),
      slice = @Slice(from = @At(value = "CONSTANT", args = "stringValue=prismarine_brick_slab"))
   )
   private static SlabBlock iw$prismarineBrickSlab(Properties p) {
      return new CrackableSlabBlock(Crackable.CrackLevel.UNCRACKED, () -> ModItems.PRISMARINE_BRICK.get(), p);
   }

   @Redirect(
      method = "<clinit>()V",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/world/level/block/Blocks;legacyStair(Lnet/minecraft/world/level/block/Block;)Lnet/minecraft/world/level/block/Block;",
         ordinal = 0
      ),
      slice = @Slice(from = @At(value = "CONSTANT", args = "stringValue=prismarine_brick_stairs"))
   )
   private static Block iw$prismarineBrickStairs(Block base) {
      return new CrackableStairsBlock(
         Crackable.CrackLevel.UNCRACKED, () -> PRISMARINE_BRICKS, () -> ModItems.PRISMARINE_BRICK.get(), Properties.ofFullCopy(base)
      );
   }

   @Redirect(
      method = "<clinit>()V",
      at = @At(
         value = "NEW",
         target = "(Lnet/minecraft/world/level/block/state/BlockBehaviour$Properties;)Lnet/minecraft/world/level/block/Block;",
         ordinal = 0
      ),
      slice = @Slice(from = @At(value = "CONSTANT", args = "stringValue=end_stone_bricks"))
   )
   private static Block iw$endStoneBricks(Properties p) {
      return new CrackableBlock(Crackable.CrackLevel.UNCRACKED, () -> ModItems.END_STONE_BRICK.get(), p);
   }

   @Redirect(
      method = "<clinit>()V",
      at = @At(
         value = "NEW",
         target = "(Lnet/minecraft/world/level/block/state/BlockBehaviour$Properties;)Lnet/minecraft/world/level/block/SlabBlock;",
         ordinal = 0
      ),
      slice = @Slice(from = @At(value = "CONSTANT", args = "stringValue=end_stone_brick_slab"))
   )
   private static SlabBlock iw$endStoneBrickSlab(Properties p) {
      return new CrackableSlabBlock(Crackable.CrackLevel.UNCRACKED, () -> ModItems.END_STONE_BRICK.get(), p);
   }

   @Redirect(
      method = "<clinit>()V",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/world/level/block/Blocks;legacyStair(Lnet/minecraft/world/level/block/Block;)Lnet/minecraft/world/level/block/Block;",
         ordinal = 0
      ),
      slice = @Slice(from = @At(value = "CONSTANT", args = "stringValue=end_stone_brick_stairs"))
   )
   private static Block iw$endStoneBrickStairs(Block base) {
      return new CrackableStairsBlock(Crackable.CrackLevel.UNCRACKED, () -> END_STONE_BRICKS, () -> ModItems.END_STONE_BRICK.get(), Properties.ofFullCopy(base));
   }

   @Redirect(
      method = "<clinit>()V",
      at = @At(
         value = "NEW",
         target = "(Lnet/minecraft/world/level/block/state/BlockBehaviour$Properties;)Lnet/minecraft/world/level/block/WallBlock;",
         ordinal = 0
      ),
      slice = @Slice(from = @At(value = "CONSTANT", args = "stringValue=end_stone_brick_wall"))
   )
   private static WallBlock iw$endStoneBrickWall(Properties p) {
      return new CrackableWallBlock(Crackable.CrackLevel.UNCRACKED, () -> ModItems.END_STONE_BRICK.get(), p);
   }

   @Redirect(
      method = "<clinit>()V",
      at = @At(
         value = "NEW",
         target = "(Lnet/minecraft/world/level/block/state/BlockBehaviour$Properties;)Lnet/minecraft/world/level/block/IronBarsBlock;",
         ordinal = 0
      ),
      slice = @Slice(from = @At(value = "CONSTANT", args = "stringValue=iron_bars"))
   )
   private static IronBarsBlock iw$ironBars(Properties p) {
      return new RustableBarsBlock(Rustable.RustLevel.UNAFFECTED, p);
   }

   @Redirect(
      method = "<clinit>()V",
      at = @At(
         value = "NEW",
         target = "(Lnet/minecraft/world/level/block/state/properties/BlockSetType;Lnet/minecraft/world/level/block/state/BlockBehaviour$Properties;)Lnet/minecraft/world/level/block/DoorBlock;",
         ordinal = 0
      ),
      slice = @Slice(from = @At(value = "CONSTANT", args = "stringValue=iron_door"))
   )
   private static DoorBlock iw$ironDoor(BlockSetType type, Properties p) {
      return new RustableDoorBlock(Rustable.RustLevel.UNAFFECTED, p);
   }

   @Redirect(
      method = "<clinit>()V",
      at = @At(
         value = "NEW",
         target = "(Lnet/minecraft/world/level/block/state/properties/BlockSetType;Lnet/minecraft/world/level/block/state/BlockBehaviour$Properties;)Lnet/minecraft/world/level/block/TrapDoorBlock;",
         ordinal = 0
      ),
      slice = @Slice(from = @At(value = "CONSTANT", args = "stringValue=iron_trapdoor"))
   )
   private static TrapDoorBlock iw$ironTrapdoor(BlockSetType type, Properties p) {
      return new RustableTrapdoorBlock(Rustable.RustLevel.UNAFFECTED, p);
   }
}
