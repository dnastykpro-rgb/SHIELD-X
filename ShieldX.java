import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;

public class ShieldX extends JFrame {

    // Цветовая палитра
    public static final Color BG_DARK = new Color(18, 18, 24);
    public static final Color PANEL_DARK = new Color(28, 28, 38);
    public static final Color PANEL_HOVER = new Color(38, 38, 52);
    public static final Color ACCENT_PURPLE = new Color(138, 43, 226);
    public static final Color ACCENT_GREEN = new Color(46, 204, 113);
    public static final Color TEXT_MAIN = new Color(245, 245, 250);
    public static final Color TEXT_MUTED = new Color(160, 160, 175);

    private CardLayout cardLayout;
    private JPanel contentPanel;
    private Point initialClick;

    public ShieldX() {
        setTitle("ShieldX");
        setSize(400, 650); // Узкий компактный вертикальный размер
        setUndecorated(true);
        setLocationRelativeTo(null);
        setBackground(new Color(0, 0, 0, 0));

        // Главный контейнер со скруглением 32px
        RoundedPanel root = new RoundedPanel(32, BG_DARK);
        root.setLayout(new BorderLayout(0, 12));
        root.setBorder(new EmptyBorder(15, 18, 15, 18));
        setContentPane(root);

        // Верхняя панель (заголовок и кнопка закрытия)
        root.add(createTopBar(), BorderLayout.NORTH);

        // Рабочая область со сменой вкладок
        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        contentPanel.setOpaque(false);

        // Добавляем 3 вкладки (VPN открывается сразу при запуске)
        contentPanel.add(createVpnPanel(), "VPN");
        contentPanel.add(createDeviceProfilePanel(), "PROFILE");
        contentPanel.add(createSettingsPanel(), "SETTINGS");

        root.add(contentPanel, BorderLayout.CENTER);

        // Компактная нижняя панель навигации вместо широкого бокового меню
        root.add(createBottomNav(), BorderLayout.SOUTH);
    }

    private JPanel createTopBar() {
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setOpaque(false);
        topBar.setBorder(new EmptyBorder(2, 6, 4, 6));

        JLabel appTitle = new JLabel("SHIELDX");
        appTitle.setFont(new Font("SansSerif", Font.BOLD, 16));
        appTitle.setForeground(TEXT_MAIN);

        JButton closeBtn = new JButton("✕");
        closeBtn.setFont(new Font("SansSerif", Font.BOLD, 15));
        closeBtn.setForeground(TEXT_MUTED);
        closeBtn.setContentAreaFilled(false);
        closeBtn.setBorderPainted(false);
        closeBtn.setFocusPainted(false);
        closeBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        closeBtn.addActionListener(e -> System.exit(0));

        // Перетаскивание окна за шапку
        topBar.addMouseListener(new MouseAdapter() {
            public void mousePressed(MouseEvent e) {
                initialClick = e.getPoint();
            }
        });
        topBar.addMouseMotionListener(new MouseAdapter() {
            public void mouseDragged(MouseEvent e) {
                int thisX = getLocation().x;
                int thisY = getLocation().y;
                int xMoved = e.getX() - initialClick.x;
                int yMoved = e.getY() - initialClick.y;
                setLocation(thisX + xMoved, thisY + yMoved);
            }
        });

        topBar.add(appTitle, BorderLayout.WEST);
        topBar.add(closeBtn, BorderLayout.EAST);
        return topBar;
    }

