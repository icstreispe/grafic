package ss.ss23;

import lombok.RequiredArgsConstructor;

import java.awt.*;
import java.awt.geom.Path2D;
import java.awt.image.BufferedImage;
import java.awt.image.DataBufferInt;
import java.util.*;
import java.util.List;

import static ss.ss23.ConstanteUnivers.Z_NEAR_INELE;

@RequiredArgsConstructor
public class RandatorScena3D {

    private static final int SEGMENTE_ORBITA = 140;
    private static final int SEGMENTE_INELE = 96;
    private static final Map<BufferedImage, int[]> CACHE_PIXELI_TEXTURA = new WeakHashMap<>();

    private final Univers univers;
    private final StareVizualizare viz;
    private final Graphics2D g2d;
    private static BufferedImage bufferSferaReutilizabil;

    public void deseneaza(int latime, int inaltime) {
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        viz.pregatesteCadru(latime, inaltime);
        Proiector3D proiector = viz.getProiector();

        deseneazaFundal(latime, inaltime);

        List<Corp> toateCorpurile = univers.getCorpuri();
        for (Corp c : toateCorpurile) {
            proiector.proiecteazaCorp(c);
        }

        if (viz.isArataConstelatii()) {
            deseneazaLiniiConstelatii();
        }

        for (Corp c : toateCorpurile) {
            if (c.areOrbitaVizibila(viz.getZoom())) {
                deseneazaOrbita(c);
            }
        }

        List<Corp> ordineDesenare = new ArrayList<>(toateCorpurile.size());
        for (Corp c : toateCorpurile) {
            if (proiector.esteVizibil(c.getCamZ())) {
                ordineDesenare.add(c);
            }
        }
        ordineDesenare.sort(Comparator.comparingDouble(Corp::getCamZ).reversed());

        for (Corp c : ordineDesenare) {
            deseneazaCorpComplet(c);
        }

        for (int i = ordineDesenare.size() - 1; i >= 0; i--) {
            deseneazaEtichetaSiSelectie(ordineDesenare.get(i));
        }

        new RandatorHUD(univers, viz, g2d).deseneaza(latime, inaltime);
    }

    private void deseneazaFundal(int latime, int inaltime) {
        g2d.setColor(new Color(4, 6, 12));
        g2d.fillRect(0, 0, latime, inaltime);
    }

    private void deseneazaLiniiConstelatii() {
        Proiector3D proiector = viz.getProiector();
        g2d.setColor(new Color(70, 105, 155, 75));
        g2d.setStroke(new BasicStroke(1.0f));

        for (SegmentConstelatie seg : univers.getLiniiConstelatii()) {
            Corp s1 = seg.stea1;
            Corp s2 = seg.stea2;
            if (proiector.esteVizibil(s1.getCamZ()) && proiector.esteVizibil(s2.getCamZ())) {
                g2d.drawLine(s1.getEcranX(), s1.getEcranY(), s2.getEcranX(), s2.getEcranY());
            }
        }
    }

    private void deseneazaOrbita(Corp c) {
        Motor3D motor = univers.getMotorFizic();
        Proiector3D proiector = viz.getProiector();

        configureazaStilOrbita(c);

        Path2D cale = new Path2D.Double();
        boolean punctValidAnterior = false;

        for (int i = 0; i <= SEGMENTE_ORBITA; i++) {
            double anomalieExcentrica = (2.0 * Math.PI * i) / SEGMENTE_ORBITA;
            Punct3D posOrbita = motor.calculeazaPunctOrbita(c, anomalieExcentrica);
            Punct3D camPos = proiector.rotesteFataDeCamera(posOrbita);

            if (!proiector.esteVizibil(camPos.z())) {
                punctValidAnterior = false;
                continue;
            }

            Point p = proiector.proiecteazaPeEcran(camPos, true);
            if (!punctValidAnterior) {
                cale.moveTo(p.x, p.y);
                punctValidAnterior = true;
            } else {
                cale.lineTo(p.x, p.y);
            }
        }
        g2d.draw(cale);
    }

    private void configureazaStilOrbita(Corp c) {
        Corp urmarit = viz.getCorpUrmarit();
        boolean esteRelevanta = (urmarit == null || urmarit.esteSoare())
                ||  viz.isFocus(c)
                || c.orbiteazaPe(urmarit)
                || (urmarit.getParinte() != null && (c == urmarit.getParinte() || c.orbiteazaPe(urmarit.getParinte())));

        int alpha =  viz.isFocus(c) ? 145 : (esteRelevanta ? 65 : 22);
        Color col = c.getCuloare();
        g2d.setColor(new Color(col.getRed(), col.getGreen(), col.getBlue(), alpha));
        g2d.setStroke(new BasicStroke( viz.isFocus(c) ? 1.4f : 1.0f));
    }

