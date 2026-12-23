package org.spongepowered.configurate.reactive;

public interface TransactionalSubscriber<V> extends Subscriber<V> {
   @Override
   default void submit(V item) {
      try {
         this.beginTransaction(item);
         this.commit();
      } catch (TransactionFailedException ex) {
         this.rollback();
      } catch (Exception ex) {
         this.rollback();
         throw ex;
      }
   }

   void beginTransaction(V newValue) throws TransactionFailedException;

   void commit();

   void rollback();
}
