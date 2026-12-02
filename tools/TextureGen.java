import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import javax.imageio.ImageIO;

/**
 * Procedural pixel-art generator for the Greek Gods 1.1 textures.
 * Run from the project root: java tools/TextureGen.java
 * Recolored textures are derived only from the mod's own existing textures.
 */
public class TextureGen {
   static final String ROOT = "src/main/resources/assets/greekgods/textures/";

   public static void main(String[] args) throws IOException {
      // ---------------------------------------------------------------- recolors of the mod's own art
      for (String piece : new String[]{"helmet", "chestplate", "leggings", "boots"}) {
         save(tint(load("item/steel_" + piece), 212, 0.42F, 1.12F, true), "item/athena_divine_" + piece);
         save(tint(load("item/silver_" + piece), 105, 0.38F, 0.95F, false), "item/demeter_divine_" + piece);
         if (!piece.equals("helmet")) {
            save(tint(load("item/silver_" + piece), 200, 0.06F, 1.18F, false), "item/fine_silver_" + piece);
         }
      }

      for (String layer : new String[]{"humanoid", "humanoid_leggings"}) {
         save(tint(load("entity/equipment/" + layer + "/steel"), 212, 0.42F, 1.12F, true), "entity/equipment/" + layer + "/athena_divine");
         save(tint(load("entity/equipment/" + layer + "/silver"), 105, 0.38F, 0.95F, false), "entity/equipment/" + layer + "/demeter_divine");
      }

      save(tint(load("item/divine_shard_hephaestus"), 205, 0.7F, 1.1F, false), "item/divine_shard_athena");
      save(tint(load("item/divine_shard_hephaestus"), 110, 0.65F, 1.0F, false), "item/divine_shard_demeter");
      save(tint(load("item/silver_hoe"), 100, 0.5F, 1.0F, true), "item/divine_sickle");

      // ---------------------------------------------------------------- materials
      save(cotton(), "item/cotton");
      save(seeds(0xFFE8DCC0, 0xFF9C8460), "item/cotton_seeds");
      save(fabric(), "item/fabric");
      save(sack(), "item/flour");
      save(dough(), "item/dough");

      // ---------------------------------------------------------------- dishes
      save(roasted(0xFF8E1E3A, 0xFF5A1024, 0xFF3C7A2A), "item/roasted_beetroot");
      save(wedge(), "item/roasted_pumpkin");
      save(roll(), "item/sweet_roll");
      save(cookie(), "item/sugar_cookie");
      save(pie(0xFFD9A441, 0xFFB5462E), "item/apple_pie");
      save(tart(0xFFB01E2E, 0xFF6E0E18, false), "item/sweet_berry_tart");
      save(tart(0xFFF2A63A, 0xFFFFE07A, true), "item/glow_berry_tart");
      save(tart(0xFF5A3420, 0xFF3A2010, false), "item/chocolate_pastry");
      save(tart(0xFFE8506A, 0xFF4E9A3A, false), "item/melon_tart");
      save(tart(0xFFF0B030, 0xFFFFD86A, true), "item/honey_pastry");
      save(bowl(0xFFE07A1E, 0xFFFFB050, 0), "item/pumpkin_stew");
      save(bowl(0xFF9A6A42, 0xFFD6B48A, 1), "item/hearty_mushroom_stew");
      save(bowl(0xFFC8642A, 0xFF5AAA3A, 2), "item/vegetable_stew");
      save(bowl(0xFF8A1C2C, 0xFFC08A5A, 1), "item/mushroom_beetroot_soup");
      save(bowl(0xFF8C5A30, 0xFFD8301E, 2), "item/spiced_mushroom_stew");
      save(bowl(0xFFE8B828, 0xFFFFF09A, 2), "item/golden_vegetable_stew");
      save(salad(0xFFC81E3C), "item/berry_salad");
      save(salad(0xFFFFB43C), "item/glow_berry_salad");
      save(salad(0xFFF06A7A), "item/melon_salad");
      save(salad(0xFFD8281E), "item/apple_salad");
      save(cakeItem(), "item/chocolate_cake");

      // ---------------------------------------------------------------- Athena gear
      save(spear(0xFF6E4A2A, 0xFFB8C4CC, 0xFFFFFFFF), "item/athena_spear");
      save(spear(0xFF3A5A8A, 0xFFF2C94C, 0xFFFFF6C0), "item/divine_spear");
      save(shield(0xFFB07A3A, 0xFFC8D0D8, 0xFF3A6AA0), "item/aegis");
      save(shield(0xFFF2C94C, 0xFF6EA8E0, 0xFFFFFFFF), "item/divine_aegis");

      // ---------------------------------------------------------------- Demeter blocks
      for (int stage = 0; stage < 4; stage++) {
         save(cottonPlant(stage, false), "block/cotton_crop_stage" + stage);
      }

      save(cottonPlant(3, true), "block/wild_cotton");
      save(sapling(), "block/golden_apple_sapling");
      save(leaves(false), "block/golden_apple_leaves");
      save(leaves(true), "block/golden_apple_leaves_ripe");
      save(cakeTop(), "block/chocolate_cake_top");
      save(cakeSide(), "block/chocolate_cake_side");
      save(cakeBottom(), "block/chocolate_cake_bottom");
      save(cakeInner(), "block/chocolate_cake_inner");

      // ---------------------------------------------------------------- status effect icons (18x18)
      save(effectHourglass(0xFFF2C94C), "mob_effect/vow_cooldown");
      save(effectHourglass(0xFF8AD8FF), "mob_effect/frost_cooldown");
      save(effectHeart(0xFFFF6A8A, true), "mob_effect/restoration");
      save(effectEye(), "mob_effect/insight");
      save(effectHeart(0xFF7A2A3A, false), "mob_effect/smitten");
      save(effectArrow(), "mob_effect/momentum");
      save(effectShield(), "mob_effect/aegis_stance");
      save(effectFlame(), "mob_effect/forgeheart");
      System.out.println("Textures written.");
   }

