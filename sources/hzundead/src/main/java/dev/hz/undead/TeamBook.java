package dev.hz.undead;

import java.util.*;

/** Server-thread only, Minecraft-independent roster and invitation rules.
 * Stable team UUIDs are independent of their changeable public tags. */
final class TeamBook {
    static final int MAX_TAG=12, MAX_NAME=24, MAX_MEMBERS=128, MAX_TEAMS=4096;
    static final int MAX_INVITES_PER_PLAYER=8, MAX_INVITES_TOTAL=4096;
    static final long INVITE_TICKS=5*60*20L;

    enum Result {
        OK, ALREADY_MEMBER, NOT_MEMBER, NOT_LEADER, INVALID_TAG, TAG_TAKEN,
        INVALID_NAME, LIMIT, ALREADY_INVITED, NO_INVITE, TARGET_MEMBER,
        NO_PLAYER, SELF, TRANSFER_FIRST
    }

    record Member(UUID id,String account) {}
    record Info(UUID id,UUID leader,String tag,String name,List<Member> members) {
        Info { members=List.copyOf(members); }
    }
    private static final class Team {
        final UUID id;
        UUID leader;
        String tag,name;
        final LinkedHashMap<UUID,String> members=new LinkedHashMap<>();
        Team(Info info){
            id=info.id;leader=info.leader;tag=info.tag;name=info.name;
            for(Member m:info.members)members.put(m.id,m.account);
        }
        Info snapshot(){return new Info(id,leader,tag,name,members.entrySet().stream()
            .map(e->new Member(e.getKey(),e.getValue())).toList());}
    }
    private final Map<UUID,Team> teams=new LinkedHashMap<>();
    private final Map<UUID,Team> players=new HashMap<>();
    private final Map<String,Team> tags=new HashMap<>();
    // Invitations deliberately expire on restart. Neither recipient nor team can
    // be forged by a client; accepting requires a live invitation for its UUID.
    private final Map<UUID,LinkedHashMap<UUID,Long>> invites=new HashMap<>();
    private int inviteCount;

