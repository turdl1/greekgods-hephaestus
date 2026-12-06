package com.greekgods.mod.client.ui;

import com.greekgods.mod.client.ClientConfig;
import com.greekgods.mod.client.ClientGodData;
import com.greekgods.mod.powers.Powers;
import java.util.function.Consumer;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.tooltip.Tooltip;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

/**
 * An inventory button for one power. Clicking it uses the power; the small box inside its right edge binds the
 * power to the "bound power" key (G by default).
 */
public class PowerButton extends ButtonWidget {
   public static final int BIND_SIZE = 12;
   private final Powers.Power power;
   private final Consumer<String> use;
   private String keyName = "G";

   public PowerButton(Powers.Power power, int width, Consumer<String> use) {
      super(0, 0, width, 16, Text.literal(power.name()), button -> {}, DEFAULT_NARRATION_SUPPLIER);
      this.power = power;
      this.use = use;
   }

   public Powers.Power power() {
      return this.power;
   }

   private boolean overBind(double mouseX, double mouseY) {
      int left = this.getX() + this.width - BIND_SIZE - 2;
      int top = this.getY() + 2;
      return mouseX >= left && mouseX < left + BIND_SIZE && mouseY >= top && mouseY < top + BIND_SIZE;
   }

   private boolean bound() {
      return this.power.id().equals(ClientConfig.boundPower());
   }

   @Override
   public void onClick(double mouseX, double mouseY) {
      if (this.overBind(mouseX, mouseY)) {
         ClientConfig.setBoundPower(this.bound() ? "" : this.power.id());
      } else if (this.power.active()) {
         this.use.accept(this.power.id());
      }
   }

   /** Refreshes the label, enabled state and tooltip from the synced data. */
   public void update(String boundKeyName) {
      this.keyName = boundKeyName.length() > 2 ? boundKeyName.substring(0, 1) : boundKeyName;
      long cooldown = ClientGodData.cooldownTicks(this.power.id());
      String name = this.power.name();
      MinecraftClient client = MinecraftClient.getInstance();
      int room = this.width - BIND_SIZE - 10;
      String label = cooldown > 0 ? Powers.formatTicks(cooldown) : name;
      if (cooldown > 0) {
         String shortName = client.textRenderer.trimToWidth(name, Math.max(0, room - client.textRenderer.getWidth(" " + label)));
         label = shortName.isEmpty() ? label : shortName + " " + label;
      } else {
         label = client.textRenderer.trimToWidth(label, room);
      }

      this.setMessage(cooldown > 0 || !this.power.active() ? Text.literal(label).formatted(Formatting.GRAY) : Text.literal(label).formatted(this.power.god().formatting));
      StringBuilder tip = new StringBuilder(name);
      tip.append(" (").append(this.power.god().displayName);
      if (this.power.vow()) {
         tip.append("'s Vow");
      }

      if (this.power.hasCooldown()) {
         tip.append(", cooldown ").append(Powers.formatTicks(this.power.cooldownTicks()));
      }

      tip.append(")\n").append(this.power.description());
      if (cooldown > 0) {
         tip.append("\nReady in ").append(Powers.formatTicks(cooldown));
      }

      if (this.power.active()) {
         tip.append(this.bound() ? "\nBound to " + boundKeyName + " (click the box to unbind)" : "\nClick the box to bind it to " + boundKeyName);
      }

      this.setTooltip(Tooltip.of(Text.literal(tip.toString())));
   }

   @Override
   protected void renderWidget(DrawContext context, int mouseX, int mouseY, float delta) {
      super.renderWidget(context, mouseX, mouseY, delta);
      if (!this.power.active()) {
         return;
      }

      int left = this.getX() + this.width - BIND_SIZE - 2;
      int top = this.getY() + 2;
      boolean bound = this.bound();
      boolean hover = this.overBind(mouseX, mouseY);
      context.fill(left, top, left + BIND_SIZE, top + BIND_SIZE, bound ? 0xFF2F7F3F : (hover ? 0xFF505050 : 0xFF2A2A2A));
      context.drawBorder(left, top, BIND_SIZE, BIND_SIZE, hover ? 0xFFFFFFFF : 0xFFA0A0A0);
      MinecraftClient client = MinecraftClient.getInstance();
      String key = this.keyName;
      context.drawText(client.textRenderer, key, left + (BIND_SIZE - client.textRenderer.getWidth(key)) / 2 + 1, top + 2, bound ? 0xFFFFFFFF : 0xFF909090, false);
   }
}
