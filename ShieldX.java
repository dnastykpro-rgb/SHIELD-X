import javax.sound.sampled.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.datatransfer.StringSelection;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

public class ShieldX extends JFrame {

    // Динамические цвета интерфейса (меняются в Настройках)
    public static Color BG_MAIN = new Color(56, 56, 58);
    public static Color SIDEBAR_BG = new Color(36, 36, 38);
    public static Color ITEM_BG = new Color(46, 46, 48);
    public static Color ITEM_HOVER = new Color(68, 68, 72);
    public static Color BTN_GRAY = new Color(82, 82, 85);
    public static Color BTN_GREEN = new Color(46, 195, 95);
    public static Color TEXT_WHITE = new Color(240, 240, 242);
    public static Color TEXT_GRAY = new Color(180, 180, 185);
    public static Color BORDER_COLOR = new Color(85, 85, 90);

    // Глобальный переключатель звука "Пиньк"
    public static boolean soundEnabled = true;

    private CardLayout rightCardLayout;
    private JPanel rightContentPanel;
    private Point initialClick;
    private final List<SmoothPillButton> navButtons = new ArrayList<>();

    // Общие состояния вкладок
    private boolean uavProtectionEnabled = false;
    private boolean vpnActive = false;
    private JLabel uavTopBanner;

    // Встроенный синтезатор звонкого звука "Пиньк"
    public static void playPinkSound() {
        if (!soundEnabled) return;
        new Thread(() -> {
            try {
                float sampleRate = 44100f;
                int durationMs = 110;
                int samples = (int) (sampleRate * durationMs / 1000);
                byte[] buffer = new byte[samples * 2];

                for (int i = 0; i < samples; i++) {
                    double t = i / sampleRate;
                    double envelope = Math.exp(-t * 32.0);
                    double wave = (Math.sin(2.0 * Math.PI * 1320.0 * t) * 0.65
                                 + Math.sin(2.0 * Math.PI * 1980.0 * t) * 0.35) * envelope;
                    short val = (short) (wave * 18000);
                    buffer[i * 2] = (byte) (val & 0xFF);
                    buffer[i * 2 + 1] = (byte) ((val >> 8) & 0xFF);
                }

                AudioFormat format = new AudioFormat(sampleRate, 16, 1, true, false);
                try (SourceDataLine line = AudioSystem.getSourceDataLine(format)) {
                    line.open(format);
                    line.start();
                    line.write(buffer, 0, buffer.length);
                    line.drain();
                }
            } catch (Exception ignored) {
            }
        }).start();
    }