    // Нижняя панель с 3 кнопками (VPN, Устройство, Настройки)
    private JPanel createBottomNav() {
        RoundedPanel navBar = new RoundedPanel(20, PANEL_DARK);
        navBar.setLayout(new GridLayout(1, 3, 6, 0));
        navBar.setBorder(new EmptyBorder(6, 6, 6, 6));

        AnimatedNavButton vpnBtn = new AnimatedNavButton("VPN", true);
        AnimatedNavButton profileBtn = new AnimatedNavButton("Устройство", false);
        AnimatedNavButton settingsBtn = new AnimatedNavButton("Настройки", false);

        vpnBtn.addActionListener(e -> {
            vpnBtn.setActive(true);
            profileBtn.setActive(false);
            settingsBtn.setActive(false);
            cardLayout.show(contentPanel, "VPN");
        });

        profileBtn.addActionListener(e -> {
            profileBtn.setActive(true);
            vpnBtn.setActive(false);
            settingsBtn.setActive(false);
            cardLayout.show(contentPanel, "PROFILE");
        });

        settingsBtn.addActionListener(e -> {
            settingsBtn.setActive(true);
            vpnBtn.setActive(false);
            profileBtn.setActive(false);
            cardLayout.show(contentPanel, "SETTINGS");
        });

        navBar.add(vpnBtn);
        navBar.add(profileBtn);
        navBar.add(settingsBtn);
        return navBar;
    }

    // Панель со сглаженными углами
    public static class RoundedPanel extends JPanel {
        private final int radius;
        private Color bgColor;

        public RoundedPanel(int radius, Color bgColor) {
            this.radius = radius;
            this.bgColor = bgColor;
            setOpaque(false);
        }

