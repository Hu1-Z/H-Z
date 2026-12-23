package com.railwayteam.railways.content.custom_bogeys.blocks.narrow;

import com.railwayteam.railways.content.custom_bogeys.blocks.base.CRBogeyBlock;
import com.railwayteam.railways.registry.CRBogeyStyles;
import com.railwayteam.railways.registry.CRTrackMaterials;
import com.simibubi.create.content.trains.bogey.BogeySizes;
import com.simibubi.create.content.trains.bogey.BogeyStyle;
import com.simibubi.create.content.trains.bogey.BogeySizes.BogeySize;
import com.simibubi.create.content.trains.track.TrackMaterial.TrackType;
import com.tterrag.registrate.util.nullness.NonNullFunction;
import java.util.function.Supplier;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.phys.Vec3;

public class NarrowGaugeBogeyBlock extends CRBogeyBlock {
   public final NarrowGaugeBogeyBlock.NarrowGaugeStandardStyle style;

   public static NonNullFunction<Properties, NarrowGaugeBogeyBlock> create(NarrowGaugeBogeyBlock.NarrowGaugeStandardStyle style) {
      return props -> new NarrowGaugeBogeyBlock(props, style);
   }

   public NarrowGaugeBogeyBlock(Properties props, NarrowGaugeBogeyBlock.NarrowGaugeStandardStyle style) {
      super(props, style.style.get(), style.size.get());
      this.style = style;
   }

   @Override
   public TrackType getTrackType(BogeyStyle style) {
      return CRTrackMaterials.CRTrackType.NARROW_GAUGE;
   }

   @Override
   public Vec3 getConnectorAnchorOffset() {
      return switch (this.style) {
         case SMALL, SCOTCH_YOKE -> new Vec3(0.0, 0.21875, 1.0);
         case DOUBLE_SCOTCH_YOKE -> new Vec3(0.0, 0.21875, 1.1875);
      };
   }

   @Override
   public double getWheelRadius() {
      return (this.size == BogeySizes.LARGE ? 8.75 : 6.5) / 16.0;
   }

   public enum NarrowGaugeStandardStyle {
      SMALL(() -> CRBogeyStyles.NARROW_DEFAULT, () -> BogeySizes.SMALL),
      SCOTCH_YOKE(() -> CRBogeyStyles.NARROW_DEFAULT, () -> BogeySizes.LARGE),
      DOUBLE_SCOTCH_YOKE(() -> CRBogeyStyles.NARROW_DOUBLE_SCOTCH, () -> BogeySizes.LARGE);

      public final Supplier<BogeyStyle> style;
      public final Supplier<BogeySize> size;

      NarrowGaugeStandardStyle(Supplier<BogeyStyle> style, Supplier<BogeySize> size) {
         this.style = style;
         this.size = size;
      }
   }
}
