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
 double horizontalDistanceSqr(){return x*x+z*z;}
 double distanceTo(Vec3 v){return subtract(v).length();}
 Vec3 lerp(Vec3 v,double t){return add(v.subtract(this).scale(t));}
 double length(){return Math.sqrt(lengthSqr());}
 Vec3 normalize(){return length()<1e-9?new Vec3(0,0,0):scale(1/length());}
 static Vec3 atBottomCenterOf(BlockPos p){return new Vec3(p.x()+.5,p.y(),p.z()+.5);}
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
 ArrayList<AABB>walls=new ArrayList<>();boolean loaded=true,safe=true;
 Map<BlockPos,BlockState> doors=new HashMap<>();Set<BlockPos> climbables=new HashSet<>();
 boolean hasChunkAt(BlockPos p){return loaded;}
 BlockState getBlockState(BlockPos p){return doors.getOrDefault(p,new BlockState(false,false,Direction.EAST,climbables.contains(p)));}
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
class Sanctuary{static boolean inside(Mob m){return false;}static boolean clear(Level l,Vec3 a,Vec3 b){return l.safe;}}
class Clinch{static boolean busy(Mob m){return false;}}
class SiegeGoal{static Vec3 intent(NightThreat.Brain b,long now){return b.aim;}}
class NightThreat{
 static class Context{Map<UUID,Brain> brains=new HashMap<>();Siege siege=new Siege();long pathTick=Long.MIN_VALUE,accessTick=Long.MIN_VALUE,paths,pathBudgetDenied,accessChecks,accessBudgetDenied;int pathCount,accessCount;/*ACCESS_BUDGET*/ /*PATH_BUDGET*/ long ledgeTick=Long.MIN_VALUE;int ledgeCount;/*LEDGE_BUDGET*/}
 static class Brain{Mob mob;Context context;Vec3 aim,memory,lastVisual;long rememberedAt,lastSight;boolean active(long now){return false;}boolean clue(){return false;}Brain(Mob m,Vec3 aim){mob=m;this.aim=aim;context=new Context();context.brains.put(m.getUUID(),this);}}
}
class Siege{long tick=Long.MIN_VALUE,totalTraversals,deniedTraversals;int probes,traversals,roofs,hits,breaks;/*SIEGE_RESET*/ /*TRAVERSE_BUDGET*/ /*ROOF_BUDGET*/}
abstract class Goal{
 enum Flag{MOVE,LOOK,JUMP}void setFlags(EnumSet<Flag> f){}
 public abstract boolean canUse();public abstract boolean canContinueToUse();public abstract boolean requiresUpdateEveryTick();
 public abstract void start();public abstract void tick();public abstract void stop();
}
enum Pose{STANDING,CROUCHING,SWIMMING}
record BlockPos(int x,int y,int z){
 static BlockPos containing(Vec3 p){return new BlockPos((int)Math.floor(p.x),(int)Math.floor(p.y),(int)Math.floor(p.z));}
 BlockPos offset(int a,int b,int c){return new BlockPos(x+a,y+b,z+c);}
}
enum Direction {
 EAST(1,0),WEST(-1,0),NORTH(0,-1),SOUTH(0,1);final int x,z;
 Direction(int x,int z){this.x=x;this.z=z;}int getStepX(){return x;}int getStepZ(){return z;}
}
enum DoubleBlockHalf{LOWER,UPPER}
class Property<T>{}
class DoorBlock{
 static final Property<Boolean> OPEN=new Property<>();
 static final Property<DoubleBlockHalf> HALF=new Property<>();
 static final Property<Direction> FACING=new Property<>();
}
class BlockTags{static final Object CLIMBABLE=new Object();}
class ZombieVariant{static boolean is(Mob m){return true;}}
record BlockState(boolean door,boolean open,Direction facing,boolean climbable){
 BlockState(boolean door,boolean open,Direction facing){this(door,open,facing,false);}
 boolean is(Object tag){return tag==BlockTags.CLIMBABLE&&climbable;}
 Object getBlock(){return door?new DoorBlock():new Object();}
 @SuppressWarnings("unchecked") <T>T getValue(Property<T> p){
  if(p==DoorBlock.OPEN)return (T)Boolean.valueOf(open);
  if(p==DoorBlock.HALF)return (T)DoubleBlockHalf.LOWER;
  if(p==DoorBlock.FACING)return (T)facing;
  throw new IllegalArgumentException();
 }
}
class Path{boolean canReach(){return true;}BlockPos getTarget(){return new BlockPos(0,0,0);}}
record EntityDimensions(float width,float height){
 static EntityDimensions scalable(float w,float h){return new EntityDimensions(w,h);}
 EntityDimensions withEyeHeight(float f){return this;}
 float eyeHeight(){return height*.85f;}
 AABB makeBoundingBox(Vec3 p){return new AABB(p.x-width/2,p.y,p.z-width/2,p.x+width/2,p.y+height,p.z+width/2);}
}
record EntityType(EntityDimensions dimensions){EntityDimensions getDimensions(){return dimensions;}}
class EliteCombat{static EliteRules.Mutant role(Mob m){return m.role;}}
class Mob{
 Level w;Vec3 p,v=Vec3.ZERO;EliteRules.Mutant role=EliteRules.Mutant.BLISTER;double radius,height;EntityType type;Pose pose=Pose.STANDING; boolean ground=true,hasImpulse,horizontalCollision,verticalCollision;float fallDistance;
 Mob(Level w,Vec3 p,double r,double h){this.w=w;this.p=p;radius=r;height=h;type=new EntityType(new EntityDimensions((float)(2*r),(float)h));}
 UUID getUUID(){return new UUID(0,1);}Level level(){return w;}Vec3 position(){return p;}double getY(){return p.y;}boolean onGround(){return ground;}boolean onClimbable(){return w.climbables.contains(BlockPos.containing(p));}
 EntityType getType(){return type;}Pose getPose(){return pose;}void setPose(Pose p){pose=p;}void refreshDimensions(){var d=pose==Pose.CROUCHING&&MutantDuck.supported(this)?MutantDuck.crouched(type.getDimensions()):type.getDimensions();height=d.height();radius=d.width()/2;}
 boolean isNoAi(){return false;}boolean isInWaterOrBubble(){return false;}boolean isPassenger(){return false;}boolean isAlive(){return true;}
 AABB getBoundingBox(){return new AABB(p.x-radius,p.y,p.z-radius,p.x+radius,p.y+height,p.z+radius);}
 Mob getNavigation(){return this;}Mob getLookControl(){return this;}void setLookAt(double...x){}void stop(){}boolean isDone(){return true;}Path getPath(){return null;}Path createPath(BlockPos p,int i){return null;}boolean moveTo(Path p,double speed){return true;}
 void setDeltaMovement(Vec3 d){v=d;}void setDeltaMovement(double x,double y,double z){v=new Vec3(x,y,z);}Vec3 getDeltaMovement(){return v;}
 void setOnGround(boolean g){ground=g;}Random getRandom(){return new Random(1);}Mob getPersistentData(){return this;}boolean getBoolean(String s){return true;}
 void move(){
  if(onClimbable())v=new Vec3(Math.clamp(v.x,-.15,.15),Math.max(v.y,-.15),Math.clamp(v.z,-.15,.15));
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
 static final EntityDimensions LOW=EntityDimensions.scalable(.78f,.82f);
 static final byte LAND=1,FLIGHT=2,NORMAL=0,CLIMB=3;long leapReady,lipUntil;int leapCount;String leapStatus;NightThreat.Context budget;
 NightStalker(Level w,Vec3 p,Vec3 aim){super(w,p,.44,2.1);budget=new NightThreat.Brain(this,aim).context;}
 boolean escape=false;boolean escaped=false;boolean cover=true;double shadeAt=1.5;Vec3 hint,plannedShelter;boolean climbed;StalkerAccess access;
 boolean hunting(){return !escape;}boolean indoors(){return false;}boolean low(){return pose==Pose.SWIMMING;}void pose(byte a){climbed|=a==CLIMB;}
 boolean accessSeeking(){return escape;}boolean accessShelter(Vec3 p){return cover&&p.x>shadeAt;}Vec3 accessCoverHint(){return hint;}void accessPassed(long t,Vec3 s){escaped=true;plannedShelter=s;}
 boolean accessClimb(){return access!=null&&access.climbPending();}
 Vec3 accessLedge(){return access==null?null:access.ledgeHint();}
 Mob getTarget(){return null;}boolean canClaw(Mob m){return false;}
 EntityDimensions getDefaultDimensions(Pose p){return p==Pose.SWIMMING?LOW:p==Pose.CROUCHING?EntityDimensions.scalable(.88f,1.94f):type.getDimensions();}
 @Override void refreshDimensions(){var d=getDefaultDimensions(pose);radius=d.width()/2;height=d.height();}
 void riseIfClear(){for(Pose p:new Pose[]{Pose.STANDING,Pose.CROUCHING})if(w.getBlockCollisions(this,getDefaultDimensions(p).makeBoundingBox(position()).deflate(.001)).isEmpty()){setPose(p);refreshDimensions();return;}}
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
 static void crouch(double height,double opening,boolean expected){
  Level l=new ServerLevel();
  // One-block-wide doorway, with a solid wall on both sides.
  l.walls.add(new AABB(0,0,-2,1,4,0));l.walls.add(new AABB(0,0,1,1,4,3));
  l.walls.add(new AABB(0,opening,0,1,4,1));
  Mob m=new Mob(l,new Vec3(-.85,0,.7),.45,height);
  MutantDuck g=new MutantDuck(new NightThreat.Brain(m,new Vec3(4,0,.5)));
  check(g.canUse()==expected,"door plan "+height+"/"+opening);
  if(!expected)return;
  g.start();boolean lowered=false;
  for(int j=0;j<55&&g.canContinueToUse();j++){g.tick();m.move();lowered|=m.getPose()==Pose.CROUCHING;}
  g.stop();check(lowered&&m.p.x>1.45&&m.getPose()==Pose.STANDING,"door crossing "+height+" at "+m.p.x);
  System.out.printf("duck %.1f -> x %.2f and standing%n",height,m.p.x);
 }
 static void box(Level l,boolean swap,double x,double y,double z,double X,double Y,double Z){
  l.walls.add(swap?new AABB(z,y,x,Z,Y,X):new AABB(x,y,z,X,Y,Z));
 }
 static Vec3 point(boolean swap,double x,double y,double z){return swap?new Vec3(z,y,x):new Vec3(x,y,z);}
 static void doubleDoor(boolean swap,boolean stairs,boolean blocked,boolean close,EliteRules.Mutant role,double radius,double height,boolean expected){
  Level l=new ServerLevel();
  double y=stairs?1:0; Direction facing=swap?Direction.SOUTH:Direction.EAST;
  // Full 2-wide doorway, both opened leaves consume 3/16 of a block.
  box(l,swap,0,0,-5,1,y+4,0);box(l,swap,0,0,2,1,y+4,6);
  box(l,swap,0,y+2,0,1,y+4,2);
  box(l,swap,0,y,0,1,y+2,.1875);
  if(blocked)box(l,swap,0,y,1,.1875,y+2,2);
  else box(l,swap,0,y,1.8125,1,y+2,2);
  if(stairs){
   box(l,swap,-2,0,0,-1,0.5,2);
   box(l,swap,-1,0,0,0,1,2);
   box(l,swap,0,0,-5,7,1,6);
   // Thin snow outside the steps.
   box(l,swap,-5,0,-2,-2,.125,4);
  }
  BlockPos first=BlockPos.containing(point(swap,.5,y,.5)),second=BlockPos.containing(point(swap,.5,y,1.5));
  l.doors.put(first,new BlockState(true,true,facing));l.doors.put(second,new BlockState(true,!blocked,facing));
  Mob m=new Mob(l,point(swap,-2.75,stairs?.125:0,.68),radius,height);m.role=role;
  MutantDuck g=new MutantDuck(new NightThreat.Brain(m,point(swap,3,y,1)));
  boolean planned=g.canUse();
  check(planned==expected,"double-door plan "+role+" stairs="+stairs+" swap="+swap+" blocked="+blocked);
  if(!planned)return;
  g.start();boolean door=g.doorway(),ducked=false;
  for(int j=0;j<90&&g.canContinueToUse();j++){
   if(close&&j==5){box(l,swap,0,y,0,.1875,y+2,2);l.doors.put(first,new BlockState(true,false,facing));l.doors.put(second,new BlockState(true,false,facing));}
   g.tick();m.move();ducked|=m.getPose()==Pose.CROUCHING;
  }
  g.stop();
  double forward=swap?m.p.z:m.p.x;
  check(door,"uses doorway rather than legacy single-width route");
  if(close){check(forward<-.15,"closed while approaching, not passed");return;}
  check(forward>1.3 && Math.abs(m.p.y-y)<.15 && (!EliteRules.ducking(role)||ducked),"double doorway crossed "+m.p.x+"/"+m.p.y+"/"+m.p.z+" "+role);
  check(m.getPose()==Pose.STANDING,"restore normal body after double door");
  System.out.printf("double door %s stairs=%s swap=%s -> %.2f / %.2f%n",role,stairs,swap,forward,m.p.y);
 }
 static void roofSteps(){
  Level l=new ServerLevel();
  l.walls.add(new AABB(0,0,-4,6,3,4));
  l.walls.add(new AABB(-1,3,-4,6,4,4));
  l.walls.add(new AABB(.25,4,-4,6,5,4));
  l.walls.add(new AABB(1.5,5,-4,6,6,4));
  l.walls.add(new AABB(2.75,6,-4,6,7,4));
  l.walls.add(new AABB(4,7,-4,6,8,4));
  NightStalker m=new NightStalker(l,new Vec3(-.5,0,.5),new Vec3(4.6,8,.5));m.leapReady=99999;
  StalkerLedge g=new StalkerLedge(m);
  check(g.canUse(),"find intermediate eave below 8-block ridge even on pounce cooldown");
  g.start();
  for(int j=0;j<90&&g.canContinueToUse();j++){g.tick();m.move();}
  g.stop();check(m.p.y>=4&&m.p.x>=-1.1,"staged roof "+m.p.x+" "+m.p.y);
  System.out.printf("stepped roof first landing %.2f / %.2f%n",m.p.x,m.p.y);
  for(int j=0;j<8;j++)m.move();
  check(g.canUse(),"second-stage roof plan "+m.p.x+"/"+m.p.y);
  g.start();
  for(int j=0;j<90&&g.canContinueToUse();j++){g.tick();m.move();}
  g.stop();
  check(m.p.y>=7.9,"second-stage roof landing "+m.p.x+"/"+m.p.y);
  System.out.printf("stepped roof final landing %.2f / %.2f%n",m.p.x,m.p.y);

 }
 static void accessDoor(boolean blocked,boolean snow){
  Level l=new ServerLevel();
  l.walls.add(new AABB(0,0,-5,1,3,0));l.walls.add(new AABB(0,0,1,1,3,5));
  l.walls.add(new AABB(0,blocked?.7:1,0,1,3,1));
  l.walls.add(new AABB(1,2,-3,8,3,3));
  if(snow)l.walls.add(new AABB(-2,0,0,1,.125,1));
  NightStalker m=new NightStalker(l,new Vec3(-1.5,snow?.125:0,.75),new Vec3(4,0,3.5));m.escape=true;m.setPose(Pose.CROUCHING);m.refreshDimensions();
  StalkerAccess g=new StalkerAccess(m);m.access=g;
  boolean planned=false;for(int j=0;j<20&&!planned;j++){planned=g.canUse();if(!planned)l.time+=4;}
  check(planned==!blocked,"offset doorway plan, blocked="+blocked+", snow="+snow);
  if(!planned)return;
  g.start();for(int j=0;j<110&&g.canContinueToUse();j++){g.tick();m.move();}
  g.stop();check(m.escaped&&m.p.x>1.4&&!m.low(),"low access crossed "+m.p.x+"/"+m.p.y);
  System.out.printf("alternate low access through %s -> %.2f / %.2f%n",snow?"snow":"offset opening",m.p.x,m.p.y);
 }
 static void roofAccess(boolean blocked){
  Level l=new ServerLevel();
  // Enclosed house with one 1x1 shaft in a flat roof; the known target is INSIDE.
  l.walls.add(new AABB(0,0,-2,1,4,4));l.walls.add(new AABB(5,0,-2,6,4,4));
  l.walls.add(new AABB(1,0,-2,5,4,-1));l.walls.add(new AABB(1,0,3,5,4,4));
  l.walls.add(new AABB(0,3,-2,2,4,4));l.walls.add(new AABB(3,3,-2,6,4,4));
  l.walls.add(new AABB(2,3,-2,3,4,1));l.walls.add(new AABB(2,3,2,3,4,4));
  if(blocked)l.walls.add(new AABB(2,3,1,3,4,2));
  NightStalker m=new NightStalker(l,new Vec3(-1.5,0,1.5),new Vec3(2.5,0,1.5));
  StalkerAccess g=new StalkerAccess(m);m.access=g;
  for(int j=0;j<20&&g.ledgeHint()==null;j++){g.canUse();l.time+=4;}
  check((g.ledgeHint()!=null)==!blocked,"roof access hint when target is below roof");
  if(blocked)return;
  StalkerLedge jump=new StalkerLedge(m);
  check(jump.canUse(),"roof route handed to actual ledge goal");
  jump.start();for(int j=0;j<90&&jump.canContinueToUse();j++){jump.tick();m.move();}jump.stop();
  check(m.p.y>=3.9,"roof access roof landing "+m.p.y);
  boolean planned=false;for(int j=0;j<24&&!planned;j++){planned=g.canUse();if(!planned){m.move();l.time+=3;}}
  check(planned,"roof access approach from ledge "+m.p.x+"/"+m.p.y+"/"+m.p.z);
  g.start();for(int j=0;j<100&&g.canContinueToUse();j++){g.tick();m.move();}
  g.stop();check(m.p.y<.2&&m.p.x>2&&m.p.x<3&&m.p.z>1&&m.p.z<2&&!m.low(),"roof drop "+m.p.x+"/"+m.p.y+"/"+m.p.z);
  System.out.printf("roof bypass with player below: physical drop at %.2f / %.2f / %.2f%n",m.p.x,m.p.y,m.p.z);
 }
 static void excludeAccess(){
  Level l=new ServerLevel();l.walls.add(new AABB(0,0,-5,1,3,0));l.walls.add(new AABB(0,0,1,1,3,5));l.walls.add(new AABB(0,1,0,1,3,1));
  NightStalker m=new NightStalker(l,new Vec3(-1.5,0,.5),new Vec3(4,0,.5));m.escape=true;m.cover=false;
  StalkerAccess g=new StalkerAccess(m);m.access=g;
  for(int j=0;j<20;j++){check(!g.canUse(),"unverified shelter rejected");l.time+=4;}
  m.cover=true;l.loaded=false;for(int j=0;j<20;j++){check(!g.canUse(),"unloaded entrance refused");l.time+=4;}
  l.loaded=true;l.safe=false;for(int j=0;j<20;j++){check(!g.canUse(),"SAFE crossing refused");l.time+=4;}
 }
 static void raisedAccess(double sill,boolean blocked,boolean escape){
  Level l=new ServerLevel();
  l.walls.add(new AABB(0,0,-5,1,sill+3,0));l.walls.add(new AABB(0,0,1,1,sill+3,5));
  l.walls.add(new AABB(0,0,0,1,sill,1));l.walls.add(new AABB(0,sill+(blocked?.7:1),0,1,sill+3,1));
  l.walls.add(new AABB(1,sill+1.1,-3,10,sill+2.1,3));
  NightStalker m=new NightStalker(l,new Vec3(-1.5,0,.75),new Vec3(4,0,.5));m.escape=escape;
  if(escape){m.setPose(Pose.CROUCHING);m.refreshDimensions();}
  StalkerAccess g=new StalkerAccess(m);m.access=g;
  boolean planned=false;for(int j=0;j<20&&!planned;j++){planned=g.canUse();if(!planned)l.time+=4;}
  check(planned==!blocked,"raised window planned "+sill+"/"+blocked);
  if(!planned)return;
  g.start();
  double maxY=0;
  for(int j=0;j<170&&g.canContinueToUse();j++){g.tick();m.move();maxY=Math.max(maxY,m.p.y);}
  g.stop();
  check(m.climbed&&maxY>=sill-.05&&m.p.x>1.4&&m.p.y<.2&&!m.low()&&m.leapCount==0,"climb through raised window "+m.p.x+"/"+m.p.y);
  check(!escape||m.escaped,"raised shelter accepted after crossing");
  System.out.printf("raised window %.1f -> %.2f / %.2f, climbed, no pounce%n",sill,m.p.x,m.p.y);
 }
 static void deepShade(){
  Level l=new ServerLevel();
  l.walls.add(new AABB(0,0,-8,1,3,0));l.walls.add(new AABB(0,0,1,1,3,8));l.walls.add(new AABB(0,1,0,1,3,1));
  l.walls.add(new AABB(1,3,-8,20,4,8));
  NightStalker m=new NightStalker(l,new Vec3(-1.5,0,.75),null);m.escape=true;m.shadeAt=10;m.hint=new Vec3(15.5,0,.5);
  m.setPose(Pose.CROUCHING);m.refreshDimensions();
  StalkerAccess g=new StalkerAccess(m);m.access=g;
  boolean planned=false;for(int j=0;j<25&&!planned;j++){planned=g.canUse();if(!planned)l.time+=4;}
  check(planned,"find deep room beyond light from aperture");
  g.start();for(int j=0;j<120&&g.canContinueToUse();j++){g.tick();m.move();}
  g.stop();check(m.escaped&&m.p.x>1.4&&m.plannedShelter!=null&&m.plannedShelter.x>10,"cross and remember deep shade");
  System.out.printf("deep hallway shelter retained at %.2f%n",m.plannedShelter.x);
 }
 static void distantShade(){
  Level l=new ServerLevel();
  l.walls.add(new AABB(0,0,-12,1,5,0));l.walls.add(new AABB(0,0,1,1,5,12));l.walls.add(new AABB(0,1,0,1,5,1));
  l.walls.add(new AABB(1,4,-12,20,5,12));
  NightStalker m=new NightStalker(l,new Vec3(-13.5,0,.5),null);m.escape=true;m.shadeAt=10;m.hint=new Vec3(12.5,0,.5);
  m.setPose(Pose.CROUCHING);m.refreshDimensions();
  StalkerAccess g=new StalkerAccess(m);m.access=g;
  boolean planned=false;for(int j=0;j<135&&!planned;j++){planned=g.canUse();if(!planned)l.time+=4;}
  check(planned,"find one-block entrance beyond old six-block search radius");
  g.start();for(int j=0;j<220&&g.canContinueToUse();j++){g.tick();m.move();}
  g.stop();check(m.escaped&&m.p.x>1.4&&m.plannedShelter.x>10,"cross distant entrance");
  System.out.printf("distant one-block entrance crossed from 13 blocks%n");
 }
 static void climbPreference(){
  Level wall=new ServerLevel();wall.walls.add(new AABB(0,0,-4,4,4,4));
  NightStalker m=new NightStalker(wall,new Vec3(-.5,0,.5),new Vec3(1.5,4,.5));
  check(StalkerAccessGeometry.ordinaryClimb(m,new Vec3(1.5,4,.5)),"unobstructed wall preferred");
  check(!new StalkerLedge(m).canUse(),"no unnecessary roof jump on climbable wall");
  wall.walls.add(new AABB(-1,3,-4,4,4,4));
  check(!StalkerAccessGeometry.ordinaryClimb(m,new Vec3(1.5,4,.5)),"eave requires ledge jump");
 }
 static void shortLedge(double rise,double radius,double height,boolean blocked){
  Level l=new ServerLevel();
  l.walls.add(new AABB(0,0,0,1,2,1));
  l.walls.add(new AABB(3,1+rise,0,7,2+rise,3));
  if(blocked)l.walls.add(new AABB(1,0,-4,3,8,5));
  Mob m=new Mob(l,new Vec3(.5,2,.5),radius,height);
  LedgePursuit g=new LedgePursuit(new NightThreat.Brain(m,new Vec3(4.5,2+rise,.5)));
  boolean planned=false;
  for(int i=0;i<8&&!planned;i++){planned=g.canUse();if(!planned)l.time+=20;}
  check(planned!=blocked,"short ledge path "+rise+" blocked="+blocked+" body="+height);
  if(blocked)return;
  g.start();
  for(int j=0;j<75&&g.canContinueToUse();j++){g.tick();m.move();}
  g.stop();
  check(m.p.x>=3&&m.p.y>=2+rise-.13,"tower to ledge actual motion "+m.p.x+" / "+m.p.y);
  System.out.printf("short ledge body %.2f rise %.2f -> %.2f / %.2f%n",height,rise,m.p.x,m.p.y);
 }
 static void gripLedge(){
  Level l=new ServerLevel();l.walls.add(new AABB(0,0,0,1,2,1));
  l.walls.add(new AABB(3,1,0,7,3,3));
  // The low roof allows a standing zombie on the ledge, but little vertical flight headroom.
  l.walls.add(new AABB(3,5.07,0,7,6,3));
  Mob m=new Mob(l,new Vec3(.5,2,.5),.30,1.95);
  LedgePursuit g=new LedgePursuit(new NightThreat.Brain(m,new Vec3(4.5,3,.5)));
  boolean planned=false;for(int j=0;j<8&&!planned;j++){planned=g.canUse();if(!planned)l.time+=20;}
  check(planned,"low headroom ledge acquired");
  try{
    var f=LedgePursuit.class.getDeclaredField("plan");f.setAccessible(true);Object plan=f.get(g);
    var grip=plan.getClass().getDeclaredMethod("grip");grip.setAccessible(true);
    check(grip.invoke(plan)!=null,"real lip-grab route selected under low ceiling");
  }catch(ReflectiveOperationException ex){throw new AssertionError(ex);}
  g.start();for(int j=0;j<80&&g.canContinueToUse();j++){g.tick();m.move();}
  g.stop();check(m.p.x>=3&&m.p.y>=2.87,"low headroom ledge landing "+m.p.x+"/"+m.p.y);
 }
 static void climbPlant(boolean gap,boolean snow,boolean stall,boolean distant,boolean noExit){
  Level l=new ServerLevel();
  double h=5, roofY=h+(snow?.125:0);
  l.walls.add(new AABB(0,0,-2,4,noExit?9:h,6));
  if(snow)l.walls.add(new AABB(0,h,-2,4,roofY,6));
  for(int y=0;y<5;y++)if(!gap||y!=2)l.climbables.add(new BlockPos(-1,y,0));
  Vec3 entry=new Vec3(-.5,0,.5),aim=distant?new Vec3(-10,roofY,.5):new Vec3(1.5,roofY,.5);
  Mob m=new Mob(l,entry,.30,1.95);
  NightThreat.Brain b=new NightThreat.Brain(m,aim);InfectedClimb g=new InfectedClimb(b);
  boolean planned=g.canUse();
  check(planned==(!distant&&!noExit),"plant route gap="+gap+" snow="+snow+" distant="+distant+" noExit="+noExit);
  if(!planned)return;
  g.start();
  for(int i=0;i<145&&g.canContinueToUse();i++){g.tick();if(!stall)m.move();else l.time++;}
  g.stop();
  if(!stall){
   check(m.p.x>0&&Math.abs(m.p.y-roofY)<.14&&Traversal.support(m,m.p),"plant exit actual supported landing "+m.p.x+"/"+m.p.y);
   System.out.printf("vine/ivy exit gap=%s snow=%s -> %.2f / %.2f%n",gap,snow,m.p.x,m.p.y);
  }else check(l.time<40,"stall abort instead of full deadline");
  // Deliberately restore the initial position as if the mob fell back down.
  m.p=entry;m.v=Vec3.ZERO;m.ground=true;l.time+=25;
  check(!g.canUse(),"repeated same climb suppressed before cooldown");
  // A genuinely changed known target can immediately make an ascent useful.
  b.aim=new Vec3(1.5,roofY,4.5);l.time+=15;
  check(g.canUse(),"meaningfully changed target reopens route");
 }
 static void plantWindow(boolean disconnected,boolean obstructed){
  Level l=new ServerLevel();
  l.walls.add(new AABB(0,0,-1,1,3,2));
  l.walls.add(new AABB(1,2.5,-1,5,3,2));
  l.walls.add(new AABB(0,5.25,-1,1,8,2));
  for(int y=0;y<3;y++)if(!disconnected||y==0)l.climbables.add(new BlockPos(-1,y,0));
  if(obstructed)l.walls.add(new AABB(0,3,-1,1,5.25,2));
  Mob m=new Mob(l,new Vec3(-.5,0,.5),.30,1.95);
  NightThreat.Brain b=new NightThreat.Brain(m,new Vec3(2.5,3,.5));InfectedClimb g=new InfectedClimb(b);
  boolean planned=g.canUse();
  if(disconnected){
   // Normal 3-block climb is intentionally still allowed: it must not be
   // classified as a tagged plant route across unsupported air.
   if(planned)try{var f=InfectedClimb.class.getDeclaredField("ladder");f.setAccessible(true);check(!f.getBoolean(g),"no false contact across disconnected plants");}catch(ReflectiveOperationException ex){throw new AssertionError(ex);}
   return;
  }
  check(planned!=obstructed,"window exit blocked="+obstructed);
  if(!planned)return;
  g.start();for(int i=0;i<100&&g.canContinueToUse();i++){g.tick();m.move();}g.stop();
  check(m.p.x>0&&Math.abs(m.p.y-3)<.14&&Traversal.support(m,m.p),"supported windowsill exit "+m.p.x+"/"+m.p.y);
  System.out.printf("ivy window exit -> %.2f / %.2f%n",m.p.x,m.p.y);
 }
 static void budget(){
  for(int actors:new int[]{50,100,200}){
   NightThreat.Context c=new NightThreat.Context();
   for(int t=0;t<40;t++){
    int paths=0,access=0,travel=0,roof=0,ledge=0;
    for(int actor=0;actor<actors;actor++){
     if(c.reservePath(t))paths++;
     if(c.reserveAccess(t))access++;
     if(c.siege.traverse(t))travel++;
     if(c.siege.roof(t))roof++;if(c.reserveLedge(t))ledge++;
    }
    check(paths==8&&access==1&&travel==2&&roof==1&&ledge==2,"per-tick budgets under "+actors+" requests");
   }
   check(c.paths==320&&c.accessChecks==40&&c.siege.totalTraversals==80
     &&c.pathBudgetDenied==(actors-8)*40&&c.accessBudgetDenied==(actors-1)*40
     &&c.siege.deniedTraversals==(actors-2)*40,"budget observability "+actors);
   System.out.printf("budget stress %d candidate requests/tick: paths<=8, access<=1, door/fence<=2, roof<=1%n",actors);
  }
 }
 public static void main(String[] args){budget();climbPlant(false,false,false,false,false);climbPlant(true,false,false,false,false);climbPlant(false,true,false,false,false);climbPlant(false,false,true,false,false);climbPlant(false,false,false,true,false);climbPlant(false,false,false,false,true);plantWindow(false,false);plantWindow(true,false);plantWindow(false,true);shortLedge(0,.30,1.95,false);shortLedge(1,.30,1.95,false);shortLedge(1,.42,.85,false);shortLedge(1,.30,1.95,true);gripLedge();doubleDoor(false,true,false,false,EliteRules.Mutant.BLISTER,.45,2.3,true);doubleDoor(false,true,false,false,EliteRules.Mutant.SPLIT,.45,2.5,true);doubleDoor(true,true,false,false,EliteRules.Mutant.ROTTEN,.45,2.7,true);doubleDoor(false,false,false,false,EliteRules.Mutant.CRAWLER,.55,.9,true);doubleDoor(true,true,false,false,EliteRules.Mutant.CRAWLER,.55,.9,true);doubleDoor(false,true,true,false,EliteRules.Mutant.SPLIT,.45,2.5,true);doubleDoor(true,false,true,false,EliteRules.Mutant.ROTTEN,.45,2.7,true);doubleDoor(false,false,true,false,EliteRules.Mutant.BRUTE,1,2.7,false);doubleDoor(false,true,false,true,EliteRules.Mutant.SPLIT,.45,2.5,true);doubleDoor(false,true,false,false,EliteRules.Mutant.BRUTE,1,2.7,false);climbPreference();raisedAccess(1,false,false);raisedAccess(1,false,true);raisedAccess(2,false,false);raisedAccess(1,true,false);deepShade();distantShade();excludeAccess();accessDoor(false,false);accessDoor(false,true);accessDoor(true,false);roofAccess(false);roofAccess(true);unavailable();roofSteps();crouch(2.3,2,true);crouch(2.5,2,true);crouch(2.7,2,true);crouch(2.7,1,false);crawl(1,true);crawl(1.5,true);crawl(2,true);crawl(3,true);crawl(4,false);ledge(3,true);ledge(4,true);ledge(5,true);ledge(6,true);ledge(8,false);}
}
'''

def method(source, name):
    """Reuse production budget code, not a separately copied implementation."""
    import re
    match = re.search(r'(?:private )?(?:boolean|void) ' + name + r'\(long now\)\s*\{', source)
    assert match, name
    start = match.start()
    depth = 1
    end = match.end()
    while depth:
        depth += (source[end] == '{') - (source[end] == '}')
        end += 1
    return source[start:end]

def main():
    source = HEAD
    threat=(SRC/'NightThreat.java').read_text()
    siege=(SRC/'Siege.java').read_text()
    for placeholder,code,name in [('ACCESS_BUDGET',threat,'reserveAccess'),('PATH_BUDGET',threat,'reservePath'),('LEDGE_BUDGET',threat,'reserveLedge'),
            ('SIEGE_RESET',siege,'reset'),('TRAVERSE_BUDGET',siege,'traverse'),('ROOF_BUDGET',siege,'roof')]:
        source=source.replace('/*'+placeholder+'*/',method(code,name))
    for name in ("Traversal", "CrawlerFence", "StalkerLedge", "MutantDuck", "OpenDoorway", "StalkerAccessGeometry", "StalkerAccess", "LedgePursuit", "InfectedClimb"):
        code = (SRC / f"{name}.java").read_text()
        start = "public final class" if name in ("CrawlerFence","MutantDuck") else "final class"
        source += "\n" + code[code.index(start):].replace("public final class CrawlerFence", "final class CrawlerFence").replace("public final class MutantDuck","final class MutantDuck")
    with tempfile.TemporaryDirectory() as folder:
        generated = pathlib.Path(folder) / "TraversalBench.java"
        generated.write_text(source + TAIL, encoding="utf-8")
        deps = [str(SRC / f"{name}.java") for name in ("LeapArc", "CombatMath", "EliteRules", "Preset", "StalkerRules")]
        subprocess.run(["javac", "-encoding", "UTF-8", "-d", folder, *deps, str(generated)], check=True)
        subprocess.run(["java", "-cp", folder, "dev.hz.undead.TraversalBench"], check=True)

if __name__ == "__main__":
    main()
