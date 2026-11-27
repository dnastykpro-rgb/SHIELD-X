import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;

public class ShieldX extends JFrame {

    // Цветовая палитра (тёмная тема с фиолетовым акцентом)
    public static final Color BG_DARK = new Color(18, 18, 24);
    public static final Color PANEL_DARK = new Color(28, 28, 38);
    public static final Color PANEL_HOVER = new Color(38, 38, 52);
    public static final Color ACCENT_PURPLE = new Color(138, 43, 226);
    public static final Color TEXT_MAIN = new Color(245, 245, 250);
    public static final Color TEXT_MUTED = new Color(160, 160, 175);

    private CardLayout cardLayout;
    private JPanel contentPanel;
    private Point initialClick;

    public ShieldX() {
        setTitle("ShieldX");
        setSize(900, 600);
        setUndecorated(true); // Убираем системную рамку для плавного скругления
        setLocationRelativeTo(null);
        setBackground(new Color(0, 0, 0, 0)); // Прозрачный фон окна

        // Главный контейнер со скруглением 30px
        RoundedPanel root = new RoundedPanel(30, BG_DARK);
        root.setLayout(new BorderLayout(15, 15));
        root.setBorder(new EmptyBorder(15, 15, 15, 15));
        setContentPane(root);

        // Верхняя панель управления окном
        root.add(createTopBar(), BorderLayout.NORTH);

        // Боковое меню (код во 2-й части)
        root.add(createSidebar(), BorderLayout.WEST);

        // Рабочая область со сменой вкладок
        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        contentPanel.setOpaque(false);

        // Добавляем вкладки (код в 3-й части)
        contentPanel.add(createDeviceProfilePanel(), "PROFILE");
        contentPanel.add(createSettingsPanel(), "SETTINGS");

        root.add(contentPanel, BorderLayout.CENTER);
    }

