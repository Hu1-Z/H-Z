package dev.hz.blood;

import java.util.ArrayList;
import java.util.List;

public final class TrailRulesTest {
    private static void require(boolean value,String message){if(!value)throw new AssertionError(message);}
    private static TrailPath.Point p(double x){return new TrailPath.Point(x,64,0);}
    private static List<TrailPath.Stroke> walk(int severity,double stride,int steps){
        var s=new TrailPath.Sampler();var r=new ArrayList<TrailPath.Stroke>();
        s.step(p(0),severity,true,false);
        for(int i=1;i<=steps;i++)r.addAll(s.step(p(i*stride),severity,true,true));
        return r;
    }
    private static TrailStore.Mark mark(long id,double x,double z,long expires){
        return new TrailStore.Mark(id,x,64,z,1,0,.25f,.052f,1,expires);
    }
    public static void main(String[] args){
        var a=walk(1,.1,100);var b=walk(2,.1,100);var c=walk(3,.1,100);
        require(!a.isEmpty()&&a.size()<b.size()&&b.size()<c.size(),"progressive density");
        require(a.getFirst().width()<b.getFirst().width()&&b.getFirst().width()<c.getFirst().width(),"progressive width");
        require(TrailPath.profile(1).opacity()<TrailPath.profile(2).opacity()&&TrailPath.profile(2).opacity()<TrailPath.profile(3).opacity(),"opacity");
        var fast=walk(2,.5,20);
        require(b.size()==fast.size(),"speed independent spacing");
        for(int i=0;i<b.size();i++)require(Math.abs(b.get(i).center().x()-fast.get(i).center().x())<1e-6,"distance integration");
        require(walk(0,.1,100).isEmpty(),"no bleeding");
        double min=100,max=0;
        for(int i=1;i<b.size();i++){
            double gap=b.get(i).center().x()-b.get(i-1).center().x();min=Math.min(min,gap);max=Math.max(max,gap);
        }
        require(max-min>.22,"nonuniform gaps");
        var grid=TrailPixels.cells(new TrailStore.Mark(9,1.015,64,-.07,.70710677f,.70710677f,.30f,.13f,3,100));
        require(!grid.isEmpty()&&grid.size()<=12&&grid.equals(TrailPixels.cells(new TrailStore.Mark(9,1.015,64,-.07,.70710677f,.70710677f,.30f,.13f,3,100))),"stable bounded pixel pattern");
        require(grid.stream().allMatch(pix->Math.abs(pix.centerX()*16-Math.floor(pix.centerX()*16)-.5)<1e-8&&Math.abs(pix.centerZ()*16-Math.floor(pix.centerZ()*16)-.5)<1e-8),"actual block pixel grid");

        var s=new TrailPath.Sampler();s.step(p(0),3,true,false);
        for(int i=0;i<100;i++)require(s.step(p(0),3,true,true).isEmpty(),"stationary");
        require(s.step(p(1),3,false,true).isEmpty(),"ineligible");
        require(s.previous()==null&&s.step(p(2),3,true,true).isEmpty(),"reset");
        require(s.step(p(100),3,true,true).isEmpty(),"teleport");
        require(s.step(p(100.5),3,true,false).isEmpty(),"blocked segment");
        require(s.step(p(102.9),3,true,true).size()<=TrailPath.MAX_STROKES_PER_TICK,"bounded segment");
        require(s.step(new TrailPath.Point(103,67,0),3,true,true).isEmpty(),"vertical discontinuity");
        var m=mark(1,-.01,-16.01,100);
        require(m.valid()&&m.cornerX(0)<m.x()&&m.cornerX(2)>m.x()&&m.cornerZ(1)>m.z(),"floor quad");
        require(TrailStore.floorChunk(-.01)==-1&&TrailStore.floorChunk(-16.01)==-2,"negative chunks");
        require(!mark(0,0,0,100).valid()&&!mark(2,Double.NaN,0,100).valid(),"invalid payload");
        var store=new TrailStore();
        for(int i=0;i<500;i++)store.add(mark(store.nextId(),.01,0,100));
        require(store.size()==TrailStore.CHUNK_CAP&&store.countAt(0,0)==TrailStore.CHUNK_CAP,"per-chunk cap");
        for(int i=0;i<5000;i++)store.add(mark(store.nextId(),i*16,0,100));
        require(store.size()==TrailStore.GLOBAL_CAP,"world cap");
        var near=new TrailStore();
        for(int i=0;i<1000;i++)near.add(mark(near.nextId(),(i%32)*2,(i/32)*2,200));
        var selected=near.snapshot(20,64,20,56,100);
        require(selected.size()==TrailStore.MAX_BATCH,"snapshot size");
        for(int i=1;i<selected.size();i++)require(selected.get(i-1).d2(20,64,20)<=selected.get(i).d2(20,64,20),"nearest first");
        require(near.snapshot(20,64,20,56,200).isEmpty(),"expired not transmitted");
        near.expire(200);
        require(near.size()==0,"expiration");
        System.out.println("Ground trail rules: PASS");
    }
}
