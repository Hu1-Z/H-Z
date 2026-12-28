package dev.hz.undead;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Arrays;

/** PIN verifier: no plaintext PIN is persisted or sent to clients. */
final class LockPin {
    private static final SecureRandom RANDOM = new SecureRandom();
    private final byte[] salt, digest;
    private LockPin(byte[] salt, byte[] digest){this.salt=salt.clone();this.digest=digest.clone();}
    static boolean valid(String pin){
        if(pin==null||pin.length()<4||pin.length()>6)return false;
        for(int i=0;i<pin.length();i++)if(pin.charAt(i)<'0'||pin.charAt(i)>'9')return false;
        return true;
    }
    static LockPin create(String pin){
        if(!valid(pin))throw new IllegalArgumentException("Invalid PIN");
        byte[] salt=new byte[16];RANDOM.nextBytes(salt);return new LockPin(salt,hash(salt,pin));
    }
    static LockPin load(byte[] salt,byte[] digest){
        return salt.length==16&&digest.length==32?new LockPin(salt,digest):null;
    }
    boolean matches(String pin){return valid(pin)&&MessageDigest.isEqual(digest,hash(salt,pin));}
    byte[] salt(){return salt.clone();}
    byte[] digest(){return digest.clone();}
    private static byte[] hash(byte[] salt,String pin){
        try{
            MessageDigest md=MessageDigest.getInstance("SHA-256");md.update(salt);
            return md.digest(pin.getBytes(StandardCharsets.US_ASCII));
        }catch(NoSuchAlgorithmException e){throw new IllegalStateException(e);}
    }
}
