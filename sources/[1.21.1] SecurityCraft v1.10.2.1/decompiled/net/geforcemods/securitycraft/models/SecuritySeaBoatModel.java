package net.geforcemods.securitycraft.models;

import com.google.common.collect.ImmutableList;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.geforcemods.securitycraft.ClientHandler;
import net.minecraft.client.model.ChestBoatModel;
import net.minecraft.client.model.geom.ModelPart;

public class SecuritySeaBoatModel extends ChestBoatModel {
   public SecuritySeaBoatModel(ModelPart modelPart) {
      super(modelPart);
   }

   public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int packedLight, int packedOverlay, int packedARGB) {
      int tinted = ClientHandler.mixWithReinforcedTintIfEnabled(packedARGB, null);
      ImmutableList<ModelPart> parts = this.parts();

      for (int i = 0; i < parts.size() - 2; i++) {
         ((ModelPart)parts.get(i)).render(poseStack, buffer, packedLight, packedOverlay, tinted);
      }

      for (int i = parts.size() - 3; i < parts.size(); i++) {
         ((ModelPart)parts.get(i)).render(poseStack, buffer, packedLight, packedOverlay, packedARGB);
      }
   }
}
