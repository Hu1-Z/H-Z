package com.moulberry.axiom.utils;

import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import com.moulberry.axiom.VersionUtils;
import com.moulberry.axiom.block_maps.HDVoxelMap;
import com.moulberry.axiom.exceptions.FaultyImplementationError;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import net.minecraft.class_2246;
import net.minecraft.class_2248;
import net.minecraft.class_2259;
import net.minecraft.class_2281;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_2415;
import net.minecraft.class_2470;
import net.minecraft.class_2510;
import net.minecraft.class_2533;
import net.minecraft.class_2680;
import net.minecraft.class_2682;
import net.minecraft.class_2741;
import net.minecraft.class_2745;
import net.minecraft.class_2756;
import net.minecraft.class_2760;
import net.minecraft.class_2771;
import net.minecraft.class_7923;
import net.minecraft.class_2259.class_7211;
import net.minecraft.class_2350.class_2351;
import org.jetbrains.annotations.NotNull;

public class BlockHelper {
   public static Set<class_2248> ignoreRotation = Set.of();
   public static Map<class_2680, class_2680> customRotateY = new HashMap<>();
   public static Map<class_2680, class_2680> customFlipX = new HashMap<>();
   public static Map<class_2680, class_2680> customFlipY = new HashMap<>();
   public static Map<class_2680, class_2680> customFlipZ = new HashMap<>();
   private static final LoadingCache<class_2680, Boolean> HAS_COLLISION_CACHE = CacheBuilder.newBuilder()
      .maximumSize(512L)
      .weakKeys()
      .build(new CacheLoader<class_2680, Boolean>() {
         public Boolean load(class_2680 blockState) {
            return !blockState.method_26220(class_2682.field_12294, class_2338.field_10980).method_1110();
         }
      });

   public static boolean hasCollision(class_2680 blockState) {
      return (Boolean)HAS_COLLISION_CACHE.getUnchecked(blockState);
   }

   public static class_2470 rotationFromRadians(double radians) {
      return rotationFromDegrees(Math.toDegrees(radians));
   }

   public static class_2470 rotationFromDegrees(double degrees) {
      long rotationCount = Math.round(degrees / 90.0);
      rotationCount %= 4L;
      if (rotationCount < 0L) {
         rotationCount += 4L;
      }
      return switch ((int)rotationCount) {
         case 1 -> class_2470.field_11463;
         case 2 -> class_2470.field_11464;
         case 3 -> class_2470.field_11465;
         default -> class_2470.field_11467;
      };
   }

   public static class_2680 rotateX(class_2680 blockState, class_2470 rotation) {
      if (rotation == class_2470.field_11467) {
         return blockState;
      }

      if (ignoreRotation.contains(blockState.method_26204())) {
         return blockState;
      }

      if (blockState.method_26204() instanceof class_2510) {
         int voxel = HDVoxelMap.createVoxel222ForStair(blockState);
         int a = voxel & 5;
         int b = voxel >> 1 & 5;
         int c = voxel >> 4 & 5;
         int d = voxel >> 5 & 5;
         int newVoxel = a << 1 | b << 5 | c | d << 4;

         try {
            class_2680 rotated = HDVoxelMap.createFromVoxel222(newVoxel, null, blockState, null);
            if (rotated != null) {
               blockState = rotated;
            }
         } catch (Exception var9) {
         }
      }

      return customRotateXZ(blockState, rotation, class_2351.field_11048, class_2351.field_11051);
   }

   public static class_2680 rotateZ(class_2680 blockState, class_2470 rotation) {
      if (rotation == class_2470.field_11467) {
         return blockState;
      }

      if (ignoreRotation.contains(blockState.method_26204())) {
         return blockState;
      }

      if (blockState.method_26204() instanceof class_2510) {
         int voxel = HDVoxelMap.createVoxel222ForStair(blockState);
         int a = voxel & 3;
         int b = voxel >> 2 & 3;
         int c = voxel >> 4 & 3;
         int d = voxel >> 6 & 3;
         int newVoxel = a << 4 | b | c << 6 | d << 2;

         try {
            class_2680 rotated = HDVoxelMap.createFromVoxel222(newVoxel, null, blockState, null);
            if (rotated != null) {
               blockState = rotated;
            }
         } catch (Exception var9) {
         }
      }

      return customRotateXZ(blockState, rotation, class_2351.field_11051, class_2351.field_11048);
   }