    private void deseneazaCorpComplet(Corp c) {
        if (c.getTip() == TipCorp.COMETA) {
            deseneazaCoadaCometa(c);
        }

        if (c.isAreInele()) {
            deseneazaBandaInele3D(c, false);
        }

        deseneazaCorpCuIluminare(c, univers.getSoare());

        if (c.isAreInele()) {
            deseneazaBandaInele3D(c, true);
        }
    }

    private void deseneazaCorpCuIluminare(Corp c, Corp soare) {
        int x = c.getEcranX();
        int y = c.getEcranY();
        int r = c.getRazaEcran();

        if (c.esteSteaIndepartata()) {
            g2d.setColor(c.getCuloare());
            g2d.fillOval(x - r, y - r, r * 2, r * 2);
            return;
        }

        if (c.esteSoare()) {
            deseneazaCoronaSolara(c, x, y, r);
        }

        if (r >= 6 && c.getTexturaImg() != null) {
            deseneazaSfera3DTexturata(c, soare, x, y, r);
        } else {
            g2d.setColor(c.getCuloare());
            g2d.fillOval(x - r, y - r, r * 2, r * 2);
        }

        if (c.getCuloareAtmosfera() != null && r >= 12) {
            deseneazaAtmosferaFresnel(c, r);
        }
    }

    private double[] calculeazaDirectieLumina(Corp corp, Corp soare) {
        if (soare == null || corp.esteSoare()) {
            return new double[]{0.0, 0.0, 1.0};
        }
        double dx = soare.getEcranX() - corp.getEcranX();
        double dy = soare.getEcranY() - corp.getEcranY();
        double dz = (soare.getCamZ() - corp.getCamZ()) * 0.5;
        double len = Math.hypot(Math.hypot(dx, dy), dz);
        return (len > 1e-6)
                ? new double[]{dx / len, dy / len, dz / len}
                : new double[]{0.0, 0.0, 1.0};
    }

    private double calculeazaLuminaPixel(boolean esteSoare, double nx, double ny, double nz, double[] dirSoare) {
        if (esteSoare) {
            return 0.82 + 0.18 * (-nz);
        }
        double dot = nx * dirSoare[0] + ny * dirSoare[1] + nz * dirSoare[2];
        return Math.max(0.12, Math.min(1.0, dot * 1.15 + 0.18));
    }

    private int aplicaLuminaSiMargine(int rgb, double lumina, double distMargine) {
        int alpha = (rgb >>> 24) & 0xFF;
        if (distMargine < 0.04) {
            alpha = (int) (alpha * (distMargine / 0.04));
        }
        int red   = (int) (((rgb >>> 16) & 0xFF) * lumina);
        int green = (int) (((rgb >>> 8) & 0xFF) * lumina);
        int blue  = (int) ((rgb & 0xFF) * lumina);
        return (alpha << 24) | (red << 16) | (green << 8) | blue;
    }

    private void deseneazaCoronaSolara(Corp soare, int x, int y, int r) {
        int razaCorona = Math.max(r + 8, (int) (r * 2.4));
        Color col = soare.getCuloare();
        RadialGradientPaint corona = new RadialGradientPaint(
                new Point(x, y),
                razaCorona,
                new float[]{0.0f, 0.35f, 0.7f, 1.0f},
                new Color[]{
                        new Color(255, 250, 220, 230),
                        new Color(col.getRed(), col.getGreen(), col.getBlue(), 140),
                        new Color(col.getRed(), col.getGreen(), col.getBlue(), 40),
                        new Color(col.getRed(), col.getGreen(), col.getBlue(), 0)
                }
        );
        Paint vechi = g2d.getPaint();
        g2d.setPaint(corona);
        g2d.fillOval(x - razaCorona, y - razaCorona, razaCorona * 2, razaCorona * 2);
        g2d.setPaint(vechi);
    }

    private int[] obtinePixeliTextura(BufferedImage tex) {
        return CACHE_PIXELI_TEXTURA.computeIfAbsent(tex, img ->
                img.getRGB(0, 0, img.getWidth(), img.getHeight(), null, 0, img.getWidth())
        );
    }

    private BufferedImage obtineBufferSfera(int latime, int inaltime) {
        if (bufferSferaReutilizabil == null
                || bufferSferaReutilizabil.getWidth() < latime
                || bufferSferaReutilizabil.getHeight() < inaltime) {
            bufferSferaReutilizabil = new BufferedImage(
                    Math.max(latime, 512), Math.max(inaltime, 512), BufferedImage.TYPE_INT_ARGB
            );
        }
        return bufferSferaReutilizabil;
    }

