package dev.hz.undead;

public final class AcidSurfaceRulesTest {
    private static void check(boolean ok,String message){if(!ok)throw new AssertionError(message);}
    public static void main(String[] args){
        check(AcidSurface.acceptable(.125,true)&&AcidSurface.acceptable(.25,true)&&AcidSurface.acceptable(.375,true),"visible layers and cap");
        check(!AcidSurface.acceptable(.5,false)&&!AcidSurface.acceptable(1,true)&&!AcidSurface.acceptable(-1,true),"no wall or disconnected roof");
        check(AcidSurface.boundary(.91,1.22)==1.0&&AcidSurface.boundary(-.1,.2)==0,"split block boundaries including negative coords");
        check(AcidSurface.boundary(1.46,1.7)==1.5&&AcidSurface.boundary(1.5,1.7)==1.7,"split stair risers");
        for(double start=-4.99;start<4.99;start+=.013){
            double end=start+.32,at=start;int steps=0;
            while(at<end-1e-6){double next=AcidSurface.boundary(at,end);check(next>at&&next<=end,"positive bounded tile");at=next;steps++;}
            check(steps<=2,"bounded per-axis subdivision");
        }
        System.out.println("Acid snow surface/cell splitting rules passed");
    }
}