   private static class_2680 customRotateXZ(class_2680 blockState, class_2470 rotation, class_2351 main, class_2351 cross) {
      int rotations = switch (rotation) {
         case field_11467 -> 0;
         case field_11463 -> 1;
         case field_11464 -> 2;
         case field_11465 -> 3;
         default -> throw new IncompatibleClassChangeError();
      };
      if (blockState.method_26204() instanceof class_2533) {
         boolean open = (Boolean)blockState.method_11654(class_2741.field_12537);
         if (rotations == 1 || rotations == 3) {
            class_2350 first = switch (cross) {
               case field_11048 -> class_2350.field_11039;
               case field_11052 -> throw new UnsupportedOperationException();
               case field_11051 -> class_2350.field_11035;
               default -> throw new IncompatibleClassChangeError();
            };

            class_2350 second = switch (cross) {
               case field_11048 -> class_2350.field_11034;
               case field_11052 -> throw new UnsupportedOperationException();
               case field_11051 -> class_2350.field_11043;
               default -> throw new IncompatibleClassChangeError();
            };
            if (rotations == 3) {
               class_2350 temp = first;
               first = second;
               second = temp;
            }

            if (open) {
               class_2350 facing = (class_2350)blockState.method_11654(class_2741.field_12481);
               if (facing == first) {
                  blockState = (class_2680)blockState.method_11657(class_2741.field_12518, class_2760.field_12617);
                  blockState = (class_2680)blockState.method_11657(class_2741.field_12537, false);
               } else if (facing == second) {
                  blockState = (class_2680)blockState.method_11657(class_2741.field_12518, class_2760.field_12619);
                  blockState = (class_2680)blockState.method_11657(class_2741.field_12537, false);
               }
            } else {
               class_2760 half = (class_2760)blockState.method_11654(class_2741.field_12518);
               if (half == class_2760.field_12619) {
                  blockState = (class_2680)blockState.method_11657(class_2741.field_12481, first);
                  blockState = (class_2680)blockState.method_11657(class_2741.field_12537, true);
               } else if (half == class_2760.field_12617) {
                  blockState = (class_2680)blockState.method_11657(class_2741.field_12481, second);
                  blockState = (class_2680)blockState.method_11657(class_2741.field_12537, true);
               }
            }
         } else if (rotations == 2) {
            blockState = (class_2680)blockState.method_28493(class_2741.field_12518);
            class_2350 facing = (class_2350)blockState.method_11654(class_2741.field_12481);
            if (facing.method_10166() == cross) {
               blockState = (class_2680)blockState.method_11657(class_2741.field_12481, facing.method_10153());
            }
         }

         return blockState;
      } else {
         if (blockState.method_28498(class_2741.field_12496)) {
            class_2351 axis = (class_2351)blockState.method_11654(class_2741.field_12496);
            if (rotations == 1 || rotations == 3) {
               if (axis == cross) {
                  blockState = (class_2680)blockState.method_11657(class_2741.field_12496, class_2351.field_11052);
               } else if (axis == class_2351.field_11052) {
                  blockState = (class_2680)blockState.method_11657(class_2741.field_12496, cross);
               }
            }
         }

         if (blockState.method_28498(class_2741.field_12525)) {
            class_2350 facing = (class_2350)blockState.method_11654(class_2741.field_12525);
            if (facing.method_10166() != main) {
               class_2350 newFacing = switch (rotation) {
                  case field_11467 -> facing;
                  case field_11463 -> facing.method_35833(main);
                  case field_11464 -> facing.method_10153();
                  case field_11465 -> facing.method_35834(main);
                  default -> throw new IncompatibleClassChangeError();
               };
               blockState = (class_2680)blockState.method_11657(class_2741.field_12525, newFacing);
            }
         }

         if (blockState.method_28498(class_2741.field_12485) && rotations == 2) {
            class_2771 slabType = (class_2771)blockState.method_11654(class_2741.field_12485);

            blockState = (class_2680)blockState.method_11657(class_2741.field_12485, switch (slabType) {
               case field_12679 -> class_2771.field_12681;
               case field_12681 -> class_2771.field_12679;
               case field_12682 -> class_2771.field_12682;
               default -> throw new IncompatibleClassChangeError();
            });
         }

         return blockState;
      }
   }

   public static class_2680 rotateY(class_2680 blockState, class_2470 rotation) {
      if (rotation == class_2470.field_11467) {
         return blockState;
      }

      if (ignoreRotation.contains(blockState.method_26204())) {
         return blockState;
      }

      if (!customRotateY.containsKey(blockState)) {
         return blockState.method_26186(rotation);
      }

      int rotations;
      for (rotations = switch (rotation) {
         case field_11467 -> 0;
         case field_11463 -> 1;
         case field_11464 -> 2;
         case field_11465 -> 3;
         default -> throw new IncompatibleClassChangeError();
      }; rotations > 0; rotations--) {
         class_2680 rotated = customRotateY.get(blockState);
         if (rotated == blockState) {
            return blockState;
         }

         if (rotated == null) {
            break;
         }

         blockState = rotated;
      }

      if (rotations > 0) {
         class_2470 remainingRotation = switch (rotations) {
            case 1 -> class_2470.field_11463;
            case 2 -> class_2470.field_11464;
            case 3 -> class_2470.field_11465;
            default -> throw new FaultyImplementationError();
         };
         return blockState.method_26186(remainingRotation);
      } else {
         return blockState;
      }
   }

