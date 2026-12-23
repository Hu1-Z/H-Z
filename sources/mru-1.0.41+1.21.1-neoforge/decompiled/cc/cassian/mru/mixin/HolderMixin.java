package cc.cassian.mru.mixin;

import cc.cassian.mru.util.Identifiable;
import java.util.Optional;
import net.minecraft.core.Holder.Reference;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(Reference.class)
public abstract class HolderMixin implements Identifiable {
   @Shadow
   public abstract Optional<ResourceKey<?>> unwrapKey();

   @Override
   public ResourceLocation mru$identifier() {
      return this.unwrapKey().orElseThrow().location();
   }
}
