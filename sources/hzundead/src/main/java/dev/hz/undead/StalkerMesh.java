package dev.hz.undead;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;
import static java.lang.Math.*;

/** Original tapered cross-sections, in model pixels. Bake once and reuse the rig's pose matrices. */
final class StalkerMesh {
    record Vertex(float x,float y,float z,float u,float v,float nx,float ny,float nz) {}
    private record V(double x,double y,double z) {
        V sub(V p){return new V(x-p.x,y-p.y,z-p.z);}
        V add(V p){return new V(x+p.x,y+p.y,z+p.z);}
        V mul(double k){return new V(x*k,y*k,z*k);}
        double dot(V p){return x*p.x+y*p.y+z*p.z;}
        V cross(V p){return new V(y*p.z-z*p.y,z*p.x-x*p.z,x*p.y-y*p.x);}
        double length(){return sqrt(dot(this));}
        V unit(){return mul(1/length());}
    }
    private static final int HIDE=0, SLATE=1, COAL=2, BONE=3, TALON=4, MOUTH=5, SINEW=6, RAG=7,
            SKULL=8, CRACK=9, TOOTH=10, VERTEBRA=11;
    static final Map<String,Vertex[]> PARTS=new StalkerMesh().bake();
    private final Map<String,ArrayList<Vertex>> parts=new LinkedHashMap<>();
    private ArrayList<Vertex> current;
    private void bone(String name) { current=parts.computeIfAbsent(name,k->new ArrayList<>()); }

