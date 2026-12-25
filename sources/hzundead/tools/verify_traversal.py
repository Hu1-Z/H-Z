"""Exercise actual traversal goal source in a deterministic geometry/drag fixture.
This is a headless regression model, not a Minecraft integration test.
"""
import pathlib
import subprocess
import tempfile

ROOT = pathlib.Path(__file__).resolve().parents[1]
SRC = ROOT / "src/main/java/dev/hz/undead"
HEAD = r'''package dev.hz.undead;
import java.util.*;
class Vec3 {
 final double x,y,z;
 Vec3(double x,double y,double z){this.x=x;this.y=y;this.z=z;}
 Vec3 add(double x,double y,double z){return new Vec3(this.x+x,this.y+y,this.z+z);}
 Vec3 add(Vec3 v){return add(v.x,v.y,v.z);}
 Vec3 subtract(Vec3 v){return add(-v.x,-v.y,-v.z);}
 double dot(Vec3 v){return x*v.x+y*v.y+z*v.z;}
 double distanceToSqr(Vec3 v){return subtract(v).lengthSqr();}
 Vec3 multiply(double a,double b,double c){return new Vec3(x*a,y*b,z*c);}
 Vec3 scale(double k){return multiply(k,k,k);}
 double lengthSqr(){return dot(this);}
 double horizontalDistance(){return Math.hypot(x,z);}
 double distanceTo(Vec3 v){return subtract(v).length();}
 Vec3 lerp(Vec3 v,double t){return add(v.subtract(this).scale(t));}
 double length(){return Math.sqrt(lengthSqr());}
 Vec3 normalize(){return length()<1e-9?new Vec3(0,0,0):scale(1/length());}
 static final Vec3 ZERO=new Vec3(0,0,0);
 static Vec3 directionFromRotation(double a,double j){return new Vec3(-Math.sin(Math.toRadians(j)),0,Math.cos(Math.toRadians(j)));}
}
class AABB {
 double minX,minY,minZ,maxX,maxY,maxZ;
 AABB(double a,double b,double c,double d,double e,double f){minX=a;minY=b;minZ=c;maxX=d;maxY=e;maxZ=f;}
 AABB move(double a,double b,double c){return new AABB(minX+a,minY+b,minZ+c,maxX+a,maxY+b,maxZ+c);}
 AABB move(Vec3 d){return move(d.x,d.y,d.z);}
 AABB deflate(double r){return new AABB(minX+r,minY+r,minZ+r,maxX-r,maxY-r,maxZ-r);}
 AABB expandTowards(Vec3 d){return new AABB(minX+Math.min(0,d.x),minY+Math.min(0,d.y),minZ+Math.min(0,d.z),maxX+Math.max(0,d.x),maxY+Math.max(0,d.y),maxZ+Math.max(0,d.z));}
 boolean overlaps(AABB b){return minX<b.maxX && maxX>b.minX && minY<b.maxY && maxY>b.minY && minZ<b.maxZ && maxZ>b.minZ;}
}

class Level{
 static final String OVERWORLD="overworld";
 long time;
 ArrayList<AABB>walls=new ArrayList<>();boolean loaded=true;
 Level(){walls.add(new AABB(-30,-1,-30,30,0,30));}
 long getGameTime(){return time;} Level getWorldBorder(){return this;}
 boolean isWithinBounds(AABB b){return true;} boolean containsAnyLiquid(AABB b){return false;}
 List<AABB>getBlockCollisions(Mob s,AABB box){return walls.stream().filter(b->b.overlaps(box)).toList();}
 HitResult clip(ClipContext c){
  double y=Double.NEGATIVE_INFINITY;
  for(var w:walls)if(c.start.x>=w.minX&&c.start.x<=w.maxX&&c.start.z>=w.minZ&&c.start.z<=w.maxZ&&w.maxY<=c.start.y&&w.maxY>=c.end.y)y=Math.max(y,w.maxY);
  return new HitResult(new Vec3(c.start.x,y,c.start.z),y==Double.NEGATIVE_INFINITY?HitResult.Type.MISS:HitResult.Type.BLOCK);
 }
}
class ServerLevel extends Level{String dimension(){return OVERWORLD;}}
class HitResult{enum Type{BLOCK,MISS}Vec3 p;Type t;HitResult(Vec3 p,Type t){this.p=p;this.t=t;}Type getType(){return t;}Vec3 getLocation(){return p;}}
class ClipContext{enum Block{COLLIDER}enum Fluid{NONE}Vec3 start,end;ClipContext(Vec3 a,Vec3 b,Block k,Fluid f,Mob m){start=a;end=b;}}
class NightVision{static boolean loaded(Level w,Vec3 a,Vec3 b){return w.loaded;} static boolean applicable(Mob m){return true;}}
class Sanctuary{static boolean inside(Mob m){return false;}static boolean clear(Level l,Vec3 a,Vec3 b){return true;}}
class Clinch{static boolean busy(Mob m){return false;}}
class SiegeGoal{static Vec3 intent(NightThreat.Brain b,long now){return b.aim;}}
class NightThreat{
 static class Context{Map<Integer,Brain> brains=new HashMap<>();Siege siege=new Siege();}
 static class Brain{Mob mob;Context context;Vec3 aim;Brain(Mob m,Vec3 aim){mob=m;this.aim=aim;context=new Context();context.brains.put(1,this);}}
}
class Siege{boolean traverse(long t){return true;}}
abstract class Goal{
 enum Flag{MOVE,LOOK,JUMP}void setFlags(EnumSet<Flag> f){}
 public abstract boolean canUse();public abstract boolean canContinueToUse();public abstract boolean requiresUpdateEveryTick();
 public abstract void start();public abstract void tick();public abstract void stop();
}
class Mob{
 Level w;Vec3 p,v=Vec3.ZERO;double radius,height; boolean ground=true,hasImpulse,horizontalCollision,verticalCollision;float fallDistance;
 Mob(Level w,Vec3 p,double r,double h){this.w=w;this.p=p;radius=r;height=h;}
 Level level(){return w;}Vec3 position(){return p;}double getY(){return p.y;}boolean onGround(){return ground;}
 boolean isInWaterOrBubble(){return false;}boolean isPassenger(){return false;}boolean isAlive(){return true;}
 AABB getBoundingBox(){return new AABB(p.x-radius,p.y,p.z-radius,p.x+radius,p.y+height,p.z+radius);}
 Mob getNavigation(){return this;}Mob getLookControl(){return this;}void setLookAt(double...x){}void stop(){}
 void setDeltaMovement(Vec3 d){v=d;}void setDeltaMovement(double x,double y,double z){v=new Vec3(x,y,z);}Vec3 getDeltaMovement(){return v;}
 void setOnGround(boolean g){ground=g;}Random getRandom(){return new Random(1);}Mob getPersistentData(){return this;}boolean getBoolean(String s){return true;}
 void move(){
  final double dy=v.y;
  AABB b=getBoundingBox();double y=v.y,x=v.x,z=v.z;
  for(AABB o:w.walls)if(b.maxX>o.minX&&b.minX<o.maxX&&b.maxZ>o.minZ&&b.minZ<o.maxZ){
   if(y>0&&b.maxY<=o.minY)y=Math.min(y,o.minY-b.maxY);
   if(y<0&&b.minY>=o.maxY)y=Math.max(y,o.maxY-b.minY);
  }
  b=b.move(0,y,0);
  for(AABB o:w.walls)if(b.maxY>o.minY&&b.minY<o.maxY&&b.maxZ>o.minZ&&b.minZ<o.maxZ){
   if(x>0&&b.maxX<=o.minX)x=Math.min(x,o.minX-b.maxX);
   if(x<0&&b.minX>=o.maxX)x=Math.max(x,o.maxX-b.minX);
  }
  b=b.move(x,0,0);
  for(AABB o:w.walls)if(b.maxY>o.minY&&b.minY<o.maxY&&b.maxX>o.minX&&b.minX<o.maxX){
   if(z>0&&b.maxZ<=o.minZ)z=Math.min(z,o.minZ-b.maxZ);
   if(z<0&&b.minZ>=o.maxZ)z=Math.max(z,o.maxZ-b.minZ);
  }
  horizontalCollision=x!=v.x||z!=v.z;verticalCollision=y!=v.y;
  p=p.add(x,y,z);ground=verticalCollision&&dy<0 || w.getBlockCollisions(this,new AABB(p.x-radius+.01,p.y-.012,p.z-radius+.01,p.x+radius-.01,p.y,p.z+radius-.01)).size()>0;
  v=new Vec3(x*(ground?.546:.91),(y-.08)*.98,z*(ground?.546:.91));w.time++;
 }
}
class NightStalker extends Mob{
 static final byte LAND=1,FLIGHT=2,NORMAL=0;long leapReady;int leapCount;String leapStatus;NightThreat.Context budget;
 NightStalker(Level w,Vec3 p,Vec3 aim){super(w,p,.44,2.1);budget=new NightThreat.Brain(this,aim).context;}
 boolean hunting(){return true;}boolean indoors(){return false;}boolean low(){return false;}int getUUID(){return 1;}void pose(byte a){}
}

'''
TAIL = r'''class TraversalBench{
 static void check(boolean b,String s){if(!b)throw new AssertionError(s);}
 static void crawl(double h,boolean expected){
  Level l=new ServerLevel();l.walls.add(new AABB(0,0,-4,.4,h,4));
  Mob m=new Mob(l,new Vec3(-.45,0,.5),.4,.8);
  CrawlerFence g=new CrawlerFence(new NightThreat.Brain(m,new Vec3(5,0,.5)));
  check(g.canUse()==expected,"crawl plan "+h);
  if(!expected)return;
  g.start();double maxY=0;
  for(int i=0;i<45&&g.canContinueToUse();i++){g.tick();m.move();maxY=Math.max(maxY,m.p.y);}
  g.stop();System.out.printf("crawl %.1f -> x %.2f, y %.2f, max y %.2f%n",h,m.p.x,m.p.y,maxY);
  check(m.p.x>=.8&&maxY<=3.08,"crawl crossing "+h);
 }
 static void ledge(double h,boolean expected){
  Level l=new ServerLevel();l.walls.add(new AABB(0,0,-4,4,h-1,4));l.walls.add(new AABB(-1,h-1,-4,4,h,4));
  NightStalker m=new NightStalker(l,new Vec3(h==3?-1.5:-.5,0,.5),new Vec3(1.5,h,.5));
  StalkerLedge g=new StalkerLedge(m);check(g.canUse()==expected,"ledge plan "+h);
  if(!expected)return;
  g.start();double maxY=0;
  for(int i=0;i<75&&g.canContinueToUse();i++){g.tick();m.move();maxY=Math.max(maxY,m.p.y);}
  g.stop();System.out.printf("ledge %.1f -> x %.2f, y %.2f, max y %.2f %s%n",h,m.p.x,m.p.y,maxY,m.leapStatus);
  check(m.p.x>=0&&m.p.y>=h-.1,"ledge landing "+h);
 }
 static void unavailable(){
  Level l=new ServerLevel();l.loaded=false;l.walls.add(new AABB(0,0,-4,.4,2,4));
  Mob m=new Mob(l,new Vec3(-.45,0,.5),.4,.8);
  check(!new CrawlerFence(new NightThreat.Brain(m,new Vec3(5,0,.5))).canUse(),"no unloaded climb");
  l.walls.add(new AABB(-1,3,-4,4,4,4));
  NightStalker s=new NightStalker(l,new Vec3(-.5,0,.5),new Vec3(1.5,4,.5));
  check(!new StalkerLedge(s).canUse(),"no unloaded high jump");
 }
 public static void main(String[] args){unavailable();crawl(1,true);crawl(1.5,true);crawl(2,true);crawl(3,true);crawl(4,false);ledge(3,true);ledge(4,true);ledge(5,true);ledge(6,false);}
}
'''

def main():
    source = HEAD
    for name in ("Traversal", "CrawlerFence", "StalkerLedge"):
        code = (SRC / f"{name}.java").read_text()
        start = "public final class" if name == "CrawlerFence" else "final class"
        source += "\n" + code[code.index(start):].replace("public final class CrawlerFence", "final class CrawlerFence")
    with tempfile.TemporaryDirectory() as folder:
        generated = pathlib.Path(folder) / "TraversalBench.java"
        generated.write_text(source + TAIL, encoding="utf-8")
        deps = [str(SRC / f"{name}.java") for name in ("LeapArc", "CombatMath", "EliteRules", "Preset")]
        subprocess.run(["javac", "-encoding", "UTF-8", "-d", folder, *deps, str(generated)], check=True)
        subprocess.run(["java", "-cp", folder, "dev.hz.undead.TraversalBench"], check=True)

if __name__ == "__main__":
    main()
