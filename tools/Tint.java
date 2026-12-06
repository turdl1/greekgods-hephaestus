import java.awt.image.BufferedImage;
import java.io.File;
import java.nio.file.*;
import java.util.*;
import javax.imageio.ImageIO;

/** Texture generator: recolors vanilla textures. Recipe lines: out | op | args... */
public class Tint {
   static Path vanilla, out;

   public static void main(String[] a) throws Exception {
      vanilla = Path.of(a[0]);
      out = Path.of(a[1]);
      if (a[2].equals("dump")) { dump(load(a[3])); return; }
      for (String line : Files.readAllLines(Path.of(a[2]))) {
         line = line.trim();
         if (line.isEmpty() || line.startsWith("#")) continue;
         String[] p = Arrays.stream(line.split(java.util.regex.Pattern.quote("|"))).map(String::trim).toArray(String[]::new);
         try {
            BufferedImage img = run(p);
            Path dst = out.resolve(p[0] + ".png");
            Files.createDirectories(dst.getParent());
            ImageIO.write(img, "png", dst.toFile());
         } catch (Exception e) {
            System.err.println("FAILED " + line + ": " + e);
         }
      }
   }

   static BufferedImage load(String name) throws Exception {
      Path p = name.startsWith("@") ? out.resolve(name.substring(1) + ".png") : vanilla.resolve(name + ".png");
      BufferedImage src = ImageIO.read(p.toFile());
      BufferedImage img = new BufferedImage(src.getWidth(), src.getHeight(), BufferedImage.TYPE_INT_ARGB);
      img.getGraphics().drawImage(src, 0, 0, null);
      return img;
   }

   static BufferedImage run(String[] p) throws Exception {
      switch (p[1]) {
         case "tint": { // tint | src | color | mask
            BufferedImage img = load(p[2]);
            tint(img, Integer.parseInt(p[3], 16), mask(img, p.length > 4 ? p[4] : "all"), p.length > 5 ? Double.parseDouble(p[5]) : 1.0);
            return img;
         }
         case "ore": { // ore | stone | ore | color
            BufferedImage stone = load(p[2]);
            BufferedImage img = load(p[3]);
            boolean[][] m = new boolean[img.getWidth()][img.getHeight()];
            for (int x = 0; x < img.getWidth(); x++)
               for (int y = 0; y < img.getHeight(); y++)
                  m[x][y] = dist(stone.getRGB(x, y), img.getRGB(x, y)) > 40;
            tint(img, Integer.parseInt(p[4], 16), m, 1.0);
            return img;
         }
         case "move": { // move | src | mask | dx | dy : keeps only masked pixels, shifted
            BufferedImage src = load(p[2]);
            boolean[][] m = mask(src, p[3]);
            BufferedImage img = new BufferedImage(src.getWidth(), src.getHeight(), BufferedImage.TYPE_INT_ARGB);
            int dx = Integer.parseInt(p[4]), dy = Integer.parseInt(p[5]);
            for (int x = 0; x < src.getWidth(); x++)
               for (int y = 0; y < src.getHeight(); y++)
                  if (m[x][y] && x + dx >= 0 && y + dy >= 0 && x + dx < img.getWidth() && y + dy < img.getHeight()) img.setRGB(x + dx, y + dy, src.getRGB(x, y));
            return img;
         }
         case "stack": { // stack | base | overlay(@ or vanilla) ; overlay drawn on top
            BufferedImage img = load(p[2]);
            for (int i = 3; i < p.length; i++) img.getGraphics().drawImage(load(p[i]), 0, 0, null);
            return img;
         }
         default: throw new IllegalArgumentException(p[1]);
      }
   }

