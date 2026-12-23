package snownee.kiwi.recipe;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.common.conditions.ICondition;
import net.neoforged.neoforge.common.conditions.ICondition.IContext;
import snownee.kiwi.Kiwi;

public record ModuleLoadedCondition(ResourceLocation module) implements ICondition {
   public static final MapCodec<ModuleLoadedCondition> CODEC = RecordCodecBuilder.mapCodec(
      instance -> instance.group(ResourceLocation.CODEC.fieldOf("module").forGetter(ModuleLoadedCondition::module)).apply(instance, ModuleLoadedCondition::new)
   );

   public boolean test(IContext ctx) {
      return Kiwi.isLoaded(this.module);
   }

   public MapCodec<? extends ICondition> codec() {
      return CODEC;
   }
}
