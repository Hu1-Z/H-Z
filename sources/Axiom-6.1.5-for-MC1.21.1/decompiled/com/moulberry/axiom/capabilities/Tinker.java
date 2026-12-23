package com.moulberry.axiom.capabilities;

import com.mojang.serialization.DataResult;
import com.moulberry.axiom.Axiom;
import com.moulberry.axiom.AxiomClient;
import com.moulberry.axiom.block_maps.DyedBlockMap;
import com.moulberry.axiom.block_maps.FlowerPotBlockMap;
import com.moulberry.axiom.block_maps.HDVoxelMap;
import com.moulberry.axiom.buildertools.BuilderToolManager;
import com.moulberry.axiom.custom_blocks.CustomBlockState;
import com.moulberry.axiom.custom_blocks.ServerCustomBlocks;
import com.moulberry.axiom.editor.EditorUI;
import com.moulberry.axiom.packets.AxiomServerboundSetBlock;
import com.moulberry.axiom.world_modification.BlockBuffer;
import com.moulberry.axiom.world_modification.CompressedBlockEntity;
import com.moulberry.axiom.world_modification.Dispatcher;
import it.unimi.dsi.fastutil.longs.LongSet;
import java.io.ByteArrayOutputStream;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.Map.Entry;
import net.minecraft.class_1268;
import net.minecraft.class_1269;
import net.minecraft.class_1297;
import net.minecraft.class_1747;
import net.minecraft.class_1767;
import net.minecraft.class_1769;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_2241;
import net.minecraft.class_2246;
import net.minecraft.class_2248;
import net.minecraft.class_2269;
import net.minecraft.class_2276;
import net.minecraft.class_2281;
import net.minecraft.class_2312;
import net.minecraft.class_2323;
import net.minecraft.class_2338;
import net.minecraft.class_2344;
import net.minecraft.class_2349;
import net.minecraft.class_2350;
import net.minecraft.class_2354;
import net.minecraft.class_2362;
import net.minecraft.class_2363;
import net.minecraft.class_2366;
import net.minecraft.class_2381;
import net.minecraft.class_2389;
import net.minecraft.class_2401;
import net.minecraft.class_2404;
import net.minecraft.class_2429;
import net.minecraft.class_243;
import net.minecraft.class_2482;
import net.minecraft.class_2487;
import net.minecraft.class_2498;
import net.minecraft.class_2509;
import net.minecraft.class_2510;
import net.minecraft.class_2520;
import net.minecraft.class_2533;
import net.minecraft.class_2544;
import net.minecraft.class_265;
import net.minecraft.class_2665;
import net.minecraft.class_2671;
import net.minecraft.class_2680;
import net.minecraft.class_2737;
import net.minecraft.class_2741;
import net.minecraft.class_2746;
import net.minecraft.class_2756;
import net.minecraft.class_2764;
import net.minecraft.class_2768;
import net.minecraft.class_2769;
import net.minecraft.class_2771;
import net.minecraft.class_310;
import net.minecraft.class_3419;
import net.minecraft.class_3532;
import net.minecraft.class_3708;
import net.minecraft.class_3726;
import net.minecraft.class_3736;
import net.minecraft.class_3965;
import net.minecraft.class_4587;
import net.minecraft.class_4588;
import net.minecraft.class_4778;
import net.minecraft.class_5321;
import net.minecraft.class_638;
import net.minecraft.class_7202;
import net.minecraft.class_746;
import net.minecraft.class_7714;
import net.minecraft.class_8168;
import net.minecraft.class_8173;
import net.minecraft.class_8526;
import net.minecraft.class_9766;
import net.minecraft.class_2350.class_2351;
import net.minecraft.class_2350.class_2352;
import net.minecraft.class_4587.class_4665;

public class Tinker {
   private static final Set<class_5321<class_1792>> DECORATED_POT_PATTERN_ITEMS = new HashSet<>();
   private static TinkerData tinkerData;

   public static void clearRegistryDerivedData() {
      tinkerData = null;
   }

