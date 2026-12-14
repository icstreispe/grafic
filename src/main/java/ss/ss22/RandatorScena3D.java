package ss.ss22;

import java.awt.*;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.Point2D;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import static ss.ss22.ConstanteUnivers.Z_NEAR_INELE;

public class RandatorScena3D {

    private final Univers univers;
    private final StareVizualizare viz;
    private final Proiector3D proiector;
    private final RandatorHUD hud;
    private Graphics2D g2d;

    public RandatorScena3D(Univers univers, StareVizualizare viz) {
        this.univers = univers;
        this.viz = viz;
        this.proiector = new Proiector3D(viz);
        this.hud = new RandatorHUD(univers, viz);
    }

    public void deseneaza(Graphics2D g2d, int latime, int inaltime) {
        this.g2d = g2d;
        this.g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        proiector.pregatesteCadru(latime, inaltime);

        deseneazaOrbite();
        deseneazaCorpuri();
        hud.deseneaza(g2d, latime);
    }

    private void deseneazaOrbite() {
        Motor3D motor = univers.getMotorFizic();

        for (Corp c : univers.getCorpuri()) {
            if (!c.areOrbitaVizibila(viz.getZoom())) continue;

            if (c == viz.getCorpUrmarit()) g2d.setColor(new Color(0, 200, 150, 110));
            else if (c.getTip() == TipCorp.COMETA) g2d.setColor(new Color(45, 75, 95));
            else if (c.getTip() == TipCorp.PLANETA) g2d.setColor(new Color(45, 45, 52));
            else g2d.setColor(new Color(65, 65, 85));

            int segmente = (c.getTip() == TipCorp.SATELIT) ? 40 : 120;
            Point punctAnterior = null;
            boolean anteriorVizibil = false;

            Point primulPunct = null;
            boolean primulVizibil = false;

            for (int i = 0; i < segmente; i++) {
                double t = (2 * Math.PI * i) / segmente;
                Punct3D pos = motor.calculeazaPunctOrbita(c, t);
                Punct3D rot = proiector.rotesteFataDeCamera(pos);

                boolean curentVizibil = proiector.esteVizibil(rot.z());
                Point punctCurent = curentVizibil ? proiector.proiecteazaPeEcran(rot, true) : null;

                if (i == 0) {
                    primulPunct = punctCurent;
                    primulVizibil = curentVizibil;
                }

                if (curentVizibil && anteriorVizibil && punctCurent != null && punctAnterior != null) {
                    g2d.drawLine(punctAnterior.x, punctAnterior.y, punctCurent.x, punctCurent.y);
                }

                punctAnterior = punctCurent;
                anteriorVizibil = curentVizibil;
            }

            if (primulVizibil && anteriorVizibil && primulPunct != null && punctAnterior != null) {
                g2d.drawLine(punctAnterior.x, punctAnterior.y, primulPunct.x, primulPunct.y);
            }
        }
    }

    private void deseneazaCorpuri() {
        for (Corp c : univers.getCorpuri()) {
            proiector.proiecteazaCorp(c);
        }

        if (viz.isArataConstelatii()) {
            deseneazaLiniiConstelatii();
        }

        List<Corp> ordineDesenare = new ArrayList<>(univers.getCorpuri());
        ordineDesenare.sort(Comparator.comparingDouble(Corp::getCamZ).reversed());

        for (Corp c : ordineDesenare) {
            if (!proiector.esteVizibil(c.getCamZ())) continue;
            deseneazaUnCorp(c);
        }
    }

    private void deseneazaLiniiConstelatii() {
        g2d.setColor(new Color(65, 105, 150, 75));
        for (SegmentConstelatie seg : univers.getLiniiConstelatii()) {
            Corp s1 = seg.stea1;
            Corp s2 = seg.stea2;
            if (!proiector.esteVizibil(s1.getCamZ()) || !proiector.esteVizibil(s2.getCamZ())) continue;

            g2d.drawLine(s1.getEcranX(), s1.getEcranY(), s2.getEcranX(), s2.getEcranY());
        }
    }

