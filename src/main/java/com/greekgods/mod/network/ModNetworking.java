package com.greekgods.mod.network;

import com.greekgods.mod.god.God;
import com.greekgods.mod.powers.ActivePowers;
import com.greekgods.mod.powers.EnchantmentEffects;
import com.greekgods.mod.powers.HermesPowers;
import com.greekgods.mod.powers.Powers;
import com.greekgods.mod.powers.PoseidonPowers;
import com.greekgods.mod.powers.Seasons;
import com.greekgods.mod.progression.GodPlayerData;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;

public final class ModNetworking {
   private ModNetworking() {
   }

   /** Server -> client: the player's god levels, flags, vow, power cooldowns (ticks left) and blue (water) hearts. */
   public record GodSyncPayload(int[] levels, int activeVow, List<String> flags, Map<String, Integer> cooldowns, int vowChangeIn, int blueHearts)
      implements CustomPayload {
      public static final Id<GodSyncPayload> ID = new Id<>(Identifier.of("greekgods", "god_sync"));
      public static final PacketCodec<PacketByteBuf, GodSyncPayload> CODEC = CustomPayload.codecOf(GodSyncPayload::write, GodSyncPayload::read);

      private void write(PacketByteBuf buf) {
         buf.writeVarInt(this.levels.length);
         for (int level : this.levels) {
            buf.writeVarInt(level);
         }

         buf.writeVarInt(this.activeVow);
         buf.writeVarInt(this.flags.size());
         for (String flag : this.flags) {
            buf.writeString(flag);
         }

         buf.writeVarInt(this.cooldowns.size());
         this.cooldowns.forEach((id, ticks) -> {
            buf.writeString(id);
            buf.writeVarInt(ticks);
         });
         buf.writeVarInt(this.vowChangeIn);
         buf.writeVarInt(this.blueHearts);
      }

      private static GodSyncPayload read(PacketByteBuf buf) {
         int[] levels = new int[buf.readVarInt()];
         for (int i = 0; i < levels.length; i++) {
            levels[i] = buf.readVarInt();
         }

         int vow = buf.readVarInt();
         int count = buf.readVarInt();
         List<String> flags = new ArrayList<>(count);
         for (int i = 0; i < count; i++) {
            flags.add(buf.readString());
         }

         int cooldownCount = buf.readVarInt();
         Map<String, Integer> cooldowns = new HashMap<>();
         for (int i = 0; i < cooldownCount; i++) {
            cooldowns.put(buf.readString(), buf.readVarInt());
         }

         return new GodSyncPayload(levels, vow, flags, cooldowns, buf.readVarInt(), buf.readVarInt());
      }

      @Override
      public Id<? extends CustomPayload> getId() {
         return ID;
      }
   }

   /** Client -> server: use a power by id ("" = the sworn god's vow power). */
   public record UseAbilityPayload(String power) implements CustomPayload {
      public static final Id<UseAbilityPayload> ID = new Id<>(Identifier.of("greekgods", "use_power"));
      public static final PacketCodec<PacketByteBuf, UseAbilityPayload> CODEC = CustomPayload.codecOf(
         (payload, buf) -> buf.writeString(payload.power), buf -> new UseAbilityPayload(buf.readString())
      );

      @Override
      public Id<? extends CustomPayload> getId() {
         return ID;
      }
   }

   /** Client -> server: the player did a mid-air jump (0 = Riptide boots, 1 = Hermes double jump). */
   public record DoubleJumpPayload(int kind) implements CustomPayload {
      public static final Id<DoubleJumpPayload> ID = new Id<>(Identifier.of("greekgods", "double_jump"));
      public static final PacketCodec<PacketByteBuf, DoubleJumpPayload> CODEC = CustomPayload.codecOf(
         (payload, buf) -> buf.writeVarInt(payload.kind), buf -> new DoubleJumpPayload(buf.readVarInt())
      );

      @Override
      public Id<? extends CustomPayload> getId() {
         return ID;
      }
   }

