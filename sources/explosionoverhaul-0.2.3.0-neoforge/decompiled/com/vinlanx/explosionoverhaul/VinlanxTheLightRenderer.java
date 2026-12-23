package com.vinlanx.explosionoverhaul;

import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider.Context;
import software.bernie.geckolib.renderer.GeoBlockRenderer;

public class VinlanxTheLightRenderer extends GeoBlockRenderer<VinlanxTheLightBlockEntity> {
   public VinlanxTheLightRenderer(Context context) {
      super(new VinlanxTheLightModel());
   }
}