    private void deseneazaSfera3DTexturata(Corp c, Corp soare, int cx, int cy, int r) {
        BufferedImage tex = c.getTexturaImg();
        int diam = r * 2;
        if (tex == null || diam <= 0) return;

        // 1. Taiem (clip) strict la zona vizibila pe ecran!
        Rectangle clip = g2d.getClipBounds();
        int ecranW = (clip != null) ? clip.width : 2560;
        int ecranH = (clip != null) ? clip.height : 1440;

        int minPx = Math.max(0, -(cx - r));
        int maxPx = Math.min(diam, ecranW - (cx - r));
        int minPy = Math.max(0, -(cy - r));
        int maxPy = Math.min(diam, ecranH - (cy - r));

        int latimeVizibila = maxPx - minPx;
        int inaltimeVizibila = maxPy - minPy;
        if (latimeVizibila <= 0 || inaltimeVizibila <= 0) return;

        BufferedImage imgSfera = obtineBufferSfera(latimeVizibila, inaltimeVizibila);
        int[] dstPixels = ((DataBufferInt) imgSfera.getRaster().getDataBuffer()).getData();
        int dstStride = imgSfera.getWidth();

        int[] texPixels = obtinePixeliTextura(tex);
        int texW = tex.getWidth();
        int texH = tex.getHeight();

        double invR = 1.0 / r;
        double inv2Pi = 1.0 / (2.0 * Math.PI);
        double invPi = 1.0 / Math.PI;
        double rotatie = c.getRotatieAxa();
        boolean esteSoare = c.esteSoare();
        double[] dirSoare = calculeazaDirectieLumina(c, soare);
        double sx = dirSoare[0], sy = dirSoare[1], sz = dirSoare[2];

        for (int py = minPy; py < maxPy; py++) {
            double ny = (py - r + 0.5) * invR;
            double ny2 = ny * ny;
            int rowOffset = (py - minPy) * dstStride;

            if (ny2 >= 1.0) {
                java.util.Arrays.fill(dstPixels, rowOffset, rowOffset + latimeVizibila, 0);
                continue;
            }

            double v = 0.5 + Math.asin(Math.max(-1.0, Math.min(1.0, ny))) * invPi;
            int tyOffset = Math.min(texH - 1, (int) (v * texH)) * texW;

            for (int px = minPx; px < maxPx; px++) {
                int dstIdx = rowOffset + (px - minPx);
                double nx = (px - r + 0.5) * invR;
                double r2 = nx * nx + ny2;
                if (r2 >= 1.0) {
                    dstPixels[dstIdx] = 0;
                    continue;
                }

                double nz = -Math.sqrt(1.0 - r2);
                double u = ((Math.atan2(nx, -nz) + rotatie) * inv2Pi) % 1.0;
                if (u < 0) u += 1.0;

                int tx = Math.min(texW - 1, (int) (u * texW));
                int rgb = texPixels[tyOffset + tx];

                double lumina = esteSoare
                        ? (0.82 + 0.18 * (-nz))
                        : Math.max(0.12, Math.min(1.0, (nx * sx + ny * sy + nz * sz) * 1.15 + 0.18));

                int alpha = (rgb >>> 24) & 0xFF;
                if (r2 > 0.9216) { // echivalent distMargine < 0.04 fara Math.sqrt!
                    double distMargine = 1.0 - Math.sqrt(r2);
                    alpha = (int) (alpha * (distMargine * 25.0));
                }

                int red   = (int) (((rgb >>> 16) & 0xFF) * lumina);
                int green = (int) (((rgb >>> 8) & 0xFF) * lumina);
                int blue  = (int) ((rgb & 0xFF) * lumina);

                dstPixels[dstIdx] = (alpha << 24) | (red << 16) | (green << 8) | blue;
            }
        }

        g2d.drawImage(
                imgSfera,
                cx - r + minPx, cy - r + minPy,
                cx - r + maxPx, cy - r + maxPy,
                0, 0, latimeVizibila, inaltimeVizibila,
                null
        );
    }


