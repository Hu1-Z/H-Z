package dev.hz.undead;

import java.util.*;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

final class RegionCommands {
    record Selection(ResourceKey<Level> dimension,BlockPos a,BlockPos b) {}
    private static final Map<UUID,Selection> selections=new HashMap<>();
    static void clear(){selections.clear();}
    static void register(RegisterCommandsEvent event) {
        var root=Commands.literal("hzundead").requires(s->s.hasPermission(2));
        var region=Commands.literal("region");
        region.then(Commands.literal("pos1").executes(c->select(c.getSource(),true)));
        region.then(Commands.literal("pos2").executes(c->select(c.getSource(),false)));
        region.then(Commands.literal("create").then(Commands.argument("id",StringArgumentType.word()).then(
            Commands.argument("preset",StringArgumentType.word()).suggests((c,b)->{
                for(Preset p:Preset.values())b.suggest(p.name().toLowerCase(Locale.ROOT));return b.buildFuture();
            }).executes(c->{
                var s=c.getSource();var player=s.getPlayerOrException();var sel=selections.get(player.getUUID());
                if(sel==null || sel.a==null || sel.b==null || !sel.dimension.equals(s.getLevel().dimension()))return fail(s,"Select both points in this dimension first.");
                try{
                    Preset p=Preset.parse(StringArgumentType.getString(c,"preset"));
                    String id=StringArgumentType.getString(c,"id");
                    return RegionData.get(s.getLevel()).add(id,sel.a,sel.b,p)?ok(s,"Created "+id):fail(s,"Invalid ID, duplicate, overlap or region limit.");
                }catch(IllegalArgumentException ex){return fail(s,"Unknown preset.");}
            }))));
        region.then(Commands.literal("delete").then(Commands.argument("id",StringArgumentType.word()).executes(c->
            RegionData.get(c.getSource().getLevel()).remove(StringArgumentType.getString(c,"id"))?ok(c.getSource(),"Region deleted."):fail(c.getSource(),"Unknown region."))));
        region.then(Commands.literal("preset").then(Commands.argument("id",StringArgumentType.word()).then(Commands.argument("preset",StringArgumentType.word()).executes(c->{
            try{return RegionData.get(c.getSource().getLevel()).setPreset(StringArgumentType.getString(c,"id"),Preset.parse(StringArgumentType.getString(c,"preset")))?ok(c.getSource(),"Preset updated."):fail(c.getSource(),"Unknown region.");}
            catch(IllegalArgumentException ex){return fail(c.getSource(),"Unknown preset.");}
        }))));
        region.then(Commands.literal("density").then(Commands.argument("id",StringArgumentType.word()).then(Commands.argument("value",IntegerArgumentType.integer(0,32)).executes(c->
            RegionData.get(c.getSource().getLevel()).setDensity(StringArgumentType.getString(c,"id"),IntegerArgumentType.getInteger(c,"value"))?ok(c.getSource(),"Density updated."):fail(c.getSource(),"Unknown region or safe-zone density must be zero.")))));
        region.then(Commands.literal("siege").then(Commands.argument("id",StringArgumentType.word())
            .then(Commands.argument("enabled",BoolArgumentType.bool()).executes(c->{
                var s=c.getSource();
                boolean enabled=BoolArgumentType.getBool(c,"enabled");
                return RegionData.get(s.getLevel()).setSiege(StringArgumentType.getString(c,"id"),enabled)
                    ?ok(s,"Siege "+(enabled?"enabled":"disabled")):fail(s,"Unknown region or SAFE cannot enable siege.");
            }))));
        region.then(Commands.literal("siege_all").then(Commands.argument("enabled",BoolArgumentType.bool()).executes(c->{
            boolean enabled=BoolArgumentType.getBool(c,"enabled");var source=c.getSource();
            int changed=RegionData.get(source.getLevel()).setAllSiege(enabled);
            return ok(source,"Siege "+(enabled?"enabled":"disabled")+" in "+changed+" non-SAFE regions; SAFE unchanged.");
        })));
        region.then(Commands.literal("info").executes(c->{
            var s=c.getSource();var r=RegionData.get(s.getLevel()).at(BlockPos.containing(s.getPosition()));
            return ok(s,r==null?"FOREST (default), density 4, siege enabled":describe(r,RegionData.get(s.getLevel())));
        }).then(Commands.argument("id",StringArgumentType.word()).executes(c->{
            var r=RegionData.get(c.getSource().getLevel()).byId(StringArgumentType.getString(c,"id"));
            return r==null?fail(c.getSource(),"Unknown region."):ok(c.getSource(),describe(r,RegionData.get(c.getSource().getLevel())));
        })));
        region.then(Commands.literal("population").executes(c->{
            var s=c.getSource();ServerPlayer player=s.getEntity() instanceof ServerPlayer p?p:null;
            String info=PopulationData.get(s.getLevel()).info(s.getLevel(),BlockPos.containing(s.getPosition()),player);
            for(String line:info.split("\\R"))s.sendSuccess(()->Component.literal(line),false);
            return 1;
        }));
        region.then(Commands.literal("list").executes(c->{
            var all=RegionData.get(c.getSource().getLevel()).all();
            return ok(c.getSource(),all.size()+" regions: "+String.join(", ",all.stream().map(RegionData.Region::id).toList()));
        }));
        event.getDispatcher().register(root.then(region));
    }
    private static int select(CommandSourceStack s,boolean first)throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        UUID id=s.getPlayerOrException().getUUID();var dim=s.getLevel().dimension();
        var pos=BlockPos.containing(s.getPosition());
        setPoint(id,dim,pos,first);
        return ok(s,(first?"Pos1: ":"Pos2: ")+pos.getX()+", "+pos.getZ());
    }
    static void setPoint(UUID id,ResourceKey<Level> dim,BlockPos pos,boolean first){
        var old=selections.get(id);if(old==null || !old.dimension.equals(dim))old=new Selection(dim,null,null);
        selections.put(id,new Selection(dim,first?pos.immutable():old.a,first?old.b:pos.immutable()));
    }
    static Selection selection(ServerPlayer p){
        return selection(p.getUUID(),p.level().dimension());
    }
    static Selection selection(UUID id,ResourceKey<Level> dim){
        var old=selections.get(id);
        return old!=null && old.dimension.equals(dim)?old:new Selection(dim,null,null);
    }
    static String describe(RegionData.Region r,RegionData data){
        return r.id()+" "+r.preset()+" density="+r.density()+" siege="+data.siegeEnabled(r.id())+" X="+r.minX()+".."+r.maxX()+" Z="+r.minZ()+".."+r.maxZ();
    }
    private static int ok(CommandSourceStack s,String m){s.sendSuccess(()->Component.literal(m),false);return 1;}
    private static int fail(CommandSourceStack s,String m){s.sendFailure(Component.literal(m));return 0;}
}
