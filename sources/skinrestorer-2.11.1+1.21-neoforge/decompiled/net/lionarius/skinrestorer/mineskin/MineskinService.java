package net.lionarius.skinrestorer.mineskin;

import com.mojang.authlib.properties.Property;
import it.unimi.dsi.fastutil.Pair;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpResponse.BodyHandlers;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Optional;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ThreadFactory;
import net.lionarius.skinrestorer.SkinRestorer;
import net.lionarius.skinrestorer.config.Config;
import net.lionarius.skinrestorer.config.provider.MineskinProviderConfig;
import net.lionarius.skinrestorer.skin.SkinVariant;
import net.lionarius.skinrestorer.skin.provider.SkinSigner;
import net.lionarius.skinrestorer.util.JsonUtils;
import net.lionarius.skinrestorer.util.PlayerUtils;
import net.lionarius.skinrestorer.util.WebUtils;
import org.jetbrains.annotations.Nullable;
import org.mineskin.JobCheckOptions;
import org.mineskin.MineSkinClient;
import org.mineskin.data.JobInfo;
import org.mineskin.data.SkinInfo;
import org.mineskin.data.Variant;
import org.mineskin.data.Visibility;
import org.mineskin.options.GenerateQueueOptions;
import org.mineskin.options.GetQueueOptions;
import org.mineskin.request.GenerateRequest;
import org.mineskin.response.QueueResponse;

public final class MineskinService implements SkinSigner {
   public static final MineskinService INSTANCE = new MineskinService();
   private static final String SKIN_NAME = "skinrestorer-skin";
   private static final ScheduledExecutorService SCHEDULER = Executors.newSingleThreadScheduledExecutor(daemonThreadFactory("SkinRestorer-MineSkin-Scheduler"));
   private static final Executor GET_EXECUTOR = Executors.newSingleThreadExecutor(daemonThreadFactory("SkinRestorer-MineSkin-Get"));
   private static final Executor GENERATE_EXECUTOR = Executors.newSingleThreadExecutor(daemonThreadFactory("SkinRestorer-MineSkin-Generate"));
   private volatile MineSkinClient mineskinClient;
   private volatile boolean proxyUrlUpload;
   private volatile Java11RequestHandler requestHandler;

   private MineskinService() {
   }

   private static ThreadFactory daemonThreadFactory(String name) {
      return runnable -> {
         Thread thread = new Thread(runnable, name);
         thread.setDaemon(true);
         return thread;
      };
   }

   public void reload() {
      Config config = SkinRestorer.getConfig();
      MineskinProviderConfig mineskinConfig = config.providers().mineskin();
      String configApiKey = mineskinConfig.apiKey();
      InetSocketAddress proxy = config.request().proxy().map(value -> new InetSocketAddress(value.host(), value.port())).orElse(null);
      Java11RequestHandler oldRequestHandler = this.requestHandler;
      this.proxyUrlUpload = mineskinConfig.proxyUrlUpload();
      this.mineskinClient = MineSkinClient.builder()
         .userAgent(WebUtils.getUserAgent())
         .gson(JsonUtils.GSON)
         .timeout((int)Duration.ofSeconds(config.request().timeout()).toMillis())
         .getExecutor(GET_EXECUTOR)
         .generateExecutor(GENERATE_EXECUTOR)
         .generateQueueOptions(GenerateQueueOptions.create(SCHEDULER))
         .getQueueOptions(GetQueueOptions.create(SCHEDULER))
         .jobCheckOptions(JobCheckOptions.create(SCHEDULER))
         .requestHandler((baseUrl, userAgent, apiKey, timeout, gson) -> {
            Java11RequestHandler handler = new Java11RequestHandler(baseUrl, userAgent, apiKey, timeout, gson, proxy);
            this.requestHandler = handler;
            return handler;
         })
         .apiKey(configApiKey.isEmpty() ? null : configApiKey)
         .build();
      if (oldRequestHandler != null) {
         oldRequestHandler.close();
      }
   }

   @Override
   public Optional<Property> signSkin(URI uri, SkinVariant variant) throws Exception {
      return this.generateSkin(uri, variant);
   }

   @Override
   public Optional<Property> signSkin(Property property) throws Exception {
      Pair<String, SkinVariant> skin = PlayerUtils.getSkinUrl(property);
      return skin == null ? Optional.empty() : this.generateSkin(new URI((String)skin.first()), (SkinVariant)skin.second());
   }

   private Optional<Property> generateSkin(URI uri, @Nullable SkinVariant variant) throws Exception {
      Variant mineskinVariant = switch (variant) {
         case null -> Variant.AUTO;
         case CLASSIC -> Variant.CLASSIC;
         case SLIM -> Variant.SLIM;
      };
      GenerateRequest request = this.createGenerateRequest(uri).variant(mineskinVariant).name("skinrestorer-skin").visibility(Visibility.UNLISTED);
      SkinInfo skin = this.mineskinClient
         .queue()
         .submit(request)
         .<JobInfo>thenApply(QueueResponse::getJob)
         .thenCompose(jobInfo -> jobInfo.waitForCompletion(this.mineskinClient))
         .thenCompose(jobReference -> jobReference.getOrLoadSkin(this.mineskinClient))
         .join();
      return Optional.of(new Property("textures", skin.texture().data().value(), skin.texture().data().signature()));
   }

   private GenerateRequest createGenerateRequest(URI uri) throws Exception {
      if ("file".equals(uri.getScheme())) {
         return GenerateRequest.upload(Files.newInputStream(Path.of(uri)));
      } else {
         return (GenerateRequest)(isHttpUrl(uri) && this.proxyUrlUpload
            ? GenerateRequest.upload(new ByteArrayInputStream(this.downloadImage(uri)))
            : GenerateRequest.url(uri));
      }
   }

   private byte[] downloadImage(URI uri) throws IOException {
      HttpRequest request = HttpRequest.newBuilder().uri(uri).GET().build();
      HttpResponse<byte[]> response = WebUtils.executeRequest(request, BodyHandlers.ofByteArray());
      WebUtils.throwOnClientErrors(response);
      if (response.statusCode() != 200) {
         throw new IOException("unexpected status code " + response.statusCode());
      } else {
         return response.body();
      }
   }

   private static boolean isHttpUrl(URI uri) {
      return "http".equals(uri.getScheme()) || "https".equals(uri.getScheme());
   }
}
