package dev.hz.undead;

import com.mojang.blaze3d.vertex.PoseStack;
import java.io.*;
import java.util.zip.GZIPInputStream;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;

/** UV-mapped original meshes from the approved Blender files. No preview yard is shipped. */
final class RaidApprovedMesh {
    record Model(byte[] tags,float[] vertices,ResourceLocation texture){}
    private static final Model[] MODELS=new Model[4];
    private static Model get(int model){
        if(MODELS[model]!=null)return MODELS[model];
        String path="raid/approved_"+model;
        try(var raw=RaidApprovedMesh.class.getResourceAsStream("/assets/hzundead/"+path+".bin.gz");
            var in=new DataInputStream(new BufferedInputStream(new GZIPInputStream(java.util.Objects.requireNonNull(raw))))){
            if(in.readInt()!=0x485a4150||in.readInt()!=1)throw new IOException("Approved artwork header");
            int count=in.readInt();if(count<1||count>12000)throw new IOException("Approved artwork size");
            byte[] tags=new byte[count];float[] v=new float[count*18];
            for(int i=0;i<count;i++){
                tags[i]=in.readByte();
                for(int j=0;j<18;j++){v[i*18+j]=in.readFloat();if(!Float.isFinite(v[i*18+j]))throw new IOException("Non-finite artwork");}
            }
            if(in.read()!=-1)throw new IOException("Artwork trailer");
            return MODELS[model]=new Model(tags,v,ResourceLocation.fromNamespaceAndPath("hzundead",path+".png"));
        }catch(IOException e){throw new UncheckedIOException(e);}
    }
    static void draw(int model,int age,PoseStack pose,MultiBufferSource buffers,int light,int overlay){
        draw(model,age,false,pose,buffers,light,overlay);
    }
    static void draw(int model,int age,boolean noRing,PoseStack pose,MultiBufferSource buffers,int light,int overlay){
        drawParts(model,age,noRing?1:0,pose,buffers,light,overlay);
    }
    // filter 0: all, 1: body only, 2: separate decorative ring only.
    static void drawParts(int model,int age,int filter,PoseStack pose,MultiBufferSource buffers,int light,int overlay){
        Model m=get(model);var out=buffers.getBuffer(RenderType.entityCutoutNoCull(m.texture));var p=pose.last();
        for(int i=0;i<m.tags.length;i++){
            int tag=m.tags[i];if(filter==1&&tag==1||filter==2&&tag!=1)continue;
            int color=tag==2&&age>=0&&!RaidEquipmentRules.Charge.HEAVY.screenFlash(age)?0xff51432a:0xffffffff;
            int start=i*18;
            for(int k=0;k<4;k++){
                int j=start+3+5*Math.min(k,2);
                out.addVertex(p,m.vertices[j],m.vertices[j+1],m.vertices[j+2]).setColor(color)
                    .setUv(m.vertices[j+3],m.vertices[j+4]).setLight(light).setOverlay(overlay)
                    .setNormal(p,m.vertices[start],m.vertices[start+1],m.vertices[start+2]);
            }
        }
    }
}
