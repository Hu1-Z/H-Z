package dev.hz.undead;

import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;

public final class TeamDataTest {
    private static void check(boolean ok,String message){if(!ok)throw new AssertionError(message);}
    public static void main(String[] args){
        var data=new TeamData();var a=new UUID(2,1);var b=new UUID(2,2);var c=new UUID(2,3);
        check(data.book.create(a,"Alpha","HZ","Дозор",5)==TeamBook.Result.OK,"create");
        check(data.book.invite(a,b,0,32)==TeamBook.Result.OK,"invite");
        check(data.book.accept(b,"Bravo","HZ",1,32)==TeamBook.Result.OK,"accept");
        check(data.book.transfer(a,b)==TeamBook.Result.OK,"transfer");
        check(data.book.invite(b,c,2,32)==TeamBook.Result.OK,"pending");
        var nbt=data.save(new CompoundTag(),null);
        check(nbt.getInt("schema")==1,"schema");
        var entries=nbt.getList("teams",Tag.TAG_COMPOUND);entries.add(entries.getCompound(0).copy());
        var next=TeamData.load(nbt,null);
        check(next.book.all().size()==1&&next.book.sameTeam(a,b),"restore deduplicates");
        var info=next.book.info(a);
        check(info.leader().equals(b)&&info.id().equals(data.book.teamId(a))&&"Дозор".equals(info.name()),"persist identity and leader");
        check(next.book.pending(c,3).isEmpty(),"invitations do not survive restart");
        check(next.book.kick(a,b)==TeamBook.Result.NOT_LEADER,"permissions persist");
        check(next.book.kick(b,a)==TeamBook.Result.OK&&next.book.tag(a)==null,"removal");
        Component hidden=Component.literal("Hidden alias");
        Component server=TeamPresentation.withTag(Component.literal("Account"),"HZ");
        Component combined=TeamPresentation.preserveTabTag(hidden,server);
        check(combined.getSiblings().size()==2&&combined.getSiblings().getFirst().getContents() instanceof TranslatableContents,"prefix recognized after HiddenNames");
        check(combined.getSiblings().getLast().equals(hidden),"preserves alias");
        check(TeamPresentation.preserveTabTag(server,server)==server,"no double prefix");
        check(TeamPresentation.preserveTabTag(hidden,null)==hidden,"untagged unchanged");
        System.out.println("HZTeam NBT round trip, offline roster, transient invitations and TAB decoration passed");
    }
}