    private void deseneazaUnCorp(Corp c) {
        if (c.getTip() == TipCorp.COMETA) deseneazaCoadaCometei(c);
        if (c.isAreInele()) deseneazaBandaInele3D(c, false);

        if (c.getTip() == TipCorp.STEA_CENTRALA) {
            deseneazaSoareCuCoroana(c);
        } else if (c.getTip() == TipCorp.PLANETA || c.getTip() == TipCorp.SATELIT || c.getTip() == TipCorp.COMETA) {
            deseneazaCorpCuIluminare(c);
        } else {
            g2d.setColor(c.getCuloare());
            int r = c.getRazaEcran();
            g2d.fillOval(c.getEcranX() - r, c.getEcranY() - r, r * 2, r * 2);
        }

        if (c.isAreInele()) deseneazaBandaInele3D(c, true);

        if (c.getTip() == TipCorp.STEA_CONSTELATIE && viz.isArataConstelatii() && c.getNume() != null) {
            g2d.setColor(new Color(120, 160, 205, 155));
            g2d.setFont(new Font("SansSerif", Font.ITALIC, 10));
            g2d.drawString(c.getNume(), c.getEcranX() + 5, c.getEcranY() + 3);
        }

        if (c.esteSelectabil()) {
            deseneazaEtichetaSiSelectie(c);
        }
    }

    private void deseneazaEtichetaSiSelectie(Corp c) {
        int r = c.getRazaEcran();
        if (c == viz.getCorpUrmarit() && c.getTip() != TipCorp.STEA_CENTRALA) {
            g2d.setColor(new Color(0, 255, 180, 150));
            g2d.drawOval(c.getEcranX() - r - 4, c.getEcranY() - r - 4, (r + 4) * 2, (r + 4) * 2);
        }

        if (c.areEtichetaVizibila(viz.getZoom())) {
            g2d.setColor(c == viz.getCorpUrmarit() ? new Color(0, 255, 180)
                    : (c.getTip() == TipCorp.SATELIT ? Color.LIGHT_GRAY : Color.WHITE));
            int marimeFont = (c == viz.getCorpUrmarit()) ? 15 : 13;
            g2d.setFont(new Font("SansSerif", (c == viz.getCorpUrmarit()) ? Font.BOLD : Font.PLAIN, marimeFont));
            g2d.drawString(c.getNume(), c.getEcranX() - r, c.getEcranY() - r - 4);
        }
    }

    private BufferedImage randareSferaTexturata(Corp c, Punct3D dirLumina, boolean inEclipsa) {
        int r = Math.min(c.getRazaEcran(), 260);
        int dim = r * 2;
        BufferedImage sferaImg = new BufferedImage(dim, dim, BufferedImage.TYPE_INT_ARGB);

        BufferedImage tex = c.getTexturaImg();
        int texW = tex.getWidth();
        int texH = tex.getHeight();
        boolean esteStea = (c.getTip() == TipCorp.STEA_CENTRALA);

        double inc = c.getInclinatieAxaRad();
        double cosInc = Math.cos(inc);
        double sinInc = Math.sin(inc);

        for (int py = 0; py < dim; py++) {
            double ny = (py - r + 0.5) / r;
            double ny2 = ny * ny;
            if (ny2 > 1.0) continue;

            for (int px = 0; px < dim; px++) {
                double nx = (px - r + 0.5) / r;
                double d2 = nx * nx + ny2;
                if (d2 > 1.0) continue;

                double nz = -Math.sqrt(1.0 - d2);
                Punct3D normalaCam = new Punct3D(nx, ny, nz);
                Punct3D normalaLume = proiector.rotesteInversDirectie(normalaCam);

                double lx = normalaLume.x() * cosInc + normalaLume.y() * sinInc;
                double ly = -normalaLume.x() * sinInc + normalaLume.y() * cosInc;
                double lz = normalaLume.z();

                double lat = Math.asin(Math.max(-1.0, Math.min(1.0, ly)));
                int v = (int) (((lat / Math.PI) + 0.5) * (texH - 1));

                double lon = Math.atan2(lx, lz) + c.getRotatieAxa();
                double uNorm = (lon / (2.0 * Math.PI)) % 1.0;
                if (uNorm < 0) uNorm += 1.0;
                int u = (int) (uNorm * (texW - 1));

                int rgb = tex.getRGB(u, v);
                double lumina = calculeazaIluminareTextura(normalaCam, dirLumina, esteStea, inEclipsa);
                int alpha = (d2 > 0.96) ? (int) (255 * ((1.0 - d2) / 0.04)) : 255;

                int rOut = Math.min(255, (int) (((rgb >> 16) & 0xFF) * lumina));
                int gOut = Math.min(255, (int) (((rgb >> 8) & 0xFF) * lumina));
                int bOut = Math.min(255, (int) ((rgb & 0xFF) * lumina));

                sferaImg.setRGB(px, py, (alpha << 24) | (rOut << 16) | (gOut << 8) | bOut);
            }
        }
        return sferaImg;
    }

