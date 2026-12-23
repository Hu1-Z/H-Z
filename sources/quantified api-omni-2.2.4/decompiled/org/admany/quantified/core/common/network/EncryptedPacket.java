package org.admany.quantified.core.common.network;

import java.nio.ByteBuffer;
import java.security.SecureRandom;
import java.util.Arrays;
import javax.crypto.Cipher;
import javax.crypto.Mac;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;

public final class EncryptedPacket {
   private static final int VERSION = 2;
   private static final int HEADER_SIZE = 76;
   private static final int GCM_TAG_LENGTH = 128;
   private static final SecureRandom RANDOM = new SecureRandom();
   private final int version;
   private final long sequenceNumber;
   private final byte[] encryptedPayload;
   private final byte[] iv;
   private final byte[] authTag;
   private final byte[] hmac;

   private EncryptedPacket(int version, long sequenceNumber, byte[] encryptedPayload, byte[] iv, byte[] authTag, byte[] hmac) {
      this.version = version;
      this.sequenceNumber = sequenceNumber;
      this.encryptedPayload = (byte[])encryptedPayload.clone();
      this.iv = (byte[])iv.clone();
      this.authTag = (byte[])authTag.clone();
      this.hmac = (byte[])hmac.clone();
   }

   public static EncryptedPacket encrypt(byte[] plaintext, byte[] aesKey, byte[] hmacKey, long sequenceNumber) throws Exception {
      if (plaintext != null && aesKey != null && hmacKey != null && aesKey.length == 32 && hmacKey.length == 32) {
         byte[] iv = new byte[12];
         RANDOM.nextBytes(iv);
         Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
         SecretKeySpec keySpec = new SecretKeySpec(aesKey, "AES");
         GCMParameterSpec gcmSpec = new GCMParameterSpec(128, iv);
         cipher.init(1, keySpec, gcmSpec);
         byte[] encrypted = cipher.doFinal(plaintext);
         byte[] encryptedPayload = Arrays.copyOf(encrypted, encrypted.length - 16);
         byte[] tag = Arrays.copyOfRange(encrypted, encrypted.length - 16, encrypted.length);
         Mac mac = Mac.getInstance("HmacSHA256");
         SecretKeySpec hmacSpec = new SecretKeySpec(hmacKey, "HmacSHA256");
         mac.init(hmacSpec);
         mac.update(ByteBuffer.allocate(12).putInt(2).putLong(sequenceNumber).array());
         mac.update(encryptedPayload);
         mac.update(tag);
         byte[] hmacValue = mac.doFinal();
         return new EncryptedPacket(2, sequenceNumber, encryptedPayload, iv, tag, hmacValue);
      } else {
         throw new IllegalArgumentException("Invalid parameters for encryption");
      }
   }

   public byte[] decrypt(byte[] aesKey, byte[] hmacKey, long expectedSequence) throws Exception {
      if (aesKey == null || hmacKey == null || aesKey.length != 32 || hmacKey.length != 32) {
         throw new IllegalArgumentException("Invalid key for decryption");
      }

      if (this.sequenceNumber <= expectedSequence) {
         throw new SecurityException("Replay attack detected: sequence number " + this.sequenceNumber + " <= " + expectedSequence);
      }

      Mac mac = Mac.getInstance("HmacSHA256");
      SecretKeySpec hmacSpec = new SecretKeySpec(hmacKey, "HmacSHA256");
      mac.init(hmacSpec);
      mac.update(ByteBuffer.allocate(12).putInt(this.version).putLong(this.sequenceNumber).array());
      mac.update(this.encryptedPayload);
      mac.update(this.authTag);
      byte[] computedHmac = mac.doFinal();
      if (!Arrays.equals(this.hmac, computedHmac)) {
         throw new SecurityException("HMAC verification failed");
      }

      Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
      SecretKeySpec keySpec = new SecretKeySpec(aesKey, "AES");
      GCMParameterSpec gcmSpec = new GCMParameterSpec(128, this.iv);
      cipher.init(2, keySpec, gcmSpec);
      byte[] encryptedWithTag = new byte[this.encryptedPayload.length + this.authTag.length];
      System.arraycopy(this.encryptedPayload, 0, encryptedWithTag, 0, this.encryptedPayload.length);
      System.arraycopy(this.authTag, 0, encryptedWithTag, this.encryptedPayload.length, this.authTag.length);
      return cipher.doFinal(encryptedWithTag);
   }

   public byte[] toBytes() {
      ByteBuffer buffer = ByteBuffer.allocate(76 + this.encryptedPayload.length);
      buffer.putInt(this.version);
      buffer.putInt(this.encryptedPayload.length);
      buffer.putLong(this.sequenceNumber);
      buffer.put(this.hmac);
      buffer.put(this.iv);
      buffer.put(this.authTag);
      buffer.put(this.encryptedPayload);
      return buffer.array();
   }

   public static EncryptedPacket fromBytes(byte[] data) {
      if (data.length < 76) {
         throw new IllegalArgumentException("Packet data too short");
      }

      ByteBuffer buffer = ByteBuffer.wrap(data);
      int version = buffer.getInt();
      int payloadLen = buffer.getInt();
      long sequenceNumber = buffer.getLong();
      if (version != 2) {
         throw new IllegalArgumentException("Unsupported packet version: " + version);
      }

      if (data.length != 76 + payloadLen) {
         throw new IllegalArgumentException("Invalid packet length");
      }

      byte[] hmac = new byte[32];
      buffer.get(hmac);
      byte[] iv = new byte[12];
      buffer.get(iv);
      byte[] tag = new byte[16];
      buffer.get(tag);
      byte[] encryptedPayload = new byte[payloadLen];
      buffer.get(encryptedPayload);
      return new EncryptedPacket(version, sequenceNumber, encryptedPayload, iv, tag, hmac);
   }

   public int getVersion() {
      return this.version;
   }

   public long getSequenceNumber() {
      return this.sequenceNumber;
   }

   public int getPayloadLength() {
      return this.encryptedPayload.length;
   }
}
