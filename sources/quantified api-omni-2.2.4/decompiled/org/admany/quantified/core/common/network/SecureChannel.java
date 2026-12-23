package org.admany.quantified.core.common.network;

import java.security.KeyFactory;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.SecureRandom;
import java.security.spec.X509EncodedKeySpec;
import java.util.Arrays;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;
import javax.crypto.KeyAgreement;

public final class SecureChannel {
   private static final String ECDH_ALGORITHM = "ECDH";
   private static final SecureRandom RANDOM = new SecureRandom();
   private final UUID channelId;
   private final AtomicReference<SecureChannel.ChannelState> state;
   private final AtomicReference<SecureChannel.KeyExchangeData> pendingKeys;
   private final AtomicReference<SecureChannel.SessionKey> sessionKey;
   private final AtomicLong sequenceCounter;
   private final AtomicLong lastSequence;

   public SecureChannel(UUID channelId) {
      this.channelId = channelId;
      this.state = new AtomicReference<>(SecureChannel.ChannelState.INITIALIZING);
      this.pendingKeys = new AtomicReference<>(null);
      this.sessionKey = new AtomicReference<>(null);
      this.sequenceCounter = new AtomicLong(0L);
      this.lastSequence = new AtomicLong(0L);
   }

   public UUID getChannelId() {
      return this.channelId;
   }

   public SecureChannel.KeyExchangeData initialize() throws NoSuchAlgorithmException {
      KeyPairGenerator keyGen = KeyPairGenerator.getInstance("ECDH");
      keyGen.initialize(256, RANDOM);
      KeyPair keyPair = keyGen.generateKeyPair();
      SecureChannel.KeyExchangeData keys = new SecureChannel.KeyExchangeData(this.channelId, keyPair.getPublic(), keyPair.getPrivate());
      this.pendingKeys.set(keys);
      this.state.set(SecureChannel.ChannelState.HANDSHAKING);
      return keys;
   }

   public void completeKeyExchange(SecureChannel.KeyExchangeData localKeys, PublicKey remotePublicKey) throws Exception {
      KeyAgreement keyAgreement = KeyAgreement.getInstance("ECDH");
      keyAgreement.init(localKeys.privateKey);
      keyAgreement.doPhase(remotePublicKey, true);
      byte[] sharedSecret = keyAgreement.generateSecret();
      MessageDigest digest = MessageDigest.getInstance("SHA-256");
      digest.update(sharedSecret);
      digest.update("aes".getBytes());
      byte[] aesKey = Arrays.copyOf(digest.digest(), 32);
      digest.reset();
      digest.update(sharedSecret);
      digest.update("hmac".getBytes());
      byte[] hmacKey = Arrays.copyOf(digest.digest(), 32);
      SecureChannel.SessionKey key = new SecureChannel.SessionKey(aesKey, hmacKey);
      this.sessionKey.set(key);
      this.state.set(SecureChannel.ChannelState.ESTABLISHED);
      Arrays.fill(sharedSecret, (byte)0);
   }

   public EncryptedPacket encrypt(byte[] data) throws Exception {
      SecureChannel.SessionKey key = this.sessionKey.get();
      if (key != null && this.state.get() == SecureChannel.ChannelState.ESTABLISHED) {
         long seq = this.sequenceCounter.incrementAndGet();
         return EncryptedPacket.encrypt(data, key.aesKey, key.hmacKey, seq);
      } else {
         throw new IllegalStateException("Channel not established");
      }
   }

   public byte[] decrypt(EncryptedPacket packet) throws Exception {
      SecureChannel.SessionKey key = this.sessionKey.get();
      if (key != null && this.state.get() == SecureChannel.ChannelState.ESTABLISHED) {
         byte[] result = packet.decrypt(key.aesKey, key.hmacKey, this.lastSequence.get());
         this.lastSequence.set(packet.getSequenceNumber());
         return result;
      } else {
         throw new IllegalStateException("Channel not established");
      }
   }

   public SecureChannel.ChannelState getState() {
      return this.state.get();
   }

   public void rotateKey() {
      SecureChannel.SessionKey oldKey = this.sessionKey.get();
      if (oldKey != null) {
         SecureChannel.SessionKey newSessionKey = new SecureChannel.SessionKey();
         this.sessionKey.set(newSessionKey);
         Arrays.fill(oldKey.aesKey, (byte)0);
         Arrays.fill(oldKey.hmacKey, (byte)0);
      }
   }

   public void close() {
      SecureChannel.SessionKey key = this.sessionKey.getAndSet(null);
      if (key != null) {
         Arrays.fill(key.aesKey, (byte)0);
         Arrays.fill(key.hmacKey, (byte)0);
      }

      this.pendingKeys.set(null);
      this.lastSequence.set(0L);
      this.state.set(SecureChannel.ChannelState.CLOSED);
   }

   public SecureChannel.KeyExchangeData getPendingKeys() {
      return this.pendingKeys.get();
   }

   public static PublicKey decodePublicKey(byte[] encoded) throws Exception {
      if (encoded != null && encoded.length != 0) {
         KeyFactory kf = KeyFactory.getInstance("ECDH");
         return kf.generatePublic(new X509EncodedKeySpec(encoded));
      } else {
         throw new IllegalArgumentException("Public key bytes missing");
      }
   }

   public enum ChannelState {
      INITIALIZING,
      HANDSHAKING,
      ESTABLISHED,
      CLOSED;
   }

   public static final class KeyExchangeData {
      public final UUID channelId;
      public final PublicKey publicKey;
      public final PrivateKey privateKey;

      public KeyExchangeData(UUID channelId, PublicKey publicKey, PrivateKey privateKey) {
         this.channelId = channelId;
         this.publicKey = publicKey;
         this.privateKey = privateKey;
      }
   }

   private static final class SessionKey {
      final byte[] aesKey;
      final byte[] hmacKey;

      SessionKey(byte[] aesKey, byte[] hmacKey) {
         this.aesKey = (byte[])aesKey.clone();
         this.hmacKey = (byte[])hmacKey.clone();
      }

      SessionKey() {
         this.aesKey = new byte[32];
         SecureChannel.RANDOM.nextBytes(this.aesKey);
         this.hmacKey = new byte[32];
         SecureChannel.RANDOM.nextBytes(this.hmacKey);
      }
   }
}
