package com.duffopuffo.weatherglass.client;

import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;

public final class FilmLight {
   public static final int FRONT = 0;
   public static final int BOTH = 8;

   private FilmLight() {
   }

   public static int[] corners(BlockAndTintGetter view, BlockPos pos, Direction side) {
      Direction along = side.getAxis() == Axis.X ? Direction.SOUTH : Direction.EAST;
      Direction across = side.getAxis() == Axis.Y ? Direction.SOUTH : Direction.UP;
      int[] front = new int[18];
      int[] both = new int[18];
      MutableBlockPos cell = new MutableBlockPos();

      for (int dy = -1; dy <= 1; dy++) {
         for (int da = -1; da <= 1; da++) {
            int i = (dy + 1) * 3 + da + 1;

            for (int layer = -1; layer <= 1; layer++) {
               cell.set(
                  pos.getX() + along.getStepX() * da + across.getStepX() * dy + side.getStepX() * layer,
                  pos.getY() + across.getStepY() * dy + side.getStepY() * layer,
                  pos.getZ() + along.getStepZ() * da + across.getStepZ() * dy + side.getStepZ() * layer
               );
               BlockState state = view.getBlockState(cell);
               if (!state.isSolidRender(view, cell) || state.emissiveRendering(view, cell)) {
                  int light = LevelRenderer.getLightColor(view, cell);
                  int block = LightTexture.block(light);
                  int sky = LightTexture.sky(light);
                  both[i] = Math.max(both[i], block);
                  both[9 + i] = Math.max(both[9 + i], sky);
                  if (layer >= 0) {
                     front[i] = Math.max(front[i], block);
                     front[9 + i] = Math.max(front[9 + i], sky);
                  }
               }
            }
         }
      }

      int[] corners = new int[16];

      for (int cy = 0; cy <= 1; cy++) {
         for (int ca = 0; ca <= 1; ca++) {
            int corner = cy * 2 + ca;

            for (int dy = cy - 1; dy <= cy; dy++) {
               for (int da = ca - 1; da <= ca; da++) {
                  int i = (dy + 1) * 3 + da + 1;
                  corners[0 + corner] = Math.max(corners[0 + corner], front[i]);
                  corners[4 + corner] = Math.max(corners[4 + corner], front[9 + i]);
                  corners[8 + corner] = Math.max(corners[8 + corner], both[i]);
                  corners[12 + corner] = Math.max(corners[12 + corner], both[9 + i]);
               }
            }
         }
      }

      return corners;
   }

   public static int at(int[] corners, int set, float along, float y) {
      float a = Math.clamp(along, 0.0F, 1.0F);
      float t = Math.clamp(y, 0.0F, 1.0F);
      float block = blend(corners, set, a, t);
      float sky = blend(corners, set + 4, a, t);
      return Math.round(block * 16.0F) | Math.round(sky * 16.0F) << 16;
   }

   public static float along(Direction side, float x, float z) {
      return side.getAxis() == Axis.X ? z : x;
   }

   public static float across(Direction side, float y, float z) {
      return side.getAxis() == Axis.Y ? z : y;
   }

   private static float blend(int[] corners, int at, float a, float t) {
      float bottom = corners[at] + (corners[at + 1] - corners[at]) * a;
      float top = corners[at + 2] + (corners[at + 3] - corners[at + 2]) * a;
      return bottom + (top - bottom) * t;
   }
}
