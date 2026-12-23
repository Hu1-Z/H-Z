package tailorworks.betterbloodoverlay_1_20_1;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import org.joml.Matrix3f;
import org.joml.Vector3f;

public class ArmorBloodLayer<T extends LivingEntity, M extends HumanoidModel<T>> extends RenderLayer<T, M> {
   private final HumanoidModel<T> inner;
   private final HumanoidModel<T> outer;

   public ArmorBloodLayer(RenderLayerParent<T, M> parent, HumanoidModel<T> inner, HumanoidModel<T> outer) {
      super(parent);
      this.inner = inner;
      this.outer = outer;
   }

   public void render(
      PoseStack ps,
      MultiBufferSource buffer,
      int light,
      T entity,
      float limbSwing,
      float limbSwingAmount,
      float partialTicks,
      float ageInTicks,
      float netHeadYaw,
      float headPitch
   ) {
      if (WoundStore.hasServerMod() && !BloodOverlayRenderer.tooFarToRender(entity)) {
         List<WoundStore.ClientWound> all = WoundStore.getWounds(entity.getUUID());
         if (!all.isEmpty()) {
            List<WoundStore.ClientWound> onArmor = new ArrayList<>();

            for (WoundStore.ClientWound cw : all) {
               if (cw.onArmor
                  && !cw.smear
                  && !cw.washed
                  && (cw.data.category() == DamageCategory.BLOOD || cw.data.category() == DamageCategory.BULLET)
                  && !entity.getItemBySlot(WoundStore.armorSlot(cw.data.limb())).isEmpty()) {
                  onArmor.add(cw);
               }
            }

            if (!onArmor.isEmpty()) {
               ((HumanoidModel)this.getParentModel()).copyPropertiesTo(this.inner);
               ((HumanoidModel)this.getParentModel()).copyPropertiesTo(this.outer);
               List<MeshBloodLayer.Box> boxes = new ArrayList<>();
               if (!entity.getItemBySlot(EquipmentSlot.HEAD).isEmpty()) {
                  collect(this.outer.head, ps, boxes, 1.0F);
               }

               if (!entity.getItemBySlot(EquipmentSlot.CHEST).isEmpty()) {
                  collect(this.outer.body, ps, boxes, 1.0F);
                  collect(this.outer.rightArm, ps, boxes, 1.0F);
                  collect(this.outer.leftArm, ps, boxes, 1.0F);
               }

               if (!entity.getItemBySlot(EquipmentSlot.LEGS).isEmpty()) {
                  collect(this.inner.body, ps, boxes, 0.5F);
                  collect(this.inner.rightLeg, ps, boxes, 0.5F);
                  collect(this.inner.leftLeg, ps, boxes, 0.5F);
               }

               if (!boxes.isEmpty()) {
                  Matrix3f rootN = ps.last().normal();
                  Vector3f up = rootN.transform(new Vector3f(0.0F, -1.0F, 0.0F)).normalize();
                  Vector3f front = rootN.transform(new Vector3f(0.0F, 0.0F, -1.0F)).normalize();
                  Vector3f right = rootN.transform(new Vector3f(-1.0F, 0.0F, 0.0F)).normalize();
                  Vector3f feet = ps.last().pose().transformPosition(0.0F, 1.501F, 0.0F, new Vector3f());
                  MeshBloodLayer.renderWounds(
                     buffer, light, LivingEntityRenderer.getOverlayCoords(entity, 0.0F), entity, onArmor, boxes, up, front, right, feet
                  );
               }
            }
         }
      }
   }

   private static void collect(ModelPart part, PoseStack ps, List<MeshBloodLayer.Box> out, float grow) {
      part.visit(
         ps,
         (pose, path, idx, cube) -> out.add(
            MeshBloodLayer.Box.inflated(
               pose.pose(), pose.normal(), new float[]{cube.minX, cube.minY, cube.minZ}, new float[]{cube.maxX, cube.maxY, cube.maxZ}, grow
            )
         )
      );
   }
}
