package dev.hz.undead;
import java.io.*;
import java.util.zip.GZIPInputStream;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import com.mojang.blaze3d.vertex.PoseStack;

/** Sampled original Blender viewmodel motions, not a reconstruction of another game's sequence. */
final class RaidMotion{
    private static final float[][][] CLIPS=new float[4][][];
    private static final byte[][] FLAGS=new byte[4][];
    static{
        load(0);load(1);
    }
    private static void load(int model){
        try(var raw=RaidMotion.class.getResourceAsStream("/assets/hzundead/raid/motion_"+model+".bin.gz");
            var in=new DataInputStream(new BufferedInputStream(new GZIPInputStream(java.util.Objects.requireNonNull(raw))))){
            if(in.readInt()!=0x485a4d4f||in.readInt()!=1)throw new IOException("Motion header");
            int clips=in.readInt();if(clips<1||clips>4)throw new IOException("Motion count");
            for(int j=0;j<clips;j++){
                int id=in.readInt(),n=in.readInt();if(id<0||id>=CLIPS.length||n<1||n>250)throw new IOException("Motion clip");
                byte[] flags=new byte[n];float[][] frames=new float[n][28];
                for(int i=0;i<n;i++){flags[i]=in.readByte();for(int k=0;k<28;k++){frames[i][k]=in.readFloat();if(!Float.isFinite(frames[i][k]))throw new IOException("Bad motion");}}
                CLIPS[id]=frames;FLAGS[id]=flags;
            }
            if(in.read()!=-1)throw new IOException("Trailing motion data");
        }catch(IOException e){throw new UncheckedIOException(e);}
    }
    record Frame(float[] f,int ring){
        void model(PoseStack pose,int i){
            pose.translate(f[i],f[i+1],f[i+2]);
            pose.mulPose(new Quaternionf(f[i+3],f[i+4],f[i+5],f[i+6]).normalize());
            pose.scale(f[i+7],f[i+7],f[i+7]);
        }
        Vector3f elbow(int i){return new Vector3f(f[i],f[i+1],f[i+2]);}
        Vector3f hand(int i){return new Vector3f(f[i+3],f[i+4],f[i+5]);}
    }
    static Frame frame(int clip,float age){
        float[][] frames=CLIPS[clip];float t=Math.clamp(age,0,frames.length-1);
        int a=(int)t,b=Math.min(a+1,frames.length-1);float w=t-a;
        float[] f=new float[28];for(int i=0;i<f.length;i++)f[i]=frames[a][i]*(1-w)+frames[b][i]*w;
        // Interpolate rotations as quaternions, avoiding sign flips.
        for(int i:new int[]{3,11}){
            Quaternionf q=new Quaternionf(frames[a][i],frames[a][i+1],frames[a][i+2],frames[a][i+3])
                .slerp(new Quaternionf(frames[b][i],frames[b][i+1],frames[b][i+2],frames[b][i+3]),w).normalize();
            f[i]=q.x;f[i+1]=q.y;f[i+2]=q.z;f[i+3]=q.w;
        }
        return new Frame(f,FLAGS[clip][a]);
    }
}
