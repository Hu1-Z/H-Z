package dev.hz.blood;

import java.util.ArrayDeque;
import java.util.LinkedHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;

/** Small, bounded batch of ground-facing decals; never enters BetterBloodOverlay's particle list. */
@EventBusSubscriber(modid="hzbloodcompat",value=Dist.CLIENT)
public final class TrailClient {
    private static final ResourceLocation ATLAS=ResourceLocation.fromNamespaceAndPath("hzbloodcompat","textures/trail/streak.png");
    private static final int CAP=2048, VALIDATIONS=48, RENDER_CAP=768;
    private static final double RANGE=64;
    private static ClientLevel world;
    private static final LinkedHashMap<Long,Entry> marks=new LinkedHashMap<>();
    private static final ArrayDeque<Long> queue=new ArrayDeque<>();
    private static final class Entry {
        final TrailStore.Mark mark;
        final long expires;
        boolean supported;
        Entry(TrailStore.Mark mark,long expires){this.mark=mark;this.expires=expires;}
    }
    static {TrailNetwork.client=TrailClient::receive;}
    private static void reset(ClientLevel level){
        if(level!=world){world=level;marks.clear();queue.clear();}
    }
    private static void receive(TrailNetwork.Batch batch){
        var level=Minecraft.getInstance().level;
        reset(level);
        if(level==null||!level.dimension().location().equals(batch.dimension()))return;
        long now=level.getGameTime();
        // Snapshots arrive closest-first. Reverse insertion so the closest fresh marks survive eviction.
        for(int i=batch.marks().size()-1;i>=0;i--){
            var m=batch.marks().get(i);
            long ttl=m.expires()-batch.issued();
            if(ttl<=0||ttl>TrailStore.LIFETIME||marks.containsKey(m.id()))continue;
            while(marks.size()>=CAP){long id=marks.firstEntry().getKey();marks.remove(id);queue.remove(id);}
            marks.put(m.id(),new Entry(m,now+ttl));queue.addFirst(m.id());
        }
    }
    @SubscribeEvent public static void tick(ClientTickEvent.Post e){
        var mc=Minecraft.getInstance();var level=mc.level;reset(level);
        if(level==null||mc.player==null)return;
        long now=level.getGameTime();
        marks.values().removeIf(x->x.expires<=now);
        queue.removeIf(id->!marks.containsKey(id));
        int budget=Math.min(VALIDATIONS,queue.size());
        for(int i=0;i<budget;i++){
            long id=queue.removeFirst();var x=marks.get(id);if(x==null)continue;
            var m=x.mark;
            x.supported=m.d2(mc.player.getX(),mc.player.getY(),mc.player.getZ())<=(RANGE+8)*(RANGE+8)
                    &&TrailSurface.supported(level,m);
            queue.addLast(id);
        }
    }
    @SubscribeEvent public static void render(RenderLevelStageEvent e){
        if(e.getStage()!=RenderLevelStageEvent.Stage.AFTER_PARTICLES||marks.isEmpty())return;
        var mc=Minecraft.getInstance();var level=mc.level;
        if(level==null||level!=world)return;
        var cam=e.getCamera().getPosition();
        var buffers=mc.renderBuffers().bufferSource();var type=RenderType.entityTranslucent(ATLAS);
        var out=buffers.getBuffer(type);var pose=e.getPoseStack().last();
        long now=level.getGameTime();int drawn=0;
        for(var x:marks.reversed().values()){
            var m=x.mark;
            if(!x.supported||x.expires<=now||m.d2(cam.x,cam.y,cam.z)>RANGE*RANGE)continue;
            var pos=BlockPos.containing(m.x(),m.y()+.02,m.z());
            if(!level.hasChunkAt(pos))continue;
            // Do not display a floating mark after its full-block support disappeared.
            if(level.getBlockState(pos).isAir()&&level.getBlockState(pos.below()).isAir()
                    &&level.getBlockState(pos.below(2)).isAir())continue;
            int light=LevelRenderer.getLightColor(level,pos);
            int alpha=(int)(TrailPath.profile(m.severity()).opacity()*Math.min(1,(double)(x.expires-now)/TrailStore.FADE));
            float y=(float)(m.y()-cam.y+.012+(m.id()&7)*.0004);
            for(int i=0;i<4;i++){
                float u=i<2?0:1,v=i==0||i==3?0:1;
                if((m.id()&1)==0)u=1-u;
                out.addVertex(pose,(float)(m.cornerX(i)-cam.x),y,(float)(m.cornerZ(i)-cam.z))
                        .setColor(255,255,255,alpha).setUv(u,v).setOverlay(OverlayTexture.NO_OVERLAY)
                        .setLight(light).setNormal(pose,0,1,0);
            }
            if(++drawn>=RENDER_CAP)break;
        }
        buffers.endBatch(type);
    }
    private TrailClient(){}
}
