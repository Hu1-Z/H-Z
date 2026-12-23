package net.mehvahdjukaar.supplementaries.integration;

import java.util.function.Function;
import net.mehvahdjukaar.moonlight.api.fluids.SoftFluidTank;
import net.mehvahdjukaar.polytone.api.VoxelCell;
import net.mehvahdjukaar.polytone.api.VoxelVolumeApi;
import net.mehvahdjukaar.polytone.api.VoxelVolumeApi.Activation;
import net.mehvahdjukaar.supplementaries.common.block.tiles.GobletBlockTile;
import net.mehvahdjukaar.supplementaries.common.block.tiles.JarBlockTile;
import net.mehvahdjukaar.supplementaries.reg.ModRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

public class PolytoneCompat {
   public static void setupClient() {
      VoxelVolumeApi.registerCallback(Activation.ONLY_WITH_COLORED_LIGHT_PACKS, event -> {
         event.addBlockEntityCallback(ModRegistry.JAR_TILE.get(), (tile, cell) -> colorFromFluid(tile, JarBlockTile::getSoftFluidTank, cell));
         event.addBlockEntityCallback(ModRegistry.GOBLET_TILE.get(), (tile, cell) -> colorFromFluid(tile, GobletBlockTile::getSoftFluidTank, cell));
         event.addBlockEntityCallback(ModRegistry.FAUCET_TILE.get(), (tile, cell) -> colorFromFluid(tile, t -> t.tempFluidHolder, cell));
         event.addBlockLight(ModRegistry.CRYSTAL_DISPLAY.get(), 11689215);
         event.addBlockAlias(ModRegistry.SCONCE.get(), litAs(Blocks.TORCH));
         event.addBlockAlias(ModRegistry.SCONCE_WALL.get(), litAs(Blocks.WALL_TORCH));
         event.addBlockAlias(ModRegistry.SCONCE_LEVER.get(), litAs(Blocks.WALL_TORCH));
         event.addBlockAlias(ModRegistry.SCONCE_SOUL.get(), litAs(Blocks.SOUL_TORCH));
         event.addBlockAlias(ModRegistry.SCONCE_WALL_SOUL.get(), litAs(Blocks.SOUL_WALL_TORCH));
         event.addBlockLight(ModRegistry.SCONCE_GREEN.get(), 9696124);
         event.addBlockLight(ModRegistry.SCONCE_WALL_GREEN.get(), 9696124);
         event.addBlockAlias(ModRegistry.BLACKSTONE_LAMP.get(), Blocks.SOUL_TORCH);
         event.addBlockAlias(ModRegistry.REDSTONE_LANTERN.get(), s -> s.getValue(BlockStateProperties.POWERED) ? s : Blocks.REDSTONE_TORCH.defaultBlockState());
         event.addBlockLight(ModRegistry.BLAZE_ROD_BLOCK.get(), 15975242);
         event.addBlockLight(ModRegistry.GROUPER.get(), 5234896);
         event.addBlockLight(ModRegistry.END_STONE_LAMP.get(), 15260917);
      });
   }

   private static Function<BlockState, BlockState> litAs(Block torch) {
      return s -> s.getValue(BlockStateProperties.LIT) ? torch.withPropertiesOf(s) : s;
   }

   public static void markDirty(BlockPos pos) {
      VoxelVolumeApi.markDirty(pos);
   }

   private static <T extends BlockEntity> void colorFromFluid(T tile, Function<T, SoftFluidTank> tankGetter, VoxelCell cell) {
      SoftFluidTank tank = tankGetter.apply(tile);
      if (cell.lightLevel() != 0 && tank != null && !tank.isEmpty()) {
         cell.setLight(tank.getCachedParticleColor(tile.getLevel(), tile.getBlockPos()), cell.lightLevel());
      }
   }
}
