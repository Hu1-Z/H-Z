package dev.hz.blood;

import java.util.ArrayList;
import java.util.List;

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
        new Profile(.82,.25,.052,178),
        new Profile(.59,.34,.083,215),
        new Profile(.46,.40,.122,242)
    };
    static Profile profile(int severity){return PROFILES[BleedPolicy.clamp(severity)];}
    record Stroke(Point center,double ux,double uz,double length,double width,int severity){}
    static final class Sampler {
        private Point last;
        private double remaining;
        private int severity;
        private int ordinal;
        Point previous(){return last;}
        void reset(){last=null;remaining=0;severity=0;}
        List<Stroke> step(Point now,int level,boolean eligible,boolean connected){
            level=BleedPolicy.clamp(level);
            if(!eligible||level==0||!now.finite()){reset();return List.of();}
            Profile p=profile(level);
            if(last==null||level!=severity||!connected){
                last=now;severity=level;remaining=p.spacing*.45;return List.of();
            }
            Point from=last;last=now;
            double distance=from.horizontal(now);
            if(distance>MAX_STEP||Math.abs(now.y-from.y)>MAX_RISE){
                remaining=p.spacing*.45;return List.of();
            }
            if(distance<.012)return List.of();
            double ux=(now.x-from.x)/distance,uz=(now.z-from.z)/distance;
            var result=new ArrayList<Stroke>(4);
            while(remaining<=distance+1e-8&&result.size()<MAX_STROKES_PER_TICK){
                Point center=from.lerp(now,Math.clamp(remaining/distance,0,1));
                // Small deterministic irregularity, not a series of identical straight lines.
                int n=ordinal++&3;
                double length=p.length*(.90+.035*n),width=p.width*(.90+.05*((n+1)&3));
                result.add(new Stroke(center,ux,uz,length,width,level));
                remaining+=p.spacing;
            }
            remaining=Math.max(.005,remaining-distance);
            return result;
        }
    }
    private TrailPath(){}
}