   // =================================================================== helpers

   static BufferedImage img(int size) {
      return new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
   }

   static BufferedImage load(String path) throws IOException {
      return ImageIO.read(new File(ROOT + path + ".png"));
   }

   static void save(BufferedImage image, String path) throws IOException {
      File file = new File(ROOT + path + ".png");
      file.getParentFile().mkdirs();
      ImageIO.write(image, "png", file);
   }

   static void px(BufferedImage im, int x, int y, int c) {
      if (x >= 0 && y >= 0 && x < im.getWidth() && y < im.getHeight()) {
         im.setRGB(x, y, c);
      }
   }

   static int get(BufferedImage im, int x, int y) {
      return x >= 0 && y >= 0 && x < im.getWidth() && y < im.getHeight() ? im.getRGB(x, y) : 0;
   }

   static boolean solid(BufferedImage im, int x, int y) {
      return (get(im, x, y) >>> 24) > 0;
   }

   static void rect(BufferedImage im, int x0, int y0, int x1, int y1, int c) {
      for (int y = y0; y <= y1; y++) {
         for (int x = x0; x <= x1; x++) {
            px(im, x, y, c);
         }
      }
   }

   static void disc(BufferedImage im, double cx, double cy, double r, int c) {
      for (int y = 0; y < im.getHeight(); y++) {
         for (int x = 0; x < im.getWidth(); x++) {
            double dx = x + 0.5 - cx;
            double dy = y + 0.5 - cy;
            if (dx * dx + dy * dy <= r * r) {
               px(im, x, y, c);
            }
         }
      }
   }

   static void ellipse(BufferedImage im, double cx, double cy, double rx, double ry, int c) {
      for (int y = 0; y < im.getHeight(); y++) {
         for (int x = 0; x < im.getWidth(); x++) {
            double dx = (x + 0.5 - cx) / rx;
            double dy = (y + 0.5 - cy) / ry;
            if (dx * dx + dy * dy <= 1.0) {
               px(im, x, y, c);
            }
         }
      }
   }

