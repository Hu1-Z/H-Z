package bin.cnpcplus.mixin.perf;

import java.util.Collections;
import java.util.Stack;
import noppes.npcs.blocks.tiles.TileBuilder;
import noppes.npcs.schematics.SchematicWrapper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = TileBuilder.class, remap = false)
public abstract class MixinTileBuilderPositions {
   @Shadow
   private SchematicWrapper schematic;
   @Shadow
   private Stack<Integer> positions;
   @Shadow
   private Stack<Integer> positionsSecond;

   @Shadow
   public abstract int xyzToIndex(int var1, int var2, int var3);

   @Inject(method = "setSchematic", at = @At("HEAD"), cancellable = true, remap = false)
   private void cnpcplus$linearBuildOrder(SchematicWrapper schematics, CallbackInfo ci) {
      this.schematic = schematics;
      if (schematics == null) {
         this.positions.clear();
         this.positionsSecond.clear();
         ci.cancel();
      } else {
         int width = schematics.schema.getWidth();
         int height = schematics.schema.getHeight();
         int length = schematics.schema.getLength();
         int halfW = width / 2;
         int halfL = length / 2;
         Stack<Integer> ordered = new Stack<>();
         int total = width * height * length;
         if (total > 0) {
            ordered.ensureCapacity(total);
         }

         for (int y = 0; y < height; y++) {
            for (int z = 0; z < halfL; z++) {
               for (int x = 0; x < halfW; x++) {
                  ordered.add(this.xyzToIndex(x, y, z));
               }
            }

            for (int z = 0; z < halfL; z++) {
               for (int x = halfW; x < width; x++) {
                  ordered.add(this.xyzToIndex(x, y, z));
               }
            }

            for (int z = halfL; z < length; z++) {
               for (int x = 0; x < halfW; x++) {
                  ordered.add(this.xyzToIndex(x, y, z));
               }
            }

            for (int z = halfL; z < length; z++) {
               for (int x = halfW; x < width; x++) {
                  ordered.add(this.xyzToIndex(x, y, z));
               }
            }
         }

         Collections.reverse(ordered);
         this.positions = ordered;
         this.positionsSecond.clear();
         ci.cancel();
      }
   }
}
