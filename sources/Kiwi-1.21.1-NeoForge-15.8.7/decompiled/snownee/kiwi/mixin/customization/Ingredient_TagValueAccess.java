package snownee.kiwi.mixin.customization;

import com.mojang.serialization.Codec;
import net.minecraft.world.item.crafting.Ingredient.TagValue;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(TagValue.class)
public interface Ingredient_TagValueAccess {
   @Accessor
   static Codec<TagValue> getCODEC() {
      throw new UnsupportedOperationException();
   }
}
