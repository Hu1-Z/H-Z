"""Headless fixture for exact extracted HordeEgg.place/valid methods; no real game world."""
from pathlib import Path
import subprocess
import tempfile
root=Path(__file__).resolve().parents[1]/"src/main/java/dev/hz/undead"
source=(root/'HordeEgg.java').read_text()
body=source[source.index('    private boolean place('):source.index('    private static InteractionResult error(')]
body=body.replace('net.minecraft.world.entity.LivingEntity','LivingEntity')
mock=r'''package dev.hz.undead;
import java.util.*;
import java.util.function.Predicate;
record BlockPos(int x,int y,int z){
 int getX(){return x;}int getY(){return y;}int getZ(){return z;}
 BlockPos offset(int x,int y,int z){return new BlockPos(this.x+x,this.y+y,this.z+z);}
 static BlockPos containing(double x,double y,double z){return new BlockPos((int)Math.floor(x),(int)Math.floor(y),(int)Math.floor(z));}
}
record Vec3(double x,double y,double z){Vec3 add(double x,double y,double z){return new Vec3(this.x+x,this.y+y,this.z+z);}static Vec3 atCenterOf(BlockPos p){return new Vec3(p.x()+.5,p.y()+.5,p.z()+.5);}}
class AABB{
 double minX,minY,minZ,maxX,maxY,maxZ;
 AABB(double a,double b,double c,double d,double e,double f){minX=a;minY=b;minZ=c;maxX=d;maxY=e;maxZ=f;}
 AABB move(double x,double y,double z){return new AABB(minX+x,minY+y,minZ+z,maxX+x,maxY+y,maxZ+z);}
 AABB inflate(double n){return new AABB(minX-n,minY-n,minZ-n,maxX+n,maxY+n,maxZ+n);}
 boolean intersects(AABB b){return minX<b.maxX&&maxX>b.minX&&minY<b.maxY&&maxY>b.minY&&minZ<b.maxZ&&maxZ>b.minZ;}
}
class HitResult{enum Type{MISS,BLOCK}Type type;HitResult(Type t){type=t;}Type getType(){return type;}}
record ClipContext(Vec3 from,Vec3 to,Block block,Fluid fluid,Mob mob){enum Block{COLLIDER}enum Fluid{NONE}}
class Direction{enum Axis{Y}}
class Shape{double h;Shape(double h){this.h=h;}boolean isEmpty(){return h==0;}double max(Direction.Axis a){return h;}}
class State{double h;State(double h){this.h=h;}Shape getCollisionShape(ServerLevel l,BlockPos p){return new Shape(h);}}
class LivingEntity{boolean isAlive(){return true;}AABB box;}
class Mob extends LivingEntity{
 ServerLevel l;double w,h;Vec3 p;
 Mob(ServerLevel l,double w,double h){this.l=l;this.w=w;this.h=h;}
 void moveTo(double x,double y,double z,float a,float b){p=new Vec3(x,y,z);box=new AABB(x-w/2,y,z-w/2,x+w/2,y+h,z+w/2);}
 AABB getBoundingBox(){return box;}Vec3 position(){return p;}double getBbHeight(){return h;}
}
class ServerPlayer extends LivingEntity{float getYRot(){return 0;}}
class ServerLevel{
 Map<BlockPos,Double> solids=new HashMap<>();
 List<LivingEntity> entities=new ArrayList<>();
 List<AABB> water=new ArrayList<>();
 int loadedRadius=20,safeX=1000;
 boolean hasChunkAt(BlockPos p){return Math.abs(p.x())<=loadedRadius&&Math.abs(p.z())<=loadedRadius;}
 int getMinBuildHeight(){return -64;}int getMaxBuildHeight(){return 320;}
 State getBlockState(BlockPos p){if(!hasChunkAt(p))throw new AssertionError("unloaded block access");return new State(solids.getOrDefault(p,0.0));}
 ServerLevel getWorldBorder(){return this;}
 boolean isWithinBounds(AABB box){return true;}
 boolean noCollision(Mob m,AABB box){
  for(var v:solids.entrySet()){BlockPos p=v.getKey();if(box.intersects(new AABB(p.x(),p.y(),p.z(),p.x()+1,p.y()+v.getValue(),p.z()+1)))return false;}
  return true;
 }
 HitResult clip(ClipContext c){
   var a=c.from();var b=c.to();
   for(int i=0;i<=200;i++){double f=i/200.0;double x=a.x()+(b.x()-a.x())*f,y=a.y()+(b.y()-a.y())*f,z=a.z()+(b.z()-a.z())*f;
    var p=BlockPos.containing(x,y,z);if(y-p.y()<solids.getOrDefault(p,0.0))return new HitResult(HitResult.Type.BLOCK);}
   return new HitResult(HitResult.Type.MISS);
 }
 boolean containsAnyLiquid(AABB box){return water.stream().anyMatch(a->a.intersects(box));}
 List<LivingEntity> getEntities(Mob m,AABB b,Predicate<LivingEntity> predicate){return entities.stream().filter(e->e.box.intersects(b)&&predicate.test(e)).toList();}
 void floor(int r,double h){for(int x=-r;x<=r;x++)for(int z=-r;z<=r;z++)solids.put(new BlockPos(x,-1,z),h);}
}
class Sanctuary{
 static boolean inside(Mob m){return inside(m.l,BlockPos.containing(m.p.x(),m.p.y(),m.p.z()));}
 static boolean inside(ServerLevel l,BlockPos p){return p.x()>=l.safeX;}
 static boolean clear(ServerLevel l,Vec3 a,Vec3 b){return a.x()<l.safeX&&b.x()<l.safeX;}
}
class NightVision{
 static boolean loaded(ServerLevel l,Vec3 a,Vec3 b){return l.hasChunkAt(BlockPos.containing(a.x(),a.y(),a.z()))&&l.hasChunkAt(BlockPos.containing(b.x(),b.y(),b.z()));}
}
public class PlacementFixture {
 private final int horde;
 static final int[] HEIGHTS={0,-1,1,-2,2,-3};
 static final List<HordePlan.Offset> GROUP_OFFSETS=HordePlan.offsets(7),SINGLE_OFFSETS=HordePlan.offsets(1);
 PlacementFixture(int h){horde=h;}
''' + body + r'''
 static List<Mob> plan(ServerLevel level,int n){
   var f=new PlacementFixture(n);var player=new ServerPlayer();
   var result=new ArrayList<Mob>();
   for(String id:HordePlan.members(n)){
    double w=switch(id){case HordePlan.BRUTE->1.9;case HordePlan.SPITTER->1.35;case HordePlan.STALKER->.88;case HordePlan.CRAWLER->.85;default->.65;};
    double h=switch(id){case HordePlan.BRUTE->3.1;case HordePlan.STALKER->2.1;case HordePlan.CRAWLER->.65;default->2.15;};
    var mob=new Mob(level,w,h);
    if(!f.place(level,mob,new BlockPos(0,0,0),result,player))return List.of();
    result.add(mob);
   }
   for(int i=0;i<result.size();i++)if(!valid(level,result.get(i),new BlockPos(0,0,0),result.subList(0,i)))throw new AssertionError("final placement");
   return result;
 }
 static void need(boolean b,String s){if(!b)throw new AssertionError(s);System.out.println("PASS "+s);}
 public static void main(String[] args){
  int[] totals={1,5,7,10,12,14};
  for(double height:new double[]{1,.5,.125})for(int i=0;i<totals.length;i++){
    var l=new ServerLevel();l.floor(9,height);
    var result=plan(l,i);need(result.size()==totals[i],"recipe "+i+" floor height "+height);
  }
  var narrow=new ServerLevel();narrow.floor(0,1);need(plan(narrow,5).isEmpty(),"insufficient platform rejects entire group");
  var safe=new ServerLevel();safe.floor(9,1);safe.safeX=0;need(plan(safe,5).isEmpty(),"SAFE origin rejects entire group");
  var loaded=new ServerLevel();loaded.floor(9,1);loaded.loadedRadius=1;need(plan(loaded,5).isEmpty(),"unloaded surroundings fail without load");
  var water=new ServerLevel();water.floor(9,1);water.water.add(new AABB(-10,0,-10,10,6,10));need(plan(water,3).isEmpty(),"water rejects group");
  var blocked=new ServerLevel();blocked.floor(9,1);for(int x=-9;x<=9;x++)for(int z=-9;z<=9;z++)blocked.solids.put(new BlockPos(x,1,z),1.0);need(plan(blocked,5).isEmpty(),"low roof rejects spawning on roof");
  var wall=new ServerLevel();wall.floor(9,1);for(int y=0;y<5;y++)for(int z=-9;z<=9;z++)wall.solids.put(new BlockPos(1,y,z),1.0);
  var group=plan(wall,5);need(group.size()==14&&group.stream().allMatch(m->m.box.maxX<=1),"group stays on clicked side of wall");
  var sanctuary=new ServerLevel();sanctuary.floor(9,1);sanctuary.safeX=1;group=plan(sanctuary,5);
  need(group.size()==14&&group.stream().allMatch(m->m.box.maxX<=1),"group stays outside nearby SAFE");
  var occupied=new ServerLevel();occupied.floor(9,1);var human=new LivingEntity();human.box=new AABB(0,0,0,1,2,1);occupied.entities.add(human);
  group=plan(occupied,5);need(group.size()==14&&group.stream().noneMatch(m->m.box.intersects(human.box)),"group never overlaps existing living entity");
 }
}
'''
with tempfile.TemporaryDirectory(prefix="hz-horde-") as directory:
    out=Path(directory)
    (out/'PlacementFixture.java').write_text(mock)
    subprocess.run(['javac','-d',str(out),str(root/'HordePlan.java'),str(out/'PlacementFixture.java')],check=True)
    subprocess.run(['java','-cp',str(out),'dev.hz.undead.PlacementFixture'],check=True)
