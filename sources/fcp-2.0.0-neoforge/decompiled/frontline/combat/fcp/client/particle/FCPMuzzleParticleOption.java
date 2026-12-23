package frontline.combat.fcp.client.particle;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import frontline.combat.fcp.init.ModParticleTypes;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;

public record FCPMuzzleParticleOption(
   int color,
   int life,
   float fade,
   int animationSpeed,
   float baseScale,
   float targetScale,
   int frameCount,
   int layer,
   boolean lingerSmoke,
   int movementDuration,
   int attachVehicleId,
   int attachSeatIndex
) implements ParticleOptions {
   public static final int NO_ATTACH = -1;
   public static final int LAYER_SMOKE = 0;
   public static final int LAYER_BANG_STATIC = 1;
   public static final int LAYER_BANG_SPARK = 2;
   public static final int LAYER_BLOOM = 3;
   public static final MapCodec<FCPMuzzleParticleOption> CODEC = RecordCodecBuilder.mapCodec(
      builder -> builder.group(
            Codec.INT.fieldOf("color").forGetter(FCPMuzzleParticleOption::color),
            Codec.INT.fieldOf("life").forGetter(FCPMuzzleParticleOption::life),
            Codec.FLOAT.fieldOf("fade").forGetter(FCPMuzzleParticleOption::fade),
            Codec.INT.fieldOf("animationSpeed").forGetter(FCPMuzzleParticleOption::animationSpeed),
            Codec.FLOAT.fieldOf("baseScale").forGetter(FCPMuzzleParticleOption::baseScale),
            Codec.FLOAT.fieldOf("targetScale").forGetter(FCPMuzzleParticleOption::targetScale),
            Codec.INT.fieldOf("frameCount").forGetter(FCPMuzzleParticleOption::frameCount),
            Codec.INT.fieldOf("layer").forGetter(FCPMuzzleParticleOption::layer),
            Codec.BOOL.fieldOf("lingerSmoke").forGetter(FCPMuzzleParticleOption::lingerSmoke),
            Codec.INT.optionalFieldOf("movementDuration", 0).forGetter(FCPMuzzleParticleOption::movementDuration),
            Codec.INT.optionalFieldOf("attachVehicleId", -1).forGetter(FCPMuzzleParticleOption::attachVehicleId),
            Codec.INT.optionalFieldOf("attachSeatIndex", 0).forGetter(FCPMuzzleParticleOption::attachSeatIndex)
         )
         .apply(builder, FCPMuzzleParticleOption::new)
   );
   public static final StreamCodec<FriendlyByteBuf, FCPMuzzleParticleOption> STREAM_CODEC = StreamCodec.of(
      (buffer, option) -> {
         buffer.writeInt(option.color);
         buffer.writeInt(option.life);
         buffer.writeFloat(option.fade);
         buffer.writeInt(option.animationSpeed);
         buffer.writeFloat(option.baseScale);
         buffer.writeFloat(option.targetScale);
         buffer.writeInt(option.frameCount);
         buffer.writeInt(option.layer);
         buffer.writeBoolean(option.lingerSmoke);
         buffer.writeVarInt(option.movementDuration);
         buffer.writeVarInt(option.attachVehicleId);
         buffer.writeVarInt(option.attachSeatIndex);
      },
      buffer -> new FCPMuzzleParticleOption(
         buffer.readInt(),
         buffer.readInt(),
         buffer.readFloat(),
         buffer.readInt(),
         buffer.readFloat(),
         buffer.readFloat(),
         buffer.readInt(),
         buffer.readInt(),
         buffer.readBoolean(),
         buffer.readVarInt(),
         buffer.readVarInt(),
         buffer.readVarInt()
      )
   );

   public FCPMuzzleParticleOption(
      float r, float g, float b, int life, float fade, int animationSpeed, float baseScale, float targetScale, int frameCount, int layer
   ) {
      this(r, g, b, life, fade, animationSpeed, baseScale, targetScale, frameCount, layer, false, 0);
   }

   public FCPMuzzleParticleOption(
      float r, float g, float b, int life, float fade, int animationSpeed, float baseScale, float targetScale, int frameCount, int layer, boolean lingerSmoke
   ) {
      this(r, g, b, life, fade, animationSpeed, baseScale, targetScale, frameCount, layer, lingerSmoke, 0);
   }

   public FCPMuzzleParticleOption(
      float r,
      float g,
      float b,
      int life,
      float fade,
      int animationSpeed,
      float baseScale,
      float targetScale,
      int frameCount,
      int layer,
      boolean lingerSmoke,
      int movementDuration
   ) {
      this(
         (int)(r * 255.0F) << 16 | (int)(g * 255.0F) << 8 | (int)(b * 255.0F),
         life,
         fade,
         animationSpeed,
         baseScale,
         targetScale,
         frameCount,
         layer,
         lingerSmoke,
         movementDuration,
         -1,
         0
      );
   }

   public boolean hasBarrelAttach() {
      return this.attachVehicleId >= 0 && this.layer == 0 && this.lingerSmoke;
   }

   public FCPMuzzleParticleOption withBarrelAttach(int vehicleId, int seatIndex) {
      return new FCPMuzzleParticleOption(
         this.color,
         this.life,
         this.fade,
         this.animationSpeed,
         this.baseScale,
         this.targetScale,
         this.frameCount,
         this.layer,
         this.lingerSmoke,
         this.movementDuration,
         vehicleId,
         seatIndex
      );
   }

   public float red() {
      return (this.color >> 16 & 0xFF) / 255.0F;
   }

   public float green() {
      return (this.color >> 8 & 0xFF) / 255.0F;
   }

   public float blue() {
      return (this.color & 0xFF) / 255.0F;
   }

   public ParticleType<?> getType() {
      return switch (this.layer) {
         case 1, 2 -> (ParticleType)ModParticleTypes.MUZZLE_BANG.get();
         case 3 -> (ParticleType)ModParticleTypes.MUZZLE_BLOOM.get();
         default -> (ParticleType)ModParticleTypes.MUZZLE_SMOKE.get();
      };
   }
}
