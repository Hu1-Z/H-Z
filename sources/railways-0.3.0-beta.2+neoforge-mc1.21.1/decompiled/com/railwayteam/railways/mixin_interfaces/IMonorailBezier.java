package com.railwayteam.railways.mixin_interfaces;

import com.mojang.blaze3d.vertex.PoseStack.Pose;
import net.createmod.catnip.data.Couple;
import net.minecraft.core.BlockPos;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

public interface IMonorailBezier {
   @OnlyIn(Dist.CLIENT)
   IMonorailBezier.MonorailAngles[] getBakedMonorails();

   @OnlyIn(Dist.CLIENT)
   class MonorailAngles {
      public Pose beam;
      public Couple<Pose> beamCaps;
      public BlockPos lightPosition;
   }
}
