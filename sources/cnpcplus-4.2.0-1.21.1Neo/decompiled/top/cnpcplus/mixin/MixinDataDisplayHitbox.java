package top.cnpcplus.mixin;

import net.minecraft.nbt.CompoundTag;
import noppes.npcs.entity.EntityNPCInterface;
import noppes.npcs.entity.data.DataDisplay;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import top.cnpcplus.data.NpcHitboxStore;

@Mixin(value = DataDisplay.class, remap = false)
public abstract class MixinDataDisplayHitbox {
   @Shadow
   EntityNPCInterface npc;

   @Inject(method = "readToNBT", at = @At("HEAD"), require = 1)
   private void cnpcplus$readHitbox(CompoundTag tag, CallbackInfo ci) {
      NpcHitboxStore.read((DataDisplay)this, tag);
   }

   @Inject(method = "save", at = @At("RETURN"), require = 1)
   private void cnpcplus$saveHitbox(CompoundTag tag, CallbackInfoReturnable<CompoundTag> cir) {
      NpcHitboxStore.write((DataDisplay)this, (CompoundTag)cir.getReturnValue());
   }

   @Inject(method = "setSize", at = @At("TAIL"), require = 1)
   private void cnpcplus$refreshSize(int size, CallbackInfo ci) {
      this.cnpcplus$refreshHitbox();
   }

   @Inject(method = "setHitboxState", at = @At("TAIL"), require = 1)
   private void cnpcplus$refreshState(byte state, CallbackInfo ci) {
      this.cnpcplus$refreshHitbox();
   }

   private void cnpcplus$refreshHitbox() {
      if (this.npc != null && this.npc.display != null && this.npc.level() != null) {
         double x = this.npc.getX();
         double y = this.npc.getY();
         double z = this.npc.getZ();
         this.npc.refreshDimensions();
         this.npc.setPos(x, y, z);
      }
   }
}
