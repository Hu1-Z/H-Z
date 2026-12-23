package bin.cnpcplus.mixin.puppet;

import bin.cnpcplus.accessor.EquipmentModelDataAccessor;
import net.minecraft.nbt.CompoundTag;
import noppes.npcs.ModelDataShared;
import noppes.npcs.ModelPartConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = ModelDataShared.class, remap = false)
public abstract class MixinModelDataSharedEquipment implements EquipmentModelDataAccessor {
   @Unique
   public ModelPartConfig mainhand = new ModelPartConfig();
   @Unique
   public ModelPartConfig offhand = new ModelPartConfig();
   @Unique
   public ModelPartConfig helmet = new ModelPartConfig();
   @Unique
   public ModelPartConfig chestplate = new ModelPartConfig();
   @Unique
   public ModelPartConfig leggings = new ModelPartConfig();
   @Unique
   public ModelPartConfig boots = new ModelPartConfig();

   @Unique
   @Override
   public ModelPartConfig getMainhand() {
      return this.mainhand;
   }

   @Unique
   @Override
   public ModelPartConfig getOffhand() {
      return this.offhand;
   }

   @Unique
   @Override
   public ModelPartConfig getHelmet() {
      return this.helmet;
   }

   @Unique
   @Override
   public ModelPartConfig getChestplate() {
      return this.chestplate;
   }

   @Unique
   @Override
   public ModelPartConfig getLeggings() {
      return this.leggings;
   }

   @Unique
   @Override
   public ModelPartConfig getBoots() {
      return this.boots;
   }

   @Inject(method = "save", at = @At("RETURN"))
   private void saveEquipment(CallbackInfoReturnable<CompoundTag> cir) {
      CompoundTag tag = (CompoundTag)cir.getReturnValue();
      tag.put("MainhandConfig", this.mainhand.writeToNBT());
      tag.put("OffhandConfig", this.offhand.writeToNBT());
      tag.put("HelmetConfig", this.helmet.writeToNBT());
      tag.put("ChestplateConfig", this.chestplate.writeToNBT());
      tag.put("LeggingsConfig", this.leggings.writeToNBT());
      tag.put("BootsConfig", this.boots.writeToNBT());
   }

   @Inject(method = "load", at = @At("TAIL"))
   private void loadEquipment(CompoundTag compound, CallbackInfo ci) {
      if (compound.contains("MainhandConfig")) {
         this.mainhand.readFromNBT(compound.getCompound("MainhandConfig"));
      }

      if (compound.contains("OffhandConfig")) {
         this.offhand.readFromNBT(compound.getCompound("OffhandConfig"));
      }

      if (compound.contains("HelmetConfig")) {
         this.helmet.readFromNBT(compound.getCompound("HelmetConfig"));
      }

      if (compound.contains("ChestplateConfig")) {
         this.chestplate.readFromNBT(compound.getCompound("ChestplateConfig"));
      }

      if (compound.contains("LeggingsConfig")) {
         this.leggings.readFromNBT(compound.getCompound("LeggingsConfig"));
      }

      if (compound.contains("BootsConfig")) {
         this.boots.readFromNBT(compound.getCompound("BootsConfig"));
      }
   }
}