   static void line(BufferedImage im, int x0, int y0, int x1, int y1, int c) {
      int dx = Math.abs(x1 - x0), sx = x0 < x1 ? 1 : -1, dy = -Math.abs(y1 - y0), sy = y0 < y1 ? 1 : -1, err = dx + dy;
      while (true) {
         px(im, x0, y0, c);
         if (x0 == x1 && y0 == y1) {
            break;
         }

         int e2 = 2 * err;
         if (e2 >= dy) {
            err += dy;
            x0 += sx;
         }

         if (e2 <= dx) {
            err += dx;
            y0 += sy;
         }
      }
   }

   static int shade(int c, double f) {
      int a = c >>> 24, r = (c >> 16) & 255, g = (c >> 8) & 255, b = c & 255;
      r = (int)Math.max(0, Math.min(255, r * f));
      g = (int)Math.max(0, Math.min(255, g * f));
      b = (int)Math.max(0, Math.min(255, b * f));
      return a << 24 | r << 16 | g << 8 | b;
   }

   /** Dark outline around every opaque region, the way vanilla item sprites are drawn. */
   static BufferedImage outline(BufferedImage im, int color) {
      BufferedImage out = img(im.getWidth());
      for (int y = 0; y < im.getHeight(); y++) {
         for (int x = 0; x < im.getWidth(); x++) {
            if (solid(im, x, y)) {
               out.setRGB(x, y, im.getRGB(x, y));
            } else if (solid(im, x - 1, y) || solid(im, x + 1, y) || solid(im, x, y - 1) || solid(im, x, y + 1)) {
               out.setRGB(x, y, color);
            }
         }
      }

      return out;
   }

   /** Simple top-left lighting: brighten pixels whose upper-left neighbour is empty, darken lower-right edges. */
   static void light(BufferedImage im) {
      BufferedImage copy = img(im.getWidth());
      copy.setData(im.getData());
      for (int y = 0; y < im.getHeight(); y++) {
         for (int x = 0; x < im.getWidth(); x++) {
            if (!solid(copy, x, y)) {
               continue;
            }

            if (!solid(copy, x - 1, y) || !solid(copy, x, y - 1)) {
               im.setRGB(x, y, shade(copy.getRGB(x, y), 1.25));
            } else if (!solid(copy, x + 1, y) || !solid(copy, x, y + 1)) {
               im.setRGB(x, y, shade(copy.getRGB(x, y), 0.75));
            }
         }
      }
   }

   static BufferedImage tint(BufferedImage src, float hueDeg, float sat, float bright, boolean goldHighlights) {
      BufferedImage out = img(src.getWidth());
      if (src.getHeight() != src.getWidth()) {
         out = new BufferedImage(src.getWidth(), src.getHeight(), BufferedImage.TYPE_INT_ARGB);
      }

      for (int y = 0; y < src.getHeight(); y++) {
         for (int x = 0; x < src.getWidth(); x++) {
            int c = src.getRGB(x, y);
            int a = c >>> 24;
            if (a == 0) {
               continue;
            }

            float[] hsb = java.awt.Color.RGBtoHSB((c >> 16) & 255, (c >> 8) & 255, c & 255, null);
            float value = Math.min(1.0F, hsb[2] * bright);
            float hue = hueDeg / 360.0F;
            float s = sat;
            if (goldHighlights && hsb[2] > 0.82F) {
               hue = 45.0F / 360.0F; // gold trim on the brightest pixels
               s = 0.65F;
            }

            int rgb = java.awt.Color.HSBtoRGB(hue, s, value) & 0xFFFFFF;
            out.setRGB(x, y, a << 24 | rgb);
         }
      }

      return out;
   }

   // =================================================================== materials

   static BufferedImage cotton() {
      BufferedImage im = img(16);
      rect(im, 7, 11, 8, 14, 0xFF7A5A36);
      line(im, 5, 12, 10, 12, 0xFF6A4A2A);
      disc(im, 5.5, 8, 3.2, 0xFFF4F4F0);
      disc(im, 10.5, 8, 3.2, 0xFFF4F4F0);
      disc(im, 8, 5, 3.4, 0xFFFFFFFF);
      disc(im, 8, 9.5, 2.8, 0xFFE8E8E2);
      light(im);
      return outline(im, 0xFF6E6E68);
   }