    private void deseneazaBandaInele3D(Corp planeta, boolean parteFata) {
        int segmente = 72;
        double rInt = planeta.getRaza() * planeta.getInelIntFactor();
        double rExt = planeta.getRaza() * planeta.getInelExtFactor();

        Punct3D posPlaneta = planeta.getPozitieLocala();
        Punct3D dirSoareLaPlaneta = (posPlaneta.lungime() > 0.1)
                ? posPlaneta.normalizeaza()
                : new Punct3D(1.0, 0.0, 0.0);

        Color culoareInel = planeta.getCuloareInel();

        for (int i = 0; i < segmente; i++) {
            double t1 = (2 * Math.PI * i) / segmente;
            double t2 = (2 * Math.PI * (i + 1)) / segmente;

            Punct3D pInt1 = proiector.punctPeInel3D(planeta, rInt, t1);
            Punct3D pExt1 = proiector.punctPeInel3D(planeta, rExt, t1);
            Punct3D pExt2 = proiector.punctPeInel3D(planeta, rExt, t2);
            Punct3D pInt2 = proiector.punctPeInel3D(planeta, rInt, t2);

            Punct3D rotInt1 = proiector.rotesteFataDeCamera(posPlaneta.aduna(pInt1));
            Punct3D rotExt1 = proiector.rotesteFataDeCamera(posPlaneta.aduna(pExt1));
            Punct3D rotExt2 = proiector.rotesteFataDeCamera(posPlaneta.aduna(pExt2));
            Punct3D rotInt2 = proiector.rotesteFataDeCamera(posPlaneta.aduna(pInt2));

            double zMediu = (rotInt1.z() + rotExt1.z() + rotExt2.z() + rotInt2.z()) * 0.25;
            if ((zMediu < planeta.getCamZ()) != parteFata) continue;
            if (rotInt1.z() < Z_NEAR_INELE || rotExt1.z() < Z_NEAR_INELE || rotExt2.z() < Z_NEAR_INELE || rotInt2.z() < Z_NEAR_INELE) continue;

            Punct3D mid = pInt1.mijloc(pExt2);
            double proiectie = mid.produsScalar(dirSoareLaPlaneta);

            boolean inUmbra = false;
            if (proiectie > 0) {
                double perp = mid.scade(dirSoareLaPlaneta.inmulteste(proiectie)).lungime();
                if (perp < planeta.getRaza() * 0.98) inUmbra = true;
            }

            Point s1 = proiector.proiecteazaPeEcran(rotInt1, true);
            Point s2 = proiector.proiecteazaPeEcran(rotExt1, true);
            Point s3 = proiector.proiecteazaPeEcran(rotExt2, true);
            Point s4 = proiector.proiecteazaPeEcran(rotInt2, true);

            Path2D.Double banda = new Path2D.Double();
            banda.moveTo(s1.x, s1.y);
            banda.lineTo(s2.x, s2.y);
            banda.lineTo(s3.x, s3.y);
            banda.lineTo(s4.x, s4.y);
            banda.closePath();

            if (inUmbra) {
                g2d.setColor(new Color(20, 20, 25, 190));
            } else {
                int mod = (i % 2 == 0) ? 0 : -12;
                g2d.setColor(new Color(
                        Math.max(0, culoareInel.getRed() + mod),
                        Math.max(0, culoareInel.getGreen() + mod),
                        Math.max(0, culoareInel.getBlue() + mod),
                        culoareInel.getAlpha()
                ));
            }
            g2d.fill(banda);
        }
    }