    // Each ring is center xyz, width radius and depth radius. Mirror X once to match GeckoLib.
    private void loft(int material,int sides,double... rings) {
        int count=rings.length/5;
        if(rings.length%5!=0 || count<2)throw new IllegalArgumentException("Invalid section");
        V[] centers=new V[count];
        for(int i=0;i<count;i++)centers[i]=new V(-rings[5*i],rings[5*i+1],rings[5*i+2]);
        Vertex[] prev=null;
        V across=new V(1,0,0);
        for(int i=0;i<count;i++){
            int a=max(i-1,0),b=min(i+1,count-1);
            V tangent=centers[b].sub(centers[a]);
            double span=tangent.length();
            V axis=tangent.unit();
            if(abs(across.dot(axis))>.99)across=abs(axis.y)<.8 ? new V(0,1,0) : new V(0,0,1);
            across=across.sub(axis.mul(across.dot(axis))).unit();
            V deep=axis.cross(across);
            double w=rings[5*i+3],d=rings[5*i+4];
            Vertex[] next=new Vertex[sides+1];
            for(int k=0;k<=sides;k++){
                double angle=2*PI*k/sides,c=cos(angle),s=sin(angle);
                V pos=centers[i].add(across.mul(c*w)).add(deep.mul(s*d)).mul(1./16);
                double taper=(c*c*(rings[5*b+3]-rings[5*a+3])/w + s*s*(rings[5*b+4]-rings[5*a+4])/d)/span;
                V normal=across.mul(c/w).add(deep.mul(s/d)).sub(axis.mul(taper)).unit();
                float u=((material%4)*32+1+30f*k/sides)/128, v=((material/4)*32+1+30f*i/(count-1))/128;
                next[k]=new Vertex((float)pos.x,(float)pos.y,(float)pos.z,u,v,
                        (float)normal.x,(float)normal.y,(float)normal.z);
                if(prev!=null && k>0){
                    current.add(prev[k-1]);current.add(prev[k]);current.add(next[k]);current.add(next[k-1]);
                }
            }
            prev=next;
        }
    }
    private void shell(int m,double x,double y,double z,double w,double h,double d) {
        loft(m,8,x,y-h,z,.018,.018, x,y-.64*h,z,w*.76,d*.76, x,y,z,w,d,
                x,y+.64*h,z,w*.76,d*.76, x,y+h,z,.018,.018);
    }
    private void claw(int m,double x,double y,double z,double x2,double y2,double z2,double x3,double y3,double z3,double r) {
        loft(m,5,x,y,z,r,r, x2,y2,z2,r*.66,r*.72, x3,y3,z3,.019,.019);
    }
    private Map<String,Vertex[]> bake(){
        bone("hips");
        loft(RAG,10,0,11,0,.02,.02, 0,12.4,0,3.8,2.1, 0,14.4,.4,4.2,2.45,
                0,16.3,.5,2.5,1.8, 0,17,.4,.05,.05);
        bone("spine");
        loft(HIDE,12,0,14,.5,.5,.5, 0,16,.5,2.3,1.85, 0,18.3,.6,2.45,2,
                0,21,.2,4.1,3.05, 0,23.6,.1,5.1,3.25, 0,25.6,.4,4.6,2.7,
                0,27,.4,2.6,1.9, 0,27.7,0,.08,.08);
        loft(SINEW,6,0,17,-1.3,.4,.4, 0,21,-2.8,.7,.35, 0,24,-3,.4,.38, 0,25,-2,.14,.12);
        for(int i=0;i<6;i++) {
            double y=17+i*1.88,z=2.3+1.1*sin(i*.54);
            shell(VERTEBRA,0,y,z,.77,.91,.72);
            if(i>=2)claw(SLATE,0,y,z, 0,y+.87,z+1, 0,y+1.44,z+1.65,.53);
        }
        bone("neck");
        loft(SLATE,9,0,24,0,1.95,2, 0,26,-1.25,2.4,2.1, .34,27.75,-3.6,2.14,1.67, .5,29,-4,.32,.32);
        bone("head");
        loft(COAL,11,0,25.7,-5.7,.1,.1, -.21,27.4,-5.4,1.98,2.04,
                0,29.3,-4.95,3.02,3.25, .48,31.8,-4.3,2.72,2.6, .64,33.2,-4.2,1.52,1.38, .68,33.7,-4.1,.05,.05);
        shell(CRACK,0,29,-7.59,1.38,2.99,.77);
        for(int s:new int[]{-1,1}){
            double tilt=s<0?.35:-.3;
            loft(SKULL,8,s*.8,26.8+tilt,-7.6,.11,.08, s*1.21,27.8+tilt,-7.51,.91,.71,
                    s*1.69,29.7+tilt,-7.2,1.37,1.54, s*1.47+.28,31.8+tilt,-6.59,1.35,1.8,
                    s*.91+.5,33.16+tilt,-5.2,.96,1.32, .62,33.64+tilt,-4.52,.04,.05);
            claw(BONE,s*2.35,29,-6.27, s*2.14,27.4,-6.95, s*1.78,25.16,-7.8,.67);
            for(int i=0;i<3;i++)claw(TOOTH,s*(.42+.4*i),27.66,-7.52,
                    s*(.4+.42*i),26.91,-7.81, s*(.35+.44*i),26.3-.26*i,-7.66,.25);
        }
        bone("jaw");
        loft(MOUTH,8,0,24.7,-6.81,.12,.17, 0,25.28,-6.26,1.44,1.35,
                0,26.2,-5.8,1.83,1.99, 0,27.6,-4.67,.88,1.13);
        for(int s:new int[]{-1,1}){
            claw(TALON,s*1.18,25.72,-6.66, s*1.04,25.22,-7.89, s*.6,26.64,-8.32,.42);
        }
        for(int s:new int[]{-1,1}){
            limb(s);
        }
        var result=new LinkedHashMap<String,Vertex[]>();
        parts.forEach((key,list)->result.put(key,list.toArray(Vertex[]::new)));
        return Map.copyOf(result);
    }
    private void limb(int s){
        String side=s>0?"l":"r";
        bone("spine");
        for(int i=0;i<4;i++) {
            double y=18.45+1.72*i, w=2.85+.61*i;
            loft(BONE,5,s*.51,y+1.5,2.15,.42,.49, s*(w-.61),y+1.54,2.28,.51,.51,
                    s*w,y+1,.05,.44,.47, s*(w-.44),y,-1.93,.36,.33,
                    s*1.53,y-.35,-2.82,.24,.31, s*.77,y-.5,-2.92,.025,.035);
        }
        claw(VERTEBRA,s*2.3,25.35,1.7,s*4.3,28.42,2.34,s*5.58,29.3,2.11,.94);
        bone("hips");
        for(int i=0;i<3;i++)claw(RAG,s*(1.9+i*.83),14.33,1.1,s*(2.5+i*.82),11.35,1.8,s*(2.9+i*.85),9.6+i*.94,2.2,.82);
        bone("arm_"+side);
        shell(SLATE,s*5.63,24.62,.21,2.54,2.41,2.72);
        loft(HIDE,8,s*5.61,25.4,0,1.2,1.13, s*6.37,23,-.27,1.98,2.22, s*6.91,20.44,.05,1.53,1.63,
                s*6.96,17,.06,1.04,1.12, s*7,16,.08,.21,.23);
        claw(VERTEBRA,s*7.37,23.56,.25, s*7.99,22.72,.1, s*8.15,20.41,.2,.6);
        bone("fore_"+side);
        shell(COAL,s*6.95,17.1,0,1.45,1.39,1.36);
        loft(SLATE,8,s*6.95,17.5,0,.56,.63, s*7.37,15.87,.11,1.55,1.73, s*7.53,14,-.27,1.28,1.52,
                s*7.02,10.02,-.8,.98,.92, s*7,9.3,-.87,.17,.27);
        loft(VERTEBRA,5,s*7.3,16.52,-1.03,.22,.33, s*7.7,14.94,-1.68,.37,.31,
                s*7.33,10.46,-1.62,.24,.24);
        claw(COAL,s*7,16.8,.65,s*7.6,17.7,1.74,s*8.54,18.42,2.94,.69);
        bone("hand_"+side);
        loft(COAL,8,s*7,10.63,-.72,.85,.67,s*7,9.41,-1.12,1.44,.98,s*7,8.07,-1.56,1.98,1.09,
                s*7,7.53,-1.72,1.71,.66);
        for(int f=-1;f<=1;f++){
            double x=s*(7+1.18*f), y=4.2+abs(f)*.91;
            loft(TALON,5,x,8.4,-1.45,.49,.59, x+s*f*.44,6.21,-1.84,.49,.45,
                    x+s*f*.61,y,-2.75,.39,.42, x+s*f*.51,y-.94,-3.83,.26,.28,
                    x+s*f*.39,y+.4,-4.45,.02,.02);
        }
        claw(TALON,s*5.85,9,-1.34,s*4.77,7.21,-2.22,s*4.97,6.93,-3.74,.56);
        bone("leg_"+side);
        loft(RAG,8,s*2,15,.16,.41,.42,s*2.5,13.3,.14,1.97,2.23,s*2.8,10.98,-.33,1.74,2.11,
                s*2.67,7.04,-.17,1.24,1.43,s*2.65,6.6,-.19,.62,.56);
        shell(VERTEBRA,s*2.65,7.39,-1.37,1.04,1.38,.67);
        bone("shin_"+side);
        loft(HIDE,8,s*2.6,7.56,-.1,.91,1.12,s*2.7,5.42,.59,1.47,1.63,s*2.7,2.25,.84,.96,1.01,
                s*2.7,1.08,.22,1.16,1.21);
        claw(BONE,s*2.86,6.2,-.89,s*2.93,4.9,-1.03,s*2.76,1.47,-.58,.35);
        bone("foot_"+side);
        loft(COAL,8,s*2.7,1,.6,1.33,.96,s*2.7,1.1,-.72,1.8,1,s*2.7,.86,-2.41,1.71,.72);
        for(int i=-1;i<=1;i++)claw(TALON,s*2.7+i,1.1,-2,s*2.7+1.19*i,.76,-3.38,s*2.7+1.33*i,.14,-4.44+.44*abs(i),.55);
    }
}