   static BufferedImage seeds(int body, int dark) {
      BufferedImage im = img(16);
      int[][] spots = {{4, 5}, {9, 4}, {6, 9}, {11, 9}, {8, 12}, {3, 11}};
      for (int[] s : spots) {
         rect(im, s[0], s[1], s[0] + 1, s[1] + 1, body);
         px(im, s[0] + 1, s[1] + 1, dark);
      }

      return outline(im, shade(dark, 0.6));
   }

   static BufferedImage fabric() {
      BufferedImage im = img(16);
      rect(im, 2, 4, 13, 12, 0xFFF0EEE6);
      rect(im, 2, 8, 13, 8, 0xFFD6D2C6);
      rect(im, 2, 11, 13, 12, 0xFFDCD8CC);
      for (int x = 3; x < 13; x += 3) {
         px(im, x, 5, 0xFFE0DCD0);
         px(im, x + 1, 10, 0xFFE0DCD0);
      }

      light(im);
      return outline(im, 0xFF7A766C);
   }

   static BufferedImage sack() {
      BufferedImage im = img(16);
      ellipse(im, 8, 10, 5.5, 4.8, 0xFFC8A876);
      rect(im, 6, 3, 9, 5, 0xFFC8A876);
      rect(im, 5, 5, 10, 5, 0xFF8A6A3E);
      ellipse(im, 8, 9, 3, 2, 0xFFF8F6F0);
      light(im);
      return outline(im, 0xFF5A4424);
   }

   static BufferedImage dough() {
      BufferedImage im = img(16);
      ellipse(im, 8, 10, 6, 4, 0xFFF2DEA8);
      ellipse(im, 7, 8, 4, 3, 0xFFF8E8BC);
      px(im, 6, 7, 0xFFFFF4D6);
      light(im);
      return outline(im, 0xFF9A8456);
   }

   // =================================================================== dishes

   static BufferedImage roasted(int body, int dark, int leaf) {
      BufferedImage im = img(16);
      ellipse(im, 8, 10, 4.5, 4.5, body);
      px(im, 6, 11, dark);
      px(im, 9, 12, dark);
      px(im, 10, 9, 0xFF3A2410);
      px(im, 6, 8, 0xFF3A2410);
      line(im, 8, 5, 7, 2, leaf);
      line(im, 9, 5, 11, 2, leaf);
      light(im);
      return outline(im, shade(dark, 0.5));
   }

   static BufferedImage wedge() {
      BufferedImage im = img(16);
      for (int y = 4; y <= 13; y++) {
         int half = (y - 4) / 2 + 1;
         rect(im, 8 - half, y, 8 + half, y, 0xFFE0841E);
      }

      rect(im, 3, 12, 13, 13, 0xFFB86A18);
      px(im, 7, 9, 0xFF6A3A0A);
      px(im, 9, 7, 0xFF6A3A0A);
      px(im, 8, 11, 0xFFFFC870);
      light(im);
      return outline(im, 0xFF5A3008);
   }

   static BufferedImage roll() {
      BufferedImage im = img(16);
      disc(im, 8, 8.5, 6, 0xFFC88A3E);
      line(im, 8, 8, 10, 8, 0xFFFFFFFF);
      line(im, 10, 8, 10, 10, 0xFFFFFFFF);
      line(im, 10, 10, 6, 10, 0xFFFFFFFF);
      line(im, 6, 10, 6, 6, 0xFFFFFFFF);
      line(im, 6, 6, 11, 6, 0xFFFFFFFF);
      light(im);
      return outline(im, 0xFF5A3410);
   }

   static BufferedImage cookie() {
      BufferedImage im = img(16);
      disc(im, 8, 8.5, 5.5, 0xFFF0D8A0);
      int[][] dots = {{6, 6, 0xFFFF6A8A}, {10, 7, 0xFF6AC8FF}, {7, 10, 0xFFFFE06A}, {10, 11, 0xFFFF6A8A}, {8, 8, 0xFFFFFFFF}};
      for (int[] d : dots) {
         px(im, d[0], d[1], d[2]);
      }

      light(im);
      return outline(im, 0xFF8A6A3A);
   }