    private void deseneazaSoareCuCoroana(Corp soare) {
        int r = soare.getRazaEcran();
        int razaCoroana = r * 3;
        g2d.setPaint(new RadialGradientPaint(
                new Point2D.Float(soare.getEcranX(), soare.getEcranY()), Math.max(1, razaCoroana),
                new float[]{0.0f, 0.32f, 0.65f, 1.0f},
                new Color[]{
                        new Color(255, 255, 220, 255),
                        new Color(255, 210, 50, 200),
                        new Color(255, 140, 0, 70),
                        new Color(255, 100, 0, 0)
                }));
        g2d.fillOval(soare.getEcranX() - razaCoroana, soare.getEcranY() - razaCoroana, razaCoroana * 2, razaCoroana * 2);
        if (soare.getTexturaImg() != null && r >= 4) {
            g2d.drawImage(randareSferaTexturata(soare, Punct3D.ZERO, false),
                    soare.getEcranX() - r, soare.getEcranY() - r, r * 2, r * 2, null);
        }
    }

    private void deseneazaCorpCuIluminare(Corp c) {
        boolean inEclipsa = univers.getMotorFizic().esteInEclipsa(c);
        int r = c.getRazaEcran();
        Color col = c.getCuloare();

        if (r <= 2) {
            g2d.setColor(inEclipsa ? col.darker().darker() : col);
            g2d.fillOval(c.getEcranX() - r, c.getEcranY() - r, r * 2, r * 2);
            return;
        }

        Punct3D pos = c.getPozitieLocala();
        if (pos.lungime() < 0.001) return;

        Punct3D dirLumina = proiector.rotesteDirectie(pos.normalizeaza().inmulteste(-1.0));

        if (c.getCuloareAtmosfera() != null && r >= 5) {
            deseneazaHalouAtmosfera(c, dirLumina);
        }

        if (c.getTexturaImg() != null && r >= 5) {
            g2d.drawImage(randareSferaTexturata(c, dirLumina, inEclipsa),
                    c.getEcranX() - r, c.getEcranY() - r, r * 2, r * 2, null);
            return;
        }

        Shape formaSfera = new Ellipse2D.Double(c.getEcranX() - r, c.getEcranY() - r, r * 2, r * 2);
        float focusX = (float) (c.getEcranX() + dirLumina.x() * r * 0.58);
        float focusY = (float) (c.getEcranY() + dirLumina.y() * r * 0.58);
        float razaLumina = Math.max(3.0f, r * 1.55f * (float) (1.22 - dirLumina.z() * 0.42));

        Color highlight = new Color(
                Math.min(255, col.getRed() + 65),
                Math.min(255, col.getGreen() + 65),
                Math.min(255, col.getBlue() + 65)
        );
        Color noapte = new Color(
                (int) (col.getRed() * (inEclipsa ? 0.05 : 0.12)),
                (int) (col.getGreen() * (inEclipsa ? 0.05 : 0.12)),
                (int) (col.getBlue() * (inEclipsa ? 0.05 : 0.15))
        );

        g2d.setPaint(new RadialGradientPaint(
                new Point2D.Float(c.getEcranX(), c.getEcranY()), razaLumina,
                new Point2D.Float(focusX, focusY),
                new float[]{0.0f, 0.55f, 1.0f},
                new Color[]{highlight, col, noapte},
                MultipleGradientPaint.CycleMethod.NO_CYCLE
        ));
        g2d.fill(formaSfera);
    }

