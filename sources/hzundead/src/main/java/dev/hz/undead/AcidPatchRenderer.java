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
        matrices.scale(radius,1,radius);
        var out=buffers.getBuffer(RenderType.entityTranslucent(ATLAS));
        int id=patch.getId(),frame=(int)((patch.level().getGameTime()/5+id)&3);
        float baseY=-.034f+(id&15)*.00053f;
        for (int z=0;z<8;z++) {
            int bits=(int)(mask >>> (8*z)) & 255;
            for(int x=0;x<8;) {
                if ((bits&(1<<x))==0) { x++; continue; }
                int from=x;
                float lift=patch.lift(z*8+x);
                float y=baseY+lift;
                do { x++; } while (x<8 && (bits&(1<<x))!=0 && patch.lift(z*8+x)==lift);
                point(out,matrices.last(),from,z,y,frame,id,light,alpha);
                point(out,matrices.last(),from,z+1,y,frame,id,light,alpha);
                point(out,matrices.last(),x,z+1,y,frame,id,light,alpha);
                point(out,matrices.last(),x,z,y,frame,id,light,alpha);
            }
        }
        matrices.popPose();
    }
    private static void point(VertexConsumer out,PoseStack.Pose pose,int x,int z,float y,int frame,int id,int light,int alpha) {
        float step=(float)AcidPatch.STEP;
        float u=((id&1)==0 ? x : 8-x)/8f;
        float v=((id&2)==0 ? z : 8-z)/8f;
        out.addVertex(pose,(x-4)*step,y,(z-4)*step).setColor(255,255,255,alpha)
                .setUv((frame+.009f+u*.982f)*.25f,v).setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(light).setNormal(pose,0,1,0);
    }
}
