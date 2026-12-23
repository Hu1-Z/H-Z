package bin.cnpcplus.mixin.puppet;

import bin.cnpcplus.puppet.JobPuppetAccessor;
import java.util.Objects;
import net.minecraft.nbt.CompoundTag;
import noppes.npcs.api.entity.data.role.IJobPuppet.IJobPuppetPart;
import noppes.npcs.entity.EntityNPCInterface;
import noppes.npcs.roles.JobPuppet;
import noppes.npcs.roles.JobPuppet.PartConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = JobPuppet.class, remap = false)
public abstract class MixinJobPuppetEquipment implements JobPuppetAccessor {
   @Unique
   public PartConfig cnpcplus$mainhand;
   @Unique
   public PartConfig cnpcplus$offhand;
   @Unique
   public PartConfig cnpcplus$helmet;
   @Unique
   public PartConfig cnpcplus$chestplate;
   @Unique
   public PartConfig cnpcplus$leggings;
   @Unique
   public PartConfig cnpcplus$boots;
   @Unique
   public PartConfig cnpcplus$mainhand2;
   @Unique
   public PartConfig cnpcplus$offhand2;
   @Unique
   public PartConfig cnpcplus$helmet2;
   @Unique
   public PartConfig cnpcplus$chestplate2;
   @Unique
   public PartConfig cnpcplus$leggings2;
   @Unique
   public PartConfig cnpcplus$boots2;

   @Inject(method = "<init>", at = @At("RETURN"))
   private void cnpcplus$initEquipmentParts(EntityNPCInterface npc, CallbackInfo ci) {
      JobPuppet self = (JobPuppet)this;
      Objects.requireNonNull(self);
      this.cnpcplus$mainhand = new PartConfig(self);
      Objects.requireNonNull(self);
      this.cnpcplus$offhand = new PartConfig(self);
      Objects.requireNonNull(self);
      this.cnpcplus$helmet = new PartConfig(self);
      Objects.requireNonNull(self);
      this.cnpcplus$chestplate = new PartConfig(self);
      Objects.requireNonNull(self);
      this.cnpcplus$leggings = new PartConfig(self);
      Objects.requireNonNull(self);
      this.cnpcplus$boots = new PartConfig(self);
      Objects.requireNonNull(self);
      this.cnpcplus$mainhand2 = new PartConfig(self);
      Objects.requireNonNull(self);
      this.cnpcplus$offhand2 = new PartConfig(self);
      Objects.requireNonNull(self);
      this.cnpcplus$helmet2 = new PartConfig(self);
      Objects.requireNonNull(self);
      this.cnpcplus$chestplate2 = new PartConfig(self);
      Objects.requireNonNull(self);
      this.cnpcplus$leggings2 = new PartConfig(self);
      Objects.requireNonNull(self);
      this.cnpcplus$boots2 = new PartConfig(self);
   }

   @Inject(method = "save", at = @At("RETURN"))
   private void cnpcplus$saveEquipmentParts(CompoundTag compound, CallbackInfoReturnable<CompoundTag> cir) {
      CompoundTag tag = (CompoundTag)cir.getReturnValue();
      tag.put("PuppetMainHand", this.cnpcplus$mainhand.writeNBT());
      tag.put("PuppetOffHand", this.cnpcplus$offhand.writeNBT());
      tag.put("PuppetHelmet", this.cnpcplus$helmet.writeNBT());
      tag.put("PuppetChestplate", this.cnpcplus$chestplate.writeNBT());
      tag.put("PuppetLeggings", this.cnpcplus$leggings.writeNBT());
      tag.put("PuppetBoots", this.cnpcplus$boots.writeNBT());
      tag.put("PuppetMainHand2", this.cnpcplus$mainhand2.writeNBT());
      tag.put("PuppetOffHand2", this.cnpcplus$offhand2.writeNBT());
      tag.put("PuppetHelmet2", this.cnpcplus$helmet2.writeNBT());
      tag.put("PuppetChestplate2", this.cnpcplus$chestplate2.writeNBT());
      tag.put("PuppetLeggings2", this.cnpcplus$leggings2.writeNBT());
      tag.put("PuppetBoots2", this.cnpcplus$boots2.writeNBT());
   }