    private JPanel createTopBar() {
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setOpaque(false);
        topBar.setBorder(new EmptyBorder(0, 10, 5, 10));

        JLabel appTitle = new JLabel("SHIELDX // SYSTEM");
        appTitle.setFont(new Font("SansSerif", Font.BOLD, 14));
        appTitle.setForeground(TEXT_MUTED);

        JButton closeBtn = new JButton("✕");
        closeBtn.setFont(new Font("SansSerif", Font.BOLD, 14));
        closeBtn.setForeground(TEXT_MUTED);
        closeBtn.setContentAreaFilled(false);
        closeBtn.setBorderPainted(false);
        closeBtn.setFocusPainted(false);
        closeBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        closeBtn.addActionListener(e -> System.exit(0));

        // Перетаскивание окна за верхнюю панель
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
    // Создание левой панели навигации
    private JPanel createSidebar() {
        RoundedPanel sidebar = new RoundedPanel(25, PANEL_DARK);
        sidebar.setPreferredSize(new Dimension(210, 0));
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(new EmptyBorder(20, 15, 20, 15));

        JLabel menuLabel = new JLabel("МЕНЮ");
        menuLabel.setFont(new Font("SansSerif", Font.BOLD, 12));
        menuLabel.setForeground(TEXT_MUTED);
        menuLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        sidebar.add(menuLabel);
        sidebar.add(Box.createRigidArea(new Dimension(0, 15)));

        // Кнопки вкладок
        AnimatedNavButton profileBtn = new AnimatedNavButton("Профиль устройства", true);
        AnimatedNavButton settingsBtn = new AnimatedNavButton("Настройки", false);

        // Логика переключения экранов и подсветки активной вкладки
        profileBtn.addActionListener(e -> {
            profileBtn.setActive(true);
            settingsBtn.setActive(false);
            cardLayout.show(contentPanel, "PROFILE");
        });

        settingsBtn.addActionListener(e -> {
            settingsBtn.setActive(true);
            profileBtn.setActive(false);
            cardLayout.show(contentPanel, "SETTINGS");
        });

        sidebar.add(profileBtn);
        sidebar.add(Box.createRigidArea(new Dimension(0, 10)));
        sidebar.add(settingsBtn);
        sidebar.add(Box.createVerticalGlue()); // Прижимает текст версии к низу

        JLabel versionLabel = new JLabel("ShieldX v1.0 • Java");
        versionLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        versionLabel.setForeground(TEXT_MUTED);
        versionLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        sidebar.add(versionLabel);

        return sidebar;
    }

    // Кнопка меню со скруглёнными углами и плавной сменой цвета при наведении
    public static class AnimatedNavButton extends JButton {
        private boolean isActive;
        private float hoverAlpha = 0f;
        private Timer animTimer;

        public AnimatedNavButton(String text, boolean active) {
            super(text);
            this.isActive = active;

            setFont(new Font("SansSerif", Font.BOLD, 14));
            setForeground(active ? TEXT_MAIN : TEXT_MUTED);
            setHorizontalAlignment(SwingConstants.LEFT);
            setBorder(new EmptyBorder(12, 16, 12, 16));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
            setContentAreaFilled(false);
            setFocusPainted(false);
            setBorderPainted(false);
            setCursor(new Cursor(Cursor.HAND_CURSOR));

            // Таймер плавной анимации (60 FPS)
            animTimer = new Timer(15, e -> {
                if (getModel().isRollover()) {
                    hoverAlpha = Math.min(1f, hoverAlpha + 0.12f);
                } else {
                    hoverAlpha = Math.max(0f, hoverAlpha - 0.12f);
                }
                repaint();
                if ((getModel().isRollover() && hoverAlpha == 1f) || (!getModel().isRollover() && hoverAlpha == 0f)) {
                    animTimer.stop();
                }
            });

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    animTimer.start();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    animTimer.start();
                }
            });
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
                g2.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 16, 16));
            } else if (hoverAlpha > 0f) {
                int alpha = (int) (hoverAlpha * 255);
                g2.setColor(new Color(PANEL_HOVER.getRed(), PANEL_HOVER.getGreen(), PANEL_HOVER.getBlue(), alpha));
                g2.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 16, 16));
            }

            g2.dispose();
            super.paintComponent(g);
        }
    }
    // Вкладка 1: Карточка "ПРОФИЛЬ УСТРОЙСТВА" с реальными параметрами системы
    private JPanel createDeviceProfilePanel() {
        RoundedPanel card = new RoundedPanel(25, PANEL_DARK);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(25, 25, 25, 25));

        JLabel title = new JLabel("ПРОФИЛЬ УСТРОЙСТВА");
        title.setFont(new Font("SansSerif", Font.BOLD, 18));
        title.setForeground(TEXT_MAIN);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        card.add(title);
        card.add(Box.createRigidArea(new Dimension(0, 20)));

        // Получаем реальные характеристики устройства
        String osName = System.getProperty("os.name") + " (" + System.getProperty("os.arch") + ")";
        String userName = System.getProperty("user.name");
        String javaVersion = System.getProperty("java.version");
        int cpuCores = Runtime.getRuntime().availableProcessors();
        long maxMemoryMB = Runtime.getRuntime().maxMemory() / (1024 * 1024);

        // Выводим строки характеристик в виде скруглённых плашек
        card.add(createInfoRow("Пользователь:", userName));
        card.add(Box.createRigidArea(new Dimension(0, 12)));
        card.add(createInfoRow("Операционная система:", osName));
        card.add(Box.createRigidArea(new Dimension(0, 12)));
        card.add(createInfoRow("Потоки процессора:", cpuCores + " ядер/потоков"));
        card.add(Box.createRigidArea(new Dimension(0, 12)));
        card.add(createInfoRow("Выделено ОЗУ (JVM):", maxMemoryMB + " МБ"));
        card.add(Box.createRigidArea(new Dimension(0, 12)));
        card.add(createInfoRow("Версия Java:", "Java " + javaVersion));

        card.add(Box.createVerticalGlue());
        return card;
    }

    // Вспомогательный метод для скруглённой строки с параметром
    private JPanel createInfoRow(String labelText, String valueText) {
        RoundedPanel row = new RoundedPanel(15, BG_DARK);
        row.setLayout(new BorderLayout());
        row.setBorder(new EmptyBorder(12, 16, 12, 16));
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        row.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel label = new JLabel(labelText);
        label.setFont(new Font("SansSerif", Font.PLAIN, 14));
        label.setForeground(TEXT_MUTED);

        JLabel value = new JLabel(valueText);
        value.setFont(new Font("SansSerif", Font.BOLD, 14));
        value.setForeground(TEXT_MAIN);

        row.add(label, BorderLayout.WEST);
        row.add(value, BorderLayout.EAST);
        return row;
    }

    // Вкладка 2: Настройки
    private JPanel createSettingsPanel() {
        RoundedPanel card = new RoundedPanel(25, PANEL_DARK);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(25, 25, 25, 25));

        JLabel title = new JLabel("НАСТРОЙКИ SHIELDX");
        title.setFont(new Font("SansSerif", Font.BOLD, 18));
        title.setForeground(TEXT_MAIN);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel desc = new JLabel("Здесь можно управлять параметрами интерфейса и модулей.");
        desc.setFont(new Font("SansSerif", Font.PLAIN, 14));
        desc.setForeground(TEXT_MUTED);
        desc.setAlignmentX(Component.LEFT_ALIGNMENT);

        card.add(title);
        card.add(Box.createRigidArea(new Dimension(0, 10)));
        card.add(desc);
        card.add(Box.createVerticalGlue());
        return card;
    }

    // Точка входа в программу
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            ShieldX app = new ShieldX();
            app.setVisible(true);
        });
    }
}
