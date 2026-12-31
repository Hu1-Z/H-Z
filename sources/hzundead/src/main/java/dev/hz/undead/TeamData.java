package dev.hz.undead;

import java.util.*;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;

/** One global SavedData in Overworld, shared by every dimension. */
final class TeamData extends SavedData {
    private static final Factory<TeamData> FACTORY=new Factory<>(TeamData::new,TeamData::load,null);
    final TeamBook book=new TeamBook();
    static TeamData get(MinecraftServer server){
        return server.overworld().getDataStorage().computeIfAbsent(FACTORY,"hzundead_teams");
    }
    static TeamData load(CompoundTag tag,HolderLookup.Provider lookup){
        TeamData data=new TeamData();
        ListTag teams=tag.getList("teams",Tag.TAG_COMPOUND);
        for(int i=0;i<Math.min(TeamBook.MAX_TEAMS,teams.size());i++){
            CompoundTag t=teams.getCompound(i);
            if(!t.hasUUID("id")||!t.hasUUID("leader"))continue;
            ListTag list=t.getList("members",Tag.TAG_COMPOUND);
            if(list.size()>TeamBook.MAX_MEMBERS)continue;
            List<TeamBook.Member> members=new ArrayList<>();
            for(int j=0;j<list.size();j++){
                CompoundTag m=list.getCompound(j);
                if(m.hasUUID("id"))members.add(new TeamBook.Member(m.getUUID("id"),m.getString("account")));
            }
            if(members.size()!=list.size())continue;
            data.book.restore(new TeamBook.Info(t.getUUID("id"),t.getUUID("leader"),t.getString("tag"),t.getString("name"),members));
        }
        return data;
    }
    @Override public CompoundTag save(CompoundTag tag,HolderLookup.Provider lookup){
        ListTag teams=new ListTag();
        for(TeamBook.Info info:book.all()){
            CompoundTag t=new CompoundTag();t.putUUID("id",info.id());t.putUUID("leader",info.leader());
            t.putString("tag",info.tag());t.putString("name",info.name());ListTag members=new ListTag();
            for(TeamBook.Member member:info.members()){
                CompoundTag m=new CompoundTag();m.putUUID("id",member.id());m.putString("account",member.account());members.add(m);
            }
            t.put("members",members);teams.add(t);
        }
        tag.putInt("schema",1);tag.put("teams",teams);return tag;
    }
}