    static String normalizedTag(String tag,int max){
        if(tag==null || !tag.matches("[a-zA-Z0-9]{2,"+Math.clamp(max,2,MAX_TAG)+"}"))return null;
        return tag.toUpperCase(Locale.ROOT);
    }
    static String normalizedName(String name){
        if(name==null)return null;
        String value=name.strip();
        if(value.isEmpty()||value.codePointCount(0,value.length())>MAX_NAME)return null;
        return value.codePoints().allMatch(c->Character.isLetterOrDigit(c)||c==' '||c=='-'||c=='_')?value:null;
    }
    private static boolean validAccount(String s){
        return s!=null && s.matches("[A-Za-z0-9_]{1,32}");
    }
    boolean restore(Info info){
        if(info==null||info.id==null||info.leader==null||teams.size()>=MAX_TEAMS||teams.containsKey(info.id)
            ||!Objects.equals(normalizedTag(info.tag,MAX_TAG),info.tag)||info.tag==null||tags.containsKey(info.tag)
            ||!Objects.equals(normalizedName(info.name),info.name)||info.name==null
            ||info.members.isEmpty()||info.members.size()>MAX_MEMBERS)return false;
        Set<UUID> members=new HashSet<>();
        for(Member m:info.members)
            if(m.id==null||!validAccount(m.account)||players.containsKey(m.id)||!members.add(m.id))return false;
        if(!members.contains(info.leader))return false;
        Team team=new Team(info);teams.put(team.id,team);tags.put(team.tag,team);
        team.members.keySet().forEach(id->players.put(id,team));return true;
    }
    Info info(UUID player){Team t=players.get(player);return t==null?null:t.snapshot();}
    UUID teamId(UUID player){Team t=players.get(player);return t==null?null:t.id;}
    String tag(UUID player){Team t=players.get(player);return t==null?null:t.tag;}
    boolean sameTeam(UUID a,UUID b){Team t=players.get(a);return t!=null&&t==players.get(b);}
    List<Info> all(){return teams.values().stream().map(Team::snapshot).toList();}
    Result create(UUID player,String account,String tag,String name,int maxTag){
        if(players.containsKey(player))return Result.ALREADY_MEMBER;
        tag=normalizedTag(tag,maxTag);name=normalizedName(name);
        if(tag==null)return Result.INVALID_TAG;if(name==null)return Result.INVALID_NAME;
        if(tags.containsKey(tag))return Result.TAG_TAKEN;
        if(teams.size()>=MAX_TEAMS||!validAccount(account))return Result.LIMIT;
        if(!restore(new Info(UUID.randomUUID(),player,tag,name,List.of(new Member(player,account)))))return Result.LIMIT;
        removeInvites(player);return Result.OK;
    }
    private Result leader(UUID actor,Team t){return t==null?Result.NOT_MEMBER:!t.leader.equals(actor)?Result.NOT_LEADER:Result.OK;}
    boolean refreshName(UUID id,String account){
        Team t=players.get(id);if(t==null||!validAccount(account)||Objects.equals(t.members.get(id),account))return false;
        t.members.put(id,account);return true;
    }
    Result rename(UUID actor,String name){
        Team t=players.get(actor);Result r=leader(actor,t);if(r!=Result.OK)return r;
        name=normalizedName(name);if(name==null)return Result.INVALID_NAME;t.name=name;return Result.OK;
    }
    Result retag(UUID actor,String tag,int maxTag){
        Team t=players.get(actor);Result r=leader(actor,t);if(r!=Result.OK)return r;
        tag=normalizedTag(tag,maxTag);if(tag==null)return Result.INVALID_TAG;
        if(tags.containsKey(tag)&&tags.get(tag)!=t)return Result.TAG_TAKEN;
        tags.remove(t.tag);t.tag=tag;tags.put(tag,t);return Result.OK;
    }
    private void expire(long now){
        for(var it=invites.entrySet().iterator();it.hasNext();){
            var e=it.next();int before=e.getValue().size();
            e.getValue().entrySet().removeIf(x->x.getValue()<=now||!teams.containsKey(x.getKey()));
            inviteCount-=before-e.getValue().size();if(e.getValue().isEmpty())it.remove();
        }
    }
    private void removeInvites(UUID player){
        var removed=invites.remove(player);if(removed!=null)inviteCount-=removed.size();
    }
    private void removeInvite(UUID player,UUID team){
        var pending=invites.get(player);if(pending==null)return;
        if(pending.remove(team)!=null)inviteCount--;
        if(pending.isEmpty())invites.remove(player);
    }
    Result invite(UUID actor,UUID target,long now,int maxMembers){
        Team t=players.get(actor);Result r=leader(actor,t);if(r!=Result.OK)return r;
        if(actor.equals(target))return Result.SELF;
        if(players.containsKey(target))return Result.TARGET_MEMBER;
        if(t.members.size()>=Math.clamp(maxMembers,1,MAX_MEMBERS))return Result.LIMIT;
        expire(now);
        var pending=invites.get(target);
        if(pending!=null&&pending.containsKey(t.id))return Result.ALREADY_INVITED;
        if(inviteCount>=MAX_INVITES_TOTAL||pending!=null&&pending.size()>=MAX_INVITES_PER_PLAYER)return Result.LIMIT;
        invites.computeIfAbsent(target,k->new LinkedHashMap<>()).put(t.id,now+INVITE_TICKS);inviteCount++;
        return Result.OK;
    }
    List<Info> pending(UUID player,long now){
        expire(now);var invitations=invites.get(player);
        return invitations==null?List.of():invitations.keySet().stream().map(teams::get).filter(Objects::nonNull).map(Team::snapshot).toList();
    }
    private Team byTag(String raw){
        // Clickable invitations use immutable UUIDs; typed commands may use tags.
        try{return teams.get(UUID.fromString(raw));}catch(IllegalArgumentException ignored){}
        String tag=normalizedTag(raw,MAX_TAG);return tag==null?null:tags.get(tag);
    }
    Result accept(UUID actor,String account,String raw,long now,int maxMembers){
        if(players.containsKey(actor))return Result.ALREADY_MEMBER;
        expire(now);Team t=byTag(raw);var pending=invites.get(actor);
        if(t==null||pending==null||!pending.containsKey(t.id))return Result.NO_INVITE;
        if(t.members.size()>=Math.clamp(maxMembers,1,MAX_MEMBERS)||!validAccount(account))return Result.LIMIT;
        t.members.put(actor,account);players.put(actor,t);removeInvites(actor);return Result.OK;
    }
    Result decline(UUID actor,String raw,long now){
        expire(now);Team t=byTag(raw);var pending=invites.get(actor);
        if(t==null||pending==null||!pending.containsKey(t.id))return Result.NO_INVITE;
        removeInvite(actor,t.id);return Result.OK;
    }
    UUID memberNamed(UUID actor,String name){
        Team t=players.get(actor);if(t==null||name==null)return null;
        // Exact UUID lookup also allows an offline member to be managed after
        // username changes; account names are never authority.
        try{UUID id=UUID.fromString(name);if(t.members.containsKey(id))return id;}catch(IllegalArgumentException ignored){}
        UUID found=null;for(var e:t.members.entrySet())if(e.getValue().equalsIgnoreCase(name)){
            if(found!=null)return null;found=e.getKey();
        }
        return found;
    }
    Result kick(UUID actor,UUID target){
        Team t=players.get(actor);Result r=leader(actor,t);if(r!=Result.OK)return r;
        if(actor.equals(target))return Result.SELF;
        if(!t.members.containsKey(target))return Result.NO_PLAYER;
        t.members.remove(target);players.remove(target);return Result.OK;
    }
    Result transfer(UUID actor,UUID target){
        Team t=players.get(actor);Result r=leader(actor,t);if(r!=Result.OK)return r;
        if(actor.equals(target))return Result.SELF;
        if(!t.members.containsKey(target))return Result.NO_PLAYER;t.leader=target;return Result.OK;
    }
    private void removeTeam(Team t){
        teams.remove(t.id);tags.remove(t.tag);t.members.keySet().forEach(players::remove);
        for(var it=invites.entrySet().iterator();it.hasNext();){
            var e=it.next();if(e.getValue().remove(t.id)!=null)inviteCount--;
            if(e.getValue().isEmpty())it.remove();
        }
    }
    Result leave(UUID actor){
        Team t=players.get(actor);if(t==null)return Result.NOT_MEMBER;
        if(t.leader.equals(actor)){
            if(t.members.size()>1)return Result.TRANSFER_FIRST;removeTeam(t);
        }else{t.members.remove(actor);players.remove(actor);}
        return Result.OK;
    }
    Result disband(UUID actor){
        Team t=players.get(actor);Result r=leader(actor,t);if(r!=Result.OK)return r;
        removeTeam(t);return Result.OK;
    }
}
