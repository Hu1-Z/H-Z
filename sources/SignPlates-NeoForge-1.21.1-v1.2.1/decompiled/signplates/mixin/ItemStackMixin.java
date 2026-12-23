package signplates.mixin;

import java.util.Optional;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import signplates.LegacyPlateUpgrade;

@Mixin(ItemStack.class)
public abstract class ItemStackMixin {
   @Inject(method = "parse(Lnet/minecraft/core/HolderLookup$Provider;Lnet/minecraft/nbt/Tag;)Ljava/util/Optional;", at = @At("HEAD"), remap = false)
   private static void signplates$upgrade(Provider registries, Tag tag, CallbackInfoReturnable<Optional<ItemStack>> callback) {
      if (tag instanceof CompoundTag item) {
         LegacyPlateUpgrade.item(item);
      }
   }
}
