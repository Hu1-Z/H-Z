package org.admany.quantified.core.common.network.transport;

import java.io.Closeable;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;
import java.util.logging.Level;
import java.util.logging.Logger;

public final class TcpServer implements Closeable {
   private static final Logger LOGGER = Logger.getLogger(TcpServer.class.getName());
   private final ServerSocket serverSocket;
   private final ExecutorService acceptor;
   private final Consumer<TcpTransport> onClient;
   private final AtomicBoolean running = new AtomicBoolean(true);

   public TcpServer(int port, Consumer<TcpTransport> onClient) throws IOException {
      this.serverSocket = new ServerSocket(port);
      this.onClient = onClient;
      this.acceptor = Executors.newSingleThreadExecutor(r -> {
         Thread t = new Thread(r, "quantified-tcp-acceptor-" + port);
         t.setDaemon(true);
         return t;
      });
      this.acceptor.submit(this::acceptLoop);
   }

   private void acceptLoop() {
      while (this.running.get()) {
         try {
            Socket socket = this.serverSocket.accept();
            TcpTransport transport = TcpTransport.fromAccepted(socket);
            if (this.onClient != null) {
               this.onClient.accept(transport);
            }
         } catch (SocketException se) {
            if (this.running.get()) {
               LOGGER.log(Level.WARNING, "TCP server socket error", se);
            }
            break;
         } catch (IOException e) {
            if (this.running.get()) {
               LOGGER.log(Level.WARNING, "TCP server accept error", e);
            }
         }
      }
   }

   public int getPort() {
      return this.serverSocket.getLocalPort();
   }

   @Override
   public void close() {
      if (this.running.getAndSet(false)) {
         try {
            this.serverSocket.close();
         } catch (IOException var2) {
         }

         this.acceptor.shutdownNow();
      }
   }
}