    private void deseneazaAtmosferaFresnel(Corp c, int r) {
        int razaAtm = (int) Math.round(r * 1.07);
        Color atm = c.getCuloareAtmosfera();
        RadialGradientPaint gradient = new RadialGradientPaint(
                new Point(c.getEcranX(), c.getEcranY()),
                razaAtm,
                new float[]{0.0f, 0.80f, 0.93f, 1.0f},
                new Color[]{
                        new Color(atm.getRed(), atm.getGreen(), atm.getBlue(), 0),
                        new Color(atm.getRed(), atm.getGreen(), atm.getBlue(), 0),
                        new Color(atm.getRed(), atm.getGreen(), atm.getBlue(), 95),
                        new Color(atm.getRed(), atm.getGreen(), atm.getBlue(), 150)
                }
        );
        Paint vechi = g2d.getPaint();
        g2d.setPaint(gradient);
        g2d.fillOval(c.getEcranX() - razaAtm, c.getEcranY() - razaAtm, razaAtm * 2, razaAtm * 2);
        g2d.setPaint(vechi);
    }

    private void deseneazaBandaInele3D(Corp planeta, boolean parteFata) {
        Proiector3D proiector = viz.getProiector();
        double rInt = planeta.getRaza() * planeta.getInelIntFactor();
        double rExt = planeta.getRaza() * planeta.getInelExtFactor();
        Color col = planeta.getCuloareInel();

        g2d.setColor(col);

        for (int i = 0; i < SEGMENTE_INELE; i++) {
            double u1 = (2.0 * Math.PI * i) / SEGMENTE_INELE;
            double u2 = (2.0 * Math.PI * (i + 1)) / SEGMENTE_INELE;

            Punct3D pInt1 = planeta.getPozitieLocala().aduna(proiector.punctPeInel3D(planeta, rInt, u1));
            Punct3D pExt1 = planeta.getPozitieLocala().aduna(proiector.punctPeInel3D(planeta, rExt, u1));
            Punct3D pExt2 = planeta.getPozitieLocala().aduna(proiector.punctPeInel3D(planeta, rExt, u2));
            Punct3D pInt2 = planeta.getPozitieLocala().aduna(proiector.punctPeInel3D(planeta, rInt, u2));

            Punct3D rotInt1 = proiector.rotesteFataDeCamera(pInt1);
            Punct3D rotExt1 = proiector.rotesteFataDeCamera(pExt1);
            Punct3D rotExt2 = proiector.rotesteFataDeCamera(pExt2);
            Punct3D rotInt2 = proiector.rotesteFataDeCamera(pInt2);

            double zMediu = (rotInt1.z() + rotExt1.z() + rotExt2.z() + rotInt2.z()) * 0.25;
            if ((zMediu < planeta.getCamZ()) != parteFata) continue;
            if (rotInt1.z() < Z_NEAR_INELE || rotExt1.z() < Z_NEAR_INELE || rotExt2.z() < Z_NEAR_INELE || rotInt2.z() < Z_NEAR_INELE) {
                continue;
            }

            Point eInt1 = proiector.proiecteazaPeEcran(rotInt1, true);
            Point eExt1 = proiector.proiecteazaPeEcran(rotExt1, true);
            Point eExt2 = proiector.proiecteazaPeEcran(rotExt2, true);
            Point eInt2 = proiector.proiecteazaPeEcran(rotInt2, true);

            Polygon seg = new Polygon(
                    new int[]{eInt1.x, eExt1.x, eExt2.x, eInt2.x},
                    new int[]{eInt1.y, eExt1.y, eExt2.y, eInt2.y},
                    4
            );
            g2d.fillPolygon(seg);
        }
    }

    private Punct3D calculeazaImpulsCoadaMultiSoare(Corp cometa, List<Corp> sori) {
        Punct3D impulsTotal = Punct3D.ZERO;
        for (Corp soare : sori) {
            Punct3D dinspreSoare = cometa.getPozitieLocala().scade(soare.getPozitieLocala());
            double dist = dinspreSoare.lungime();
            if (dist < 1.0) continue;

            double contributie = ConstanteUnivers.calculeazaContributieCoadaSoare(dist);
            impulsTotal = impulsTotal.aduna(dinspreSoare.normalizeaza().inmulteste(contributie));
        }
        return impulsTotal;
    }

