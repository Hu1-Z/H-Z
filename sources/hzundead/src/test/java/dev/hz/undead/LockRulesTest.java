package dev.hz.undead;

import java.util.Arrays;

public final class LockRulesTest {
    private static void check(boolean ok,String message){if(!ok)throw new AssertionError(message);}
    public static void main(String[] args){
        for(String invalid:new String[]{"","1","123","1234567","1a23","１２３４"," 123","-123"}){
            check(!LockPin.valid(invalid),"invalid PIN "+invalid);
        }
        check(LockPin.valid("0000")&&LockPin.valid("012345"),"leading zero and lengths");
        LockPin first=LockPin.create("012345"),second=LockPin.create("012345");
        check(first.matches("012345")&&!first.matches("012344"),"verify candidate");
        check(!Arrays.equals(first.salt(),second.salt())&&!Arrays.equals(first.digest(),second.digest()),"independent salts");
        check(LockPin.load(first.salt(),first.digest()).matches("012345"),"verifier persistence");
        check(LockPin.load(new byte[0],new byte[32])==null,"invalid verifier fails closed");
        byte[] copy=first.digest();copy[0]^=1;check(first.matches("012345"),"defensive copy");
        check(LockRules.controlDistance(6,0,0,6)&&LockRules.controlDistance(3,3,3,6),"radius boundaries");
        check(!LockRules.controlDistance(6,1,0,6)&&!LockRules.controlDistance(0,7,0,6),"vertical and Euclidean bounds");
        check(!LockRules.controlDistance(Integer.MIN_VALUE,0,0,6),"overflow guarded");
        int fails=0;for(int i=0;i<12;i++)fails=LockRules.nextFailures(fails);
        check(fails==5&&LockRules.locked(599,600)&&!LockRules.locked(600,600),"lockout boundaries");
        System.out.println("PIN validation, unique salts, serialized verifier, cooldown and control radius passed");
    }
}
