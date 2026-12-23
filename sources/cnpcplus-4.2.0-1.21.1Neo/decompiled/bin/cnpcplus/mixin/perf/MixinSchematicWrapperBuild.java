package bin.cnpcplus.mixin.perf;

import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import noppes.npcs.schematics.ISchematic;
import noppes.npcs.schematics.SchematicWrapper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = SchematicWrapper.class, remap = false)
public abstract class MixinSchematicWrapperBuild {
   @Unique
   private static final int SCAN_PER_TICK = 20000;
   @Unique
   private static final int PLACE_PER_TICK = 2500;
   @Shadow
   public ISchematic schema;
   @Shadow
   public int buildPos;
   @Shadow
   public int size;
   @Shadow
   public boolean isBuilding;
   @Shadow
   public boolean firstLayer;
   @Shadow
   private Level level;
   @Unique
   private int[] cnpcplus$firstPass;
   @Unique
   private int cnpcplus$firstCount;
   @Unique
   private int cnpcplus$firstCursor;
   @Unique
   private int[] cnpcplus$secondPass;
   @Unique
   private int cnpcplus$secondCount;
   @Unique
   private int cnpcplus$secondCursor;
   @Unique
   private int cnpcplus$scanned;
   @Unique
   private boolean cnpcplus$prepared;

   @Shadow
   public abstract void place(MinecraftServer var1, int var2, int var3, int var4, int var5);

   @Inject(method = "build", at = @At("HEAD"), cancellable = true, remap = false)
   private void cnpcplus$spreadBuild(MinecraftServer server, CallbackInfo ci) {
      if (this.level != null && this.isBuilding) {
         if (!this.cnpcplus$prepared) {
            this.cnpcplus$scan();
            if (!this.cnpcplus$prepared) {
               ci.cancel();
               return;
            }
         }

         this.cnpcplus$placeSome(server);
         ci.cancel();
      } else {
         ci.cancel();
      }
   }

   @Unique
   private void cnpcplus$scan() {
      if (this.cnpcplus$firstPass == null) {
         int cap = Math.max(this.size, 1);
         this.cnpcplus$firstPass = new int[cap];
         this.cnpcplus$secondPass = new int[cap];
         this.cnpcplus$scanned = 0;
         this.cnpcplus$firstCount = 0;
         this.cnpcplus$secondCount = 0;
      }

      int width = this.schema.getWidth();
      int length = this.schema.getLength();
      int end = Math.min(this.cnpcplus$scanned + 20000, this.size);

      for (int i = this.cnpcplus$scanned; i < end; i++) {
         int x = i % width;
         int z = (i - x) / width % length;
         int y = ((i - x) / width - z) / length;

         BlockState state;
         try {
            state = this.schema.getBlockState(x, y, z);
         } catch (Exception e) {
            continue;
         }

         if (state != null) {
            boolean solid = state.isCollisionShapeFullBlock(EmptyBlockGetter.INSTANCE, BlockPos.ZERO);
            boolean air = state.getBlock() == Blocks.AIR;
            if (!solid && !air) {
               this.cnpcplus$secondPass[this.cnpcplus$secondCount++] = i;
            } else {
               this.cnpcplus$firstPass[this.cnpcplus$firstCount++] = i;
            }
         }
      }

      this.cnpcplus$scanned = end;
      if (this.cnpcplus$scanned >= this.size) {
         this.cnpcplus$prepared = true;
         this.cnpcplus$firstCursor = 0;
         this.cnpcplus$secondCursor = 0;
      }
   }

   @Unique
   private void cnpcplus$placeSome(MinecraftServer server) {
      int width = this.schema.getWidth();
      int length = this.schema.getLength();

      int placed;
      for (placed = 0; this.firstLayer && placed < 2500; placed++) {
         if (this.cnpcplus$firstCursor >= this.cnpcplus$firstCount) {
            this.firstLayer = false;
            this.buildPos = 0;
            break;
         }

         int i = this.cnpcplus$firstPass[this.cnpcplus$firstCursor++];
         int x = i % width;
         int z = (i - x) / width % length;
         int y = ((i - x) / width - z) / length;
         this.place(server, x, y, z, 1);
         this.buildPos = i + 1;
      }

      while (!this.firstLayer && placed < 2500) {
         if (this.cnpcplus$secondCursor >= this.cnpcplus$secondCount) {
            this.buildPos = this.size;
            this.isBuilding = false;
            this.cnpcplus$release();
            return;
         }

         int i = this.cnpcplus$secondPass[this.cnpcplus$secondCursor++];
         int x = i % width;
         int z = (i - x) / width % length;
         int y = ((i - x) / width - z) / length;
         this.place(server, x, y, z, 2);
         this.buildPos = i + 1;
         placed++;
      }
   }

   @Unique
   private void cnpcplus$release() {
      this.cnpcplus$firstPass = null;
      this.cnpcplus$secondPass = null;
      this.cnpcplus$prepared = false;
      this.cnpcplus$scanned = 0;
      this.cnpcplus$firstCount = 0;
      this.cnpcplus$secondCount = 0;
   }
}
