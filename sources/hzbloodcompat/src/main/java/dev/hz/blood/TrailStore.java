package dev.hz.blood;

import java.util.*;

/** In-memory, server-world-scoped and bounded. Existing BetterBloodOverlay decals are untouched. */
final class TrailStore {
    static final int LIFETIME=20*120, FADE=20*12, GLOBAL_CAP=4096, CHUNK_CAP=160, MAX_BATCH=256;
    record Mark(long id,double x,double y,double z,float ux,float uz,float length,float width,int severity,long expires) {
        boolean valid(){
            double d=ux*ux+uz*uz;
            return id>0&&Double.isFinite(x)&&Double.isFinite(y)&&Double.isFinite(z)
                    &&Math.abs(x)<=30_000_000&&Math.abs(z)<=30_000_000&&Math.abs(y)<4096
                    &&Float.isFinite(ux)&&Float.isFinite(uz)&&d>=.97&&d<=1.03
                    &&Float.isFinite(length)&&Float.isFinite(width)
                    &&length>=.05f&&length<=.5f&&width>=.018f&&width<=.16f&&severity>=1&&severity<=3;
        }
        double d2(double px,double py,double pz){double dx=x-px,dy=y-py,dz=z-pz;return dx*dx+dy*dy+dz*dz;}
        long chunk(){return key(floorChunk(x),floorChunk(z));}
        double cornerX(int corner){double along=(corner<2?-1:1)*length*.5,side=(corner==0||corner==3?-1:1)*width*.5;return x+ux*along-uz*side;}
        double cornerZ(int corner){double along=(corner<2?-1:1)*length*.5,side=(corner==0||corner==3?-1:1)*width*.5;return z+uz*along+ux*side;}
    }
    private final LinkedHashMap<Long,Mark> all=new LinkedHashMap<>();
    private final Map<Long,LinkedHashMap<Long,Mark>> chunks=new HashMap<>();
    private long nextId=1;
    static int floorChunk(double value){return Math.floorDiv((int)Math.floor(value),16);}
    static long key(int x,int z){return ((long)x<<32)^(z&0xffffffffL);}
    long nextId(){return nextId++;}
    int size(){return all.size();}
    int countAt(int x,int z){var chunk=chunks.get(key(x,z));return chunk==null?0:chunk.size();}
    void add(Mark mark){
        if(!mark.valid()||all.containsKey(mark.id))return;
        while(all.size()>=GLOBAL_CAP)remove(all.firstEntry().getKey());
        var chunk=chunks.computeIfAbsent(mark.chunk(),k->new LinkedHashMap<>());
        while(chunk.size()>=CHUNK_CAP){long oldest=chunk.firstEntry().getKey();remove(oldest);}
        chunks.computeIfAbsent(mark.chunk(),k->new LinkedHashMap<>()).put(mark.id,mark);
        all.put(mark.id,mark);
    }
    private void remove(long id){
        Mark m=all.remove(id);if(m==null)return;
        var bucket=chunks.get(m.chunk());
        if(bucket!=null){bucket.remove(id);if(bucket.isEmpty())chunks.remove(m.chunk());}
    }
    void expire(long now){
        // Fixed lifetime and insertion-ordered timestamps on the server thread.
        while(!all.isEmpty()&&all.firstEntry().getValue().expires<=now)remove(all.firstEntry().getKey());
    }
    List<Mark> snapshot(double x,double y,double z,double radius,long now){
        int minX=floorChunk(x-radius),maxX=floorChunk(x+radius),minZ=floorChunk(z-radius),maxZ=floorChunk(z+radius);
        double radius2=radius*radius;
        // Bounded heap rather than allocate/sort every stain in a busy district.
        var cmp=Comparator.<Mark>comparingDouble(m->m.d2(x,y,z)).thenComparing(Comparator.comparingLong(Mark::id).reversed());
        var nearest=new PriorityQueue<Mark>(MAX_BATCH,cmp.reversed());
        for(int a=minX;a<=maxX;a++)for(int b=minZ;b<=maxZ;b++){
            var chunk=chunks.get(key(a,b));if(chunk==null)continue;
            for(Mark m:chunk.values()){
                if(m.expires<=now||m.d2(x,y,z)>radius2)continue;
                if(nearest.size()<MAX_BATCH)nearest.add(m);
                else if(cmp.compare(m,nearest.peek())<0){nearest.poll();nearest.add(m);}
            }
        }
        var result=new ArrayList<>(nearest);result.sort(cmp);return List.copyOf(result);
    }
}
