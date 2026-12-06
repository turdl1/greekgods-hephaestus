package com.greekgods.mod.client;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import net.fabricmc.loader.api.FabricLoader;

/** Client-only settings kept in config/greekgods-client.properties. */
public final class ClientConfig {
   private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("greekgods-client.properties");
   private static String boundPower = "";
   private static boolean loaded;

   private ClientConfig() {
   }

   /** The power the "use bound power" key (G by default) triggers; "" when none is bound. */
   public static String boundPower() {
      load();
      return boundPower;
   }

   public static void setBoundPower(String power) {
      load();
      boundPower = power == null ? "" : power;
      save();
   }

   private static void load() {
      if (loaded) {
         return;
      }

      loaded = true;
      if (Files.isRegularFile(FILE)) {
         Properties properties = new Properties();
         try (Reader reader = Files.newBufferedReader(FILE)) {
            properties.load(reader);
            boundPower = properties.getProperty("boundPower", "");
         } catch (IOException ignored) {
         }
      }
   }

   private static void save() {
      Properties properties = new Properties();
      properties.setProperty("boundPower", boundPower);
      try {
         Files.createDirectories(FILE.getParent());
         try (Writer writer = Files.newBufferedWriter(FILE)) {
            properties.store(writer, "Greek Gods client settings");
         }
      } catch (IOException ignored) {
      }
   }
}
