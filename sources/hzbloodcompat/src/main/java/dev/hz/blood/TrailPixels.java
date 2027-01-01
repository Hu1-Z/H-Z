package dev.hz.blood;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.SplittableRandom;

/** Original block-aligned 1/16-cell streaks. No copied textures, no interpolation. */
final class TrailPixels {
    static final double CELL=1.0/16;
    record Pixel(int x,int z,int rgb,int alpha){
        double centerX(){return (x+.5)*CELL;}
        double centerZ(){return (z+.5)*CELL;}
    }
    static List<Pixel> cells(TrailStore.Mark m){
        var rand=new SplittableRandom(m.id()*0x9e3779b97f4a7c15L);
        var out=new LinkedHashMap<Long,Pixel>();
        int n=Math.max(1,(int)Math.round(m.length()/CELL));
        for(int i=0;i<n;i++){
            if(i>0&&i<n-1&&rand.nextInt(6)==0)continue;
            double along=(i+.5)/n*m.length()-m.length()/2;
            double side=(rand.nextDouble()-.5)*m.width()*.55;
            pixel(out,m,along,side,rand);
            // Heavy bleeding adds a second square, often not an uninterrupted line.
            if(m.severity()>1&&rand.nextDouble()<(m.severity()==3?.64:.36))
                pixel(out,m,along,side+(rand.nextBoolean()?CELL:-CELL),rand);
        }
        if(out.isEmpty())pixel(out,m,0,0,rand);
        return List.copyOf(out.values());
    }
    private static void pixel(LinkedHashMap<Long,Pixel> out,TrailStore.Mark m,double along,double side,SplittableRandom r){
        int x=(int)Math.floor((m.x()+m.ux()*along-m.uz()*side)/CELL);
        int z=(int)Math.floor((m.z()+m.uz()*along+m.ux()*side)/CELL);
        if(out.size()>=12)return;
        int[] palette={0x7d1016,0x96151a,0xb21a20,0x701014};
        int[] alpha={150,184,210,235};
        long key=((long)x<<32)^(z&0xffffffffL);
        out.putIfAbsent(key,new Pixel(x,z,palette[r.nextInt(palette.length)],alpha[r.nextInt(alpha.length)]));
    }
    private TrailPixels(){}
}
