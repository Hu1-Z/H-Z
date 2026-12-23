package tailorworks.betterbloodoverlay_1_20_1;

import com.github.alexthe666.citadel.client.model.AdvancedEntityModel;
import com.github.alexthe666.citadel.client.model.AdvancedModelBox;
import com.github.alexthe666.citadel.client.model.TabulaModelRenderUtils.ModelBox;
import com.mojang.blaze3d.vertex.PoseStack;
import it.unimi.dsi.fastutil.objects.ObjectListIterator;
import java.util.ArrayDeque;
import java.util.List;
import net.minecraft.client.model.EntityModel;

final class CitadelCompat {
   private CitadelCompat() {
   }

   static boolean handles(EntityModel<?> model) {
      return model instanceof AdvancedEntityModel;
   }

   static void collect(EntityModel<?> model, PoseStack ps, List<MeshBloodLayer.Box> out) {
      if (model instanceof AdvancedEntityModel<?> am) {
         ArrayDeque chain = new ArrayDeque();

         for (AdvancedModelBox part : am.getAllParts()) {
            if (part != null && part.cubeList != null && !part.cubeList.isEmpty()) {
               chain.clear();
               boolean visible = true;

               for (AdvancedModelBox p = part; p != null; p = p.getParent()) {
                  if (!p.showModel) {
                     visible = false;
                     break;
                  }

                  chain.push(p);
                  if (chain.size() > 64) {
                     break;
                  }
               }

               if (visible) {
                  ps.pushPose();

                  for (AdvancedModelBox p : chain) {
                     p.translateAndRotate(ps);
                  }

                  ObjectListIterator var15 = part.cubeList.iterator();

                  while (var15.hasNext()) {
                     ModelBox b = (ModelBox)var15.next();
                     float[] mn = new float[]{Math.min(b.posX1, b.posX2), Math.min(b.posY1, b.posY2), Math.min(b.posZ1, b.posZ2)};
                     float[] mx = new float[]{Math.max(b.posX1, b.posX2), Math.max(b.posY1, b.posY2), Math.max(b.posZ1, b.posZ2)};
                     int flat = 0;

                     for (int i = 0; i < 3; i++) {
                        if (mx[i] - mn[i] < 0.01F) {
                           flat++;
                        }
                     }

                     if (flat == 0) {
                        out.add(MeshBloodLayer.Box.of(ps.last().pose(), ps.last().normal(), mn, mx));
                     }
                  }

                  ps.popPose();
               }
            }
         }
      }
   }
}
