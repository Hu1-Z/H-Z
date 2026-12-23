package frontline.combat.fcp.client.renderer.Type73;

import frontline.combat.fcp.client.model.Type73.Type73Model;
import frontline.combat.fcp.client.renderer.Humvee.HumveeUnarmedRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;

public class Type73Renderer extends HumveeUnarmedRenderer {
   public Type73Renderer(Context renderManager) {
      super(renderManager, new Type73Model());
   }
}