   static BufferedImage pie(int crust, int filling) {
      BufferedImage im = img(16);
      ellipse(im, 8, 10, 7, 4, shade(crust, 0.8));
      ellipse(im, 8, 9, 6, 3.2, filling);
      for (int x = 3; x <= 13; x += 3) {
         line(im, x, 7, x + 1, 11, crust);
      }

      line(im, 3, 9, 13, 9, crust);
      light(im);
      return outline(im, shade(crust, 0.4));
   }

   static BufferedImage tart(int filling, int accent, boolean glow) {
      BufferedImage im = img(16);
      ellipse(im, 8, 10, 6.5, 4, 0xFFD2A060);
      ellipse(im, 8, 9.2, 5, 2.8, filling);
      px(im, 6, 9, accent);
      px(im, 9, 8, accent);
      px(im, 10, 10, accent);
      if (glow) {
         px(im, 7, 8, 0xFFFFFFE0);
      }

      light(im);
      return outline(im, 0xFF6A4A20);
   }

   static BufferedImage bowl(int soup, int bits, int style) {
      BufferedImage im = img(16);
      // bowl
      for (int y = 8; y <= 13; y++) {
         int half = 7 - (y - 8) * 6 / 10 - (y >= 12 ? 1 : 0);
         rect(im, 8 - half, y, 7 + half, y, 0xFF8A5A2E);
      }

      rect(im, 5, 14, 10, 14, 0xFF6A4220);
      // soup surface
      ellipse(im, 8, 8, 6.5, 2.2, soup);
      if (style >= 1) {
         px(im, 5, 8, bits);
         px(im, 9, 7, bits);
         px(im, 11, 8, bits);
      }

      if (style >= 2) {
         px(im, 7, 9, bits);
         px(im, 4, 7, shade(bits, 0.8));
      }

      light(im);
      return outline(im, 0xFF3A2410);
   }

   static BufferedImage salad(int fruit) {
      BufferedImage im = img(16);
      for (int y = 9; y <= 13; y++) {
         int half = 7 - (y - 9) * 6 / 8 - (y >= 12 ? 1 : 0);
         rect(im, 8 - half, y, 7 + half, y, 0xFF8A5A2E);
      }

      rect(im, 5, 14, 10, 14, 0xFF6A4220);
      disc(im, 5, 7.5, 2.4, 0xFF4E9A2E);
      disc(im, 9, 6.5, 2.6, 0xFF62B83A);
      disc(im, 11.5, 8, 2.2, 0xFF3E8424);
      px(im, 6, 7, fruit);
      px(im, 9, 5, fruit);
      px(im, 11, 8, fruit);
      px(im, 8, 8, fruit);
      light(im);
      return outline(im, 0xFF2A1A0A);
   }

   static BufferedImage cakeItem() {
      BufferedImage im = img(16);
      rect(im, 2, 7, 13, 13, 0xFF5A3420);
      rect(im, 2, 5, 13, 7, 0xFF3A2010);
      rect(im, 2, 9, 13, 9, 0xFFE8D0B0);
      px(im, 5, 4, 0xFFD8281E);
      px(im, 10, 4, 0xFFD8281E);
      light(im);
      return outline(im, 0xFF1E1008);
   }

   // =================================================================== Athena gear

   static BufferedImage spear(int shaft, int head, int shine) {
      BufferedImage im = img(16);
      line(im, 1, 14, 10, 5, shaft);
      line(im, 2, 14, 10, 6, shade(shaft, 0.8));
      // leaf-shaped head
      int[][] headPx = {{11, 4}, {12, 3}, {13, 2}, {14, 1}, {11, 3}, {12, 2}, {12, 4}, {13, 3}, {10, 4}, {11, 5}, {13, 1}, {14, 2}};
      for (int[] p : headPx) {
         px(im, p[0], p[1], head);
      }

      px(im, 13, 2, shine);
      px(im, 9, 5, shade(head, 0.8));
      px(im, 10, 6, shade(head, 0.8));
      px(im, 1, 14, shade(head, 0.7));
      return outline(im, 0xFF1E1E24);
   }

