package bin.cnpcplus.mixin.perf;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import noppes.npcs.schematics.ISchematic;
import noppes.npcs.schematics.SchematicWrapper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = SchematicWrapper.class, remap = false)
public abstract class MixinSchematicWrapperNBTSmall {
   @Unique
   private static final int TRANSFER_LIMIT = 100000;
   @Unique
   private static final int BYTE_BUDGET = 900000;
   @Shadow
   public ISchematic schema;
   @Shadow
   public int size;

   @Inject(method = "getNBTSmall", at = @At("HEAD"), cancellable = true, remap = false)
   private void cnpcplus$largerPreviewPayload(CallbackInfoReturnable<CompoundTag> cir) {
      CompoundTag compound = new CompoundTag();
      compound.putShort("Width", this.schema.getWidth());
      compound.putShort("Height", this.schema.getHeight());
      compound.putShort("Length", this.schema.getLength());
      compound.putString("SchematicName", this.schema.getName());
      ListTag list = new ListTag();
      int limit = Math.min(this.size, 100000);
      int bytes = 0;

      for (int i = 0; i < limit; i++) {
         BlockState state;
         try {
            state = this.schema.getBlockState(i);
         } catch (Exception e) {
            break;
         }

         CompoundTag entry;
         if (state != null && state.getBlock() != Blocks.AIR && state.getBlock() != Blocks.STRUCTURE_VOID) {
            entry = NbtUtils.writeBlockState(state);
         } else {
            entry = new CompoundTag();
         }

         int cost = cnpcplus$estimate(entry);
         if (bytes + cost > 900000) {
            break;
         }

         bytes += cost;
         list.add(entry);
      }

      compound.put("Data", list);
      cir.setReturnValue(compound);
   }

   @Unique
   private static int cnpcplus$estimate(CompoundTag tag) {
      int total = 1;

      for (String key : tag.getAllKeys()) {
         total += 3 + key.length() * 3;
         Tag value = tag.get(key);
         if (value instanceof StringTag) {
            total += 2 + value.getAsString().length() * 3;
         } else if (value instanceof CompoundTag nested) {
            total += cnpcplus$estimate(nested);
         } else {
            total += 64;
         }
      }

      return total;
   }
}
