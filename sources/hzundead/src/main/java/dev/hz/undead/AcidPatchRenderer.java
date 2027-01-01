package dev.hz.undead;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

/** World-horizontal pixel-art atlas. Adjacent covered cells share one quad per span. */
final class AcidPatchRenderer extends EntityRenderer<AcidPatch> {
    private static final ResourceLocation ATLAS=ResourceLocation.fromNamespaceAndPath("hzundead","textures/entity/bile_pool.png");
    AcidPatchRenderer(EntityRendererProvider.Context context) { super(context); shadowRadius=0; }
    @Override public ResourceLocation getTextureLocation(AcidPatch patch) { return ATLAS; }
    @Override public void render(AcidPatch patch,float yaw,float partial,PoseStack matrices,MultiBufferSource buffers,int light) {
        long mask=patch.mask();
        int alpha=Math.round(240*patch.opacity(partial));
        if(mask==0 || alpha==0)return;
        float radius=patch.factor(partial);
        matrices.pushPose();
        var out=buffers.getBuffer(RenderType.entityTranslucent(ATLAS));
        int id=patch.getId(),frame=(int)((patch.level().getGameTime()/5+id)&3);
        for(var tile:patch.tiles(radius)){
            float y=(float)(tile.y()+.009+(id&15)*.00025);
            point(out,matrices.last(),tile.x0(),tile.z0(),y,radius,frame,id,light,alpha);
            point(out,matrices.last(),tile.x0(),tile.z1(),y,radius,frame,id,light,alpha);
            point(out,matrices.last(),tile.x1(),tile.z1(),y,radius,frame,id,light,alpha);
            point(out,matrices.last(),tile.x1(),tile.z0(),y,radius,frame,id,light,alpha);
        }
        matrices.popPose();
    }
    private static void point(VertexConsumer out,PoseStack.Pose pose,double x,double z,float y,float radius,int frame,int id,int light,int alpha) {
        float u=(float)Math.clamp(x/(2*CombatMath.POOL_RADIUS*radius)+.5,0,1);
        float v=(float)Math.clamp(z/(2*CombatMath.POOL_RADIUS*radius)+.5,0,1);
        if((id&1)!=0)u=1-u;if((id&2)!=0)v=1-v;
        out.addVertex(pose,(float)x,y,(float)z).setColor(255,255,255,alpha)
                .setUv((frame+.009f+u*.982f)*.25f,v).setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(light).setNormal(pose,0,1,0);
    }
}