   public static class_1269 performUseItemOn(class_746 localPlayer, class_1268 interactionHand, class_3965 blockHitResult) {
      class_638 level = class_310.method_1551().field_1687;
      if (level == null) {
         return class_1269.field_5811;
      }

      if (!AxiomClient.isAxiomActive()) {
         return class_1269.field_5811;
      }

      if (!Capability.TINKER.isEnabled()) {
         return class_1269.field_5811;
      }

      if (localPlayer.method_5715()) {
         return class_1269.field_5811;
      }

      class_1799 itemStack = localPlayer.method_5998(interactionHand);
      class_2338 blockPos = blockHitResult.method_17777().method_10062();
      class_2680 blockState = level.method_8320(blockPos);
      class_2680 originalBlockState = blockState;
      CustomBlockState customBlockState = ServerCustomBlocks.getCustomStateFor(blockState);
      if (customBlockState != null && customBlockState.getProperties().isEmpty()) {
         return class_1269.field_5811;
      }

      class_2248 block = blockState.method_26204();
      class_2350 direction = blockHitResult.method_17780();
      Map<class_2338, class_2680> extraBlocks = new HashMap<>();
      if (tinkerData == null) {
         tinkerData = new TinkerData(localPlayer.method_56673());
      }

      if (itemStack.method_7960() && interactionHand == class_1268.field_5808) {
         if (block instanceof class_2665) {
            class_2350 currentFacing = (class_2350)blockState.method_11654(class_2741.field_12525);
            class_2764 pistonType = block == class_2246.field_10615 ? class_2764.field_12634 : class_2764.field_12637;
            class_2338 offset = blockPos.method_10093(currentFacing);
            boolean extended = (Boolean)blockState.method_11654(class_2665.field_12191);
            if (currentFacing == direction) {
               if (!extended) {
                  blockState = (class_2680)blockState.method_11657(class_2665.field_12191, true);
                  extraBlocks.put(
                     offset,
                     (class_2680)((class_2680)class_2246.field_10379.method_9564().method_11657(class_2741.field_12492, pistonType))
                        .method_11657(class_2741.field_12525, direction)
                  );
               }
            } else {
               class_2680 headBlock = level.method_8320(blockPos.method_10093(currentFacing));
               if (extended) {
                  if (headBlock.method_27852(class_2246.field_10379)
                     && headBlock.method_11654(class_2741.field_12492) == pistonType
                     && headBlock.method_11654(class_2741.field_12525) == currentFacing) {
                     extraBlocks.put(offset, class_2246.field_10124.method_9564());
                  }

                  blockState = (class_2680)blockState.method_11657(class_2741.field_12552, false);
               }

               blockState = (class_2680)blockState.method_11657(class_2741.field_12525, direction);
            }
         } else if (block instanceof class_2404 && blockState.method_28498(class_2741.field_12538)) {
            int fluidLevel = (Integer)blockState.method_11654(class_2741.field_12538);
            if (++fluidLevel >= 8) {
               fluidLevel = 0;
            }

            blockState = (class_2680)blockState.method_11657(class_2741.field_12538, fluidLevel);
         } else if (block instanceof class_2671) {
            class_2350 headFacingDirection = (class_2350)blockState.method_11654(class_2741.field_12525);
            class_2338 baseBlockPosition = blockPos.method_10079(headFacingDirection, -1);
            class_2680 baseBlock = level.method_8320(baseBlockPosition);
            class_2248 baseBlockType = blockState.method_11654(class_2741.field_12492) == class_2764.field_12637
               ? class_2246.field_10560
               : class_2246.field_10615;
            if (baseBlock.method_27852(baseBlockType)
               && (Boolean)baseBlock.method_11654(class_2665.field_12191)
               && baseBlock.method_11654(class_2741.field_12525) == headFacingDirection) {
               blockState = class_2246.field_10124.method_9564();
               extraBlocks.put(baseBlockPosition, (class_2680)baseBlock.method_11657(class_2665.field_12191, false));
            } else {
               blockState = (class_2680)blockState.method_11657(class_2741.field_12525, direction);
            }
         } else if (block instanceof class_2363) {
            if (direction.method_10166() != class_2351.field_11052) {
               class_2350 currentFacing = (class_2350)blockState.method_11654(class_2741.field_12481);
               if (currentFacing == direction) {
                  blockState = (class_2680)blockState.method_28493(class_2741.field_12548);
               } else {
                  blockState = (class_2680)blockState.method_11657(class_2741.field_12481, direction);
               }
            }
         } else if (block instanceof class_2276) {
            if (direction.method_10166() != class_2351.field_11052) {
               class_2350 currentFacing = (class_2350)blockState.method_11654(class_2741.field_12481);
               if (currentFacing == direction) {
                  if (block == class_2246.field_10147) {
                     blockState = copyProperties(blockState, class_2246.field_10009.method_9564());
                  } else {
                     blockState = copyProperties(blockState, class_2246.field_10147.method_9564());
                  }
               } else {
                  blockState = (class_2680)blockState.method_11657(class_2741.field_12481, direction);
               }
            }
         } else if (block instanceof class_2533 trapDoorBlock && !trapDoorBlock.field_42779.comp_1471()) {
            blockState = (class_2680)blockState.method_28493(class_2741.field_12537);
         } else if (block instanceof class_2323 doorBlock && !doorBlock.field_42757.comp_1471()) {
            boolean open = !(Boolean)blockState.method_11654(class_2741.field_12537);
            blockState = (class_2680)blockState.method_11657(class_2741.field_12537, open);
            class_2350 otherDoorPart = blockState.method_11654(class_2323.field_10946) == class_2756.field_12609
               ? class_2350.field_11033
               : class_2350.field_11036;
            class_2338 otherDoorPos = blockPos.method_10093(otherDoorPart);
            class_2680 otherDoorBlockState = level.method_8320(otherDoorPos);
            if (otherDoorBlockState.method_26204() instanceof class_2323) {
               extraBlocks.put(otherDoorPos, (class_2680)otherDoorBlockState.method_11657(class_2741.field_12537, open));
            }
         } else if (block == class_2246.field_10360) {
            class_243 location = blockHitResult.method_17784();
            double relativeY = location.field_1351 - blockPos.method_10264();
            if (relativeY > 0.5) {
               blockState = (class_2680)class_2246.field_10136.method_9564().method_11657(class_2741.field_12485, class_2771.field_12681);
            } else {
               blockState = (class_2680)class_2246.field_10136.method_9564().method_11657(class_2741.field_12485, class_2771.field_12679);
            }
         } else if (block == class_2246.field_10136) {
            class_2771 slabType = (class_2771)blockState.method_11654(class_2741.field_12485);
            if (slabType == class_2771.field_12681 && direction == class_2350.field_11036) {
               blockState = class_2246.field_10360.method_9564();
            } else if (slabType == class_2771.field_12679 && direction == class_2350.field_11033) {
               blockState = class_2246.field_10360.method_9564();
            }
         } else if (block instanceof class_2482) {
            HDVoxelMap.HDVoxelBaseBlocks hdVoxelBaseBlocks = HDVoxelMap.getAssociatedBlocks(block);
            if (hdVoxelBaseBlocks != null) {
               class_243 location = blockHitResult.method_17784();
               double relativeX = location.field_1352 - blockPos.method_10263();
               double relativeY = location.field_1351 - blockPos.method_10264();
               double relativeZ = location.field_1350 - blockPos.method_10260();
               double offsetRelativeY = relativeY + direction.method_10164() * 0.25F;
               if (offsetRelativeY < 0.0 || offsetRelativeY > 1.0) {
                  return class_1269.field_5811;
               }

               int index = 0;
               if (relativeZ <= 0.5) {
                  index++;
               }

               if (relativeX <= 0.5) {
                  index += 2;
               }

               int voxel = 0;
               switch ((class_2771)blockState.method_11654(class_2741.field_12485)) {
                  case field_12679:
                     voxel = 15 | 1 << index + 4;
                     if (direction.method_10166() != class_2351.field_11052) {
                        return class_1269.field_5811;
                     }
                     break;
                  case field_12681:
                     voxel = 240 | 1 << index;
                     if (direction.method_10166() != class_2351.field_11052) {
                        return class_1269.field_5811;
                     }
                     break;
                  case field_12682:
                     if (relativeY <= 0.5) {
                        index += 4;
                     }

                     voxel = 0xFF & ~(1 << index);
               }

               class_2680 newBlockState = HDVoxelMap.createFromVoxel222(
                  voxel, hdVoxelBaseBlocks.full().method_9564(), hdVoxelBaseBlocks.stair().method_9564(), hdVoxelBaseBlocks.slab().method_9564()
               );
               if (newBlockState != null && blockState.method_28498(class_2741.field_12508)) {
                  boolean waterlogged = (Boolean)blockState.method_11654(class_2741.field_12508);
                  if (newBlockState.method_28498(class_2741.field_12508)) {
                     newBlockState = (class_2680)newBlockState.method_11657(class_2741.field_12508, waterlogged);
                  }
               }

               blockState = newBlockState;
            }
         } else if (block instanceof class_2510) {
            HDVoxelMap.HDVoxelBaseBlocks hdVoxelBaseBlocks = HDVoxelMap.getAssociatedBlocks(block);
            if (hdVoxelBaseBlocks != null) {
               int voxel = HDVoxelMap.createVoxel222ForStair(blockState);
               class_243 location = blockHitResult.method_17784();
               double relativeX = location.field_1352 - blockPos.method_10263();
               double relativeY = location.field_1351 - blockPos.method_10264();
               double relativeZ = location.field_1350 - blockPos.method_10260();
               int index = 0;
               if (relativeZ - direction.method_10165() * 0.25F <= 0.5) {
                  index++;
               }

               if (relativeX - direction.method_10148() * 0.25F <= 0.5) {
                  index += 2;
               }

               if (relativeY - direction.method_10164() * 0.25F <= 0.5) {
                  index += 4;
               }

               int removeVoxel = voxel & ~(1 << index);
               class_2680 newBlockState = HDVoxelMap.createFromVoxel222(
                  removeVoxel, hdVoxelBaseBlocks.full().method_9564(), hdVoxelBaseBlocks.stair().method_9564(), hdVoxelBaseBlocks.slab().method_9564()
               );
               if (newBlockState == null) {
                  index = 0;
                  if (relativeZ + direction.method_10165() * 0.25F <= 0.5) {
                     index++;
                  }

                  if (relativeX + direction.method_10148() * 0.25F <= 0.5) {
                     index += 2;
                  }

                  if (relativeY + direction.method_10164() * 0.25F <= 0.5) {
                     index += 4;
                  }

                  int addVoxel = voxel | 1 << index;
                  newBlockState = HDVoxelMap.createFromVoxel222(
                     addVoxel, hdVoxelBaseBlocks.full().method_9564(), hdVoxelBaseBlocks.stair().method_9564(), hdVoxelBaseBlocks.slab().method_9564()
                  );
               }

               if (newBlockState != null && blockState.method_28498(class_2741.field_12508)) {
                  boolean waterlogged = (Boolean)blockState.method_11654(class_2741.field_12508);
                  if (newBlockState.method_28498(class_2741.field_12508)) {
                     newBlockState = (class_2680)newBlockState.method_11657(class_2741.field_12508, waterlogged);
                  }
               }

               blockState = newBlockState;
            }
         } else if (block instanceof class_3708) {
            class_2350 currentFacing = (class_2350)blockState.method_11654(class_2741.field_12525);
            if (currentFacing == direction) {
               blockState = (class_2680)blockState.method_28493(class_2741.field_12537);
            } else {
               blockState = (class_2680)blockState.method_11657(class_2741.field_12525, direction);
            }
         } else if (block instanceof class_2354 || block instanceof class_2389) {
            class_243 location = blockHitResult.method_17784();
            double relativeX = location.field_1352 - blockPos.method_10263();
            double relativeZ = location.field_1350 - blockPos.method_10260();
            double absX = Math.abs(relativeX - 0.5);
            double absZ = Math.abs(relativeZ - 0.5);
            if (absX > absZ) {
               if (direction.method_10166() == class_2351.field_11052 && absX < 0.125) {
                  return class_1269.field_5811;
               }

               if (relativeX > 0.5) {
                  blockState = (class_2680)blockState.method_28493(class_2741.field_12487);
               } else {
                  blockState = (class_2680)blockState.method_28493(class_2741.field_12527);
               }
            } else {
               if (direction.method_10166() == class_2351.field_11052 && absZ < 0.125) {
                  return class_1269.field_5811;
               }

               if (relativeZ > 0.5) {
                  blockState = (class_2680)blockState.method_28493(class_2741.field_12540);
               } else {
                  blockState = (class_2680)blockState.method_28493(class_2741.field_12489);
               }
            }
         } else if (block instanceof class_2544) {
            class_243 location = blockHitResult.method_17784();
            double relativeX = location.field_1352 - blockPos.method_10263();
            double relativeZ = location.field_1350 - blockPos.method_10260();
            double absX = Math.abs(relativeX - 0.5);
            double absZ = Math.abs(relativeZ - 0.5);
            if (absX > absZ) {
               if (direction.method_10166() == class_2351.field_11052 && absX < 0.25) {
                  blockState = (class_2680)blockState.method_28493(class_2741.field_12519);
               } else if (relativeX > 0.5) {
                  blockState = (class_2680)blockState.method_28493(class_2741.field_22174);
               } else {
                  blockState = (class_2680)blockState.method_28493(class_2741.field_22177);
               }
            } else if (direction.method_10166() == class_2351.field_11052 && absZ < 0.25) {
               blockState = (class_2680)blockState.method_28493(class_2741.field_12519);
            } else if (relativeZ > 0.5) {
               blockState = (class_2680)blockState.method_28493(class_2741.field_22176);
            } else {
               blockState = (class_2680)blockState.method_28493(class_2741.field_22175);
            }

            if (!(Boolean)blockState.method_11654(class_2741.field_12519)
               && blockState.method_11654(class_2741.field_22174) == class_4778.field_22178
               && blockState.method_11654(class_2741.field_22177) == class_4778.field_22178
               && blockState.method_11654(class_2741.field_22176) == class_4778.field_22178
               && blockState.method_11654(class_2741.field_22175) == class_4778.field_22178) {
               blockState = (class_2680)blockState.method_11657(class_2741.field_12519, true);
            }
         } else if (block == class_2246.field_10333) {
            class_243 location = blockHitResult.method_17784();
            double relativeX = location.field_1352 - blockPos.method_10263();
            double relativeY = location.field_1351 - blockPos.method_10264();
            double relativeZ = location.field_1350 - blockPos.method_10260();
            if (relativeY < 0.15) {
               if (relativeX >= 0.5625 && relativeZ >= 0.3125 && relativeX <= 0.9375 && relativeZ <= 0.6875) {
                  blockState = (class_2680)blockState.method_28493(class_2741.field_12554);
               } else if (relativeX >= 0.0625 && relativeZ >= 0.0625 && relativeX <= 0.4375 && relativeZ <= 0.4375) {
                  blockState = (class_2680)blockState.method_28493(class_2741.field_12500);
               } else if (relativeX >= 0.0625 && relativeZ >= 0.5625 && relativeX <= 0.4375 && relativeZ <= 0.9375) {
                  blockState = (class_2680)blockState.method_28493(class_2741.field_12531);
               }
            }
         } else if (block instanceof class_2349) {
            class_2350 facing = (class_2350)blockState.method_11654(class_2741.field_12481);
            if (direction == class_2350.field_11036) {
               blockState = (class_2680)blockState.method_28493(class_2741.field_12491);
            } else if (direction.method_10166() != facing.method_10166()) {
               switch (facing) {
                  case field_11034:
                     blockState = (class_2680)blockState.method_11657(class_2741.field_12481, class_2350.field_11035);
                     break;
                  case field_11035:
                     blockState = (class_2680)blockState.method_11657(class_2741.field_12481, class_2350.field_11039);
                     break;
                  case field_11039:
                     blockState = (class_2680)blockState.method_11657(class_2741.field_12481, class_2350.field_11043);
                     break;
                  case field_11043:
                     blockState = (class_2680)blockState.method_11657(class_2741.field_12481, class_2350.field_11034);
               }
            }
         } else if (block instanceof class_2381) {
            class_2746 property = switch (direction) {
               case field_11034 -> class_2741.field_12487;
               case field_11035 -> class_2741.field_12540;
               case field_11039 -> class_2741.field_12527;
               case field_11043 -> class_2741.field_12489;
               case field_11033 -> class_2741.field_12546;
               case field_11036 -> class_2741.field_12519;
               default -> throw new IncompatibleClassChangeError();
            };
            blockState = (class_2680)blockState.method_28493(property);
         } else if (block instanceof class_2429) {
            class_243 location = blockHitResult.method_17784();
            double relativeX = location.field_1352 - blockPos.method_10263();
            double relativeY = location.field_1351 - blockPos.method_10264();
            double relativeZ = location.field_1350 - blockPos.method_10260();
            double absX = Math.abs(relativeX - 0.5);
            double absY = Math.abs(relativeY - 0.5);
            double absZ = Math.abs(relativeZ - 0.5);
            if (absX > absZ && absX > absY) {
               if (relativeX > 0.5) {
                  blockState = (class_2680)blockState.method_28493(class_2741.field_12487);
               } else {
                  blockState = (class_2680)blockState.method_28493(class_2741.field_12527);
               }
            } else if (absY > absZ) {
               if (relativeY > 0.5) {
                  blockState = (class_2680)blockState.method_28493(class_2741.field_12519);
               } else {
                  blockState = (class_2680)blockState.method_28493(class_2741.field_12546);
               }
            } else if (relativeZ > 0.5) {
               blockState = (class_2680)blockState.method_28493(class_2741.field_12540);
            } else {
               blockState = (class_2680)blockState.method_28493(class_2741.field_12489);
            }
         } else if (block == class_2246.field_16541 || block == class_2246.field_22110) {
            blockState = (class_2680)blockState.method_28493(class_2741.field_16561);
         } else if (block instanceof class_2241) {
            class_2769<class_2768> property;
            if (blockState.method_28498(class_2741.field_12507)) {
               property = class_2741.field_12507;
            } else {
               if (!blockState.method_28498(class_2741.field_12542)) {
                  return class_1269.field_5811;
               }

               property = class_2741.field_12542;
            }

            class_243 location = blockHitResult.method_17784();
            double relativeX = location.field_1352 - blockPos.method_10263();
            double relativeZ = location.field_1350 - blockPos.method_10260();
            double absX = Math.abs(relativeX - 0.5);
            double absZ = Math.abs(relativeZ - 0.5);
            boolean east = level.method_8320(blockPos.method_10078()).method_26204() instanceof class_2241;
            boolean west = level.method_8320(blockPos.method_10067()).method_26204() instanceof class_2241;
            boolean north = level.method_8320(blockPos.method_10095()).method_26204() instanceof class_2241;
            boolean south = level.method_8320(blockPos.method_10072()).method_26204() instanceof class_2241;
            class_2768 shape = (class_2768)blockState.method_11654(property);
            switch (shape) {
               case field_12667:
               case field_12666:
                  blockState = (class_2680)blockState.method_11657(property, class_2768.field_12674);
                  break;
               case field_12670:
               case field_12668:
                  blockState = (class_2680)blockState.method_11657(property, class_2768.field_12665);
                  break;
               case field_12674:
                  if (absX > absZ) {
                     if (relativeX < 0.5) {
                        if (east) {
                           blockState = (class_2680)blockState.method_11657(property, class_2768.field_12666);
                        }
                     } else if (west) {
                        blockState = (class_2680)blockState.method_11657(property, class_2768.field_12667);
                     }
                  }

                  if (originalBlockState == blockState) {
                     if (!east && !west) {
                        blockState = (class_2680)blockState.method_11657(property, class_2768.field_12665);
                     } else if (property == class_2741.field_12507) {
                        boolean eastBias;
                        if (east && !west) {
                           eastBias = true;
                        } else if (!east && west) {
                           eastBias = false;
                        } else {
                           eastBias = relativeX > 0.5;
                        }

                        if (eastBias) {
                           if (relativeZ < 0.5) {
                              blockState = (class_2680)blockState.method_11657(property, class_2768.field_12663);
                           } else {
                              blockState = (class_2680)blockState.method_11657(property, class_2768.field_12664);
                           }
                        } else if (relativeZ < 0.5) {
                           blockState = (class_2680)blockState.method_11657(property, class_2768.field_12672);
                        } else {
                           blockState = (class_2680)blockState.method_11657(property, class_2768.field_12671);
                        }
                     }
                  }
                  break;
               case field_12663:
               case field_12672:
               case field_12664:
               case field_12671:
                  boolean x = shape != class_2768.field_12663 && shape != class_2768.field_12664 ? west : east;
                  boolean z = shape != class_2768.field_12663 && shape != class_2768.field_12672 ? south : north;
                  if (x && !z) {
                     blockState = (class_2680)blockState.method_11657(property, class_2768.field_12674);
                  } else if (!x && z) {
                     blockState = (class_2680)blockState.method_11657(property, class_2768.field_12665);
                  } else if (absX > absZ) {
                     blockState = (class_2680)blockState.method_11657(property, class_2768.field_12674);
                  } else {
                     blockState = (class_2680)blockState.method_11657(property, class_2768.field_12665);
                  }
                  break;
               case field_12665:
                  if (absZ > absX) {
                     if (relativeZ < 0.5) {
                        if (south) {
                           blockState = (class_2680)blockState.method_11657(property, class_2768.field_12670);
                        }
                     } else if (north) {
                        blockState = (class_2680)blockState.method_11657(property, class_2768.field_12668);
                     }
                  }

                  if (originalBlockState == blockState) {
                     if (!north && !south) {
                        blockState = (class_2680)blockState.method_11657(property, class_2768.field_12674);
                     } else if (property == class_2741.field_12507) {
                        boolean northBias;
                        if (north && !south) {
                           northBias = true;
                        } else if (!north && south) {
                           northBias = false;
                        } else {
                           northBias = relativeX > 0.5;
                        }

                        if (northBias) {
                           if (relativeX < 0.5) {
                              blockState = (class_2680)blockState.method_11657(property, class_2768.field_12672);
                           } else {
                              blockState = (class_2680)blockState.method_11657(property, class_2768.field_12663);
                           }
                        } else if (relativeX < 0.5) {
                           blockState = (class_2680)blockState.method_11657(property, class_2768.field_12671);
                        } else {
                           blockState = (class_2680)blockState.method_11657(property, class_2768.field_12664);
                        }
                     }
                  }
                  break;
               default:
                  if (blockState.method_28498(class_2741.field_12484)) {
                     blockState = (class_2680)blockState.method_28493(class_2741.field_12484);
                  }
            }
         } else if (block instanceof class_7714) {
            if (direction.method_10166() != class_2351.field_11052) {
               class_2350 currentFacing = (class_2350)blockState.method_11654(class_2741.field_12481);
               if (currentFacing == direction) {
                  class_243 location = blockHitResult.method_17784();
                  double relativeX = location.field_1352 - blockPos.method_10263();
                  double relativeY = location.field_1351 - blockPos.method_10264();
                  double relativeZ = location.field_1350 - blockPos.method_10260();
                  double across;
                  if (currentFacing.method_10166() == class_2351.field_11048) {
                     across = 1.0 - relativeZ;
                  } else {
                     across = relativeX;
                  }

                  if (currentFacing.method_10171() == class_2352.field_11060) {
                     across = 1.0 - across;
                  }

                  if (relativeY > 0.5) {
                     if (across < 0.33333334F) {
                        blockState = (class_2680)blockState.method_28493(class_2741.field_41317);
                     } else if (across < 0.6666667F) {
                        blockState = (class_2680)blockState.method_28493(class_2741.field_41318);
                     } else {
                        blockState = (class_2680)blockState.method_28493(class_2741.field_41319);
                     }
                  } else if (across < 0.33333334F) {
                     blockState = (class_2680)blockState.method_28493(class_2741.field_41320);
                  } else if (across < 0.6666667F) {
                     blockState = (class_2680)blockState.method_28493(class_2741.field_41321);
                  } else {
                     blockState = (class_2680)blockState.method_28493(class_2741.field_41322);
                  }
               } else {
                  blockState = (class_2680)blockState.method_11657(class_2741.field_12481, direction);
               }
            }
         } else if (block == class_2246.field_10282) {
            class_2350 blockDirection = (class_2350)blockState.method_11654(class_2741.field_12525);
            if (blockDirection == direction.method_10153()) {
               blockState = (class_2680)blockState.method_28493(class_2741.field_12484);
            } else {
               blockState = (class_2680)blockState.method_11657(class_2741.field_12525, direction.method_10153());
            }
         } else if (block == class_2246.field_10398 && direction != class_2350.field_11033) {
            if (direction == class_2350.field_11036) {
               blockState = (class_2680)blockState.method_28493(class_2741.field_12488);
            } else {
               blockState = (class_2680)blockState.method_11657(class_2741.field_12481, direction.method_10153());
            }
         } else if (block == class_2246.field_41072) {
            class_2351 axis = (class_2351)blockState.method_11654(class_2741.field_12496);
            if (axis != direction.method_10166()) {
               blockState = (class_2680)blockState.method_11657(class_2741.field_12496, direction.method_10166());
            } else {
               blockState = (class_2680)class_2246.field_41073.method_9564().method_11657(class_2741.field_12496, direction.method_10166());
            }
         } else if (block == class_2246.field_41073) {
            class_2351 axis = (class_2351)blockState.method_11654(class_2741.field_12496);
            if (axis != direction.method_10166()) {
               blockState = (class_2680)blockState.method_11657(class_2741.field_12496, direction.method_10166());
            } else {
               blockState = (class_2680)class_2246.field_41072.method_9564().method_11657(class_2741.field_12496, direction.method_10166());
            }
         } else if (block instanceof class_2281 && direction.method_10166() != class_2351.field_11052) {
            blockState = (class_2680)blockState.method_11657(class_2741.field_12481, direction);
         } else if (block == class_2246.field_16332) {
            blockState = (class_2680)blockState.method_28493(class_2741.field_12481);
         } else if (block == class_2246.field_10214) {
            class_2756 half = (class_2756)blockState.method_11654(class_2741.field_12533);
            if (half == class_2756.field_12609) {
               blockState = class_2246.field_10124.method_9564();
               extraBlocks.put(blockPos.method_10074(), class_2246.field_10479.method_9564());
            } else if (half == class_2756.field_12607) {
               blockState = class_2246.field_10479.method_9564();
               extraBlocks.put(blockPos.method_10084(), class_2246.field_10124.method_9564());
            }
         } else if (block == class_2246.field_10479 && level.method_8320(blockPos.method_10084()).method_26204() == class_2246.field_10124) {
            blockState = (class_2680)class_2246.field_10214.method_9564().method_11657(class_2741.field_12533, class_2756.field_12607);
            extraBlocks.put(
               blockPos.method_10084(), (class_2680)class_2246.field_10214.method_9564().method_11657(class_2741.field_12533, class_2756.field_12609)
            );
         } else if (block == class_2246.field_10313) {
            class_2756 half = (class_2756)blockState.method_11654(class_2741.field_12533);
            if (half == class_2756.field_12609) {
               blockState = class_2246.field_10124.method_9564();
               extraBlocks.put(blockPos.method_10074(), class_2246.field_10112.method_9564());
            } else if (half == class_2756.field_12607) {
               blockState = class_2246.field_10112.method_9564();
               extraBlocks.put(blockPos.method_10084(), class_2246.field_10124.method_9564());
            }
         } else if (block == class_2246.field_10108) {
            blockState = (class_2680)class_2246.field_10211.method_9564().method_11657(class_2741.field_12516, class_2737.field_12469);
         } else if (block == class_2246.field_10211) {
            blockState = (class_2680)blockState.method_28493(class_2741.field_12516);
            class_2737 bambooLeaves = (class_2737)blockState.method_11654(class_2741.field_12516);
            if (bambooLeaves == class_2737.field_12469) {
               class_2248 belowBlock = level.method_8320(blockPos.method_10074()).method_26204();
               if (belowBlock != class_2246.field_10211 && belowBlock != class_2246.field_10108) {
                  blockState = class_2246.field_10108.method_9564();
               }
            }
         } else if (block == class_2246.field_28675) {
            class_2248 belowBlock = level.method_8320(blockPos.method_10074()).method_26204();
            if (belowBlock != class_2246.field_28675 && belowBlock != class_2246.field_28676) {
               blockState = (class_2680)blockState.method_28493(class_2741.field_28716);
            } else {
               blockState = class_2246.field_28676.method_9564();
            }
         } else if (block == class_2246.field_22123) {
            blockState = class_2246.field_22124.method_9564();
         } else if (block == class_2246.field_28679) {
            blockState = class_2246.field_28678.method_9564();
         } else if (block == class_2246.field_28678) {
            blockState = class_2246.field_28679.method_9564();
         } else if (block == class_2246.field_10219) {
            blockState = class_2246.field_10194.method_9564();
         } else if (block == class_2246.field_10194) {
            blockState = class_2246.field_10219.method_9564();
         } else if (block == class_2246.field_43230) {
            blockState = (class_2680)blockState.method_28493(class_2741.field_12530);
         } else if (block == class_2246.field_23152) {
            blockState = (class_2680)blockState.method_28493(class_2741.field_23187);
         } else if (block == class_2246.field_22124) {
            blockState = class_2246.field_22123.method_9564();
         } else if (block == class_2246.field_23078) {
            blockState = class_2246.field_23079.method_9564();
         } else if (block == class_2246.field_23079) {
            blockState = class_2246.field_23078.method_9564();
         } else if (block == class_2246.field_10112 && level.method_8320(blockPos.method_10084()).method_26204() == class_2246.field_10124) {
            blockState = (class_2680)class_2246.field_10313.method_9564().method_11657(class_2741.field_12533, class_2756.field_12607);
            extraBlocks.put(
               blockPos.method_10084(), (class_2680)class_2246.field_10313.method_9564().method_11657(class_2741.field_12533, class_2756.field_12609)
            );
         } else if (block instanceof class_2366) {
            blockState = (class_2680)blockState.method_28493(class_2741.field_12481);
         } else if (block instanceof class_2344) {
            if ((Integer)blockState.method_11654(class_2741.field_12510) != 7) {
               blockState = (class_2680)blockState.method_11657(class_2741.field_12510, 7);
            } else {
               blockState = (class_2680)blockState.method_11657(class_2741.field_12510, 0);
            }
         } else if (block instanceof class_3736) {
            blockState = (class_2680)blockState.method_28493(class_2741.field_16562);
         } else if (block == class_2246.field_27164) {
            blockState = copyProperties(blockState, class_2246.field_27163.method_9564());
         } else if (block == class_2246.field_27163) {
            blockState = copyProperties(blockState, class_2246.field_27162.method_9564());
         } else if (block == class_2246.field_27162) {
            blockState = copyProperties(blockState, class_2246.field_27161.method_9564());
         } else if (block == class_2246.field_27161) {
            blockState = copyProperties(blockState, class_2246.field_27164.method_9564());
         } else if (blockState.method_28498(class_2741.field_12496)) {
            blockState = (class_2680)blockState.method_11657(class_2741.field_12496, direction.method_10166());
         } else if (blockState.method_28498(class_2741.field_12493)) {
            blockState = (class_2680)blockState.method_28493(class_2741.field_12493);
         } else if (blockState.method_28498(class_2741.field_42835)) {
            blockState = (class_2680)blockState.method_28493(class_2741.field_42835);
         } else if (blockState.method_28498(class_2741.field_12548)) {
            blockState = (class_2680)blockState.method_28493(class_2741.field_12548);
         } else if (blockState.method_28498(class_2741.field_28716)) {
            blockState = (class_2680)blockState.method_28493(class_2741.field_28716);
         } else if (blockState.method_28498(class_2741.field_42836)) {
            blockState = (class_2680)blockState.method_28493(class_2741.field_42836);
         } else if (blockState.method_28498(class_2741.field_12536)) {
            blockState = (class_2680)blockState.method_28493(class_2741.field_12536);
         } else if (blockState.method_28498(class_2741.field_12509)) {
            blockState = (class_2680)blockState.method_28493(class_2741.field_12509);
         } else if (blockState.method_28498(class_2741.field_28063)) {
            blockState = (class_2680)blockState.method_28493(class_2741.field_28063);
         } else if (block == class_2246.field_10593) {
            blockState = (class_2680)class_2246.field_27097.method_9564().method_11657(class_2741.field_12513, 1);
         } else if (blockState.method_28498(class_2741.field_12513)) {
            if (block == class_2246.field_27097 && (Integer)blockState.method_11654(class_2741.field_12513) == 3) {
               blockState = class_2246.field_10593.method_9564();
            } else {
               blockState = (class_2680)blockState.method_28493(class_2741.field_12513);
            }
         } else if (blockState.method_28498(class_2741.field_17586)) {
            blockState = (class_2680)blockState.method_28493(class_2741.field_17586);
         } else if (blockState.method_28498(class_2741.field_17393)) {
            blockState = (class_2680)blockState.method_28493(class_2741.field_17393);
         } else if (blockState.method_28498(class_2741.field_28717)) {
            blockState = (class_2680)blockState.method_28493(class_2741.field_28717);
         } else if (blockState.method_28498(class_2741.field_12496) && blockState.method_28501().size() == 1) {
            blockState = (class_2680)blockState.method_28493(class_2741.field_12496);
         } else if (blockState.method_28498(class_2741.field_20432)) {
            int honey = (Integer)blockState.method_11654(class_2741.field_20432);
            if (honey == 5) {
               blockState = (class_2680)blockState.method_11657(class_2741.field_20432, 0);
            } else {
               blockState = (class_2680)blockState.method_11657(class_2741.field_20432, 5);
            }
         } else if (block == class_2246.field_46287 || block == class_2246.field_46286) {
            int age = (Integer)blockState.method_11654(class_2741.field_12550);
            if (age == 7 && direction.method_10166() != class_2351.field_11052) {
               class_2248 attachedStem = block == class_2246.field_46287 ? class_2246.field_46285 : class_2246.field_46284;
               blockState = attachedStem.method_9564();
               blockState = (class_2680)blockState.method_11657(class_2741.field_12481, direction);
            } else {
               blockState = (class_2680)blockState.method_28493(class_2741.field_12550);
            }
         } else if (block == class_2246.field_46285 || block == class_2246.field_46284) {
            if (direction.method_10166() == class_2351.field_11052) {
               class_2248 stem = block == class_2246.field_46285 ? class_2246.field_46287 : class_2246.field_46286;
               blockState = stem.method_9564();
            } else {
               blockState = (class_2680)blockState.method_11657(class_2741.field_12481, direction);
            }
         } else if (blockState.method_28498(class_2741.field_12532)) {
            blockState = (class_2680)blockState.method_28493(class_2741.field_12532);
         } else if (blockState.method_28498(class_2741.field_12521)) {
            blockState = (class_2680)blockState.method_28493(class_2741.field_12521);
         } else if (blockState.method_28498(class_2741.field_12556)) {
            blockState = (class_2680)blockState.method_28493(class_2741.field_12556);
         } else if (blockState.method_28498(class_2741.field_12497)) {
            blockState = (class_2680)blockState.method_28493(class_2741.field_12497);
         } else if (blockState.method_28498(class_2741.field_37654)) {
            blockState = (class_2680)blockState.method_28493(class_2741.field_37654);
         } else if (blockState.method_28498(class_2741.field_12482)) {
            blockState = (class_2680)blockState.method_28493(class_2741.field_12482);
         } else if (blockState.method_28498(class_2741.field_12550)) {
            blockState = (class_2680)blockState.method_28493(class_2741.field_12550);
         } else if (blockState.method_28498(class_2741.field_12498)) {
            blockState = (class_2680)blockState.method_28493(class_2741.field_12498);
         } else if (blockState.method_28498(class_2741.field_12517)) {
            blockState = (class_2680)blockState.method_28493(class_2741.field_12517);
         } else if (blockState.method_28498(class_2741.field_12505)) {
            blockState = (class_2680)blockState.method_28493(class_2741.field_12505);
         } else if (blockState.method_28498(class_2741.field_12538)) {
            blockState = (class_2680)blockState.method_28493(class_2741.field_12538);
         } else if (!(block instanceof class_2323)
            && !(block instanceof class_2533)
            && !(block instanceof class_2312)
            && !(block instanceof class_2401)
            && !(block instanceof class_2269)
            && blockState.method_28498(class_2741.field_12484)) {
            blockState = (class_2680)blockState.method_28493(class_2741.field_12484);
         } else {
            if (blockHitResult.method_17784().method_1022(class_310.method_1551().field_1724.method_33571()) < 0.5) {
               return class_1269.field_5811;
            }

            HDVoxelMap.HDVoxelBaseBlocks hdVoxelBaseBlocks = HDVoxelMap.getAssociatedBlocks(block);
            if (hdVoxelBaseBlocks != null) {
               class_243 location = blockHitResult.method_17784();
               double relativeX = location.field_1352 - blockPos.method_10263();
               double relativeY = location.field_1351 - blockPos.method_10264();
               double relativeZ = location.field_1350 - blockPos.method_10260();
               int index = 0;
               if (relativeZ <= 0.5) {
                  index++;
               }

               if (relativeX <= 0.5) {
                  index += 2;
               }

               if (relativeY <= 0.5) {
                  index += 4;
               }

               blockState = HDVoxelMap.createFromVoxel222(
                  0xFF & ~(1 << index), hdVoxelBaseBlocks.full().method_9564(), hdVoxelBaseBlocks.stair().method_9564(), hdVoxelBaseBlocks.slab().method_9564()
               );
            }
         }
      } else {
         if (blockState.method_26204() instanceof class_8168 && blockHitResult.method_17780().method_10164() == 0) {
            class_1792 item = itemStack.method_7909();
            class_5321<class_1792> itemId = item.method_40131().method_40237();
            Optional<class_1792> newItem;
            if (item == class_1802.field_8621) {
               newItem = Optional.empty();
            } else {
               if (!DECORATED_POT_PATTERN_ITEMS.contains(itemId)) {
                  return class_1269.field_5811;
               }

               newItem = Optional.of(itemStack.method_7909());
            }

            int offset = blockHitResult.method_17780().method_10161() - ((class_2350)blockState.method_11654(class_2741.field_12481)).method_10161();
            offset %= 4;
            if (offset < 0) {
               offset += 4;
            }

            int finalOffset = offset;
            class_2680 finalBlockState = blockState;
            Dispatcher.requestChunkData(
               LongSet.of(blockPos.method_10063()),
               LongSet.of(),
               false,
               (blockEntities, sections) -> {
                  CompressedBlockEntity blockEntity = (CompressedBlockEntity)blockEntities.get(blockPos.method_10063());
                  class_2487 tag = blockEntity.decompress();
                  class_2520 sherds = tag.method_10580("sherds");
                  class_8526 decorations;
                  if (sherds != null) {
                     DataResult<class_8526> result = class_8526.field_49414.parse(class_2509.field_11560, sherds);
                     if (result.isError()) {
                        Axiom.LOGGER.error("Error reading sherds: {}", result.error().get());
                     }

                     decorations = result.resultOrPartial().orElse(class_8526.field_44707);
                  } else {
                     decorations = class_8526.field_44707;
                  }
                  class_8526 newDecorations = switch (finalOffset) {
                     case 0 -> new class_8526(newItem, decorations.comp_1488(), decorations.comp_1489(), decorations.comp_1490());
                     case 1 -> new class_8526(decorations.comp_1487(), decorations.comp_1488(), newItem, decorations.comp_1490());
                     case 2 -> new class_8526(decorations.comp_1487(), decorations.comp_1488(), decorations.comp_1489(), newItem);
                     case 3 -> new class_8526(decorations.comp_1487(), newItem, decorations.comp_1489(), decorations.comp_1490());
                     default -> decorations;
                  };
                  Optional<class_2520> result = class_8526.field_49414.encodeStart(class_2509.field_11560, newDecorations).result();
                  if (result.isPresent()) {
                     class_2520 newSherds = result.get();
                     tag.method_10566("sherds", newSherds);
                     BlockBuffer blockBuffer = new BlockBuffer();
                     blockBuffer.set(blockPos.method_10263(), blockPos.method_10264(), blockPos.method_10260(), finalBlockState);
                     blockBuffer.putBlockEntity(
                        blockPos.method_10263(),
                        blockPos.method_10264(),
                        blockPos.method_10260(),
                        CompressedBlockEntity.compress(tag, new ByteArrayOutputStream())
                     );
                     Dispatcher.apply(blockBuffer, false);
                  }
               }
            );
            return class_1269.field_5812;
         }

         if (itemStack.method_7909() instanceof class_1769 dyeItem) {
            EnumMap<class_1767, class_2248> map = DyedBlockMap.getAssociatedDyedBlocks(block);
            if (map != null) {
               class_1767 dyeColor = dyeItem.method_7802();
               class_2248 newBlock = map.get(dyeColor);
               if (newBlock != block) {
                  blockState = copyProperties(blockState, newBlock.method_9564());
               }
            }
         } else if (itemStack.method_7909() == class_1802.field_28654) {
            if (block == class_2246.field_10445) {
               blockState = class_2246.field_9989.method_9564();
            } else if (block == class_2246.field_10596) {
               blockState = copyProperties(blockState, class_2246.field_10207.method_9564());
            } else if (block == class_2246.field_10351) {
               blockState = copyProperties(blockState, class_2246.field_10405.method_9564());
            } else if (block == class_2246.field_10625) {
               blockState = copyProperties(blockState, class_2246.field_9990.method_9564());
            } else if (block == class_2246.field_10056) {
               blockState = class_2246.field_10065.method_9564();
            } else if (block == class_2246.field_10392) {
               blockState = copyProperties(blockState, class_2246.field_10173.method_9564());
            } else if (block == class_2246.field_10131) {
               blockState = copyProperties(blockState, class_2246.field_10024.method_9564());
            } else if (block == class_2246.field_10252) {
               blockState = copyProperties(blockState, class_2246.field_10059.method_9564());
            } else if (block == class_2246.field_10387) {
               blockState = class_2246.field_10480.method_9564();
            }
         } else if (itemStack.method_7909() == class_1802.field_8868) {
            if (block == class_2246.field_9989) {
               blockState = class_2246.field_10445.method_9564();
            } else if (block == class_2246.field_10207) {
               blockState = copyProperties(blockState, class_2246.field_10596.method_9564());
            } else if (block == class_2246.field_10405) {
               blockState = copyProperties(blockState, class_2246.field_10351.method_9564());
            } else if (block == class_2246.field_9990) {
               blockState = copyProperties(blockState, class_2246.field_10625.method_9564());
            } else if (block == class_2246.field_10065) {
               blockState = class_2246.field_10056.method_9564();
            } else if (block == class_2246.field_10173) {
               blockState = copyProperties(blockState, class_2246.field_10392.method_9564());
            } else if (block == class_2246.field_10024) {
               blockState = copyProperties(blockState, class_2246.field_10131.method_9564());
            } else if (block == class_2246.field_10059) {
               blockState = copyProperties(blockState, class_2246.field_10252.method_9564());
            } else if (block == class_2246.field_10480) {
               blockState = class_2246.field_10387.method_9564();
            }
         } else if (itemStack.method_7909() == class_1802.field_8557) {
            class_2680 next = tinkerData.cyclicChangeOverTimeMap.get(blockState);
            if (next != null) {
               blockState = next;
            }
         } else if (itemStack.method_7909() instanceof class_1747 blockItem) {
            class_2248 flowerPot = FlowerPotBlockMap.getAssociatedPotBlock(blockItem.method_7711());
            if (flowerPot != null && block instanceof class_2362) {
               blockState = flowerPot.method_9564();
            }
         }
      }

      if (blockState == null) {
         return class_1269.field_5811;
      }

      if (originalBlockState != blockState) {
         class_7202 blockStatePredictionHandler = level.method_41925().method_41937();

         try {
            int seq = blockStatePredictionHandler.method_41942();
            extraBlocks.put(blockPos, blockState);
            if (BuildSymmetry.isActive()) {
               Map<class_2338, class_2680> symmetryBlocks = new HashMap<>();

               for (Entry<class_2338, class_2680> extraEntry : extraBlocks.entrySet()) {
                  Map<class_2338, class_2680> mirrored = BuildSymmetry.applySymmetry(Map.of(extraEntry.getKey(), extraEntry.getValue()));
                  class_2248 originalBlock = level.method_8320(extraEntry.getKey()).method_26204();

                  for (Entry<class_2338, class_2680> entry : mirrored.entrySet()) {
                     if (!extraBlocks.containsKey(entry.getKey())) {
                        class_2248 mirroredOriginalBlock = level.method_8320(entry.getKey()).method_26204();
                        if (mirroredOriginalBlock == originalBlock) {
                           symmetryBlocks.put(entry.getKey(), entry.getValue());
                        }
                     }
                  }
               }

               extraBlocks.putAll(symmetryBlocks);
            }

            for (Entry<class_2338, class_2680> entry : extraBlocks.entrySet()) {
               level.method_8652(entry.getKey(), entry.getValue(), 19);
            }

            new AxiomServerboundSetBlock(extraBlocks, false, 2, false, blockHitResult, interactionHand, seq).send();
         } catch (Throwable var34) {
            if (blockStatePredictionHandler != null) {
               try {
                  blockStatePredictionHandler.close();
               } catch (Throwable var33) {
                  var34.addSuppressed(var33);
               }
            }

            throw var34;
         }

         if (blockStatePredictionHandler != null) {
            blockStatePredictionHandler.close();
         }

         return class_1269.field_5812;
      } else {
         return class_1269.field_5811;
      }
   }

