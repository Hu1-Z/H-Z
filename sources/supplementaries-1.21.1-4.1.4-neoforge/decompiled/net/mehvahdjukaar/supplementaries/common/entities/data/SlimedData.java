package net.mehvahdjukaar.supplementaries.common.entities.data;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Locale;
import net.mehvahdjukaar.moonlight.api.util.codec.CodecUtils;
import net.mehvahdjukaar.supplementaries.configs.ClientConfigs;
import net.mehvahdjukaar.supplementaries.reg.ModData;
import net.mehvahdjukaar.supplementaries.reg.ModSounds;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.LivingEntity;

public class SlimedData {
   public static final Codec<SlimedData> CODEC = Codec.withAlternative(
      RecordCodecBuilder.create(
         i -> i.group(
               Codec.INT.fieldOf("ticks").forGetter(d -> d.slimedTicks),
               SlimedData.Type.CODEC.optionalFieldOf("type", SlimedData.Type.SLIME).forGetter(d -> d.type)
            )
            .apply(i, SlimedData::new)
      ),
      Codec.INT.xmap(SlimedData::new, d -> d.slimedTicks)
   );
   public static final StreamCodec<RegistryFriendlyByteBuf, SlimedData> STREAM_CODEC = StreamCodec.composite(
      ByteBufCodecs.VAR_INT, d -> d.slimedTicks, SlimedData.Type.STREAM_CODEC, d -> d.type, SlimedData::new
   );
   private int slimedTicks;
   private SlimedData.Type type = SlimedData.Type.SLIME;

   public SlimedData(int slimedTicks) {
      this.slimedTicks = slimedTicks;
   }

   public SlimedData(int slimedTicks, SlimedData.Type type) {
      this.slimedTicks = slimedTicks;
      this.type = type;
   }

   public SlimedData() {
      this(0);
   }

   public float getAlpha(float partialTicks) {
      if (!ClientConfigs.Tweaks.SLIME_OVERLAY.get()) {
         return 0.0F;
      }

      float slimeTicks = this.slimedTicks - partialTicks;
      float maxFade = 70.0F;
      return slimeTicks > maxFade ? 1.0F : Mth.clamp(slimeTicks / maxFade, 0.0F, 1.0F);
   }

   public void tick(LivingEntity entity) {
      if (this.slimedTicks > 0) {
         if (entity.isUnderWater()) {
            this.slimedTicks = 0;
            ModData.SLIMED_DATA.sync(entity);
         } else {
            this.slimedTicks--;
         }
      }
   }

   public SlimedData.Type getType() {
      return this.type;
   }

   public void setSlimedTicks(LivingEntity entity, int newSlimedTicks) {
      this.setSlimedTicks(entity, newSlimedTicks, SlimedData.Type.SLIME);
   }

   public void setSlimedTicks(LivingEntity entity, int newSlimedTicks, SlimedData.Type type) {
      int old = this.slimedTicks;
      this.slimedTicks = newSlimedTicks;
      this.type = type;
      if (!entity.level().isClientSide) {
         ModData.SLIMED_DATA.sync(entity);
         if (newSlimedTicks > old) {
            entity.level().playSound(null, entity.getX(), entity.getY(), entity.getZ(), type.getHitSound(), entity.getSoundSource(), 1.0F, 1.0F);
         }
      }
   }

   public void clear(LivingEntity entity) {
      this.setSlimedTicks(entity, 0);
   }

   public boolean isSlimed() {
      return this.slimedTicks > 0;
   }

   public int getSlimedTicks() {
      return this.slimedTicks;
   }

   public enum Type implements StringRepresentable {
      SLIME,
      MUD;

      public static final Codec<SlimedData.Type> CODEC = StringRepresentable.fromEnum(SlimedData.Type::values);
      public static final StreamCodec<FriendlyByteBuf, SlimedData.Type> STREAM_CODEC = CodecUtils.enumStreamCodec(SlimedData.Type.class);

      public SoundEvent getHitSound() {
         return switch (this) {
            case SLIME -> (SoundEvent)ModSounds.SLIME_SPLAT.get();
            case MUD -> SoundEvents.MUD_HIT;
         };
      }

      public String getSerializedName() {
         return this.name().toLowerCase(Locale.ROOT);
      }
   }
}
