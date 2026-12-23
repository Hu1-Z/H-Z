package net.mehvahdjukaar.supplementaries.reg;

import net.mehvahdjukaar.moonlight.api.misc.IAttachmentType;
import net.mehvahdjukaar.moonlight.api.misc.WorldSavedDataType;
import net.mehvahdjukaar.moonlight.api.platform.RegHelper;
import net.mehvahdjukaar.moonlight.api.platform.RegHelper.AttachmentBuilder;
import net.mehvahdjukaar.supplementaries.Supplementaries;
import net.mehvahdjukaar.supplementaries.common.entities.data.LivingEntityTamableAttachment;
import net.mehvahdjukaar.supplementaries.common.entities.data.SlimedData;
import net.mehvahdjukaar.supplementaries.common.misc.block_movement.PulleyCooperationData;
import net.mehvahdjukaar.supplementaries.common.misc.globe.GlobeData;
import net.minecraft.world.entity.LivingEntity;

public class ModData {
   public static final WorldSavedDataType<PulleyCooperationData> COOPERATIVE_PULLEYS = RegHelper.registerWorldSavedData(
      Supplementaries.res("cooperative_pulleys"), PulleyCooperationData::new, () -> PulleyCooperationData.CODEC, null, true
   );
   public static final WorldSavedDataType<GlobeData> GLOBE_DATA = RegHelper.registerWorldSavedData(
      Supplementaries.res("globe_data"), GlobeData::createFromLevel, () -> GlobeData.CODEC, () -> GlobeData.STREAM_CODEC
   );
   public static final IAttachmentType<SlimedData, LivingEntity> SLIMED_DATA = RegHelper.registerDataAttachment(
      Supplementaries.res("slimed_data"),
      () -> AttachmentBuilder.create(SlimedData::new).syncWith(SlimedData.STREAM_CODEC).persistent(SlimedData.CODEC),
      LivingEntity.class
   );
   public static final IAttachmentType<LivingEntityTamableAttachment, LivingEntity> LIVING_TAMABLE = RegHelper.registerDataAttachment(
      Supplementaries.res("living_tamable"),
      () -> AttachmentBuilder.create(LivingEntityTamableAttachment::new).persistent(LivingEntityTamableAttachment.CODEC),
      LivingEntity.class
   );

   public static void init() {
   }
}