   /** Client -> server: Hermes movement events (see {@link HermesPowers}) so fall damage and momentum stay in sync. */
   public record HermesMovePayload(int action) implements CustomPayload {
      public static final Id<HermesMovePayload> ID = new Id<>(Identifier.of("greekgods", "hermes_move"));
      public static final PacketCodec<PacketByteBuf, HermesMovePayload> CODEC = CustomPayload.codecOf(
         (payload, buf) -> buf.writeVarInt(payload.action), buf -> new HermesMovePayload(buf.readVarInt())
      );

      @Override
      public Id<? extends CustomPayload> getId() {
         return ID;
      }
   }

   /** Server -> client: the current season (-1 none) and ticks left. */
   public record SeasonPayload(int season, int ticksLeft) implements CustomPayload {
      public static final Id<SeasonPayload> ID = new Id<>(Identifier.of("greekgods", "season"));
      public static final PacketCodec<PacketByteBuf, SeasonPayload> CODEC = CustomPayload.codecOf(
         (payload, buf) -> {
            buf.writeVarInt(payload.season);
            buf.writeVarInt(payload.ticksLeft);
         },
         buf -> new SeasonPayload(buf.readVarInt(), buf.readVarInt())
      );

      @Override
      public Id<? extends CustomPayload> getId() {
         return ID;
      }
   }

   public static void init() {
      PayloadTypeRegistry.playS2C().register(GodSyncPayload.ID, GodSyncPayload.CODEC);
      PayloadTypeRegistry.playS2C().register(SeasonPayload.ID, SeasonPayload.CODEC);
      PayloadTypeRegistry.playC2S().register(UseAbilityPayload.ID, UseAbilityPayload.CODEC);
      PayloadTypeRegistry.playC2S().register(DoubleJumpPayload.ID, DoubleJumpPayload.CODEC);
      PayloadTypeRegistry.playC2S().register(HermesMovePayload.ID, HermesMovePayload.CODEC);
      ServerPlayNetworking.registerGlobalReceiver(UseAbilityPayload.ID, (payload, context) -> {
         if (payload.power().isEmpty()) {
            ActivePowers.useVowPower(context.player());
         } else {
            ActivePowers.use(context.player(), payload.power());
         }
      });
      ServerPlayNetworking.registerGlobalReceiver(DoubleJumpPayload.ID, (payload, context) -> {
         if (payload.kind() == 1) {
            HermesPowers.onDoubleJump(context.player());
         } else {
            EnchantmentEffects.onDoubleJump(context.player());
         }
      });
      ServerPlayNetworking.registerGlobalReceiver(HermesMovePayload.ID, (payload, context) -> HermesPowers.onMove(context.player(), payload.action()));
   }

   public static void sync(ServerPlayerEntity player, GodPlayerData data) {
      int[] levels = new int[God.values().length];
      for (God god : God.values()) {
         levels[god.ordinal()] = data.getLevel(god);
      }

      long now = player.getServerWorld().getTime();
      Map<String, Integer> cooldowns = new HashMap<>();
      data.cooldowns.forEach((id, readyAt) -> {
         if (readyAt > now && Powers.byId(id) != null) {
            cooldowns.put(id, (int)Math.min(Integer.MAX_VALUE, readyAt - now));
         }
      });
      ServerPlayNetworking.send(
         player,
         new GodSyncPayload(
            levels,
            data.activeVow == null ? -1 : data.activeVow.ordinal(),
            new ArrayList<>(data.permanentFlags),
            cooldowns,
            data.activeVow == null ? 0 : (int)Math.max(0L, data.vowChangeAllowedAt - now),
            PoseidonPowers.blueHearts(player)
         )
      );
   }

   public static void sendSeason(ServerPlayerEntity player) {
      ServerPlayNetworking.send(player, new SeasonPayload(Seasons.current(player.getServer()), Seasons.ticksLeft(player.getServer())));
   }
}
