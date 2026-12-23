package noppes.npcs.mixin;

import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import noppes.npcs.entity.data.IEntityPersistentData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BlockEntity.class)
public class BlockEntityPersistentData implements IEntityPersistentData {
   @Unique
   private CompoundTag CNPC_tag;

   @Unique
   @Override
   public CompoundTag getPersistentData() {
      if (this.CNPC_tag == null) {
         this.CNPC_tag = new CompoundTag();
      }

      return this.CNPC_tag;
   }

   @Inject(method = "saveAdditional", at = @At("TAIL"))
   public void save(CompoundTag tag, Provider registries, CallbackInfo ci) {
      if (this.CNPC_tag != null) {
         tag.put("CNPC_persistantData", this.CNPC_tag);
      }
   }

   @Inject(method = "loadWithComponents", at = @At("TAIL"))
   public void read(CompoundTag compound, Provider registries, CallbackInfo ci) {
      if (compound.contains("CNPC_persistantData")) {
         this.CNPC_tag = compound.getCompound("CNPC_persistantData");
      }
   }
}
