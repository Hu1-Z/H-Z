package dev.hz.cloth;

import com.mojang.blaze3d.vertex.VertexConsumer;
import com.raiiiden.packengine.client.armor.ArmorBonePose;
import com.raiiiden.packengine.client.armor.ArmorRenderHook;
import com.raiiiden.packengine.pack.definition.ArmorDefinition;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.joml.Vector3f;
import org.joml.Vector4f;

import java.io.DataInputStream;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/** Original triangulated R15 mesh bound to PackEngine's animated humanoid pose; no visual simplification. */
final class R15Renderer implements ArmorRenderHook {
    private static final String[] BONES={"armorHead","armorBody","armorRightArm","armorLeftArm","armorRightLeg","armorLeftLeg","armorRightBoot","armorLeftBoot"};
    private static final Set<String> TRACKED=Set.of(BONES);
    private final Map<String,Mesh> cache=new HashMap<>();
    private record Section(int bone,float[] triangles){}
    private record Mesh(Section[] sections){}
    @Override public Set<String> trackedBones(ArmorDefinition def){return HZCloth.ID.equals(def.namespace())?TRACKED:Set.of();}
    private Mesh load(String key) {
        return cache.computeIfAbsent(key,k->{
            try(var source=R15Renderer.class.getResourceAsStream("/assets/hzcloth/mesh/"+k+".hcm")) {
                if(source==null)throw new IOException("Missing mesh "+k);
                try(var in=new DataInputStream(source)) {
                    if(in.readInt()!=0x48434d31)throw new IOException("Incorrect asset magic");
                    int count=in.readUnsignedByte();if(count<1||count>8)throw new IOException("Invalid sections");
                    Section[] sections=new Section[count];
                    for(int i=0;i<count;i++) {
                        int bone=in.readUnsignedByte(),tri=in.readInt();
                        if(bone>=BONES.length||tri<1||tri>100000)throw new IOException("Invalid mesh bounds");
                        float[] data=new float[tri*24];for(int j=0;j<data.length;j++)data[j]=in.readFloat();
                        sections[i]=new Section(bone,data);
                    }
                    if(in.read()!=-1)throw new IOException("Trailing mesh data");
                    return new Mesh(sections);
                }
            }catch(IOException ex){throw new IllegalStateException("HZCloth R15: "+k,ex);}
        });
    }
    static String variant(String key,LivingEntity entity){
        if(entity!=null && Catalog.PANTS.contains(key)) {
            String shoes=HZCloth.key(entity.getItemBySlot(EquipmentSlot.FEET));
            if(Catalog.SHOES.contains(shoes))return key+"__"+shoes;
        }
        if(entity!=null && Catalog.SHOES.contains(key)) {
            String pants=HZCloth.key(entity.getItemBySlot(EquipmentSlot.LEGS));
            if(Catalog.PANTS.contains(pants))return key+"__"+pants;
        }
        return key;
    }
    @Override public void afterRender(ArmorDefinition def,ItemStack stack,LivingEntity entity,Map<String,ArmorBonePose> poses,MultiBufferSource buffers,int light){
        if(!HZCloth.ID.equals(def.namespace()))return;
        Mesh mesh=load(variant(def.id(),entity));
        VertexConsumer consumer=ItemRenderer.getArmorFoilBuffer(buffers,RenderType.armorCutoutNoCull(def.texture()),stack.hasFoil());
        Vector4f p=new Vector4f();Vector3f n=new Vector3f();
        for(Section section:mesh.sections) {
            ArmorBonePose pose=poses.get(BONES[section.bone]);
            if(pose==null)continue; // PackEngine excluded this body part for the current pass.
            float[] data=section.triangles;
            for(int t=0;t<data.length;t+=24)for(int v=0;v<4;v++) {
                int i=t+Math.min(v,2)*8; // Degenerate fourth vertex for the armor QUADS buffer.
                pose.pose().transform(data[i],data[i+1],data[i+2],1,p);
                pose.normal().transform(data[i+3],data[i+4],data[i+5],n);
                consumer.addVertex(p.x,p.y,p.z,-1,data[i+6],data[i+7],OverlayTexture.NO_OVERLAY,light,n.x,n.y,n.z);
            }
        }
    }
}
