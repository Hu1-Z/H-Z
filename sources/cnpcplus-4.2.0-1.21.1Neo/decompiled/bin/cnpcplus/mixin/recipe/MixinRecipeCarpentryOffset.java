package bin.cnpcplus.mixin.recipe;

import bin.cnpcplus.recipe.RecipeCarpentryOffsetAccessor;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.crafting.RecipeSerializer;
import noppes.npcs.controllers.data.RecipeCarpentry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import top.cnpcplus.smithing.SmithingSerializers;

@Mixin(RecipeCarpentry.class)
public class MixinRecipeCarpentryOffset implements RecipeCarpentryOffsetAccessor {
   @Unique
   private int cnpcplusOffsetX;
   @Unique
   private int cnpcplusOffsetY;
   @Unique
   private boolean cnpcplusHasOffset;
   @Unique
   private boolean cnpcplus$shapeless;

   public RecipeSerializer<?> getSerializer() {
      return (RecipeSerializer<?>)SmithingSerializers.CARPENTRY.get();
   }

   @Override
   public boolean cnpcplus$isShapeless() {
      return this.cnpcplus$shapeless;
   }

   @Override
   public void cnpcplus$setShapeless(boolean value) {
      this.cnpcplus$shapeless = value;
   }

   @Override
   public int cnpcplusGetOffsetX() {
      return this.cnpcplusOffsetX;
   }

   @Override
   public int cnpcplusGetOffsetY() {
      return this.cnpcplusOffsetY;
   }

   @Override
   public boolean cnpcplusHasSavedOffset() {
      return this.cnpcplusHasOffset;
   }

   @Override
   public void cnpcplusSetOffset(int offsetX, int offsetY, boolean saved) {
      this.cnpcplusOffsetX = offsetX;
      this.cnpcplusOffsetY = offsetY;
      this.cnpcplusHasOffset = saved;
   }

   @Inject(method = "load", at = @At("RETURN"), remap = false)
   private static void cnpcplusReadOffset(CompoundTag compound, Provider provider, CallbackInfoReturnable<RecipeCarpentry> cir) {
      RecipeCarpentry recipe = (RecipeCarpentry)cir.getReturnValue();
      if (recipe != null && compound != null) {
         ((RecipeCarpentryOffsetAccessor)recipe).cnpcplus$setShapeless(compound.getBoolean("CNPCPlusShapeless"));
         if (compound.contains("cnpcplus_offsetX") || compound.contains("cnpcplus_offsetY")) {
            ((RecipeCarpentryOffsetAccessor)recipe).cnpcplusSetOffset(compound.getInt("cnpcplus_offsetX"), compound.getInt("cnpcplus_offsetY"), true);
         }
      }
   }

   @Inject(method = "writeNBT", at = @At("RETURN"), remap = false)
   private void cnpcplusWriteOffset(Provider provider, CallbackInfoReturnable<CompoundTag> cir) {
      CompoundTag tag = (CompoundTag)cir.getReturnValue();
      if (tag != null) {
         tag.putBoolean("CNPCPlusShapeless", this.cnpcplus$shapeless);
         if (this.cnpcplusHasOffset) {
            tag.putInt("cnpcplus_offsetX", this.cnpcplusOffsetX);
            tag.putInt("cnpcplus_offsetY", this.cnpcplusOffsetY);
         }
      }
   }

   @Inject(method = "copy", at = @At("RETURN"), remap = false)
   private void cnpcplusCopyOffset(RecipeCarpentry from, CallbackInfo ci) {
      RecipeCarpentryOffsetAccessor src = (RecipeCarpentryOffsetAccessor)from;
      this.cnpcplus$shapeless = src.cnpcplus$isShapeless();
      this.cnpcplusSetOffset(src.cnpcplusGetOffsetX(), src.cnpcplusGetOffsetY(), src.cnpcplusHasSavedOffset());
      RecipeCarpentry self = (RecipeCarpentry)this;
      if ((self.name == null || self.name.isEmpty()) && from.name != null) {
         self.name = from.name;
      }
   }
}