   static BufferedImage shield(int rim, int face, int emblem) {
      BufferedImage im = img(16);
      disc(im, 8, 8, 7, rim);
      disc(im, 8, 8, 5.6, face);
      disc(im, 8, 8, 2.4, emblem);
      px(im, 8, 8, shade(emblem, 1.4));
      px(im, 5, 5, shade(face, 1.3));
      px(im, 6, 4, shade(face, 1.3));
      light(im);
      return outline(im, 0xFF1E1A14);
   }

   // =================================================================== Demeter blocks

   static BufferedImage cottonPlant(int stage, boolean wild) {
      BufferedImage im = img(16);
      int height = new int[]{4, 8, 11, 13}[stage];
      int green = 0xFF4E8A2E;
      for (int stem : new int[]{4, 8, 11}) {
         line(im, stem, 15, stem + (stem == 8 ? 0 : (stem < 8 ? -1 : 1)), 15 - height, green);
         px(im, stem + 1, 15 - height / 2, 0xFF62A83A);
         px(im, stem - 1, 15 - height / 3, 0xFF62A83A);
      }

      if (stage == 2) {
         for (int stem : new int[]{4, 8, 11}) {
            px(im, stem, 15 - height, 0xFF8AB85A);
         }
      }

      if (stage == 3) {
         for (int stem : new int[]{3, 8, 12}) {
            disc(im, stem + 0.5, 15 - height + 1, 1.8, 0xFFF8F8F4);
            px(im, stem, 15 - height + 2, 0xFFD8D8D0);
         }

         if (wild) {
            disc(im, 6, 6, 1.5, 0xFFF8F8F4);
            disc(im, 10, 5, 1.5, 0xFFF8F8F4);
         }
      }

      return im;
   }

   static BufferedImage sapling() {
      BufferedImage im = img(16);
      line(im, 8, 15, 8, 6, 0xFF6A4A2A);
      disc(im, 8, 6, 3.6, 0xFF4E9A2E);
      disc(im, 5, 9, 2.2, 0xFF3E8424);
      disc(im, 11, 9, 2.2, 0xFF3E8424);
      px(im, 7, 5, 0xFFF2C94C);
      px(im, 10, 8, 0xFFF2C94C);
      return im;
   }

   static BufferedImage leaves(boolean ripe) {
      BufferedImage im = img(16);
      java.util.Random rnd = new java.util.Random(42);
      for (int y = 0; y < 16; y++) {
         for (int x = 0; x < 16; x++) {
            int roll = rnd.nextInt(10);
            if (roll == 0) {
               continue; // transparent gaps like vanilla leaves
            }

            int c = roll < 4 ? 0xFF3E7A24 : (roll < 8 ? 0xFF4E9A2E : 0xFF6AB83A);
            im.setRGB(x, y, c);
         }
      }

      for (int i = 0; i < 6; i++) {
         px(im, rnd.nextInt(16), rnd.nextInt(16), 0xFFE8C840); // golden glints
      }

      if (ripe) {
         int[][] apples = {{3, 3}, {11, 4}, {6, 10}, {12, 12}};
         for (int[] a : apples) {
            rect(im, a[0], a[1], a[0] + 1, a[1] + 1, 0xFFF2C94C);
            px(im, a[0], a[1], 0xFFFFF0A0);
            px(im, a[0] + 1, a[1] + 1, 0xFFC89A20);
         }
      }

      return im;
   }

   static BufferedImage cakeTop() {
      BufferedImage im = img(16);
      rect(im, 1, 1, 14, 14, 0xFF3A2010);
      java.util.Random rnd = new java.util.Random(7);
      for (int i = 0; i < 14; i++) {
         px(im, 2 + rnd.nextInt(12), 2 + rnd.nextInt(12), 0xFF4E2C16);
      }

      px(im, 4, 4, 0xFFD8281E);
      px(im, 11, 5, 0xFFD8281E);
      px(im, 7, 11, 0xFFD8281E);
      return im;
   }

   static BufferedImage cakeSide() {
      BufferedImage im = img(16);
      rect(im, 1, 8, 14, 15, 0xFF5A3420);
      rect(im, 1, 8, 14, 9, 0xFF3A2010);
      rect(im, 1, 12, 14, 12, 0xFFE8D0B0);
      px(im, 3, 10, 0xFF4A2A18);
      px(im, 9, 14, 0xFF4A2A18);
      return im;
   }

