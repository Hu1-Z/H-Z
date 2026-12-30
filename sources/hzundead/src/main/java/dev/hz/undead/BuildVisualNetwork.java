package dev.hz.undead;

import java.util.*;
import java.util.function.Consumer;
import java.util.function.BiConsumer;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/** Private, bounded server snapshots: no packets containing enemy base geometry. */
final class BuildVisualNetwork {
    record Zone(BlockPos min,BlockPos max,int color){}
    record Zones(List<Zone> boxes) implements CustomPacketPayload{
        static final Type<Zones> TYPE=new Type<>(ResourceLocation.fromNamespaceAndPath("hzundead","build_zones"));
        static final StreamCodec<RegistryFriendlyByteBuf,Zones> CODEC=new StreamCodec<>(){
            public Zones decode(RegistryFriendlyByteBuf b){
                int n=b.readVarInt();if(n<0||n>128)throw new IllegalArgumentException("Invalid zone count");
                List<Zone> zones=new ArrayList<>(n);for(int i=0;i<n;i++)zones.add(new Zone(b.readBlockPos(),b.readBlockPos(),b.readUnsignedByte()));
                return new Zones(List.copyOf(zones));
            }
            public void encode(RegistryFriendlyByteBuf b,Zones p){b.writeVarInt(p.boxes.size());for(Zone z:p.boxes){b.writeBlockPos(z.min);b.writeBlockPos(z.max);b.writeByte(z.color);}}
        };
        public Type<Zones> type(){return TYPE;}
    }
    record PlacementIntent(BlockPos pos,Direction face,boolean ctrl) implements CustomPacketPayload{
        static final Type<PlacementIntent> TYPE=new Type<>(ResourceLocation.fromNamespaceAndPath("hzundead","build_place_intent"));
        static final StreamCodec<RegistryFriendlyByteBuf,PlacementIntent> CODEC=new StreamCodec<>(){
            public PlacementIntent decode(RegistryFriendlyByteBuf b){return new PlacementIntent(b.readBlockPos(),Direction.from3DDataValue(b.readUnsignedByte()),b.readBoolean());}
            public void encode(RegistryFriendlyByteBuf b,PlacementIntent p){b.writeBlockPos(p.pos);b.writeByte(p.face.get3DDataValue());b.writeBoolean(p.ctrl);}
        };
        public Type<PlacementIntent> type(){return TYPE;}
    }
    record Health(BlockPos pos,int hp,int max) implements CustomPacketPayload{
        static final Type<Health> TYPE=new Type<>(ResourceLocation.fromNamespaceAndPath("hzundead","fortification_health"));
        static final StreamCodec<RegistryFriendlyByteBuf,Health> CODEC=new StreamCodec<>(){
            public Health decode(RegistryFriendlyByteBuf b){return new Health(b.readBlockPos(),b.readVarInt(),b.readVarInt());}
            public void encode(RegistryFriendlyByteBuf b,Health h){b.writeBlockPos(h.pos);b.writeVarInt(h.hp);b.writeVarInt(h.max);}
        };
        public Type<Health> type(){return TYPE;}
    }
    static Consumer<Health> healthClient=h->{};
    static Consumer<Zones> client=p->{};
    static BiConsumer<BlockPos,Direction> clientPlaceIntent=(pos,face)->{};
    static void register(RegisterPayloadHandlersEvent event){
        event.registrar("1").playToClient(Zones.TYPE,Zones.CODEC,(p,ctx)->ctx.enqueueWork(()->client.accept(p)))
            .playToClient(Health.TYPE,Health.CODEC,(h,ctx)->ctx.enqueueWork(()->healthClient.accept(h)))
            .playToServer(PlacementIntent.TYPE,PlacementIntent.CODEC,(p,ctx)->ctx.enqueueWork(()->{
                if(ctx.player() instanceof ServerPlayer player)BuildTool.markPlacement(player,p.pos,p.face,p.ctrl);
            }));
    }
    private static Zone zone(BuildZones.Box b){return new Zone(b.min(),b.max(),b.clear()?1:0);}
    static void tick(ServerLevel l,long now){
        if(now%5!=0)return;
        // Exact HP comes only from the server ledger for the single aimed-at block.
        for(ServerPlayer p:l.players()){
            if(!BuildTool.holding(p)||!p.isAlive()||p.isSpectator())continue;
            if(p.pick(p.blockInteractionRange(),1f,false) instanceof net.minecraft.world.phys.BlockHitResult hit
                &&hit.getType()==net.minecraft.world.phys.HitResult.Type.BLOCK&&l.hasChunkAt(hit.getBlockPos())){
                BlockPos pos=hit.getBlockPos();int tier=ProtectionBlocks.tier(l.getBlockState(pos));
                if(tier>=0)PacketDistributor.sendToPlayer(p,new Health(pos,ProtectionLedger.get(l).health(pos,tier),FortificationRules.hp(tier)));
            }
        }
        if(now%10!=0)return;
        HearthData data=HearthData.get(l);
        for(ServerPlayer p:l.players()){
            if(!BuildTool.holding(p)||!p.isAlive()||p.isSpectator())continue;
            BlockPos h=data.claimAt(p.blockPosition());UUID owner=h==null?null:data.owner(h);
            if(owner==null||!p.getUUID().equals(owner)&&!HZTeams.sameTeam(l.getServer(),owner,p.getUUID())){
                PacketDistributor.sendToPlayer(p,new Zones(List.of()));continue;
            }
            List<Zone> zones=new ArrayList<>();
            zones.add(new Zone(h.offset(-32,-16,-32),h.offset(32,16,32),2));
            zones.add(zone(BuildZones.hearthBox(h)));
            int cx=p.blockPosition().getX()>>4,cz=p.blockPosition().getZ()>>4;
            for(int x=cx-1;x<=cx+1;x++)for(int z=cz-1;z<=cz+1;z++){
                var chunk=l.getChunkSource().getChunkNow(x,z);if(chunk==null)continue;
                for(var be:chunk.getBlockEntities().values()){
                    if(zones.size()>124)break;
                    if(!(be instanceof SecurityEntity lock)||lock.kind()!=SecurityBlock.Kind.DOOR||!h.equals(lock.raidHearth()))continue;
                    if(p.distanceToSqr(lock.getBlockPos().getX()+.5,lock.getBlockPos().getY()+.5,lock.getBlockPos().getZ()+.5)>20*20)continue;
                    for(var b:BuildZones.doorBoxes(lock.getBlockPos(),lock.getBlockState().getValue(SecurityBlock.FACING)))zones.add(zone(b));
                }
            }
            PacketDistributor.sendToPlayer(p,new Zones(List.copyOf(zones)));
        }
    }
}
