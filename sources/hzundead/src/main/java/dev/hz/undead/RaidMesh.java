package dev.hz.undead;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import java.io.*;
import java.util.*;
import java.util.zip.GZIPInputStream;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;

/** Original approved Blender geometry, loaded once; flat normals and per-material colours. */
final class RaidMesh {
    private static final ResourceLocation WHITE=ResourceLocation.fromNamespaceAndPath("hzundead","raid/white.png");
    private record Part(int group,int colour,float[] triangles){}
    private static final List<List<Part>> MESHES=load();
    private static List<List<Part>> load(){
        try(var raw=RaidMesh.class.getResourceAsStream("/assets/hzundead/raid/raid_mesh.bin.gz");
            var in=new DataInputStream(new BufferedInputStream(new GZIPInputStream(Objects.requireNonNull(raw))))){
            if(in.readInt()!=0x485a524d||in.readInt()!=3)throw new IOException("raid model header");
            List<List<Part>> all=new ArrayList<>();
            for(int i=0;i<3;i++){
                int count=in.readInt();if(count<1||count>100)throw new IOException("raid model groups");
                List<Part> parts=new ArrayList<>();
                for(int j=0;j<count;j++){
                    int group=in.readUnsignedByte(),colour=in.readInt(),n=in.readInt();
                    if(n<1||n>5000)throw new IOException("raid model size");
                    float[] data=new float[n*12];for(int k=0;k<data.length;k++)data[k]=in.readFloat();
                    parts.add(new Part(group,colour,data));
                }
                all.add(List.copyOf(parts));
            }
            if(in.read()!=-1)throw new IOException("raid model trailing data");
            return List.copyOf(all);
        }catch(IOException e){throw new UncheckedIOException(e);}
    }
    static int led(float age){return Math.floorMod((int)Math.floor(age/7f),3);}
    static float ease(float x){x=Math.clamp(x,0f,1f);return x*x*(3-2*x);}
    static void draw(int model,float age,boolean hand,PoseStack pose,MultiBufferSource buffers,int light,int overlay){
        boolean active=age>=0;
        var out=buffers.getBuffer(RenderType.entityCutoutNoCull(WHITE));
        for(Part part:MESHES.get(model)){
            int group=part.group,colour=part.colour,lit=light;
            pose.pushPose();
            if(model==0){
                // Close the case in idle; open it and lift one separately exported game prop.
                if(group==1){
                    // Fit the fully closed lid to the .444-deep body before rotating about its back edge.
                    pose.translate(0,.135,-.222);pose.mulPose(Axis.XP.rotationDegrees(-136*(hand?ease(age/9f):1)));pose.translate(0,-.135,.222);
                    pose.translate(0,.0834,.1661);pose.scale(1,1,1.944f);
                    pose.translate(0,.084,-.219);pose.mulPose(Axis.XP.rotationDegrees(136));pose.translate(0,-.084,.219);
                }
                if(group==2&&active&&hand){float lift=ease((age-8)/8);float wiggle=(float)Math.sin(age*.23)*.018f*lift;
                    pose.translate(.20*lift,.15*lift+wiggle,-.035*lift);pose.mulPose(Axis.YP.rotationDegrees(12*lift));}
            }
            if(model==1){
                if(group>=10&&group<=14){
                    if(!active||Math.floorMod((int)(age/3)+group,5)==0)colour=0xff183c32;
                    else lit=LightTexture.FULL_BRIGHT;
                }
                if(group==15){if(active)lit=LightTexture.FULL_BRIGHT;else colour=0xff17382d;}
                if(group==3&&active)pose.translate(0,-.009f*(.5f+.5f*(float)Math.sin(age*.5)),0);
            }
            if(model==2&&group>=10){
                boolean on=active&&group-10==led(age);colour=on?0xff9bffb5:0xff28513c;
                if(on)lit=LightTexture.FULL_BRIGHT;
            }
            var p=pose.last();float[] v=part.triangles;
            // RenderType uses quads: the repeated last vertex forms a degenerate second triangle.
            for(int i=0;i<v.length;i+=12){
                for(int k=0;k<4;k++){
                    int j=i+Math.min(k,2)*3;
                    out.addVertex(p,v[j],v[j+1],v[j+2]).setColor(colour).setUv(.5f,.5f)
                        .setOverlay(overlay).setLight(lit).setNormal(p,v[i+9],v[i+10],v[i+11]);
                }
            }
            pose.popPose();
        }
    }
}