   static BufferedImage cakeBottom() {
      BufferedImage im = img(16);
      rect(im, 1, 1, 14, 14, 0xFF4A2A18);
      return im;
   }

   static BufferedImage cakeInner() {
      BufferedImage im = img(16);
      rect(im, 1, 8, 14, 15, 0xFF6A4028);
      rect(im, 1, 8, 14, 9, 0xFF3A2010);
      rect(im, 1, 12, 14, 12, 0xFFE8D0B0);
      return im;
   }

   // =================================================================== effect icons

   static BufferedImage effectHourglass(int sand) {
      BufferedImage im = img(18);
      rect(im, 4, 2, 13, 3, 0xFF8A6A3A);
      rect(im, 4, 14, 13, 15, 0xFF8A6A3A);
      for (int y = 4; y <= 13; y++) {
         int half = y <= 8 ? 5 - (y - 4) : 1 + (y - 9);
         rect(im, 9 - half, y, 8 + half, y, 0xFFDDEEFF);
      }

      for (int y = 5; y <= 7; y++) {
         int half = 4 - (y - 5);
         rect(im, 9 - half, y, 8 + half, y, sand);
      }

      rect(im, 6, 12, 11, 13, sand);
      px(im, 8, 9, sand);
      return outline(im, 0xFF2A2A2A);
   }

   static BufferedImage effectHeart(int color, boolean plus) {
      BufferedImage im = img(18);
      disc(im, 6, 7, 3.5, color);
      disc(im, 12, 7, 3.5, color);
      for (int y = 7; y <= 15; y++) {
         int half = Math.max(0, 7 - (y - 7));
         rect(im, 9 - half, y, 8 + half, y, color);
      }

      if (plus) {
         rect(im, 8, 5, 9, 12, 0xFFFFFFFF);
         rect(im, 5, 8, 12, 9, 0xFFFFFFFF);
      } else {
         line(im, 9, 5, 7, 9, 0xFF1A0A0E);
         line(im, 7, 9, 10, 11, 0xFF1A0A0E);
      }

      return outline(im, 0xFF2A0A12);
   }

   static BufferedImage effectEye() {
      BufferedImage im = img(18);
      ellipse(im, 9, 9, 7.5, 4.5, 0xFFF4F0FF);
      disc(im, 9, 9, 3.2, 0xFF8A4AE0);
      disc(im, 9, 9, 1.4, 0xFF1A0A2A);
      px(im, 8, 7, 0xFFFFFFFF);
      return outline(im, 0xFF2A1A3A);
   }

   static BufferedImage effectArrow() {
      BufferedImage im = img(18);
      line(im, 3, 14, 12, 5, 0xFFF2C94C);
      line(im, 4, 14, 13, 5, 0xFFF2C94C);
      rect(im, 9, 3, 14, 4, 0xFFF2C94C);
      rect(im, 13, 3, 14, 8, 0xFFF2C94C);
      return outline(im, 0xFF4A3A10);
   }

   static BufferedImage effectShield() {
      BufferedImage im = img(18);
      for (int y = 2; y <= 15; y++) {
         int half = y < 10 ? 6 : 6 - (y - 9);
         rect(im, 9 - half, y, 8 + half, y, 0xFF5AA0E0);
      }

      rect(im, 8, 4, 9, 12, 0xFFF2C94C);
      rect(im, 5, 7, 12, 8, 0xFFF2C94C);
      return outline(im, 0xFF14243A);
   }

   static BufferedImage effectFlame() {
      BufferedImage im = img(18);
      ellipse(im, 9, 11, 5, 5, 0xFFE0581E);
      for (int y = 2; y <= 8; y++) {
         int half = (y - 2) / 2;
         rect(im, 9 - half, y, 9 + half, y, 0xFFE0581E);
      }

      ellipse(im, 9, 12, 2.6, 3, 0xFFFFC040);
      return outline(im, 0xFF3A1004);
   }
}