   private static class_2680 copyProperties(class_2680 from, class_2680 to) {
      for (class_2769<?> property : from.method_26204().method_9595().method_11659()) {
         if (to.method_28498(property)) {
            to = copyProperty(from, to, property);
         }
      }

      return to;
   }

   private static <T extends Comparable<T>> class_2680 copyProperty(class_2680 from, class_2680 to, class_2769<T> property) {
      return (class_2680)to.method_11657(property, from.method_11654(property));
   }

   public static boolean startDestroyBlockCreative(class_3965 blockHitResult) {
      class_638 level = class_310.method_1551().field_1687;
      if (level == null) {
         return false;
      }

      if (Capability.TINKER.isEnabled() && AxiomClient.isAxiomActive()) {
         class_2680 blockState = level.method_8320(blockHitResult.method_17777());
         if (blockState.method_26204() instanceof class_2482 && blockState.method_11654(class_2741.field_12485) == class_2771.field_12682) {
            class_2338 blockPos = blockHitResult.method_17777();
            class_243 location = blockHitResult.method_17784();
            double relativeY = location.field_1351 - blockPos.method_10264();
            blockState = (class_2680)blockState.method_11657(class_2741.field_12485, relativeY > 0.5 ? class_2771.field_12681 : class_2771.field_12679);
            class_7202 blockStatePredictionHandler = level.method_41925().method_41937();

            try {
               int seq = blockStatePredictionHandler.method_41942();
               level.method_8652(blockPos, blockState, 19);
               new AxiomServerboundSetBlock(Map.of(blockPos, blockState), false, 2, true, blockHitResult, class_1268.field_5808, seq).send();
            } catch (Throwable var11) {
               if (blockStatePredictionHandler != null) {
                  try {
                     blockStatePredictionHandler.close();
                  } catch (Throwable var10) {
                     var11.addSuppressed(var10);
                  }
               }

               throw var11;
            }

            if (blockStatePredictionHandler != null) {
               blockStatePredictionHandler.close();
            }

            class_2680 opposite = (class_2680)blockState.method_11657(class_2741.field_12485, relativeY > 0.5 ? class_2771.field_12679 : class_2771.field_12681);
            if (!opposite.method_26215()) {
               class_2498 soundType = opposite.method_26231();
               level.method_45446(
                  blockPos, soundType.method_10595(), class_3419.field_15245, (soundType.method_10597() + 1.0F) / 2.0F, soundType.method_10599() * 0.8F, false
               );
            }

            level.method_31595(blockPos, opposite);
            return true;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   public static boolean legacyRenderHitOutline(
      class_4587 poseStack, class_4588 vertexConsumer, class_1297 entity, double camX, double camY, double camZ, class_2338 blockPos, class_2680 blockState
   ) {
      class_638 level = class_310.method_1551().field_1687;
      if (level == null) {
         return false;
      } else if (!AxiomClient.isAxiomActive() || EditorUI.isActive() || BuilderToolManager.isToolSlotActive()) {
         return false;
      } else if (!Capability.TINKER.isEnabled()) {
         return false;
      } else if (blockState.method_26204() instanceof class_2482 && blockState.method_11654(class_2741.field_12485) == class_2771.field_12682) {
         class_3965 blockHitResult = (class_3965)class_310.method_1551().field_1765;
         class_243 location = blockHitResult.method_17784();
         double relativeY = location.field_1351 - blockPos.method_10264();
         blockState = (class_2680)blockState.method_11657(class_2741.field_12485, relativeY > 0.5 ? class_2771.field_12679 : class_2771.field_12681);
         class_265 voxelShape = blockState.method_26172(level, blockPos, class_3726.method_16195(entity));
         double x = blockPos.method_10263() - camX;
         double y = blockPos.method_10264() - camY;
         double z = blockPos.method_10260() - camZ;
         class_4665 pose = poseStack.method_23760();
         voxelShape.method_1104(
            (k, l, m, n, o, p) -> {
               float q = (float)(n - k);
               float r = (float)(o - l);
               float s = (float)(p - m);
               float t = class_3532.method_15355(q * q + r * r + s * s);
               float var24x;
               float var25;
               float var26;
               vertexConsumer.method_22918(pose.method_23761(), (float)(k + x), (float)(l + y), (float)(m + z))
                  .method_22915(0.0F, 0.0F, 0.0F, 0.4F)
                  .method_60831(pose, var24x = q / t, var25 = r / t, var26 = s / t);
               vertexConsumer.method_22918(pose.method_23761(), (float)(n + x), (float)(o + y), (float)(p + z))
                  .method_22915(0.0F, 0.0F, 0.0F, 0.4F)
                  .method_60831(pose, var24x, var25, var26);
            }
         );
         return true;
      } else {
         return false;
      }
   }

   static {
      class_5321<class_9766> blank = class_8173.field_51897;

      for (Entry<class_1792, class_5321<class_9766>> entry : class_8173.field_42798.entrySet()) {
         class_5321<class_1792> item = entry.getKey().method_40131().method_40237();
         if (entry.getValue() != blank) {
            DECORATED_POT_PATTERN_ITEMS.add(item);
         }
      }

      tinkerData = null;
   }
}
