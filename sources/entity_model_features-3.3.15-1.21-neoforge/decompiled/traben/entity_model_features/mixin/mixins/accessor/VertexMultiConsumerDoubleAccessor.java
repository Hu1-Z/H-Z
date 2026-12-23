package traben.entity_model_features.mixin.mixins.accessor;

import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexMultiConsumer.Double;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(Double.class)
public interface VertexMultiConsumerDoubleAccessor {
   @Accessor("first")
   VertexConsumer emf$getFirst();
}