        public void setBgColor(Color color) {
            this.bgColor = color;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(bgColor);
            g2.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), radius, radius));
            g2.dispose();
            super.paintComponent(g);
        }
    }
    // Главная вкладка: VPN
    private JPanel createVpnPanel() {
        RoundedPanel card = new RoundedPanel(26, PANEL_DARK);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(20, 20, 20, 20));

        // Верхняя плашка выбора сервера
        RoundedPanel serverBox = new RoundedPanel(18, BG_DARK);
        serverBox.setLayout(new BorderLayout(10, 0));
        serverBox.setBorder(new EmptyBorder(10, 14, 10, 14));
        serverBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));

        JLabel serverTitle = new JLabel("Локация:");
        serverTitle.setFont(new Font("SansSerif", Font.PLAIN, 13));
        serverTitle.setForeground(TEXT_MUTED);

        String[] servers = {
            "Нидерланды (Амстердам)",
            "Германия (Франкфурт)",
            "Финляндия (Хельсинки)",
            "США (Нью-Йорк)"
        };
        JComboBox<String> serverSelector = new JComboBox<>(servers);
        serverSelector.setFont(new Font("SansSerif", Font.BOLD, 13));
        serverSelector.setForeground(TEXT_MAIN);
        serverSelector.setBackground(BG_DARK);
        serverSelector.setFocusable(false);
        serverSelector.setBorder(null);

        serverBox.add(serverTitle, BorderLayout.WEST);
        serverBox.add(serverSelector, BorderLayout.CENTER);

        // Статус подключения и таймер
        JLabel statusLabel = new JLabel("ОТКЛЮЧЕНО");
        statusLabel.setFont(new Font("SansSerif", Font.BOLD, 15));
        statusLabel.setForeground(TEXT_MUTED);
        statusLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel timerLabel = new JLabel("00:00:00");
        timerLabel.setFont(new Font("Monospaced", Font.BOLD, 24));
        timerLabel.setForeground(TEXT_MAIN);
        timerLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel ipLabel = new JLabel("IP: Скрыт при подключении");
        ipLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        ipLabel.setForeground(TEXT_MUTED);
        ipLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Большая круглая кнопка подключения
        PowerButton powerBtn = new PowerButton();
        powerBtn.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Таймер отсчёта времени сессии
        final int[] seconds = {0};
        Timer sessionTimer = new Timer(1000, e -> {
            seconds[0]++;
            int h = seconds[0] / 3600;
            int m = (seconds[0] % 3600) / 60;
            int s = seconds[0] % 60;
            timerLabel.setText(String.format("%02d:%02d:%02d", h, m, s));
        });

        // Логика нажатия на кнопку VPN
        final boolean[] isConnected = {false};
        powerBtn.addActionListener(e -> {
            if (!isConnected[0]) {
                // Включение VPN
                isConnected[0] = true;
                powerBtn.setConnected(true);
                statusLabel.setText("ЗАЩИЩЕНО");
                statusLabel.setForeground(ACCENT_GREEN);
                ipLabel.setText("Виртуальный IP: 185.220.101.42");
                serverSelector.setEnabled(false);
                seconds[0] = 0;
                timerLabel.setText("00:00:00");
                sessionTimer.start();
                
                // СЮДА можно добавить запуск реального прокси/туннеля
            } else {
                // Выключение VPN
                isConnected[0] = false;
                powerBtn.setConnected(false);
                statusLabel.setText("ОТКЛЮЧЕНО");
                statusLabel.setForeground(TEXT_MUTED);
                ipLabel.setText("IP: Скрыт при подключении");
                serverSelector.setEnabled(true);
                sessionTimer.stop();
                timerLabel.setText("00:00:00");
                
                // СЮДА можно добавить отключение прокси/туннеля
            }
        });

        card.add(serverBox);
        card.add(Box.createVerticalGlue());
        card.add(statusLabel);
        card.add(Box.createRigidArea(new Dimension(0, 6)));
        card.add(timerLabel);
        card.add(Box.createRigidArea(new Dimension(0, 24)));
        card.add(powerBtn);
        card.add(Box.createRigidArea(new Dimension(0, 24)));
        card.add(ipLabel);
        card.add(Box.createVerticalGlue());

        return card;
    }

    // Большая круглая кнопка питания VPN с подсветкой
    public static class PowerButton extends JButton {
        private boolean connected = false;

        public PowerButton() {
            setPreferredSize(new Dimension(150, 150));
            setMaximumSize(new Dimension(150, 150));
            setContentAreaFilled(false);
            setFocusPainted(false);
            setBorderPainted(false);
            setCursor(new Cursor(Cursor.HAND_CURSOR));
        }

        public void setConnected(boolean connected) {
            this.connected = connected;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            Color mainColor = connected ? ACCENT_GREEN : ACCENT_PURPLE;

            // Внешнее мягкое свечение
            g2.setColor(new Color(mainColor.getRed(), mainColor.getGreen(), mainColor.getBlue(), 45));
            g2.fillOval(4, 4, getWidth() - 8, getHeight() - 8);

            // Основной круг
            g2.setColor(mainColor);
            g2.fillOval(18, 18, getWidth() - 36, getHeight() - 36);

            // Текст внутри кнопки
            g2.setColor(Color.WHITE);
            g2.setFont(new Font("SansSerif", Font.BOLD, 16));
            String text = connected ? "СТОП" : "СТАРТ";
            FontMetrics fm = g2.getFontMetrics();
            int x = (getWidth() - fm.stringWidth(text)) / 2;
            int y = (getHeight() + fm.getAscent()) / 2 - 3;
            g2.drawString(text, x, y);

            g2.dispose();
        }
    }

    // Кнопка нижней панели навигации
    public static class AnimatedNavButton extends JButton {
        private boolean isActive;

        public AnimatedNavButton(String text, boolean active) {
            super(text);
            this.isActive = active;
            setFont(new Font("SansSerif", Font.BOLD, 12));
            setForeground(active ? TEXT_MAIN : TEXT_MUTED);
            setBorder(new EmptyBorder(10, 6, 10, 6));
            setContentAreaFilled(false);
            setFocusPainted(false);
            setBorderPainted(false);
            setCursor(new Cursor(Cursor.HAND_CURSOR));
        }

        public void setActive(boolean active) {
            this.isActive = active;
            setForeground(active ? TEXT_MAIN : TEXT_MUTED);
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            if (isActive) {
                g2.setColor(ACCENT_PURPLE);
                g2.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 14, 14));
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }
    // Вкладка 2: Профиль устройства (компактная вёрстка под узкое окно)
    private JPanel createDeviceProfilePanel() {
        RoundedPanel card = new RoundedPanel(26, PANEL_DARK);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(20, 18, 20, 18));

        JLabel title = new JLabel("ПРОФИЛЬ УСТРОЙСТВА");
        title.setFont(new Font("SansSerif", Font.BOLD, 16));
        title.setForeground(TEXT_MAIN);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        card.add(title);
        card.add(Box.createRigidArea(new Dimension(0, 16)));

        // Получаем реальные характеристики системы
        String osName = System.getProperty("os.name") + " (" + System.getProperty("os.arch") + ")";
        String userName = System.getProperty("user.name");
        String javaVersion = System.getProperty("java.version");
        int cpuCores = Runtime.getRuntime().availableProcessors();
        long maxMemoryMB = Runtime.getRuntime().maxMemory() / (1024 * 1024);

        card.add(createInfoRow("Пользователь", userName));
        card.add(Box.createRigidArea(new Dimension(0, 10)));
        card.add(createInfoRow("Система", osName));
        card.add(Box.createRigidArea(new Dimension(0, 10)));
        card.add(createInfoRow("Потоки CPU", cpuCores + " ядер"));
        card.add(Box.createRigidArea(new Dimension(0, 10)));
        card.add(createInfoRow("Память JVM", maxMemoryMB + " МБ"));
        card.add(Box.createRigidArea(new Dimension(0, 10)));
        card.add(createInfoRow("Версия Java", "Java " + javaVersion));

        card.add(Box.createVerticalGlue());
        return card;
    }

    // Компактная плашка с параметром устройства
    private JPanel createInfoRow(String labelText, String valueText) {
        RoundedPanel row = new RoundedPanel(14, BG_DARK);
        row.setLayout(new BorderLayout(8, 0));
        row.setBorder(new EmptyBorder(11, 14, 11, 14));
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        row.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel label = new JLabel(labelText);
        label.setFont(new Font("SansSerif", Font.PLAIN, 13));
        label.setForeground(TEXT_MUTED);

        JLabel value = new JLabel(valueText);
        value.setFont(new Font("SansSerif", Font.BOLD, 13));
        value.setForeground(TEXT_MAIN);

        row.add(label, BorderLayout.WEST);
        row.add(value, BorderLayout.EAST);
        return row;
    }

    // Вкладка 3: Настройки
    private JPanel createSettingsPanel() {
        RoundedPanel card = new RoundedPanel(26, PANEL_DARK);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(20, 18, 20, 18));

        JLabel title = new JLabel("НАСТРОЙКИ SHIELDX");
        title.setFont(new Font("SansSerif", Font.BOLD, 16));
        title.setForeground(TEXT_MAIN);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        card.add(title);
        card.add(Box.createRigidArea(new Dimension(0, 16)));

        card.add(createSettingToggle("Kill Switch (блокировка без VPN)", true));
        card.add(Box.createRigidArea(new Dimension(0, 10)));
        card.add(createSettingToggle("Автоподключение при запуске", false));
        card.add(Box.createRigidArea(new Dimension(0, 10)));
        card.add(createSettingToggle("Шифрование DNS (DoH)", true));

        card.add(Box.createVerticalGlue());
        return card;
    }

    // Плашка настройки с чекбоксом
    private JPanel createSettingToggle(String text, boolean defaultState) {
        RoundedPanel row = new RoundedPanel(14, BG_DARK);
        row.setLayout(new BorderLayout(8, 0));
        row.setBorder(new EmptyBorder(10, 14, 10, 14));
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        row.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel label = new JLabel(text);
        label.setFont(new Font("SansSerif", Font.PLAIN, 12));
        label.setForeground(TEXT_MAIN);

        JCheckBox checkBox = new JCheckBox();
        checkBox.setSelected(defaultState);
        checkBox.setOpaque(false);
        checkBox.setFocusPainted(false);

        row.add(label, BorderLayout.CENTER);
        row.add(checkBox, BorderLayout.EAST);
        return row;
    }

    // Точка входа в программу
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            ShieldX app = new ShieldX();
            app.setVisible(true);
        });
    }
}
