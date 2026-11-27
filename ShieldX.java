import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

public class ShieldX extends JFrame {

    // Цвета интерфейса (по твоему макету)
    public static final Color BG_MAIN = new Color(56, 56, 58);
    public static final Color SIDEBAR_BG = new Color(36, 36, 38);
    public static final Color ITEM_BG = new Color(46, 46, 48);
    public static final Color ITEM_HOVER = new Color(68, 68, 72);
    public static final Color BTN_GRAY = new Color(82, 82, 85);
    public static final Color BTN_GREEN = new Color(46, 195, 95);
    public static final Color TEXT_WHITE = new Color(240, 240, 242);
    public static final Color TEXT_GRAY = new Color(180, 180, 185);

    private CardLayout rightCardLayout;
    private JPanel rightContentPanel;
    private Point initialClick;
    private final List<SmoothPillButton> navButtons = new ArrayList<>();

    public ShieldX() {
        setTitle("ShieldX");
        setSize(680, 620);
        setUndecorated(true);
        setLocationRelativeTo(null);
        setBackground(new Color(0, 0, 0, 0));

        // Главный корпус окна со скруглением
        RoundedPanel root = new RoundedPanel(22, BG_MAIN, new Color(90, 90, 95));
        root.setLayout(new BorderLayout(16, 0));
        root.setBorder(new EmptyBorder(14, 14, 14, 14));
        setContentPane(root);

        // Перетаскивание окна мышкой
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

        // Левая панель навигации
        root.add(createLeftSidebar(), BorderLayout.WEST);

        // Правая рабочая область
        rightCardLayout = new CardLayout();
        rightContentPanel = new JPanel(rightCardLayout);
        rightContentPanel.setOpaque(false);

        rightContentPanel.add(createMainVpnScreen(), "VPN");
        rightContentPanel.add(createProfileScreen(), "PROFILE");
        rightContentPanel.add(createInfoScreen("ОБХОД БПЛА", "Модуль фильтрации маршрутов и защиты пакетов активен."), "UAV");
        rightContentPanel.add(createInfoScreen("НАСТРОЙКИ", "Системный туннель и автоподключение настроены."), "SETTINGS");

        root.add(rightContentPanel, BorderLayout.CENTER);
    }

    // Левая панель меню с плавной анимацией кнопок
    private JPanel createLeftSidebar() {
        RoundedPanel sidebar = new RoundedPanel(18, SIDEBAR_BG, new Color(75, 75, 80));
        sidebar.setPreferredSize(new Dimension(210, 0));
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(new EmptyBorder(16, 14, 16, 14));

        // Плашка с названием SHIELDX
        RoundedPanel logoBox = new RoundedPanel(18, ITEM_BG, null);
        logoBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        logoBox.setLayout(new GridBagLayout());
        JLabel logoLabel = new JLabel("SHIELDX");
        logoLabel.setFont(new Font("SansSerif", Font.ITALIC | Font.BOLD, 17));
        logoLabel.setForeground(TEXT_GRAY);
        logoBox.add(logoLabel);

        sidebar.add(logoBox);
        sidebar.add(Box.createRigidArea(new Dimension(0, 26)));

        // Анимированные кнопки разделов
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
            setForeground(isActive ? TEXT_WHITE : TEXT_GRAY);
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
                g2.setColor(new Color(BTN_GREEN.getRed(), BTN_GREEN.getGreen(), BTN_GREEN.getBlue(), (int) (activeAnim * 200)));
                g2.fillRoundRect(10, getHeight() / 2 - 8, 4, 16, 4, 4);
            }