    public ShieldX() {
        setTitle("ShieldX VPN");
        setSize(710, 650);
        setUndecorated(true);
        setLocationRelativeTo(null);
        setBackground(new Color(0, 0, 0, 0));

        JPanel root = new JPanel(new BorderLayout(16, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(BG_MAIN);
                g2.fill(new RoundRectangle2D.Double(0, 0, getWidth() - 1, getHeight() - 1, 22, 22));
                g2.setColor(BORDER_COLOR);
                g2.draw(new RoundRectangle2D.Double(0, 0, getWidth() - 1, getHeight() - 1, 22, 22));
                g2.dispose();
            }
        };
        root.setOpaque(false);
        root.setBorder(new EmptyBorder(14, 14, 14, 14));
        setContentPane(root);

        root.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                initialClick = e.getPoint();
            }
        });
        root.addMouseMotionListener(new MouseAdapter() {
            @Override
            public void mouseDragged(MouseEvent e) {
                setLocation(getLocation().x + e.getX() - initialClick.x,
                            getLocation().y + e.getY() - initialClick.y);
            }
        });

        root.add(createLeftSidebar(), BorderLayout.WEST);

        rightCardLayout = new CardLayout();
        rightContentPanel = new JPanel(rightCardLayout);
        rightContentPanel.setOpaque(false);

        rightContentPanel.add(createMainVpnScreen(), "VPN");
        rightContentPanel.add(createUavScreen(), "UAV");
        rightContentPanel.add(createSettingsScreen(), "SETTINGS");
        rightContentPanel.add(createProfileScreen(), "PROFILE");

        root.add(rightContentPanel, BorderLayout.CENTER);
    }

    public void applyTheme(String themeName) {
        playPinkSound();
        if ("PURPLE".equals(themeName)) {
            BG_MAIN = new Color(34, 24, 52);
            SIDEBAR_BG = new Color(22, 15, 36);
            ITEM_BG = new Color(46, 32, 72);
            ITEM_HOVER = new Color(72, 48, 112);
            BTN_GRAY = new Color(92, 62, 140);
            TEXT_WHITE = new Color(245, 240, 255);
            TEXT_GRAY = new Color(185, 170, 215);
            BORDER_COLOR = new Color(120, 80, 180);
        } else if ("LIGHT".equals(themeName)) {
            BG_MAIN = new Color(235, 237, 242);
            SIDEBAR_BG = new Color(218, 222, 230);
            ITEM_BG = new Color(248, 249, 252);
            ITEM_HOVER = new Color(205, 212, 225);
            BTN_GRAY = new Color(165, 175, 190);
            TEXT_WHITE = new Color(25, 28, 35);
            TEXT_GRAY = new Color(75, 82, 95);
            BORDER_COLOR = new Color(180, 188, 200);
        } else {
            BG_MAIN = new Color(56, 56, 58);
            SIDEBAR_BG = new Color(36, 36, 38);
            ITEM_BG = new Color(46, 46, 48);
            ITEM_HOVER = new Color(68, 68, 72);
            BTN_GRAY = new Color(82, 82, 85);
            TEXT_WHITE = new Color(240, 240, 242);
            TEXT_GRAY = new Color(180, 180, 185);
            BORDER_COLOR = new Color(85, 85, 90);
        }
        updateComponentColors(this);
        repaint();
    }

    private void updateComponentColors(Component comp) {
        if (comp instanceof JLabel) {
            JLabel lbl = (JLabel) comp;
            if (!BTN_GREEN.equals(lbl.getForeground())) {
                lbl.setForeground(TEXT_WHITE);
            }
        } else if (comp instanceof SmoothPillButton) {
            ((SmoothPillButton) comp).refreshTextColor();
        }
        if (comp instanceof Container) {
            for (Component child : ((Container) comp).getComponents()) {
                updateComponentColors(child);
            }
        }
    }

    private JPanel createLeftSidebar() {
        RoundedPanel sidebar = new RoundedPanel(18, () -> SIDEBAR_BG, () -> BORDER_COLOR);
        sidebar.setPreferredSize(new Dimension(215, 0));
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(new EmptyBorder(16, 14, 16, 14));

        // Верхняя плашка SHIELDX VPN
        RoundedPanel logoBox = new RoundedPanel(18, () -> ITEM_BG, null);
        logoBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        logoBox.setLayout(new GridBagLayout());
        JLabel logoLabel = new JLabel("SHIELDX VPN");
        logoLabel.setFont(new Font("SansSerif", Font.ITALIC | Font.BOLD, 16));
        logoLabel.setForeground(TEXT_GRAY);
        logoBox.add(logoLabel);

        sidebar.add(logoBox);
        sidebar.add(Box.createRigidArea(new Dimension(0, 26)));

        SmoothPillButton serverBtn = new SmoothPillButton("СЕРВЕР", true);
        SmoothPillButton uavBtn = new SmoothPillButton("ОБХОД БПЛА", false);
        SmoothPillButton settingsBtn = new SmoothPillButton("НАСТРОЙКИ", false);
        SmoothPillButton profileBtn = new SmoothPillButton("👤  Профиль", false);

        navButtons.add(serverBtn);
        navButtons.add(uavBtn);
        navButtons.add(settingsBtn);
        navButtons.add(profileBtn);

        serverBtn.addActionListener(e -> switchTab(serverBtn, "VPN"));
        uavBtn.addActionListener(e -> switchTab(uavBtn, "UAV"));
        settingsBtn.addActionListener(e -> switchTab(settingsBtn, "SETTINGS"));
        profileBtn.addActionListener(e -> switchTab(profileBtn, "PROFILE"));

        sidebar.add(serverBtn);
        sidebar.add(Box.createRigidArea(new Dimension(0, 14)));
        sidebar.add(uavBtn);
        sidebar.add(Box.createRigidArea(new Dimension(0, 14)));
        sidebar.add(settingsBtn);

        sidebar.add(Box.createVerticalGlue());
        sidebar.add(profileBtn);

        return sidebar;
    }

    private void switchTab(SmoothPillButton activeBtn, String cardName) {
        playPinkSound();
        for (SmoothPillButton btn : navButtons) {
            btn.setActive(btn == activeBtn);
        }
        rightCardLayout.show(rightContentPanel, cardName);
    }
    // Кнопка левого меню с плавной анимацией наведения и выбора (60 FPS)
    public static class SmoothPillButton extends JButton {
        private boolean active;
        private float hoverAnim = 0f;
        private float activeAnim;

        public SmoothPillButton(String text, boolean isActive) {
            super(text);
            this.active = isActive;
            this.activeAnim = isActive ? 1f : 0f;

            setFont(new Font("SansSerif", Font.ITALIC | Font.BOLD, 14));
            refreshTextColor();
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
            setAlignmentX(Component.CENTER_ALIGNMENT);
            setContentAreaFilled(false);
            setFocusPainted(false);
            setBorderPainted(false);
            setCursor(new Cursor(Cursor.HAND_CURSOR));

            Timer timer = new Timer(16, e -> {
                boolean repaintNeeded = false;
                if (getModel().isRollover() && hoverAnim < 1f) {
                    hoverAnim = Math.min(1f, hoverAnim + 0.1f);
                    repaintNeeded = true;
                } else if (!getModel().isRollover() && hoverAnim > 0f) {
                    hoverAnim = Math.max(0f, hoverAnim - 0.1f);
                    repaintNeeded = true;
                }

                if (active && activeAnim < 1f) {
                    activeAnim = Math.min(1f, activeAnim + 0.1f);
                    repaintNeeded = true;
                } else if (!active && activeAnim > 0f) {
                    activeAnim = Math.max(0f, activeAnim - 0.1f);
                    repaintNeeded = true;
                }

                if (repaintNeeded) repaint();
            });
            timer.start();
        }

        public void setActive(boolean active) {
            this.active = active;
            refreshTextColor();
        }

        public void refreshTextColor() {
            setForeground(active ? TEXT_WHITE : TEXT_GRAY);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            float mix = Math.min(1f, hoverAnim * 0.6f + activeAnim);
            int r = (int) (ITEM_BG.getRed() + (ITEM_HOVER.getRed() - ITEM_BG.getRed()) * mix);
            int gr = (int) (ITEM_BG.getGreen() + (ITEM_HOVER.getGreen() - ITEM_BG.getGreen()) * mix);
            int b = (int) (ITEM_BG.getBlue() + (ITEM_HOVER.getBlue() - ITEM_BG.getBlue()) * mix);

            g2.setColor(new Color(r, gr, b));
            g2.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 22, 22));

            if (activeAnim > 0.05f) {
                g2.setColor(new Color(BTN_GREEN.getRed(), BTN_GREEN.getGreen(), BTN_GREEN.getBlue(), (int) (activeAnim * 210)));
                g2.fillRoundRect(10, getHeight() / 2 - 8, 4, 16, 4, 4);
            }

            g2.dispose();
            super.paintComponent(g);
        }
    }

    // Закруглённая кнопка-переключатель локации с отображением пинга (ms)
    public static class LocationToggleButton extends JButton {
        private boolean selectedLoc;
        private float selectAnim;
        private int pingMs;

        public LocationToggleButton(String text, int initialPing, boolean isSelected) {
            super(text);
            this.pingMs = initialPing;
            this.selectedLoc = isSelected;
            this.selectAnim = isSelected ? 1f : 0f;

            setFont(new Font("SansSerif", Font.BOLD, 13));
            setForeground(TEXT_WHITE);
            setHorizontalAlignment(SwingConstants.LEFT);
            setBorder(new EmptyBorder(0, 14, 0, 14));
            setContentAreaFilled(false);
            setFocusPainted(false);
            setBorderPainted(false);
            setCursor(new Cursor(Cursor.HAND_CURSOR));

            Timer timer = new Timer(16, e -> {
                if (selectedLoc && selectAnim < 1f) {
                    selectAnim = Math.min(1f, selectAnim + 0.12f);
                    repaint();
                } else if (!selectedLoc && selectAnim > 0f) {
                    selectAnim = Math.max(0f, selectAnim - 0.12f);
                    repaint();
                }
            });
            timer.start();
        }

        public void setSelectedLoc(boolean selected) {
            this.selectedLoc = selected;
        }

        public int getPingMs() {
            return pingMs;
        }

        public void setPingMs(int pingMs) {
            this.pingMs = pingMs;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int r = (int) (ITEM_BG.getRed() + (ITEM_HOVER.getRed() - ITEM_BG.getRed()) * selectAnim);
            int gr = (int) (ITEM_BG.getGreen() + (ITEM_HOVER.getGreen() - ITEM_BG.getGreen()) * selectAnim);
            int b = (int) (ITEM_BG.getBlue() + (ITEM_HOVER.getBlue() - ITEM_BG.getBlue()) * selectAnim);

            g2.setColor(new Color(r, gr, b));
            g2.fill(new RoundRectangle2D.Double(0, 0, getWidth() - 1, getHeight() - 1, 20, 20));

            if (selectAnim > 0.05f) {
                g2.setColor(new Color(BTN_GREEN.getRed(), BTN_GREEN.getGreen(), BTN_GREEN.getBlue(), (int) (selectAnim * 220)));
                g2.draw(new RoundRectangle2D.Double(0, 0, getWidth() - 1, getHeight() - 1, 20, 20));
            }

            // Отображение пинга перед радио-точкой
            String pingText = pingMs + " ms";
            g2.setFont(new Font("Monospaced", Font.BOLD, 11));
            g2.setColor(pingMs < 40 ? BTN_GREEN : TEXT_GRAY);
            FontMetrics fm = g2.getFontMetrics();
            int dotSize = 12;
            int dotX = getWidth() - dotSize - 14;
            int pingX = dotX - fm.stringWidth(pingText) - 10;
            int pingY = (getHeight() + fm.getAscent()) / 2 - 2;
            g2.drawString(pingText, pingX, pingY);

            // Индикатор-точка справа
            int dotY = (getHeight() - dotSize) / 2;
            g2.setColor(BORDER_COLOR);
            g2.drawOval(dotX, dotY, dotSize, dotSize);

            if (selectAnim > 0.05f) {
                g2.setColor(new Color(BTN_GREEN.getRed(), BTN_GREEN.getGreen(), BTN_GREEN.getBlue(), (int) (selectAnim * 255)));
                g2.fillOval(dotX + 2, dotY + 2, dotSize - 3, dotSize - 3);
            }

            g2.dispose();
            super.paintComponent(g);
        }
    }

    // Универсальная скруглённая панель с поддержкой смены тем
    public static class RoundedPanel extends JPanel {
        private final int radius;
        private final java.util.function.Supplier<Color> bgSupplier;
        private final java.util.function.Supplier<Color> borderSupplier;

        public RoundedPanel(int radius, java.util.function.Supplier<Color> bg, java.util.function.Supplier<Color> border) {
            this.radius = radius;
            this.bgSupplier = bg;
            this.borderSupplier = border;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(bgSupplier.get());
            g2.fill(new RoundRectangle2D.Double(0, 0, getWidth() - 1, getHeight() - 1, radius, radius));
            if (borderSupplier != null) {
                g2.setColor(borderSupplier.get());
                g2.draw(new RoundRectangle2D.Double(0, 0, getWidth() - 1, getHeight() - 1, radius, radius));
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }
    // Обновление статуса "Защищено от БПЛА" над круглой кнопкой
    private void updateUavBanner() {
        if (uavTopBanner == null) return;
        if (vpnActive && uavProtectionEnabled) {
            uavTopBanner.setText("🛡 Защищено от БПЛА");
            uavTopBanner.setVisible(true);
        } else {
            uavTopBanner.setVisible(false);
        }
    }

    // Главный экран справа: статус БПЛА, круглая кнопка, IP + скорость и переключатели локаций
    private JPanel createMainVpnScreen() {
        JPanel container = new JPanel();
        container.setLayout(new BoxLayout(container, BoxLayout.Y_AXIS));
        container.setOpaque(false);

        // Верхняя строка: плашка "Защищено от БПЛА" по центру и кнопка закрытия справа
        JPanel topRow = new JPanel(new BorderLayout());
        topRow.setOpaque(false);
        topRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 28));

        uavTopBanner = new JLabel("🛡 Защищено от БПЛА", SwingConstants.CENTER);
        uavTopBanner.setFont(new Font("SansSerif", Font.BOLD, 13));
        uavTopBanner.setForeground(BTN_GREEN);
        uavTopBanner.setVisible(false);

        JButton closeBtn = new JButton("✕");
        closeBtn.setFont(new Font("SansSerif", Font.BOLD, 14));
        closeBtn.setForeground(TEXT_GRAY);
        closeBtn.setContentAreaFilled(false);
        closeBtn.setBorderPainted(false);
        closeBtn.setFocusPainted(false);
        closeBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        closeBtn.addActionListener(e -> {
            playPinkSound();
            System.exit(0);
        });

        topRow.add(uavTopBanner, BorderLayout.CENTER);
        topRow.add(closeBtn, BorderLayout.EAST);

        // Большая круглая анимированная кнопка
        BigVpnButton vpnCircleBtn = new BigVpnButton();
        vpnCircleBtn.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Кликабельная строка IP-адреса (копирует IP при нажатии)
        JLabel ipStatusLabel = new JLabel("Текущий IP: Не защищён");
        ipStatusLabel.setFont(new Font("SansSerif", Font.BOLD, 13));
        ipStatusLabel.setForeground(TEXT_GRAY);
        ipStatusLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        ipStatusLabel.setCursor(new Cursor(Cursor.HAND_CURSOR));
        ipStatusLabel.setToolTipText("Нажмите, чтобы скопировать IP");

        // Живой счётчик скорости и таймер сессии
        JLabel speedTimerLabel = new JLabel("↓ 0.0 Мбит/с  |  ↑ 0.0 Мбит/с  •  00:00");
        speedTimerLabel.setFont(new Font("Monospaced", Font.PLAIN, 11));
        speedTimerLabel.setForeground(TEXT_GRAY);
        speedTimerLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Нижний блок "Список серверов"
        RoundedPanel serversCard = new RoundedPanel(24, () -> SIDEBAR_BG, () -> BORDER_COLOR);
        serversCard.setLayout(new BorderLayout(0, 8));
        serversCard.setBorder(new EmptyBorder(10, 14, 12, 14));
        serversCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 240));

        // Заголовок "Список серверов" + кнопка автовыбора лучшего сервера ⚡
        RoundedPanel headerPill = new RoundedPanel(18, () -> BTN_GRAY, null);
        headerPill.setPreferredSize(new Dimension(0, 36));
        headerPill.setLayout(new BorderLayout());
        headerPill.setBorder(new EmptyBorder(0, 14, 0, 10));

        JLabel listTitle = new JLabel("Список серверов");
        listTitle.setFont(new Font("SansSerif", Font.BOLD, 13));
        listTitle.setForeground(TEXT_WHITE);

        JButton autoBestBtn = new JButton("⚡ Автовыбор");
        autoBestBtn.setFont(new Font("SansSerif", Font.BOLD, 11));
        autoBestBtn.setForeground(TEXT_WHITE);
        autoBestBtn.setContentAreaFilled(false);
        autoBestBtn.setBorderPainted(false);
        autoBestBtn.setFocusPainted(false);
        autoBestBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));

        headerPill.add(listTitle, BorderLayout.WEST);
        headerPill.add(autoBestBtn, BorderLayout.EAST);

        // Сетка закруглённых кнопок-переключателей локаций
        JPanel locationsGrid = new JPanel(new GridLayout(4, 1, 0, 7));
        locationsGrid.setOpaque(false);

        List<LocationToggleButton> locButtons = new ArrayList<>();
        AtomicReference<String> selectedIp = new AtomicReference<>("185.220.101.42");

        List<List<String>> locations = List.of(
            List.of("🇳🇱 Нидерланды (Амстердам)", "185.220.101.42", "28"),
            List.of("🇩🇪 Германия (Франкфурт)", "91.214.124.88", "34"),
            List.of("🇫🇮 Финляндия (Хельсинки)", "95.216.144.19", "19"),
            List.of("🇺🇸 США (Нью-Йорк)", "104.244.42.129", "86")
        );

        for (int i = 0; i < locations.size(); i++) {
            String name = locations.get(i).get(0);
            String ip = locations.get(i).get(1);
            int ping = Integer.parseInt(locations.get(i).get(2));

            LocationToggleButton locBtn = new LocationToggleButton(name, ping, i == 0);
            locButtons.add(locBtn);

            locBtn.addActionListener(e -> {
                playPinkSound();
                for (LocationToggleButton b : locButtons) {
                    b.setSelectedLoc(b == locBtn);
                }
                selectedIp.set(ip);
            });
            locationsGrid.add(locBtn);
        }

        // Логика кнопки "⚡ Автовыбор" (обновляет пинг и выбирает самый быстрый сервер)
        Random rnd = new Random();
        autoBestBtn.addActionListener(e -> {
            playPinkSound();
            int bestIdx = 0;
            int minPing = 999;
            for (int i = 0; i < locButtons.size(); i++) {
                int basePing = Integer.parseInt(locations.get(i).get(2));
                int newPing = Math.max(12, basePing + rnd.nextInt(9) - 4);
                locButtons.get(i).setPingMs(newPing);
                if (newPing < minPing) {
                    minPing = newPing;
                    bestIdx = i;
                }
            }
            for (int i = 0; i < locButtons.size(); i++) {
                locButtons.get(i).setSelectedLoc(i == bestIdx);
            }
            selectedIp.set(locations.get(bestIdx).get(1));
        });

        // Копирование нового IP в буфер обмена по клику
        ipStatusLabel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (!vpnActive) return;
                playPinkSound();
                String ip = selectedIp.get();
                Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection(ip), null);
                ipStatusLabel.setText("IP СКОПИРОВАН В БУФЕР: " + ip + " ✓");
                Timer restoreTimer = new Timer(1200, evt ->
                        ipStatusLabel.setText("НОВЫЙ IP: " + ip + " (ЗАЩИЩЕНО)"));
                restoreTimer.setRepeats(false);
                restoreTimer.start();
            }
        });

        serversCard.add(headerPill, BorderLayout.NORTH);
        serversCard.add(locationsGrid, BorderLayout.CENTER);

        // Живой счётчик скорости и таймер сессии после подключения
        AtomicInteger secCounter = new AtomicInteger(0);
        Timer liveStatsTimer = new Timer(1000, e -> {
            int s = secCounter.incrementAndGet();
            double down = 78.4 + rnd.nextDouble() * 35.0;
            double up = 34.1 + rnd.nextDouble() * 18.0;
            speedTimerLabel.setText(String.format("↓ %.1f Мбит/с  |  ↑ %.1f Мбит/с  •  00:%02d", down, up, s));
        });

        // Нажатие на большую круглую кнопку
        AtomicBoolean isRunning = new AtomicBoolean(false);
        vpnCircleBtn.addActionListener(e -> {
            playPinkSound();
            if (isRunning.get()) return;
            isRunning.set(true);
            vpnActive = true;

            // 1. Загорается зелёная кнопка с галочкой, пишется новый IP, бежит скорость и статус БПЛА
            vpnCircleBtn.setConnected(true);
            ipStatusLabel.setText("НОВЫЙ IP: " + selectedIp.get() + " (ЗАЩИЩЕНО)");
            ipStatusLabel.setForeground(BTN_GREEN);
            speedTimerLabel.setForeground(TEXT_WHITE);
            liveStatsTimer.start();
            updateUavBanner();

            // 2. Через 4 секунды запускается пранк
            Timer delayTimer = new Timer(4000, evt -> {
                liveStatsTimer.stop();
                startPrankSequence();
            });
            delayTimer.setRepeats(false);
            delayTimer.start();
        });

        container.add(topRow);
        container.add(Box.createRigidArea(new Dimension(0, 2)));
        container.add(vpnCircleBtn);
        container.add(Box.createRigidArea(new Dimension(0, 6)));
        container.add(ipStatusLabel);
        container.add(Box.createRigidArea(new Dimension(0, 4)));
        container.add(speedTimerLabel);
        container.add(Box.createRigidArea(new Dimension(0, 12)));
        container.add(serversCard);

        return container;
    }
    // Экран 2: "ОБХОД БПЛА" с переключателем защиты
    private JPanel createUavScreen() {
        RoundedPanel card = new RoundedPanel(24, () -> SIDEBAR_BG, () -> BORDER_COLOR);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(22, 22, 22, 22));

        JLabel title = new JLabel("ОБХОД БПЛА");
        title.setFont(new Font("SansSerif", Font.BOLD, 18));
        title.setForeground(TEXT_WHITE);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel desc = new JLabel("<html>Подавление телеметрии и маскировка сетевых пакетов от систем радиоэлектронного мониторинга.</html>");
        desc.setFont(new Font("SansSerif", Font.PLAIN, 13));
        desc.setForeground(TEXT_GRAY);
        desc.setAlignmentX(Component.LEFT_ALIGNMENT);

        RoundedPanel toggleRow = new RoundedPanel(16, () -> ITEM_BG, () -> BORDER_COLOR);
        toggleRow.setLayout(new BorderLayout(12, 0));
        toggleRow.setBorder(new EmptyBorder(14, 16, 14, 16));
        toggleRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 54));
        toggleRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel toggleLabel = new JLabel("Защита от БПЛА");
        toggleLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        toggleLabel.setForeground(TEXT_WHITE);

        JToggleButton uavSwitch = new JToggleButton("ВЫКЛ");
        uavSwitch.setFont(new Font("SansSerif", Font.BOLD, 12));
        uavSwitch.setFocusPainted(false);
        uavSwitch.setCursor(new Cursor(Cursor.HAND_CURSOR));
        uavSwitch.addActionListener(e -> {
            playPinkSound();
            uavProtectionEnabled = uavSwitch.isSelected();
            uavSwitch.setText(uavProtectionEnabled ? "ВКЛ" : "ВЫКЛ");
            uavSwitch.setForeground(uavProtectionEnabled ? BTN_GREEN : TEXT_GRAY);
            updateUavBanner();
        });

        toggleRow.add(toggleLabel, BorderLayout.CENTER);
        toggleRow.add(uavSwitch, BorderLayout.EAST);

        JLabel hint = new JLabel("При включении статус появится над кнопкой VPN после подключения.");
        hint.setFont(new Font("SansSerif", Font.ITALIC, 12));
        hint.setForeground(TEXT_GRAY);
        hint.setAlignmentX(Component.LEFT_ALIGNMENT);

        card.add(title);
        card.add(Box.createRigidArea(new Dimension(0, 10)));
        card.add(desc);
        card.add(Box.createRigidArea(new Dimension(0, 20)));
        card.add(toggleRow);
        card.add(Box.createRigidArea(new Dimension(0, 12)));
        card.add(hint);
        card.add(Box.createVerticalGlue());
        return card;
    }

    // Экран 3: "НАСТРОЙКИ" (темы, звук "Пиньк", функции и проверка обновлений)
    private JPanel createSettingsScreen() {
        RoundedPanel card = new RoundedPanel(24, () -> SIDEBAR_BG, () -> BORDER_COLOR);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(20, 22, 20, 22));

        JLabel title = new JLabel("НАСТРОЙКИ");
        title.setFont(new Font("SansSerif", Font.BOLD, 18));
        title.setForeground(TEXT_WHITE);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel themeHeader = new JLabel("Тема оформления");
        themeHeader.setFont(new Font("SansSerif", Font.BOLD, 13));
        themeHeader.setForeground(TEXT_GRAY);
        themeHeader.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel themeRow = new JPanel(new GridLayout(1, 3, 8, 0));
        themeRow.setOpaque(false);
        themeRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        themeRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        themeRow.add(createThemeBtn("Графит", "DARK"));
        themeRow.add(createThemeBtn("Кибер", "PURPLE"));
        themeRow.add(createThemeBtn("Светлая", "LIGHT"));

        // Отдельный переключатель звука "Пиньк"
        RoundedPanel soundRow = new RoundedPanel(14, () -> ITEM_BG, null);
        soundRow.setLayout(new BorderLayout(10, 0));
        soundRow.setBorder(new EmptyBorder(9, 14, 9, 14));
        soundRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        soundRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel soundLbl = new JLabel("Звуковой отклик интерфейса («Пиньк»)");
        soundLbl.setFont(new Font("SansSerif", Font.PLAIN, 13));
        soundLbl.setForeground(TEXT_WHITE);

        JCheckBox soundBox = new JCheckBox();
        soundBox.setSelected(true);
        soundBox.setOpaque(false);
        soundBox.setFocusPainted(false);
        soundBox.addActionListener(e -> {
            soundEnabled = soundBox.isSelected();
            playPinkSound();
        });
        soundRow.add(soundLbl, BorderLayout.CENTER);
        soundRow.add(soundBox, BorderLayout.EAST);

        // Кнопка проверки обновлений
        JButton updateBtn = new JButton("🔄 Проверить обновления базы БПЛА");
        updateBtn.setFont(new Font("SansSerif", Font.BOLD, 12));
        updateBtn.setFocusPainted(false);
        updateBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        updateBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        updateBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));

        JLabel updateStatus = new JLabel("Версия ядра: ShieldX v2.4.1 (Актуально)");
        updateStatus.setFont(new Font("SansSerif", Font.ITALIC, 12));
        updateStatus.setForeground(TEXT_GRAY);
        updateStatus.setAlignmentX(Component.LEFT_ALIGNMENT);

        updateBtn.addActionListener(e -> {
            playPinkSound();
            updateStatus.setText("Проверка серверов обновлений...");
            Timer t = new Timer(1100, evt -> {
                playPinkSound();
                updateStatus.setText("✓ Установлена новейшая версия ShieldX v2.4.1");
                updateStatus.setForeground(BTN_GREEN);
            });
            t.setRepeats(false);
            t.start();
        });

        card.add(title);
        card.add(Box.createRigidArea(new Dimension(0, 14)));
        card.add(themeHeader);
        card.add(Box.createRigidArea(new Dimension(0, 8)));
        card.add(themeRow);
        card.add(Box.createRigidArea(new Dimension(0, 14)));
        card.add(soundRow);
        card.add(Box.createRigidArea(new Dimension(0, 8)));
        card.add(createSettingOption("Kill Switch (блокировка сети при обрыве)", true));
        card.add(Box.createRigidArea(new Dimension(0, 8)));
        card.add(createSettingOption("Шифрование DNS (DNS-over-HTTPS)", true));
        card.add(Box.createRigidArea(new Dimension(0, 14)));
        card.add(updateBtn);
        card.add(Box.createRigidArea(new Dimension(0, 6)));
        card.add(updateStatus);
        card.add(Box.createVerticalGlue());
        return card;
    }

    private JButton createThemeBtn(String label, String themeCode) {
        JButton btn = new JButton(label);
        btn.setFont(new Font("SansSerif", Font.BOLD, 12));
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.addActionListener(e -> applyTheme(themeCode));
        return btn;
    }

    private JPanel createSettingOption(String name, boolean defaultVal) {
        RoundedPanel row = new RoundedPanel(14, () -> ITEM_BG, null);
        row.setLayout(new BorderLayout(10, 0));
        row.setBorder(new EmptyBorder(9, 14, 9, 14));
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        row.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lbl = new JLabel(name);
        lbl.setFont(new Font("SansSerif", Font.PLAIN, 13));
        lbl.setForeground(TEXT_WHITE);

        JCheckBox box = new JCheckBox();
        box.setSelected(defaultVal);
        box.setOpaque(false);
        box.setFocusPainted(false);
        box.addActionListener(e -> playPinkSound());

        row.add(lbl, BorderLayout.CENTER);
        row.add(box, BorderLayout.EAST);
        return row;
    }

    // Экран 4: "Профиль" (Имя: Чигадей + Авторы: Костикь и Данька)
    private JPanel createProfileScreen() {
        RoundedPanel card = new RoundedPanel(24, () -> SIDEBAR_BG, () -> BORDER_COLOR);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(22, 22, 22, 22));

        JLabel title = new JLabel("ПРОФИЛЬ УСТРОЙСТВА");
        title.setFont(new Font("SansSerif", Font.BOLD, 18));
        title.setForeground(TEXT_WHITE);
        card.add(title);
        card.add(Box.createRigidArea(new Dimension(0, 18)));

        card.add(createInfoRow("Имя пользователя", "Чигадей"));
        card.add(Box.createRigidArea(new Dimension(0, 10)));
        card.add(createInfoRow("Система", System.getProperty("os.name")));
        card.add(Box.createRigidArea(new Dimension(0, 10)));
        card.add(createInfoRow("Процессор", Runtime.getRuntime().availableProcessors() + " потоков"));
        card.add(Box.createRigidArea(new Dimension(0, 10)));
        card.add(createInfoRow("Статус лицензии", "ShieldX PRO (Активна)"));
        card.add(Box.createRigidArea(new Dimension(0, 10)));
        card.add(createInfoRow("Авторы", "Костикь и Данька"));
        card.add(Box.createVerticalGlue());
        return card;
    }

    private JPanel createInfoRow(String k, String v) {
        RoundedPanel row = new RoundedPanel(14, () -> ITEM_BG, null);
        row.setLayout(new BorderLayout());
        row.setBorder(new EmptyBorder(12, 16, 12, 16));
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        JLabel l1 = new JLabel(k);
        l1.setForeground(TEXT_GRAY);
        JLabel l2 = new JLabel(v);
        l2.setForeground(TEXT_WHITE);
        l2.setFont(new Font("SansSerif", Font.BOLD, 13));
        row.add(l1, BorderLayout.WEST);
        row.add(l2, BorderLayout.EAST);
        return row;
    }
    // 10 всплывающих окон "Ваш компьютер заблокирован" -> экран перезагрузки
    private void startPrankSequence() {
        AtomicInteger count = new AtomicInteger(0);
        Toolkit tk = Toolkit.getDefaultToolkit();
        Dimension screen = tk.getScreenSize();

        Timer spamTimer = new Timer(350, null);
        spamTimer.addActionListener(e -> {
            int current = count.incrementAndGet();
            if (current <= 10) {
                tk.beep();
                JDialog alert = new JDialog(this, "СИСТЕМНАЯ ТРЕВОГА (" + current + "/10)", false);
                alert.setSize(390, 135);
                int x = Math.max(20, (screen.width - 390) / 2 + (current - 5) * 26);
                int y = Math.max(20, (screen.height - 135) / 2 + (current - 5) * 20);
                alert.setLocation(x, y);
                alert.setAlwaysOnTop(true);

                JPanel p = new JPanel(new BorderLayout());
                p.setBackground(new Color(165, 22, 22));
                p.setBorder(new EmptyBorder(15, 15, 15, 15));
                JLabel msg = new JLabel(
                    "<html><center>⚠ ВАШ КОМПЬЮТЕР ЗАБЛОКИРОВАН!<br>Обнаружено несанкционированное изменение сети.</center></html>",
                    SwingConstants.CENTER
                );
                msg.setForeground(Color.WHITE);
                msg.setFont(new Font("SansSerif", Font.BOLD, 14));
                p.add(msg, BorderLayout.CENTER);
                alert.setContentPane(p);
                alert.setVisible(true);
            } else {
                spamTimer.stop();
                showFakeRebootScreen();
            }
        });
        spamTimer.start();
    }

    // Полноэкранная фейковая перезагрузка Windows (с экстренным выходом по клавише Esc)
    private void showFakeRebootScreen() {
        JWindow rebootWindow = new JWindow();
        Dimension fullScreen = Toolkit.getDefaultToolkit().getScreenSize();
        rebootWindow.setSize(fullScreen);
        rebootWindow.setLocation(0, 0);
        rebootWindow.setAlwaysOnTop(true);

        AtomicInteger progress = new AtomicInteger(0);
        AtomicReference<Double> spinnerAngle = new AtomicReference<>(0.0);

        JPanel rebootPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                g2.setColor(new Color(0, 103, 184));
                g2.fillRect(0, 0, getWidth(), getHeight());

                int cx = getWidth() / 2;
                int cy = getHeight() / 2 - 40;

                double currentAngle = spinnerAngle.get();
                for (int i = 0; i < 6; i++) {
                    double angle = currentAngle - i * 0.45;
                    int dotX = cx + (int) (Math.cos(angle) * 26);
                    int dotY = cy + (int) (Math.sin(angle) * 26);
                    int alpha = Math.max(40, 255 - i * 38);
                    g2.setColor(new Color(255, 255, 255, alpha));
                    g2.fillOval(dotX - 4, dotY - 4, 8, 8);
                }

                g2.setColor(Color.WHITE);
                g2.setFont(new Font("SansSerif", Font.PLAIN, 26));
                String text1 = "Перезагрузка... " + progress.get() + "%";
                String text2 = "Не выключайте компьютер. Это займёт некоторое время.";

                FontMetrics fm1 = g2.getFontMetrics();
                g2.drawString(text1, cx - fm1.stringWidth(text1) / 2, cy + 75);

                g2.setFont(new Font("SansSerif", Font.PLAIN, 18));
                FontMetrics fm2 = g2.getFontMetrics();
                g2.drawString(text2, cx - fm2.stringWidth(text2) / 2, cy + 112);

                g2.dispose();
            }
        };

        rebootWindow.setContentPane(rebootPanel);
        rebootWindow.setVisible(true);
        rebootWindow.requestFocus();

        Timer spinTimer = new Timer(16, e -> {
            spinnerAngle.set(spinnerAngle.get() + 0.12);
            rebootPanel.repaint();
        });
        spinTimer.start();

        Timer percentTimer = new Timer(140, null);

        // Завершение пранка и показ финального окна с авторами
        Runnable finishPrank = () -> {
            percentTimer.stop();
            spinTimer.stop();
            rebootWindow.dispose();

            for (Window w : Window.getWindows()) {
                if (w instanceof JDialog) w.dispose();
            }
            playPinkSound();
            JOptionPane.showMessageDialog(this,
                    "😂 ЭТО БЫЛ ПРАНК!\nТвой компьютер в полном порядке, перезагрузки не было.\n\nАвторы: Костикь и Данька",
                    "ShieldX VPN — Розыгрыш",
                    JOptionPane.INFORMATION_MESSAGE);
        };

        percentTimer.addActionListener(e -> {
            int p = progress.addAndGet(2);
            if (p >= 100) {
                progress.set(100);
                finishPrank.run();
            }
        });
        percentTimer.start();

        // Секретная клавиша Esc для мгновенной остановки экрана перезагрузки
        rebootWindow.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ESCAPE) {
                    finishPrank.run();
                }
            }
        });
    }

    // Большая круглая кнопка с плавной сменой цвета и галочкой
    public static class BigVpnButton extends JButton {
        private boolean connected = false;
        private float greenProgress = 0f;
        private float hoverProgress = 0f;
        private float pulseRadius = 0f;

        public BigVpnButton() {
            setPreferredSize(new Dimension(225, 225));
            setMaximumSize(new Dimension(225, 225));
            setContentAreaFilled(false);
            setFocusPainted(false);
            setBorderPainted(false);
            setCursor(new Cursor(Cursor.HAND_CURSOR));

            Timer animTimer = new Timer(16, e -> {
                boolean needRepaint = false;

                if (connected && greenProgress < 1f) {
                    greenProgress = Math.min(1f, greenProgress + 0.06f);
                    needRepaint = true;
                } else if (!connected && greenProgress > 0f) {
                    greenProgress = Math.max(0f, greenProgress - 0.06f);
                    needRepaint = true;
                }

                if (getModel().isRollover() && hoverProgress < 1f) {
                    hoverProgress = Math.min(1f, hoverProgress + 0.08f);
                    needRepaint = true;
                } else if (!getModel().isRollover() && hoverProgress > 0f) {
                    hoverProgress = Math.max(0f, hoverProgress - 0.08f);
                    needRepaint = true;
                }

                if (connected) {
                    pulseRadius += 0.5f;
                    if (pulseRadius > 18f) pulseRadius = 0f;
                    needRepaint = true;
                }

                if (needRepaint) repaint();
            });
            animTimer.start();
        }

        public void setConnected(boolean connected) {
            this.connected = connected;
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int size = Math.min(getWidth(), getHeight()) - 24;
            int x = (getWidth() - size) / 2;
            int y = (getHeight() - size) / 2;

            if (greenProgress > 0.1f) {
                int alpha = (int) ((1f - pulseRadius / 18f) * 90 * greenProgress);
                g2.setColor(new Color(BTN_GREEN.getRed(), BTN_GREEN.getGreen(), BTN_GREEN.getBlue(), Math.max(0, alpha)));
                int p = (int) pulseRadius;
                g2.fillOval(x - p, y - p, size + p * 2, size + p * 2);
            }

            int r = (int) (BTN_GRAY.getRed() + (BTN_GREEN.getRed() - BTN_GRAY.getRed()) * greenProgress + hoverProgress * 12);
            int gr = (int) (BTN_GRAY.getGreen() + (BTN_GREEN.getGreen() - BTN_GRAY.getGreen()) * greenProgress + hoverProgress * 12);
            int b = (int) (BTN_GRAY.getBlue() + (BTN_GREEN.getBlue() - BTN_GRAY.getBlue()) * greenProgress + hoverProgress * 12);

            g2.setColor(new Color(Math.min(255, r), Math.min(255, gr), Math.min(255, b)));
            g2.fillOval(x, y, size, size);

            if (greenProgress < 0.5f) {
                int textAlpha = (int) ((1f - greenProgress * 2f) * 255);
                g2.setColor(new Color(25, 25, 28, Math.max(0, textAlpha)));
                g2.setFont(new Font("SansSerif", Font.BOLD, 16));
                String text = "ВКЛЮЧИТЬ ВПН";
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(text, (getWidth() - fm.stringWidth(text)) / 2, (getHeight() + fm.getAscent()) / 2 - 4);
            } else {
                int checkAlpha = (int) (((greenProgress - 0.5f) * 2f) * 255);
                g2.setColor(new Color(255, 255, 255, Math.min(255, checkAlpha)));
                g2.setStroke(new BasicStroke(10f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                int cx = getWidth() / 2;
                int cy = getHeight() / 2;
                g2.drawLine(cx - 32, cy + 4, cx - 10, cy + 26);
                g2.drawLine(cx - 10, cy + 26, cx + 36, cy - 24);
            }

            g2.dispose();
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            ShieldX app = new ShieldX();
            app.setVisible(true);
        });
    }
}
