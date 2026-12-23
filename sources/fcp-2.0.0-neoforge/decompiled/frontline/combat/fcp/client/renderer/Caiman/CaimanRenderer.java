package frontline.combat.fcp.client.renderer.Caiman;

import frontline.combat.fcp.client.model.Caiman.CaimanModel;
import frontline.combat.fcp.client.renderer.Humvee.HumveeUnarmedRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;

public class CaimanRenderer extends HumveeUnarmedRenderer {
   public CaimanRenderer(Context renderManager) {
      super(renderManager, new CaimanModel());
   }
}
