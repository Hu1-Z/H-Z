package frontline.combat.fcp.entity.vehicle.Trailers;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import net.minecraft.resources.ResourceLocation;

public record TrailerTowedData(
   double towX,
   double towY,
   double towZ,
   List<ResourceLocation> allowedDrivers,
   boolean allowAnyDriver,
   float maxArticulation,
   boolean terrainFollow,
   double attachSearchRadius
) {
   public static final Codec<TrailerTowedData> CODEC = RecordCodecBuilder.create(
      inst -> inst.group(
            Codec.DOUBLE.optionalFieldOf("tow_x", 0.0).forGetter(TrailerTowedData::towX),
            Codec.DOUBLE.optionalFieldOf("tow_y", 0.5).forGetter(TrailerTowedData::towY),
            Codec.DOUBLE.fieldOf("tow_z").forGetter(TrailerTowedData::towZ),
            ResourceLocation.CODEC.listOf().optionalFieldOf("allowed_drivers", List.of()).forGetter(TrailerTowedData::allowedDrivers),
            Codec.BOOL.optionalFieldOf("allow_any_driver", false).forGetter(TrailerTowedData::allowAnyDriver),
            Codec.FLOAT.optionalFieldOf("max_articulation", 110.0F).forGetter(TrailerTowedData::maxArticulation),
            Codec.BOOL.optionalFieldOf("terrain_follow", false).forGetter(TrailerTowedData::terrainFollow),
            Codec.DOUBLE.optionalFieldOf("attach_search_radius", 6.0).forGetter(TrailerTowedData::attachSearchRadius)
         )
         .apply(inst, TrailerTowedData::new)
   );

   public boolean canBeTowedBy(ResourceLocation driverId) {
      return this.allowAnyDriver || this.allowedDrivers.contains(driverId);
   }
}
