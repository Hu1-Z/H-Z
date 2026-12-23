package com.moulberry.axiom.mixin.vanilla_structure;

import com.moulberry.axiom.block_maps.BlockEntityMap;
import com.moulberry.axiom.clipboard.ClipboardObject;
import com.moulberry.axiom.hooks.StructureTemplateExt;
import com.moulberry.axiom.world_modification.CompressedBlockEntity;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.class_2338;
import net.minecraft.class_2382;
import net.minecraft.class_2487;
import net.minecraft.class_2591;
import net.minecraft.class_2960;
import net.minecraft.class_3499;
import net.minecraft.class_7923;
import net.minecraft.class_3499.class_3501;
import net.minecraft.class_3499.class_3502;
import net.minecraft.class_3499.class_5162;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(class_3499.class)
public abstract class MixinStructureTemplate implements StructureTemplateExt {
   @Shadow
   @Final
   private List<class_5162> field_15586;
   @Shadow
   @Final
   private List<class_3502> field_15589;
   @Shadow
   private class_2382 field_15587;

   @Shadow
   private static void method_28054(class_3501 structureBlockInfo, List<class_3501> list, List<class_3501> list2, List<class_3501> list3) {
   }

   @Shadow
   private static List<class_3501> method_28055(List<class_3501> list, List<class_3501> list2, List<class_3501> list3) {
      return null;
   }

   @Override
   public void axiom$fillFromClipboard(ClipboardObject clipboardObject) {
      ArrayList<class_3501> list1 = new ArrayList<>();
      ArrayList<class_3501> list2 = new ArrayList<>();
      ArrayList<class_3501> list3 = new ArrayList<>();
      class_2338 min = clipboardObject.blockRegion().min();
      class_2338 max = clipboardObject.blockRegion().max();
      if (min != null && max != null) {
         this.field_15587 = new class_2382(
            max.method_10263() - min.method_10263() + 1, max.method_10264() - min.method_10264() + 1, max.method_10260() - min.method_10260() + 1
         );
         clipboardObject.blockRegion().forEachEntry((x, y, z, blockState) -> {
            class_2338 relative = new class_2338(x - min.method_10263(), y - min.method_10264(), z - min.method_10260());
            CompressedBlockEntity compressedBlockEntity = (CompressedBlockEntity)clipboardObject.blockEntities().get(class_2338.method_10064(x, y, z));
            class_3501 structureBlockInfo;
            if (compressedBlockEntity != null) {
               class_2487 blockEntityTag = compressedBlockEntity.decompress();
               class_2591<?> blockEntityType = BlockEntityMap.get(blockState);
               if (blockEntityType != null) {
                  class_2960 resourceLocation = class_7923.field_41181.method_10221(blockEntityType);
                  if (resourceLocation != null) {
                     blockEntityTag.method_10582("id", resourceLocation.toString());
                  }
               }

               structureBlockInfo = new class_3501(relative, blockState, blockEntityTag);
            } else {
               structureBlockInfo = new class_3501(relative, blockState, null);
            }

            method_28054(structureBlockInfo, list1, list2, list3);
         });
      }

      List<class_3501> combined = method_28055(list1, list2, list3);
      this.field_15586.clear();
      this.field_15586.add(new class_5162(combined));
      this.field_15589.clear();
   }
}
