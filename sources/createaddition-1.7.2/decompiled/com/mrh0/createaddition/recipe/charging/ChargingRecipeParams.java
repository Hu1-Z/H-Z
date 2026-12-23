package com.mrh0.createaddition.recipe.charging;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.simibubi.create.content.processing.recipe.ProcessingRecipeParams;
import java.util.function.Function;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public class ChargingRecipeParams extends ProcessingRecipeParams {
   public static MapCodec<ChargingRecipeParams> CODEC = RecordCodecBuilder.mapCodec(
      instance -> instance.group(
            codec(ChargingRecipeParams::new).forGetter(Function.identity()),
            Codec.INT.fieldOf("energy").forGetter(ChargingRecipeParams::getEnergy),
            Codec.INT.fieldOf("max_charge_rate").forGetter(ChargingRecipeParams::getMaxChargeRate)
         )
         .apply(instance, (params, energy, maxChargeRate) -> {
            params.energy = energy;
            params.maxChargeRate = maxChargeRate;
            return params;
         })
   );
   public static StreamCodec<RegistryFriendlyByteBuf, ChargingRecipeParams> STREAM_CODEC = streamCodec(ChargingRecipeParams::new);
   int energy;
   int maxChargeRate;

   public int getEnergy() {
      return this.energy;
   }

   public int getMaxChargeRate() {
      return this.maxChargeRate;
   }

   protected void encode(RegistryFriendlyByteBuf buffer) {
      super.encode(buffer);
      ByteBufCodecs.INT.encode(buffer, this.energy);
      ByteBufCodecs.INT.encode(buffer, this.maxChargeRate);
   }

   protected void decode(RegistryFriendlyByteBuf buffer) {
      super.decode(buffer);
      this.energy = (Integer)ByteBufCodecs.INT.decode(buffer);
      this.maxChargeRate = (Integer)ByteBufCodecs.INT.decode(buffer);
   }
}