    private void deseneazaCoadaCometa(Corp cometa) {
        Punct3D impuls = calculeazaImpulsCoadaMultiSoare(cometa, univers.getSori());
        double intensitate = Math.min(1.0, impuls.lungime());
        if (intensitate < 0.08) return;

        Proiector3D proiector = viz.getProiector();
        double lungimeCoada3D = 55.0 * intensitate;
        Punct3D varfCoada3D = cometa.getPozitieLocala().aduna(impuls.normalizeaza().inmulteste(lungimeCoada3D));
        Punct3D camVarf = proiector.rotesteFataDeCamera(varfCoada3D);
        if (!proiector.esteVizibil(camVarf.z())) return;

        Point pCap = new Point(cometa.getEcranX(), cometa.getEcranY());
        Point pVarf = proiector.proiecteazaPeEcran(camVarf, true);
        double dx = pVarf.x - pCap.x;
        double dy = pVarf.y - pCap.y;
        double len2D = Math.hypot(dx, dy);
        if (len2D < 3.0) return;

        int latimeVarf = Math.max(4, (int) (cometa.getRazaEcran() * 3.5));
        double nx = -dy / len2D;
        double ny = dx / len2D;
        Polygon coada = new Polygon(
                new int[]{pCap.x, (int) (pVarf.x + nx * latimeVarf), (int) (pVarf.x - nx * latimeVarf)},
                new int[]{pCap.y, (int) (pVarf.y + ny * latimeVarf), (int) (pVarf.y - ny * latimeVarf)},
                3
        );
        GradientPaint gp = new GradientPaint(
                pCap.x, pCap.y, new Color(175, 225, 255, (int) (170 * intensitate)),
                pVarf.x, pVarf.y, new Color(120, 180, 255, 0)
        );
        Paint vechi = g2d.getPaint();
        g2d.setPaint(gp);
        g2d.fillPolygon(coada);
        g2d.setPaint(vechi);
    }

    private void deseneazaEtichetaSiSelectie(Corp c) {
        boolean esteSelectat = (c == viz.getCorpSelectat());
        if (esteSelectat) {
            deseneazaCercSelectie(c);
        }
        if (esteEtichetaConstelatieVizibila(c)) {
            deseneazaEtichetaConstelatie(c);
            return;
        }
        if (c.areEtichetaVizibila(viz.getZoom())) {
            deseneazaEtichetaCorp(c);
        }
    }

    private boolean esteEtichetaConstelatieVizibila(Corp c) {
        return c.getTip() == TipCorp.STEA_CONSTELATIE && viz.isArataConstelatii() && c.getNume() != null;
    }
    private void deseneazaEtichetaConstelatie(Corp c) {
        deseneazaEtichetaNeSuprapusa(
                c.getNume(), c.getEcranX() + 5, c.getEcranY() + 3,
                new Font("SansSerif", Font.ITALIC, 10),
                new Color(120, 160, 205, 155), false
        );
    }

    private void deseneazaEtichetaCorp(Corp c) {
        boolean esteSelectat = (c == viz.getCorpSelectat());
        Font font = new Font("SansSerif", esteSelectat ? Font.BOLD : Font.PLAIN, esteSelectat ? 13 : 11);
        Color culoare = esteSelectat ? new Color(110, 245, 185) : new Color(220, 228, 242, 225);
        boolean prioritar = esteSelectat || c.getTip() == TipCorp.PLANETA;
        deseneazaEtichetaNeSuprapusa(c.getNume(), c.getEcranX() + c.getRazaEcran() + 5, c.getEcranY() + 4, font, culoare, prioritar);
    }

    private void deseneazaCercSelectie(Corp c) {
        int r = c.getRazaEcran();
        g2d.setColor(new Color(90, 230, 175, 190));
        g2d.drawOval(c.getEcranX() - r - 5, c.getEcranY() - r - 5, (r + 5) * 2, (r + 5) * 2);
    }

    private void deseneazaEtichetaNeSuprapusa(String text, int bazaX, int bazaY, Font font, Color culoare, boolean prioritar) {
        g2d.setFont(font);
        FontMetrics fm = g2d.getFontMetrics();
        Rectangle zona = gasesteZonaLiberaEticheta(bazaX, bazaY, fm.stringWidth(text), fm.getAscent(), prioritar);
        if (zona == null) return;

        viz.getEticheteDesenate().add(zona);
        g2d.setColor(culoare);
        g2d.drawString(text, zona.x + 2, zona.y + fm.getAscent());
    }

    private Rectangle gasesteZonaLiberaEticheta(int bazaX, int bazaY, int latimeText, int inaltimeText, boolean prioritar) {
        int[] offsetY = {0, 14, -14, 28, -28};
        List<Rectangle> ocupate = viz.getEticheteDesenate();

        for (int dy : offsetY) {
            Rectangle candidat = new Rectangle(bazaX - 2, bazaY + dy - inaltimeText, latimeText + 4, inaltimeText + 3);
            if (ocupate.stream().noneMatch(candidat::intersects)) {
                return candidat;
            }
        }
        return prioritar ? new Rectangle(bazaX - 2, bazaY - inaltimeText, latimeText + 4, inaltimeText + 3) : null;
    }
}