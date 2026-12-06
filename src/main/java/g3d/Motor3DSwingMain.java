package g3d;

import g3d.obiecte.*;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static java.awt.event.KeyEvent.*;

// 3. Motorul de randare Swing (independent de forma obiectului)
public class Motor3DSwingMain extends JPanel {

    private Map<Integer, Obiect3D> obiecte = new HashMap<>();
    private int indexObiectCurent = VK_0;
    private List<Punct3D> puncteCurente;

    // Variabile pentru controlul camerei cu mouse-ul
    private double unghiX = 0.4;
    private double unghiY = 0.4;
    private double scala = 160.0;
    private int lastMouseX, lastMouseY;

    public Motor3DSwingMain() {
        // Inregistram obiectele disponibile
        obiecte.put(VK_0, new CubParametric());
        obiecte.put(VK_1, new SferaParametrica());
        obiecte.put(VK_2, new TorParametric());
        obiecte.put(VK_3, new CilindruParametric());
        obiecte.put(VK_4, new ConParametric());
        obiecte.put(VK_5, new PiramidaParametrica());
        obiecte.put(VK_6, new Con2Parametric());
        obiecte.put(VK_7, new Piramida2Parametrica());
        obiecte.put(VK_8, new FunctieEix());

        incarcaObiect(indexObiectCurent);
        configureazaControale();
    }

    private void incarcaObiect(int id) {
        var obiect = obiecte.get(id);
        // Generam punctele o singura data la selectarea obiectului (performanta maxima)
        puncteCurente = obiect.genereazaPuncte();
        repaint();
    }

    private void configureazaControale() {
        // Rotire cu click-stanga + tragere (Drag)
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {    //reset view on double click
                if (e.getClickCount() == 2) {
                    unghiX = 0.4;
                    unghiY = 0.4;
                    scala = 160.0;
                    repaint();
                }
            }

            @Override
            public void mousePressed(MouseEvent e) {
                lastMouseX = e.getX();
                lastMouseY = e.getY();
            }
        });

        addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseDragged(MouseEvent e) {
                int dx = e.getX() - lastMouseX;
                int dy = e.getY() - lastMouseY;

                unghiY -= dx * 0.01;
                unghiX -= dy * 0.01;

                lastMouseX = e.getX();
                lastMouseY = e.getY();
                repaint();
            }
        });

        // Zoom cu rotita mouse-ului (Scroll)
        addMouseWheelListener(e -> {
            scala -= e.getWheelRotation() * 15;
            scala = Math.max(40, Math.min(500, scala)); // Limitam zoom-ul
            repaint();
        });

        // Schimbarea obiectului din tastatura (tastele 1, 2, 3)
        setFocusable(true);
        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                incarcaObiect(e.getKeyCode());
            }
        });
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Fundal
        g2d.setColor(new Color(18, 18, 22));
        g2d.fillRect(0, 0, getWidth(), getHeight());

        int centruX = getWidth() / 2;
        int centruY = getHeight() / 2;

        // Randam fiecare punct din obiectul curent
        for (Punct3D p : puncteCurente) {
            // Rotatie in jurul axei Y (orizontal)
            double rotX = p.x * Math.cos(unghiY) - p.z * Math.sin(unghiY);
            double rotZ = p.x * Math.sin(unghiY) + p.z * Math.cos(unghiY);

            // Rotatie in jurul axei X (vertical)
            double rotY = p.y * Math.cos(unghiX) - rotZ * Math.sin(unghiX);
            double finalZ = p.y * Math.sin(unghiX) + rotZ * Math.cos(unghiX);

            // Proiectie in perspectiva
            double distantaCamera = 3.5;
            double factorPerspectiva = distantaCamera / (distantaCamera - finalZ);

            int ecranX = (int) (centruX + rotX * scala * factorPerspectiva);
            int ecranY = (int) (centruY + rotY * scala * factorPerspectiva);

            // Colorare in functie de adancime
            int luminozitate = (int) Math.min(255, Math.max(40, (finalZ + 1.5) * 90));
            g2d.setColor(new Color(0, luminozitate, 255));
            g2d.fillRect(ecranX, ecranY, 2, 2);
        }

        // Afisam instructiunile pe ecran
        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("SansSerif", Font.BOLD, 14));
        g2d.drawString("Obiect curent: " + obiecte.get(indexObiectCurent).getNume(), 20, 30);
        
        g2d.setFont(new Font("SansSerif", Font.PLAIN, 12));
        g2d.setColor(Color.LIGHT_GRAY);
        g2d.drawString("Controale: Click + Tragere = Rotire | Scroll = Zoom | Tastele 1, 2, 3 = Schimba obiectul", 20, 52);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame fereastra = new JFrame("Motor 3D Swing - Obiecte Parametrice");
            fereastra.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            fereastra.setSize(800, 750);
            fereastra.setLocationRelativeTo(null);
            
            Motor3DSwingMain panel = new Motor3DSwingMain();
            fereastra.add(panel);
            fereastra.setVisible(true);
            panel.requestFocusInWindow(); // Necesar pentru a detecta tastele 1, 2, 3
        });
    }
}
