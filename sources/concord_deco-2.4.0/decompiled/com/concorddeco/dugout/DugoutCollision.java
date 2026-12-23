package com.concorddeco.dugout;

import com.concorddeco.clutter.Cavity;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class DugoutCollision {
   @Nullable
   private static DugoutCollision.Cells client;

   private DugoutCollision() {
   }

   public static void setClientCells(DugoutCollision.Cells cells) {
      client = cells;
   }

   @Nullable
   private static DugoutCollision.Cells cells(Level level) {
      if (level instanceof ServerLevel server) {
         final DugoutData data = DugoutData.get(server);
         return new DugoutCollision.Cells() {
            @Override
            public boolean any() {
               return !data.isEmpty();
            }

            @Override
            public Lining at(BlockPos cell) {
               return data.at(cell);
            }
         };
      } else {
         return level.isClientSide ? client : null;
      }
   }

   public static List<VoxelShape> withLinings(final Level level, Entity entity, AABB area, List<VoxelShape> shapes) {
      final DugoutCollision.Cells cells = cells(level);
      if (cells != null && cells.any()) {
         DugoutLayout.View view = new DugoutLayout.View() {
            @Override
            public Lining at(BlockPos cell) {
               return cells.at(cell);
            }

            @Override
            public boolean open(BlockPos pos) {
               return Cavity.isOpen(level, pos, level.getBlockState(pos));
            }
         };
         List<AABB> boxes = new ArrayList<>();
         MutableBlockPos pos = new MutableBlockPos();

         for (int x = Mth.floor(area.minX); x <= Mth.floor(area.maxX); x++) {
            for (int y = Mth.floor(area.minY); y <= Mth.floor(area.maxY); y++) {
               for (int z = Mth.floor(area.minZ); z <= Mth.floor(area.maxZ); z++) {
                  Lining lining = cells.at(pos.set(x, y, z));
                  if (lining != null) {
                     DugoutLayout.collisions(view, lining, boxes);
                  }
               }
            }
         }

         List<VoxelShape> result = null;

         for (AABB box : boxes) {
            if (box.intersects(area)) {
               if (result == null) {
                  result = new ArrayList<>(shapes);
               }

               result.add(Shapes.create(box));
            }
         }

         return result == null ? shapes : result;
      } else {
         return shapes;
      }
   }

   public interface Cells {
      boolean any();

      @Nullable
      Lining at(BlockPos var1);
   }
}