   static boolean[][] mask(BufferedImage img, String spec) {
      boolean[][] m = new boolean[img.getWidth()][img.getHeight()];
      String[] parts = spec.split("&");
      for (int pi = 0; pi < parts.length; pi++) {
         String part = parts[pi];
         for (int x = 0; x < img.getWidth(); x++) {
            for (int y = 0; y < img.getHeight(); y++) {
               int c = img.getRGB(x, y);
               boolean v;
               if (part.equals("all")) v = true;
               else if (part.startsWith("gray")) v = sat(c) < (part.length() > 4 ? Double.parseDouble(part.substring(4)) : 0.2);
               else if (part.startsWith("sat")) v = sat(c) >= (part.length() > 3 ? Double.parseDouble(part.substring(3)) : 0.2);
               else if (part.startsWith("dark")) v = lum(c) < Double.parseDouble(part.substring(4));
               else if (part.startsWith("light")) v = lum(c) >= Double.parseDouble(part.substring(5));
               else if (part.startsWith("rect")) {
                  String[] r = part.substring(4).split(",");
                  v = x >= Integer.parseInt(r[0]) && y >= Integer.parseInt(r[1]) && x <= Integer.parseInt(r[2]) && y <= Integer.parseInt(r[3]);
               } else if (part.startsWith("not")) {
                  String[] r = part.substring(3).split(",");
                  v = !(x >= Integer.parseInt(r[0]) && y >= Integer.parseInt(r[1]) && x <= Integer.parseInt(r[2]) && y <= Integer.parseInt(r[3]));
               } else throw new IllegalArgumentException(part);
               m[x][y] = (pi == 0 || m[x][y]) && v;
            }
         }
      }
      return m;
   }

   static void tint(BufferedImage img, int color, boolean[][] m, double strength) {
      double sum = 0; int n = 0;
      for (int x = 0; x < img.getWidth(); x++)
         for (int y = 0; y < img.getHeight(); y++)
            if (m[x][y] && (img.getRGB(x, y) >>> 24) > 0) { sum += lum(img.getRGB(x, y)); n++; }
      if (n == 0) return;
      double mean = Math.max(0.05, sum / n);
      int[] t = {color >> 16 & 255, color >> 8 & 255, color & 255};
      for (int x = 0; x < img.getWidth(); x++) {
         for (int y = 0; y < img.getHeight(); y++) {
            int c = img.getRGB(x, y);
            if (!m[x][y] || (c >>> 24) == 0) continue;
            double f = lum(c) / mean;
            int[] o = new int[3];
            int[] s = {c >> 16 & 255, c >> 8 & 255, c & 255};
            for (int i = 0; i < 3; i++) {
               double v = f <= 1 ? t[i] * f : t[i] + (255 - t[i]) * Math.min(1, (f - 1) * 0.7);
               o[i] = (int)Math.round(Math.max(0, Math.min(255, s[i] * (1 - strength) + v * strength)));
            }
            img.setRGB(x, y, (c & 0xFF000000) | o[0] << 16 | o[1] << 8 | o[2]);
         }
      }
   }

   static double lum(int c) { return (0.299 * (c >> 16 & 255) + 0.587 * (c >> 8 & 255) + 0.114 * (c & 255)) / 255.0; }
   static double sat(int c) {
      int r = c >> 16 & 255, g = c >> 8 & 255, b = c & 255;
      int max = Math.max(r, Math.max(g, b)), min = Math.min(r, Math.min(g, b));
      return max == 0 ? 0 : (max - min) / (double)max;
   }
   static int dist(int a, int b) {
      return Math.abs((a >> 16 & 255) - (b >> 16 & 255)) + Math.abs((a >> 8 & 255) - (b >> 8 & 255)) + Math.abs((a & 255) - (b & 255));
   }
   static void dump(BufferedImage img) {
      for (int y = 0; y < img.getHeight(); y++) {
         StringBuilder sb = new StringBuilder();
         for (int x = 0; x < img.getWidth(); x++) {
            int c = img.getRGB(x, y);
            if ((c >>> 24) == 0) sb.append(" .. ");
            else sb.append(String.format("%s%02d ", sat(c) < 0.2 ? "g" : "s", (int)(lum(c) * 99)));
         }
         System.out.println(sb);
      }
   }
}
