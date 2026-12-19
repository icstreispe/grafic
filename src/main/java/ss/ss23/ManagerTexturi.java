package ss.ss23;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.net.URI;
import java.util.List;
import java.util.function.Consumer;

public class ManagerTexturi {

    private final String folderCache;

    public ManagerTexturi(String folderCache) {
        this.folderCache = folderCache;
    }

    public void incarcaAsincron(List<Corp> corpuri, Consumer<String> onStatusUpdate) {
        new Thread(() -> {
            File folder = new File(folderCache);
            if (!folder.exists()) folder.mkdirs();

            int incarcate = 0;
            int total = 0;

            for (Corp c : corpuri) {
                if (c.getFisierTextura() == null) continue;
                total++;

                BufferedImage img = incarcaImagineCorp(folder, c);
                if (img != null) {
                    c.seteazaImagineTextura(redimensioneaza(img, 512, 256));
                    incarcate++;
                    onStatusUpdate.accept(String.format("Texturi HD: %d/%d", incarcate, total));
                }
            }

            onStatusUpdate.accept(incarcate > 0
                    ? String.format("Texturi HD active (%d/%d)", incarcate, total)
                    : "Mod procedural 3D (offline)");
        }, "Manager-Texturi").start();
    }

    private BufferedImage incarcaImagineCorp(File folder, Corp c) {
        try {
            File fisierLocal = new File(folder, c.getFisierTextura());
            if (fisierLocal.exists()) {
                return ImageIO.read(fisierLocal);
            }
            if (c.getUrlTextura() != null) {
                BufferedImage img = ImageIO.read(URI.create(c.getUrlTextura()).toURL());
                if (img != null) {
                    ImageIO.write(img, "jpg", fisierLocal);
                }
                return img;
            }
        } catch (Exception ignored) {
        }
        return null;
    }

    private BufferedImage redimensioneaza(BufferedImage src, int latime, int inaltime) {
        BufferedImage dst = new BufferedImage(latime, inaltime, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = dst.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g.drawImage(src, 0, 0, latime, inaltime, null);
        g.dispose();
        return dst;
    }
}
