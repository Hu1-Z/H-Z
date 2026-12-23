package com.mrh0.createaddition.recipe.liquid_burning;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.simibubi.create.content.processing.recipe.ProcessingRecipeParams;
import java.util.function.Function;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public class LiquidBurningRecipeParams extends ProcessingRecipeParams {
   public static MapCodec<LiquidBurningRecipeParams> CODEC = RecordCodecBuilder.mapCodec(
      instance -> instance.group(
            codec(LiquidBurningRecipeParams::new).forGetter(Function.identity()),
            Codec.INT.fieldOf("burn_time").forGetter(LiquidBurningRecipeParams::getBurnTime),
            Codec.BOOL.optionalFieldOf("superheated", false).forGetter(LiquidBurningRecipeParams::isSuperheated)
         )
         .apply(instance, (params, burnTime, superheated) -> {
            params.burnTime = burnTime;
            params.superheated = superheated;
            return params;
         })
   );
   public static StreamCodec<RegistryFriendlyByteBuf, LiquidBurningRecipeParams> STREAM_CODEC = streamCodec(LiquidBurningRecipeParams::new);
   int burnTime;
   boolean superheated;

   public int getBurnTime() {
      return this.burnTime;
   }

   public boolean isSuperheated() {
      return this.superheated;
   }

   protected void encode(RegistryFriendlyByteBuf buffer) {
      super.encode(buffer);
      ByteBufCodecs.INT.encode(buffer, this.burnTime);
      ByteBufCodecs.BOOL.encode(buffer, this.superheated);
   }

   protected void decode(RegistryFriendlyByteBuf buffer) {
      super.decode(buffer);
      this.burnTime = (Integer)ByteBufCodecs.INT.decode(buffer);
      this.superheated = (Boolean)ByteBufCodecs.BOOL.decode(buffer);
   }
}
