package frontline.combat.fcp.entity.vehicle.Trailers;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

public record TrailerDriverData(double hitchX, double hitchY, double hitchZ) {
   public static final Codec<TrailerDriverData> CODEC = RecordCodecBuilder.create(
      inst -> inst.group(
            Codec.DOUBLE.optionalFieldOf("hitch_x", 0.0).forGetter(TrailerDriverData::hitchX),
            Codec.DOUBLE.optionalFieldOf("hitch_y", 0.5).forGetter(TrailerDriverData::hitchY),
            Codec.DOUBLE.fieldOf("hitch_z").forGetter(TrailerDriverData::hitchZ)
         )
         .apply(inst, TrailerDriverData::new)
   );
}
