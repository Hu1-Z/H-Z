package dev.hz.blood;

import java.util.ArrayList;
import java.util.List;
import java.util.SplittableRandom;

/** Distance-based, independent of the existing drip clock, volume and flight list. */
final class TrailPath {
    static final double MAX_STEP=2.4, MAX_RISE=1.05;
    static final int MAX_STROKES_PER_TICK=8;
    record Point(double x,double y,double z){
        boolean finite(){return Double.isFinite(x)&&Double.isFinite(y)&&Double.isFinite(z);}
        double horizontal(Point b){return Math.hypot(x-b.x,z-b.z);}
        Point lerp(Point b,double t){return new Point(x+(b.x-x)*t,y+(b.y-y)*t,z+(b.z-z)*t);}
    }
    record Profile(double spacing,double length,double width,int opacity){}
    private static final Profile[] PROFILES={
        new Profile(1,0,0,0),
        new Profile(.82,.135,.066,178),
        new Profile(.59,.215,.092,215),
        new Profile(.46,.29,.125,242)
    };
    static Profile profile(int severity){return PROFILES[BleedPolicy.clamp(severity)];}
    record Stroke(Point center,double ux,double uz,double length,double width,int severity){}
    static final class Sampler {
        private Point last;
        private double remaining;
        private int severity;
        private final SplittableRandom random;
        Sampler(){this(0x485aL);}
        Sampler(long seed){random=new SplittableRandom(seed);}
        private double gap(Profile p){
            // Stop-and-start splatter, with occasional wider gaps. Distance, not wall clock.
            return p.spacing*(.43+random.nextDouble()*1.14+(random.nextInt(8)==0?.45:0));
        }
        Point previous(){return last;}
        void reset(){last=null;remaining=0;severity=0;}
        List<Stroke> step(Point now,int level,boolean eligible,boolean connected){
            level=BleedPolicy.clamp(level);
            if(!eligible||level==0||!now.finite()){reset();return List.of();}
            Profile p=profile(level);
            if(last==null||level!=severity||!connected){
                last=now;severity=level;remaining=gap(p)*.45;return List.of();
            }
            Point from=last;last=now;
            double distance=from.horizontal(now);
            if(distance>MAX_STEP||Math.abs(now.y-from.y)>MAX_RISE){
                remaining=gap(p)*.45;return List.of();
            }
            if(distance<1e-6)return List.of();
            double ux=(now.x-from.x)/distance,uz=(now.z-from.z)/distance;
            var result=new ArrayList<Stroke>(4);
            while(remaining<=distance+1e-8&&result.size()<MAX_STROKES_PER_TICK){
                Point center=from.lerp(now,Math.clamp(remaining/distance,0,1));
                // Different lengths, widths and slight left/right scatter, including isolated pixels.
                double length=Math.max(.065,p.length*(.50+random.nextDouble()*.95));
                double width=Math.max(.063,p.width*(.77+random.nextDouble()*.40));
                double lateral=(random.nextDouble()-.5)*.13;
                center=new Point(center.x-uz*lateral,center.y,center.z+ux*lateral);
                result.add(new Stroke(center,ux,uz,length,width,level));
                remaining+=gap(p);
            }
            remaining=result.size()==MAX_STROKES_PER_TICK&&remaining<=distance?gap(p):Math.max(0,remaining-distance);
            return result;
        }
    }
    private TrailPath(){}
}
