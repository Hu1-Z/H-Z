package com.moulberry.axiom.tools.stamp;

import com.moulberry.axiom.mask.MaskContext;
import com.moulberry.axiom.mask.MaskElement;
import com.moulberry.axiom.render.regions.ChunkedBlockRegion;
import com.moulberry.axiom.render.regions.ChunkedBooleanRegion;
import com.moulberry.axiom.utils.BlockHelper;
import com.moulberry.axiom.world_modification.CompressedBlockEntity;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import net.minecraft.class_1937;
import net.minecraft.class_2246;
import net.minecraft.class_2338;
import net.minecraft.class_243;
import net.minecraft.class_2680;
import net.minecraft.class_2338.class_2339;

public record StampPlacement(
   ChunkedBlockRegion blockRegion,
   Long2ObjectMap<CompressedBlockEntity> blockEntities,
   TransformedBlockRegions originalSet,
   int originalRotations,
   boolean originalFlipX,
   boolean originalFlipZ,
   int x,
   int y,
   int z,
   int baseX,
   int baseY,
   int baseZ
) {
   public StampPlacement withBasePosition(int baseX, int baseY, int baseZ) {
      int relX = this.x - this.baseX;
      int relY = this.y - this.baseY;
      int relZ = this.z - this.baseZ;
      return new StampPlacement(
         this.blockRegion,
         this.blockEntities,
         this.originalSet,
         this.originalRotations,
         this.originalFlipX,
         this.originalFlipZ,
         baseX + relX,
         baseY + relY,
         baseZ + relZ,
         baseX,
         baseY,
         baseZ
      );
   }

   public StampPlacement rotate(int rotations) {
      int newRotations = (this.originalRotations + rotations) % 4;
      return new StampPlacement(
         this.originalSet.getBlocks(newRotations, this.originalFlipX, this.originalFlipZ),
         this.originalSet.getBlockEntities(newRotations, this.originalFlipX, this.originalFlipZ),
         this.originalSet,
         newRotations,
         this.originalFlipX,
         this.originalFlipZ,
         this.x,
         this.y,
         this.z,
         this.baseX,
         this.baseY,
         this.baseZ
      );
   }

   public void pasteInto(
      ChunkedBlockRegion into, Long2ObjectMap<CompressedBlockEntity> blockEntities, MaskContext maskContext, MaskElement maskElement, boolean keepExisting
   ) {
      int minX = this.blockRegion.min().method_10263();
      int minY = this.blockRegion.min().method_10264();
      int minZ = this.blockRegion.min().method_10260();
      int maxX = this.blockRegion.max().method_10263();
      int maxY = this.blockRegion.max().method_10264();
      int maxZ = this.blockRegion.max().method_10260();
      int xo = this.x - (maxX + minX) / 2;
      int yo = this.y - (maxY + minY) / 2;
      int zo = this.z - (maxZ + minZ) / 2;
      this.blockRegion.forEachEntry((x, y, z, state) -> {
         maskContext.setPosition(x + xo, y + yo, z + zo);
         if (maskElement.test(maskContext)) {
            if (!keepExisting || into.getBlockStateOrAir(x + xo, y + yo, z + zo).method_26215()) {
               CompressedBlockEntity blockEntity = (CompressedBlockEntity)this.blockEntities.get(class_2338.method_10064(x, y, z));
               into.addBlock(x + xo, y + yo, z + zo, state);
               if (blockEntity != null) {
                  blockEntities.put(class_2338.method_10064(x + xo, y + yo, z + zo), blockEntity);
               }
            }
         }
      });
   }

   public void pasteIntoExtendToGround(
      ChunkedBlockRegion into, Long2ObjectMap<CompressedBlockEntity> blockEntities, MaskContext maskContext, MaskElement maskElement, boolean keepExisting
   ) {
      int minX = this.blockRegion.min().method_10263();
      int minY = this.blockRegion.min().method_10264();
      int minZ = this.blockRegion.min().method_10260();
      int maxX = this.blockRegion.max().method_10263();
      int maxY = this.blockRegion.max().method_10264();
      int maxZ = this.blockRegion.max().method_10260();
      int xo = this.x - (maxX + minX) / 2;
      int yo = this.y - (maxY + minY) / 2;
      int zo = this.z - (maxZ + minZ) / 2;
      this.blockRegion.forEachEntry((x, y, z, state) -> {
         maskContext.setPosition(x + xo, y + yo, z + zo);
         if (maskElement.test(maskContext)) {
            if (!keepExisting || into.getBlockStateOrAir(x + xo, y + yo, z + zo).method_26215()) {
               CompressedBlockEntity blockEntity = (CompressedBlockEntity)this.blockEntities.get(class_2338.method_10064(x, y, z));
               into.addBlock(x + xo, y + yo, z + zo, state);
               if (blockEntity != null) {
                  blockEntities.put(class_2338.method_10064(x + xo, y + yo, z + zo), blockEntity);
               }

               if (y == minY && BlockHelper.hasCollision(state)) {
                  for (int y2 = y - 1; y2 > y - 33; y2--) {
                     maskContext.setPosition(x + xo, y2 + yo, z + zo);
                     if (!maskElement.test(maskContext)) {
                        return;
                     }

                     if (!into.getBlockStateOrAir(x + xo, y2 + yo, z + zo).method_26215()) {
                        break;
                     }

                     class_2680 blockState = maskContext.getBlockState();
                     if (BlockHelper.hasCollision(blockState) || blockState.method_26204() == class_2246.field_10243) {
                        break;
                     }

                     into.addBlock(x + xo, y2 + yo, z + zo, state);
                     if (blockEntity != null) {
                        blockEntities.put(class_2338.method_10064(x + xo, y2 + yo, z + zo), blockEntity);
                     }
                  }
               }
            }
         }
      });
   }

   public void pasteIntoApplyGravity(
      ChunkedBlockRegion into,
      Long2ObjectMap<CompressedBlockEntity> blockEntities,
      class_1937 level,
      MaskContext maskContext,
      MaskElement maskElement,
      boolean keepExisting
   ) {
      int minX = this.blockRegion.min().method_10263();
      int minY = this.blockRegion.min().method_10264();
      int minZ = this.blockRegion.min().method_10260();
      int maxX = this.blockRegion.max().method_10263();
      int maxY = this.blockRegion.max().method_10264();
      int maxZ = this.blockRegion.max().method_10260();
      int xo = this.x - (maxX + minX) / 2;
      int yo = this.y - (maxY + minY) / 2;
      int zo = this.z - (maxZ + minZ) / 2;
      class_2339 mutableBlockPos = new class_2339();
      this.blockRegion.forEachEntryLowestFirst((x, y, z, state) -> {
         for (int y2 = y - 1; y2 > y - 33; y2--) {
            mutableBlockPos.method_10103(x + xo, y2 + yo, z + zo);
            class_2680 existing = into.getBlockStateOrDelegate(mutableBlockPos, level);
            if (!existing.method_26215()) {
               maskContext.setPosition(x + xo, y2 + yo + 1, z + zo);
               if (!maskElement.test(maskContext)) {
                  return;
               }

               if (keepExisting && !into.getBlockStateOrAir(x + xo, y2 + yo + 1, z + zo).method_26215()) {
                  return;
               }

               into.addBlock(x + xo, y2 + yo + 1, z + zo, state);
               long pos = class_2338.method_10064(x, y, z);
               CompressedBlockEntity blockEntity = (CompressedBlockEntity)this.blockEntities.get(pos);
               if (blockEntity != null) {
                  blockEntities.put(class_2338.method_10064(x + xo, y2 + yo + 1, z + zo), blockEntity);
               }

               return;
            }
         }
      });
   }

   public class_243 getRenderOffset() {
      int minX = this.blockRegion.min().method_10263();
      int minY = this.blockRegion.min().method_10264();
      int minZ = this.blockRegion.min().method_10260();
      int maxX = this.blockRegion.max().method_10263();
      int maxY = this.blockRegion.max().method_10264();
      int maxZ = this.blockRegion.max().method_10260();
      int x = this.x - (maxX + minX) / 2;
      int y = this.y - (maxY + minY) / 2;
      int z = this.z - (maxZ + minZ) / 2;
      return new class_243(x, y, z);
   }

   public void applyFailingDestinationMaskPreview(ChunkedBooleanRegion previewFailingDestinationMask, MaskContext maskContext, MaskElement maskElement) {
      int minX = this.blockRegion.min().method_10263();
      int minY = this.blockRegion.min().method_10264();
      int minZ = this.blockRegion.min().method_10260();
      int maxX = this.blockRegion.max().method_10263();
      int maxY = this.blockRegion.max().method_10264();
      int maxZ = this.blockRegion.max().method_10260();
      int xo = this.x - (maxX + minX) / 2;
      int yo = this.y - (maxY + minY) / 2;
      int zo = this.z - (maxZ + minZ) / 2;
      this.blockRegion.forEachEntry((x, y, z, state) -> {
         maskContext.setPosition(x + xo, y + yo, z + zo);
         if (!maskElement.test(maskContext)) {
            previewFailingDestinationMask.add(x + xo, y + yo, z + zo);
         }
      });
   }
}
