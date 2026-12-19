package ss.ss23;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.time.LocalDate;

import static ss.ss23.ConstanteUnivers.PAS_TIMP_IMPLICIT_ZILE;

public class SistemSolar3D extends JPanel implements ActionListener {

    private final Univers univers;
    private final StareVizualizare stareVizualizare = new StareVizualizare();
    private final Timer timer;

    private int ultimulMouseX, ultimulMouseY;
    private boolean aFostDrag = false;
    private boolean esteFullScreen = false;
    private Rectangle dimensiuneAnterioara;

    private JComboBox<Corp> comboSelectieCorp;
    private boolean actualizareInternaCombo = false;

    public SistemSolar3D(Univers univers) {
        this.univers = univers;
        this.stareVizualizare.initializeazaTintaImplicita(univers.getCorpuri());

        setBackground(Color.BLACK);
        setFocusable(true);
        setLayout(null);

        new ManagerTexturi("texturi").incarcaAsincron(univers.getCorpuri(), status -> {
            stareVizualizare.seteazaStatusTexturi(status);
            repaint();
        });

        configureazaComboSelectie();
        configureazaControale();

        timer = new Timer(16, this);
        timer.start();
    }

    private void configureazaComboSelectie() {
        comboSelectieCorp = new JComboBox<>();
        comboSelectieCorp.setFocusable(false);
        comboSelectieCorp.setBackground(new Color(28, 36, 52));
        comboSelectieCorp.setForeground(Color.WHITE);
        comboSelectieCorp.setFont(new Font("SansSerif", Font.BOLD, 12));

        for (Corp c : univers.getCorpuriSelectabile()) {
            comboSelectieCorp.addItem(c);
        }

        comboSelectieCorp.addActionListener(e -> {
            if (actualizareInternaCombo) return;
            Corp ales = (Corp) comboSelectieCorp.getSelectedItem();
            if (ales != null) selecteazaCorp(ales);
        });

        add(comboSelectieCorp);
        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                comboSelectieCorp.setBounds(
                        ConstanteUnivers.calculeazaHudDreaptaX(getWidth()),
                        ConstanteUnivers.HUD_COMBO_Y,
                        ConstanteUnivers.HUD_PANOU_INFO_LATIME,
                        ConstanteUnivers.HUD_COMBO_INALTIME
                );
            }
        });
    }

    private void configureazaControale() {
        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                requestFocusInWindow();
                ultimulMouseX = e.getX();
                ultimulMouseY = e.getY();
                aFostDrag = false;
            }

            @Override
            public void mouseClicked(MouseEvent e) {
                if (SwingUtilities.isLeftMouseButton(e) && e.getClickCount() == 2) {
                    toggleFullScreen();
                }
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                if (SwingUtilities.isRightMouseButton(e) && !aFostDrag) {
                    stareVizualizare.revinoLaTintaImplicita();
                    sincronizeazaCombo();
                    repaint();
                } else if (SwingUtilities.isLeftMouseButton(e) && !aFostDrag && e.getClickCount() == 1) {
                    Corp gasit = univers.gasesteCorpLaCoordonate(e.getX(), e.getY());
                    if (gasit != null) selecteazaCorp(gasit);
                }
            }
        });

        addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseDragged(MouseEvent e) {
                int dx = e.getX() - ultimulMouseX;
                int dy = e.getY() - ultimulMouseY;
                if (Math.abs(dx) > 2 || Math.abs(dy) > 2) aFostDrag = true;

                if (SwingUtilities.isLeftMouseButton(e)) {
                    stareVizualizare.rotesteCamera(dx, dy);
                } else if (SwingUtilities.isRightMouseButton(e)) {
                    stareVizualizare.rotesteRoll(dx);
                }

                ultimulMouseX = e.getX();
                ultimulMouseY = e.getY();
                if (univers.esteInPauza())  //optimizare pt randare doar de la mouse
                    repaint();
            }
        });

        addMouseWheelListener(e -> {
            stareVizualizare.aplicaZoom(e.getWheelRotation());
            if (univers.esteInPauza())  //optimizare pt randare doar de la mouse
                repaint();
        });

        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                switch (e.getKeyCode()) {
                    case KeyEvent.VK_PAGE_UP -> univers.accelereazaTimp(PAS_TIMP_IMPLICIT_ZILE);
                    case KeyEvent.VK_PAGE_DOWN -> univers.accelereazaTimp(-PAS_TIMP_IMPLICIT_ZILE);
                    case KeyEvent.VK_SPACE -> univers.togglePauza();
                    case KeyEvent.VK_H -> {
                        stareVizualizare.togglePanouControl();
                        comboSelectieCorp.setVisible(stareVizualizare.isArataPanouControl());
                    }
                    case KeyEvent.VK_C -> stareVizualizare.toggleConstelatii();
                    case KeyEvent.VK_D -> alegeDataCalendaristica();
                    case KeyEvent.VK_T -> univers.reseteazaLaPrezent();
                    case KeyEvent.VK_ESCAPE -> { if (esteFullScreen) toggleFullScreen(); }
                    case KeyEvent.VK_R -> {
                        univers.reseteazaLaPrezent();
                        stareVizualizare.resetCamera();
                        sincronizeazaCombo();
                    }
                }
                repaint();
            }
        });
    }

    private void selecteazaCorp(Corp tinta) {
        stareVizualizare.focuseazaPe(tinta);
        sincronizeazaCombo();
        requestFocusInWindow();
        repaint();
    }

    private void sincronizeazaCombo() {
        Corp curent = stareVizualizare.getCorpUrmarit();
        if (comboSelectieCorp != null && curent != null && comboSelectieCorp.getSelectedItem() != curent) {
            actualizareInternaCombo = true;
            comboSelectieCorp.setSelectedItem(curent);
            actualizareInternaCombo = false;
        }
    }


    private void alegeDataCalendaristica() {
        String input = JOptionPane.showInputDialog(
                this,
                "Introdu data dorita (format AAAA-LL-ZZ, ex: 1995-08-15):",
                univers.getDataCurenta().toLocalDate().toString()
        );
        if (input != null && !input.isBlank()) {
            try {
                univers.seteazaData(LocalDate.parse(input.trim()));
                repaint();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Format invalid. Foloseste AAAA-LL-ZZ (ex: 2026-12-14).");
            }
        }
        requestFocusInWindow();
    }

    private void toggleFullScreen() {
        Window fereastra = SwingUtilities.getWindowAncestor(this);
        if (!(fereastra instanceof JFrame frame)) return;

        esteFullScreen = !esteFullScreen;
        frame.dispose();

        if (esteFullScreen) {
            dimensiuneAnterioara = frame.getBounds();
            frame.setUndecorated(true);
            frame.setExtendedState(JFrame.MAXIMIZED_BOTH);
        } else {
            frame.setUndecorated(false);
            frame.setExtendedState(JFrame.NORMAL);
            if (dimensiuneAnterioara != null) frame.setBounds(dimensiuneAnterioara);
        }

        frame.setVisible(true);
        requestFocusInWindow();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        univers.actualizeazaLaDataCurenta();
        new RandatorScena3D(univers, stareVizualizare, (Graphics2D) g)
                .deseneaza(getWidth(), getHeight());
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (univers.avanseazaTimp()) {
            repaint();
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            Univers sistemSolar = new UniversBuilder().construiesteDinJson("univers.json");

            JFrame fereastra = new JFrame("Simulare Sistem Solar 3D - Java");
            fereastra.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            fereastra.setSize(1280, 900);
            fereastra.setLocationRelativeTo(null);
            fereastra.add(new SistemSolar3D(sistemSolar));
            fereastra.setVisible(true);
        });
    }
}