package com.greekgods.mod.network;

import com.greekgods.mod.god.God;
import com.greekgods.mod.powers.ActivePowers;
import com.greekgods.mod.progression.GodPlayerData;
import com.greekgods.mod.powers.EnchantmentEffects;
import java.util.ArrayList;
import java.util.List;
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

   /** Server -> client: the player's god levels, flags, vow and cooldowns (for the inventory buttons and altar). */
   public record GodSyncPayload(int[] levels, int activeVow, List<String> flags, int vowCooldown, int frostCooldown, int vowChangeIn)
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

         buf.writeVarInt(this.vowCooldown);
         buf.writeVarInt(this.frostCooldown);
         buf.writeVarInt(this.vowChangeIn);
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

         return new GodSyncPayload(levels, vow, flags, buf.readVarInt(), buf.readVarInt(), buf.readVarInt());
      }

      @Override
      public Id<? extends CustomPayload> getId() {
         return ID;
      }
   }

   /** Client -> server: use an active ability (0 = vow power, 1 = Demeter's Frost Wave). */
   public record UseAbilityPayload(int ability) implements CustomPayload {
      public static final Id<UseAbilityPayload> ID = new Id<>(Identifier.of("greekgods", "use_ability"));
      public static final PacketCodec<PacketByteBuf, UseAbilityPayload> CODEC = CustomPayload.codecOf(
         (payload, buf) -> buf.writeVarInt(payload.ability), buf -> new UseAbilityPayload(buf.readVarInt())
      );

      @Override
      public Id<? extends CustomPayload> getId() {
         return ID;
      }
   }

   /** Client -> server: the player performed a Riptide-boots double jump (server validates and resets fall damage). */
   public record DoubleJumpPayload() implements CustomPayload {
      public static final Id<DoubleJumpPayload> ID = new Id<>(Identifier.of("greekgods", "double_jump"));
      public static final PacketCodec<PacketByteBuf, DoubleJumpPayload> CODEC = PacketCodec.unit(new DoubleJumpPayload());

      @Override
      public Id<? extends CustomPayload> getId() {
         return ID;
      }
   }

   public static void init() {
      PayloadTypeRegistry.playS2C().register(GodSyncPayload.ID, GodSyncPayload.CODEC);
      PayloadTypeRegistry.playC2S().register(UseAbilityPayload.ID, UseAbilityPayload.CODEC);
      PayloadTypeRegistry.playC2S().register(DoubleJumpPayload.ID, DoubleJumpPayload.CODEC);
      ServerPlayNetworking.registerGlobalReceiver(UseAbilityPayload.ID, (payload, context) -> ActivePowers.use(context.player(), payload.ability()));
      ServerPlayNetworking.registerGlobalReceiver(DoubleJumpPayload.ID, (payload, context) -> EnchantmentEffects.onDoubleJump(context.player()));
   }

   public static void sync(ServerPlayerEntity player, GodPlayerData data) {
      int[] levels = new int[God.values().length];
      for (God god : God.values()) {
         levels[god.ordinal()] = data.getLevel(god);
      }

      long now = player.getServerWorld().getTime();
      ServerPlayNetworking.send(
         player,
         new GodSyncPayload(
            levels,
            data.activeVow == null ? -1 : data.activeVow.ordinal(),
            new ArrayList<>(data.permanentFlags),
            (int)Math.max(0L, data.vowPowerReadyAt - now),
            (int)Math.max(0L, data.frostReadyAt - now),
            data.activeVow == null ? 0 : (int)Math.max(0L, data.vowChangeAllowedAt - now)
         )
      );
   }
}