    private void deseneazaHalouAtmosfera(Corp c, Punct3D dirLumina) {
        int r = c.getRazaEcran();
        int grosimeAtm = Math.max(2, (int) (r * 0.24));
        int razaTot = r + grosimeAtm;

        float offsetX = (float) (dirLumina.x() * grosimeAtm * 0.45);
        float offsetY = (float) (dirLumina.y() * grosimeAtm * 0.45);

        float raportInterior = (float) r / razaTot;
        if (raportInterior >= 0.98f) return;

        Color atm = c.getCuloareAtmosfera();
        g2d.setPaint(new RadialGradientPaint(
                new Point2D.Float(c.getEcranX() + offsetX, c.getEcranY() + offsetY), razaTot,
                new float[]{raportInterior, Math.min(0.99f, raportInterior + (1f - raportInterior) * 0.4f), 1.0f},
                new Color[]{
                        new Color(atm.getRed(), atm.getGreen(), atm.getBlue(), 135),
                        new Color(atm.getRed(), atm.getGreen(), atm.getBlue(), 45),
                        new Color(atm.getRed(), atm.getGreen(), atm.getBlue(), 0)
                }));
        g2d.fillOval((int) (c.getEcranX() + offsetX - razaTot), (int) (c.getEcranY() + offsetY - razaTot), razaTot * 2, razaTot * 2);
    }

    private void deseneazaCoadaCometei(Corp cometa) {
        Punct3D pos = cometa.getPozitieLocala();
        double distSoare = pos.lungime();
        if (distSoare < 1.0) return;

        double intensitate = Math.max(0.15, Math.min(1.0, 160.0 / distSoare));
        double lungimeCoada3D = 25.0 + 130.0 * intensitate;

        Punct3D capat3D = pos.aduna(pos.normalizeaza().inmulteste(lungimeCoada3D));
        Punct3D rotCapat = proiector.rotesteFataDeCamera(capat3D);
        if (!proiector.esteVizibil(rotCapat.z())) return;

        Point capat = proiector.proiecteazaPeEcran(rotCapat, true);
        double dx = capat.x - cometa.getEcranX();
        double dy = capat.y - cometa.getEcranY();
        double lungimeEcran = Math.hypot(dx, dy);
        if (lungimeEcran < 2) return;

        double perpX = (-dy / lungimeEcran) * (cometa.getRazaEcran() * 2.2);
        double perpY = (dx / lungimeEcran) * (cometa.getRazaEcran() * 2.2);

        g2d.setPaint(new GradientPaint(
                cometa.getEcranX(), cometa.getEcranY(), new Color(180, 240, 255, (int) (180 * intensitate)),
                capat.x, capat.y, new Color(100, 180, 255, 0)
        ));
        g2d.fillPolygon(
                new int[]{cometa.getEcranX(), (int) (capat.x + perpX), (int) (capat.x - perpX)},
                new int[]{cometa.getEcranY(), (int) (capat.y + perpY), (int) (capat.y - perpY)},
                3
        );
    }

    private double calculeazaIluminareTextura(Punct3D normalaCam, Punct3D dirLumina, boolean esteStea, boolean inEclipsa) {
        double adancimeSfera = -normalaCam.z();
        if (esteStea) {
            return 0.85 + 0.25 * adancimeSfera;
        }
        double dot = Math.max(0.0, normalaCam.produsScalar(dirLumina));
        double lumina = 0.68 + 0.37 * (0.6 * adancimeSfera + 0.4 * dot);
        return inEclipsa ? (lumina * 0.65) : lumina;
    }
}