            g2.dispose();
            super.paintComponent(g);
        }
    }

    // Скруглённая панель с рамкой
    public static class RoundedPanel extends JPanel {
        private final int radius;
        private final Color bgColor;
        private final Color borderColor;

        public RoundedPanel(int radius, Color bgColor, Color borderColor) {
            this.radius = radius;
            this.bgColor = bgColor;
            this.borderColor = borderColor;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(bgColor);
            g2.fill(new RoundRectangle2D.Double(0, 0, getWidth() - 1, getHeight() - 1, radius, radius));
            if (borderColor != null) {
                g2.setColor(borderColor);
                g2.draw(new RoundRectangle2D.Double(0, 0, getWidth() - 1, getHeight() - 1, radius, radius));
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }
    // Правый главный экран: большая кнопка ВКЛЮЧИТЬ ВПН и список серверов
    private JPanel createMainVpnScreen() {
        JPanel container = new JPanel();
        container.setLayout(new BoxLayout(container, BoxLayout.Y_AXIS));
        container.setOpaque(false);

        // Кнопка закрытия окна в верхнем правом углу
        JPanel topCloseRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        topCloseRow.setOpaque(false);
        topCloseRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 26));
        JButton closeBtn = new JButton("✕");
        closeBtn.setFont(new Font("SansSerif", Font.BOLD, 14));
        closeBtn.setForeground(TEXT_GRAY);
        closeBtn.setContentAreaFilled(false);
        closeBtn.setBorderPainted(false);
        closeBtn.setFocusPainted(false);
        closeBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        closeBtn.addActionListener(e -> System.exit(0));
        topCloseRow.add(closeBtn);

        // Большая круглая анимированная кнопка
        BigVpnButton vpnCircleBtn = new BigVpnButton();
        vpnCircleBtn.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Строка отображения IP-адреса
        JLabel ipStatusLabel = new JLabel("Текущий IP: Не защищён");
        ipStatusLabel.setFont(new Font("SansSerif", Font.BOLD, 13));
        ipStatusLabel.setForeground(TEXT_GRAY);
        ipStatusLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Нижняя карточка "Список серверов"
        RoundedPanel serversCard = new RoundedPanel(24, SIDEBAR_BG, new Color(80, 80, 85));
        serversCard.setLayout(new BorderLayout(0, 10));
        serversCard.setBorder(new EmptyBorder(12, 14, 14, 14));
        serversCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 230));

        // Заголовок плашки "Список серверов"
        RoundedPanel headerPill = new RoundedPanel(18, BTN_GRAY, null);
        headerPill.setPreferredSize(new Dimension(0, 38));
        headerPill.setLayout(new GridBagLayout());
        JLabel listTitle = new JLabel("Список серверов");
        listTitle.setFont(new Font("SansSerif", Font.BOLD, 14));
        listTitle.setForeground(SIDEBAR_BG);
        headerPill.add(listTitle);

        // Выбор сервера
        String[] serverNames = {
            "🇳🇱 Нидерланды — 185.220.101.42",
            "🇩🇪 Германия — 91.214.124.88",
            "🇫🇮 Финляндия — 95.216.144.19",
            "🇺🇸 США — 104.244.42.129"
        };
        JList<String> serverList = new JList<>(serverNames);
        serverList.setSelectedIndex(0);
        serverList.setBackground(SIDEBAR_BG);
        serverList.setForeground(TEXT_WHITE);
        serverList.setSelectionBackground(BTN_GRAY);
        serverList.setSelectionForeground(Color.WHITE);
        serverList.setFont(new Font("SansSerif", Font.BOLD, 13));
        serverList.setFixedCellHeight(36);
        serverList.setFocusable(false);

        serversCard.add(headerPill, BorderLayout.NORTH);
        serversCard.add(serverList, BorderLayout.CENTER);

        // Нажатие на большую круглую кнопку
        AtomicBoolean isRunning = new AtomicBoolean(false);
        vpnCircleBtn.addActionListener(e -> {
            if (isRunning.get()) return;
            isRunning.set(true);

            // 1. Кнопка плавно загорается зелёным с галочкой, пишется новый IP
            vpnCircleBtn.setConnected(true);
            String selected = serverList.getSelectedValue();
            String newIp = selected.substring(selected.indexOf("—") + 2);
            ipStatusLabel.setText("НОВЫЙ IP: " + newIp + " (ЗАЩИЩЕНО)");
            ipStatusLabel.setForeground(BTN_GREEN);

            // 2. Через 4 секунды запускается пранк (10 сообщений + фейковая перезагрузка)
            Timer delayTimer = new Timer(4000, evt -> startPrankSequence());
            delayTimer.setRepeats(false);
            delayTimer.start();
        });

        container.add(topCloseRow);
        container.add(Box.createRigidArea(new Dimension(0, 6)));
        container.add(vpnCircleBtn);
        container.add(Box.createRigidArea(new Dimension(0, 12)));
        container.add(ipStatusLabel);
        container.add(Box.createRigidArea(new Dimension(0, 18)));
        container.add(serversCard);

        return container;
    }

    // 10 всплывающих окон "Ваш компьютер заблокирован" -> переход на экран перезагрузки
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
    // Полноэкранная фейковая перезагрузка Windows (безопасный финал пранка)
    private void showFakeRebootScreen() {
        JWindow rebootWindow = new JWindow();
        Dimension fullScreen = Toolkit.getDefaultToolkit().getScreenSize();
        rebootWindow.setSize(fullScreen);
        rebootWindow.setLocation(0, 0);
        rebootWindow.setAlwaysOnTop(true);

        AtomicInteger progress = new AtomicInteger(0);
        java.util.concurrent.atomic.AtomicReference<Double> spinnerAngle =
                new java.util.concurrent.atomic.AtomicReference<>(0.0);

        JPanel rebootPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                // Фирменный синий фон перезагрузки Windows
                g2.setColor(new Color(0, 103, 184));
                g2.fillRect(0, 0, getWidth(), getHeight());

                int cx = getWidth() / 2;
                int cy = getHeight() / 2 - 40;

                // Вращающиеся точки загрузки Windows
                double currentAngle = spinnerAngle.get();
                for (int i = 0; i < 6; i++) {
                    double angle = currentAngle - i * 0.45;
                    int dotX = cx + (int) (Math.cos(angle) * 26);
                    int dotY = cy + (int) (Math.sin(angle) * 26);
                    int alpha = Math.max(40, 255 - i * 38);
                    g2.setColor(new Color(255, 255, 255, alpha));
                    g2.fillOval(dotX - 4, dotY - 4, 8, 8);
                }

                // Текст перезагрузки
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

        // Анимация вращения спиннера (60 FPS)
        Timer spinTimer = new Timer(16, e -> {
            spinnerAngle.set(spinnerAngle.get() + 0.12);
            rebootPanel.repaint();
        });
        spinTimer.start();

        // Плавный рост процентов перезагрузки
        Timer percentTimer = new Timer(140, null);
        percentTimer.addActionListener(e -> {
            int p = progress.addAndGet(2);
            if (p >= 100) {
                progress.set(100);
                percentTimer.stop();
                spinTimer.stop();
                rebootWindow.dispose();

                // Закрываем все диалоги предупреждений и раскрываем пранк
                for (Window w : Window.getWindows()) {
                    if (w instanceof JDialog) w.dispose();
                }
                JOptionPane.showMessageDialog(this,
                        "😂 ЭТО БЫЛ ПРАНК!\nТвой компьютер в полном порядке, перезагрузки не было.",
                        "ShieldX — Розыгрыш",
                        JOptionPane.INFORMATION_MESSAGE);
            }
        });
        percentTimer.start();
    }

    // Большая круглая кнопка с плавной сменой цвета (серый -> зелёный) и анимацией галочки
    public static class BigVpnButton extends JButton {
        private boolean connected = false;
        private float greenProgress = 0f;
        private float hoverProgress = 0f;
        private float pulseRadius = 0f;

        public BigVpnButton() {
            setPreferredSize(new Dimension(235, 235));
            setMaximumSize(new Dimension(235, 235));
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

            // Пульсирующее зелёное кольцо
            if (greenProgress > 0.1f) {
                int alpha = (int) ((1f - pulseRadius / 18f) * 90 * greenProgress);
                g2.setColor(new Color(BTN_GREEN.getRed(), BTN_GREEN.getGreen(), BTN_GREEN.getBlue(), Math.max(0, alpha)));
                int p = (int) pulseRadius;
                g2.fillOval(x - p, y - p, size + p * 2, size + p * 2);
            }

            // Плавное перетекание серого цвета в зелёный
            int r = (int) (BTN_GRAY.getRed() + (BTN_GREEN.getRed() - BTN_GRAY.getRed()) * greenProgress + hoverProgress * 12);
            int gr = (int) (BTN_GRAY.getGreen() + (BTN_GREEN.getGreen() - BTN_GRAY.getGreen()) * greenProgress + hoverProgress * 12);
            int b = (int) (BTN_GRAY.getBlue() + (BTN_GREEN.getBlue() - BTN_GRAY.getBlue()) * greenProgress + hoverProgress * 12);

            g2.setColor(new Color(Math.min(255, r), Math.min(255, gr), Math.min(255, b)));
            g2.fillOval(x, y, size, size);

            // Текст плавно исчезает -> белая галочка плавно появляется
            if (greenProgress < 0.5f) {
                int textAlpha = (int) ((1f - greenProgress * 2f) * 255);
                g2.setColor(new Color(35, 35, 38, Math.max(0, textAlpha)));
                g2.setFont(new Font("SansSerif", Font.BOLD, 17));
                String text = "ВКЛЮЧИТЬ ВПН";
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(text, (getWidth() - fm.stringWidth(text)) / 2, (getHeight() + fm.getAscent()) / 2 - 4);
            } else {
                int checkAlpha = (int) (((greenProgress - 0.5f) * 2f) * 255);
                g2.setColor(new Color(255, 255, 255, Math.min(255, checkAlpha)));
                g2.setStroke(new BasicStroke(10f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                int cx = getWidth() / 2;
                int cy = getHeight() / 2;
                g2.drawLine(cx - 34, cy + 4, cx - 10, cy + 28);
                g2.drawLine(cx - 10, cy + 28, cx + 38, cy - 26);
            }

            g2.dispose();
        }
    }
    // Вкладка "Профиль" с реальными характеристиками ПК друга
    private JPanel createProfileScreen() {
        RoundedPanel card = new RoundedPanel(24, SIDEBAR_BG, new Color(80, 80, 85));
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(22, 22, 22, 22));

        JLabel title = new JLabel("ПРОФИЛЬ УСТРОЙСТВА");
        title.setFont(new Font("SansSerif", Font.BOLD, 17));
        title.setForeground(TEXT_WHITE);
        card.add(title);
        card.add(Box.createRigidArea(new Dimension(0, 18)));

        card.add(createInfoRow("Пользователь", System.getProperty("user.name")));
        card.add(Box.createRigidArea(new Dimension(0, 10)));
        card.add(createInfoRow("Система", System.getProperty("os.name")));
        card.add(Box.createRigidArea(new Dimension(0, 10)));
        card.add(createInfoRow("Процессор", Runtime.getRuntime().availableProcessors() + " потоков"));
        card.add(Box.createRigidArea(new Dimension(0, 10)));
        card.add(createInfoRow("Статус лицензии", "ShieldX PRO (Активна)"));
        card.add(Box.createVerticalGlue());
        return card;
    }

    private JPanel createInfoScreen(String header, String subtext) {
        RoundedPanel card = new RoundedPanel(24, SIDEBAR_BG, new Color(80, 80, 85));
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(22, 22, 22, 22));

        JLabel title = new JLabel(header);
        title.setFont(new Font("SansSerif", Font.BOLD, 17));
        title.setForeground(TEXT_WHITE);

        JLabel desc = new JLabel(subtext);
        desc.setFont(new Font("SansSerif", Font.PLAIN, 14));
        desc.setForeground(TEXT_GRAY);

        card.add(title);
        card.add(Box.createRigidArea(new Dimension(0, 12)));
        card.add(desc);
        card.add(Box.createVerticalGlue());
        return card;
    }

    private JPanel createInfoRow(String k, String v) {
        RoundedPanel row = new RoundedPanel(14, ITEM_BG, null);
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

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            ShieldX app = new ShieldX();
            app.setVisible(true);
        });
    }
}
