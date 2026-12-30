package dev.hz.undead;

import java.util.UUID;
import java.util.List;

public final class TeamBookTest {
    private static void check(boolean ok,String message){if(!ok)throw new AssertionError(message);}
    private static void expect(TeamBook.Result expected,TeamBook.Result actual){check(expected==actual,expected+" != "+actual);}
    public static void main(String[] args){
        var b=new TeamBook();
        UUID a=new UUID(1,1),c=new UUID(1,2),d=new UUID(1,3),e=new UUID(1,4),f=new UUID(1,5);
        expect(TeamBook.Result.INVALID_TAG,b.create(a,"Alpha","A","Team A",5));
        expect(TeamBook.Result.INVALID_TAG,b.create(a,"Alpha","TOOLONG","Team A",5));
        expect(TeamBook.Result.INVALID_NAME,b.create(a,"Alpha","AA","§aFake",5));
        expect(TeamBook.Result.OK,b.create(a,"Alpha","hz","Дозор Севера",5));
        UUID team=b.teamId(a);check("HZ".equals(b.tag(a)),"normalized tag");
        expect(TeamBook.Result.ALREADY_MEMBER,b.create(a,"Alpha","BB","Other",5));
        expect(TeamBook.Result.TAG_TAKEN,b.create(c,"Bravo","hZ","Other",5));
        expect(TeamBook.Result.NO_INVITE,b.accept(c,"Bravo","HZ",0,3));
        expect(TeamBook.Result.OK,b.invite(a,c,100,3));
        expect(TeamBook.Result.ALREADY_INVITED,b.invite(a,c,101,3));
        expect(TeamBook.Result.NO_INVITE,b.accept(c,"Bravo","HZ",100+TeamBook.INVITE_TICKS,3));
        expect(TeamBook.Result.OK,b.invite(a,c,10000,3));
        expect(TeamBook.Result.OK,b.retag(a,"WAR",5));
        expect(TeamBook.Result.NO_INVITE,b.accept(c,"Bravo","HZ",10001,3));
        check(b.pending(c,10001).getFirst().tag().equals("WAR"),"invite follows stable team id");
        expect(TeamBook.Result.OK,b.accept(c,"Bravo",team.toString(),10002,3));
        check(b.sameTeam(a,c)&&b.teamId(c).equals(team),"join stable identity");
        expect(TeamBook.Result.NOT_LEADER,b.invite(c,d,10005,3));
        expect(TeamBook.Result.NOT_LEADER,b.retag(c,"NO",5));
        expect(TeamBook.Result.NOT_LEADER,b.kick(c,a));
        expect(TeamBook.Result.NOT_LEADER,b.rename(c,"Wrong"));
        expect(TeamBook.Result.TRANSFER_FIRST,b.leave(a));
        expect(TeamBook.Result.OK,b.invite(a,d,10010,3));
        expect(TeamBook.Result.OK,b.invite(a,e,10010,3));
        expect(TeamBook.Result.OK,b.decline(e,"WAR",10011));
        expect(TeamBook.Result.NO_INVITE,b.accept(e,"Echo","WAR",10011,3));
        expect(TeamBook.Result.OK,b.accept(d,"Delta","WAR",10012,3));
        expect(TeamBook.Result.LIMIT,b.invite(a,f,10013,3));
        check(b.info(a).members().size()==3,"member limit");
        expect(TeamBook.Result.OK,b.transfer(a,c));
        expect(TeamBook.Result.OK,b.kick(c,d));
        check(b.teamId(d)==null&&!b.sameTeam(a,d),"kick removes membership");
        expect(TeamBook.Result.OK,b.leave(a));
        check(b.teamId(a)==null&&b.teamId(c).equals(team),"leave retains team");
        check(b.refreshName(c,"Bravo2")&&c.equals(b.memberNamed(c,"Bravo2")),"account rename");
        expect(TeamBook.Result.OK,b.rename(c,"New Name"));
        expect(TeamBook.Result.OK,b.invite(c,f,10015,3));
        expect(TeamBook.Result.OK,b.disband(c));
        check(b.pending(f,10016).isEmpty()&&b.tag(c)==null,"disband clears tags and invites");
        expect(TeamBook.Result.OK,b.create(f,"Fox","war","New Team",5));
        check(!team.equals(b.teamId(f)),"new team never inherits previous identity");
        expect(TeamBook.Result.OK,b.leave(f));
        check(b.all().isEmpty(),"last leader leaves cleanly");
        var restore=new TeamBook();
        var info=new TeamBook.Info(team,a,"HZ","Team",List.of(new TeamBook.Member(a,"Alpha"),new TeamBook.Member(c,"Bravo")));
        check(restore.restore(info),"restore valid");
        check(!restore.restore(new TeamBook.Info(UUID.randomUUID(),a,"AA","Bad",List.of(new TeamBook.Member(a,"Alpha")))),"duplicate membership rejected");
        check(!restore.restore(new TeamBook.Info(UUID.randomUUID(),e,"HZ","Bad",List.of(new TeamBook.Member(e,"Echo")))),"duplicate tag rejected");
        check(!restore.restore(new TeamBook.Info(UUID.randomUUID(),e,"AA","Bad",List.of(new TeamBook.Member(f,"Fox")))),"missing leader rejected");
        System.out.println("HZTeam rules: permissions, unique tags, stable identity, invitations, expiry, transfer, leave and disband passed");
    }
}