   @Inject(method = "load", at = @At("RETURN"))
   private void cnpcplus$loadEquipmentParts(CompoundTag compound, CallbackInfo ci) {
      this.cnpcplus$mainhand.readNBT(compound.getCompound("PuppetMainHand"));
      this.cnpcplus$offhand.readNBT(compound.getCompound("PuppetOffHand"));
      this.cnpcplus$helmet.readNBT(compound.getCompound("PuppetHelmet"));
      this.cnpcplus$chestplate.readNBT(compound.getCompound("PuppetChestplate"));
      this.cnpcplus$leggings.readNBT(compound.getCompound("PuppetLeggings"));
      this.cnpcplus$boots.readNBT(compound.getCompound("PuppetBoots"));
      this.cnpcplus$mainhand2.readNBT(compound.getCompound("PuppetMainHand2"));
      this.cnpcplus$offhand2.readNBT(compound.getCompound("PuppetOffHand2"));
      this.cnpcplus$helmet2.readNBT(compound.getCompound("PuppetHelmet2"));
      this.cnpcplus$chestplate2.readNBT(compound.getCompound("PuppetChestplate2"));
      this.cnpcplus$leggings2.readNBT(compound.getCompound("PuppetLeggings2"));
      this.cnpcplus$boots2.readNBT(compound.getCompound("PuppetBoots2"));
   }

   @Inject(method = "getPart", at = @At("HEAD"), cancellable = true)
   private void cnpcplus$getEquipmentPart(int part, CallbackInfoReturnable<IJobPuppetPart> cir) {
      switch (part) {
         case 12:
            cir.setReturnValue(this.cnpcplus$mainhand);
            break;
         case 13:
            cir.setReturnValue(this.cnpcplus$offhand);
            break;
         case 14:
            cir.setReturnValue(this.cnpcplus$helmet);
            break;
         case 15:
            cir.setReturnValue(this.cnpcplus$chestplate);
            break;
         case 16:
            cir.setReturnValue(this.cnpcplus$leggings);
            break;
         case 17:
            cir.setReturnValue(this.cnpcplus$boots);
            break;
         case 18:
            cir.setReturnValue(this.cnpcplus$mainhand2);
            break;
         case 19:
            cir.setReturnValue(this.cnpcplus$offhand2);
            break;
         case 20:
            cir.setReturnValue(this.cnpcplus$helmet2);
            break;
         case 21:
            cir.setReturnValue(this.cnpcplus$chestplate2);
            break;
         case 22:
            cir.setReturnValue(this.cnpcplus$leggings2);
            break;
         case 23:
            cir.setReturnValue(this.cnpcplus$boots2);
      }
   }

   @Override
   public PartConfig cnpcplus$getMainhand() {
      return this.cnpcplus$mainhand;
   }

   @Override
   public PartConfig cnpcplus$getOffhand() {
      return this.cnpcplus$offhand;
   }

   @Override
   public PartConfig cnpcplus$getHelmet() {
      return this.cnpcplus$helmet;
   }

   @Override
   public PartConfig cnpcplus$getChestplate() {
      return this.cnpcplus$chestplate;
   }

   @Override
   public PartConfig cnpcplus$getLeggings() {
      return this.cnpcplus$leggings;
   }

   @Override
   public PartConfig cnpcplus$getBoots() {
      return this.cnpcplus$boots;
   }

   @Override
   public PartConfig cnpcplus$getMainhand2() {
      return this.cnpcplus$mainhand2;
   }

   @Override
   public PartConfig cnpcplus$getOffhand2() {
      return this.cnpcplus$offhand2;
   }

   @Override
   public PartConfig cnpcplus$getHelmet2() {
      return this.cnpcplus$helmet2;
   }

   @Override
   public PartConfig cnpcplus$getChestplate2() {
      return this.cnpcplus$chestplate2;
   }

   @Override
   public PartConfig cnpcplus$getLeggings2() {
      return this.cnpcplus$leggings2;
   }

   @Override
   public PartConfig cnpcplus$getBoots2() {
      return this.cnpcplus$boots2;
   }
}