   public static class_2680 flipX(class_2680 blockState) {
      if (ignoreRotation.contains(blockState.method_26204())) {
         return blockState;
      }

      class_2680 custom = customFlipX.get(blockState);
      if (custom != null) {
         return custom;
      }

      if (blockState.method_26204() instanceof class_2281) {
         try {
            return doFixedChestFlip(blockState, class_2351.field_11048, class_2351.field_11051);
         } catch (Exception var3) {
         }
      }

      return blockState.method_26185(class_2415.field_11301);
   }

   @NotNull
   private static class_2680 doFixedChestFlip(class_2680 blockState, class_2351 parallel, class_2351 perpendicular) {
      class_2350 direction = (class_2350)blockState.method_11654(class_2281.field_10768);
      if (direction.method_10166() == parallel) {
         class_2745 chestType = (class_2745)blockState.method_11654(class_2281.field_10770);

         blockState = switch (chestType) {
            case field_12569 -> blockState;
            case field_12574 -> (class_2680)blockState.method_11657(class_2281.field_10770, class_2745.field_12571);
            case field_12571 -> (class_2680)blockState.method_11657(class_2281.field_10770, class_2745.field_12574);
            default -> throw new IncompatibleClassChangeError();
         };
         return (class_2680)blockState.method_11657(class_2281.field_10768, direction.method_10153());
      } else if (direction.method_10166() == perpendicular) {
         class_2745 chestType = (class_2745)blockState.method_11654(class_2281.field_10770);

         return switch (chestType) {
            case field_12569 -> blockState;
            case field_12574 -> (class_2680)blockState.method_11657(class_2281.field_10770, class_2745.field_12571);
            case field_12571 -> (class_2680)blockState.method_11657(class_2281.field_10770, class_2745.field_12574);
            default -> throw new IncompatibleClassChangeError();
         };
      } else {
         return blockState;
      }
   }

   public static class_2680 flipZ(class_2680 blockState) {
      if (ignoreRotation.contains(blockState.method_26204())) {
         return blockState;
      }

      class_2680 custom = customFlipZ.get(blockState);
      if (custom != null) {
         return custom;
      }

      if (blockState.method_26204() instanceof class_2281) {
         try {
            return doFixedChestFlip(blockState, class_2351.field_11051, class_2351.field_11048);
         } catch (Exception var3) {
         }
      }

      return blockState.method_26185(class_2415.field_11300);
   }

   public static class_2680 flipY(class_2680 blockState) {
      if (ignoreRotation.contains(blockState.method_26204())) {
         return blockState;
      }

      class_2680 custom = customFlipY.get(blockState);
      if (custom != null) {
         return custom;
      }

      if (blockState.method_28498(class_2741.field_12518)) {
         class_2760 half = (class_2760)blockState.method_11654(class_2741.field_12518);
         half = half == class_2760.field_12619 ? class_2760.field_12617 : class_2760.field_12619;
         return (class_2680)blockState.method_11657(class_2741.field_12518, half);
      }

      if (blockState.method_28498(class_2741.field_12533)) {
         class_2756 half = (class_2756)blockState.method_11654(class_2741.field_12533);
         half = half == class_2756.field_12609 ? class_2756.field_12607 : class_2756.field_12609;
         return (class_2680)blockState.method_11657(class_2741.field_12533, half);
      }

      if (blockState.method_28498(class_2741.field_12485)) {
         class_2771 slabType = (class_2771)blockState.method_11654(class_2741.field_12485);
         if (slabType == class_2771.field_12679) {
            return (class_2680)blockState.method_11657(class_2741.field_12485, class_2771.field_12681);
         }

         if (slabType == class_2771.field_12681) {
            return (class_2680)blockState.method_11657(class_2741.field_12485, class_2771.field_12679);
         }
      }

      if (blockState.method_28498(class_2741.field_12525)) {
         class_2350 facing = (class_2350)blockState.method_11654(class_2741.field_12525);
         if (facing.method_10166() == class_2351.field_11052) {
            return (class_2680)blockState.method_11657(class_2741.field_12525, facing.method_10153());
         }
      }

      if (blockState.method_28498(class_2741.field_12519) && blockState.method_28498(class_2741.field_12546)) {
         boolean up = (Boolean)blockState.method_11654(class_2741.field_12519);
         boolean down = (Boolean)blockState.method_11654(class_2741.field_12546);
         return (class_2680)((class_2680)blockState.method_11657(class_2741.field_12519, down)).method_11657(class_2741.field_12546, up);
      } else {
         return blockState;
      }
   }

   @Deprecated
   public static class_2680 readVanillaStateByString(String input) {
      try {
         class_7211 result = class_2259.method_41957(VersionUtils.createLookup(class_7923.field_41175), input, false);
         return result.comp_622();
      } catch (Exception e) {
         return class_2246.field_10124.method_9564();
      }
   }
}
