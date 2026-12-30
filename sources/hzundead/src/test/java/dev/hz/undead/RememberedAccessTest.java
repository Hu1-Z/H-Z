package dev.hz.undead;

import java.util.UUID;

public final class RememberedAccessTest {
    private static void check(boolean ok,String message){if(!ok)throw new AssertionError(message);}
    public static void main(String[] args){
        UUID a=new UUID(1,1),b=new UUID(1,2),c=new UUID(1,3);
        RememberedAccess lock=new RememberedAccess(),other=new RememberedAccess();
        check(!lock.contains(a),"no access before authentication");
        lock.grant(a);lock.grant(b);lock.grant(a);
        check(lock.contains(a)&&lock.contains(b)&&lock.players().size()==2,"per-player durable grants");
        check(!other.contains(a),"per lock");
        RememberedAccess reloaded=new RememberedAccess();lock.players().forEach(reloaded::grant);
        check(reloaded.contains(a)&&reloaded.contains(b),"restore persisted UUIDs");
        reloaded.resetTo(a);
        check(reloaded.contains(a)&&!reloaded.contains(b)&&!reloaded.contains(c),"PIN rotation revokes previous users");
        for(int i=0;i<RememberedAccess.LIMIT+1;i++)reloaded.grant(new UUID(2,i));
        check(reloaded.players().size()==RememberedAccess.LIMIT&&!reloaded.contains(new UUID(2,0)),"bounded data");
        reloaded.clear();check(reloaded.players().isEmpty(),"removal");
        System.out.println("Per-lock remembered access, UUID restore, PIN revocation and bounds passed");
    }
}
