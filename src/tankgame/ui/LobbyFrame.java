package tankgame.ui;

import tankgame.client.ClientController;
import tankgame.client.ClientState;
import tankgame.game.config.GameConfig;
import tankgame.server.GameServer;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.net.*;
import java.util.Enumeration;

public final class LobbyFrame extends JFrame {
    private enum ButtonStyle { PRIMARY, ACCENT, DANGER }

    private JPanel menuPanel;
    private JTextField ipField;
    private JTextField portField;
    private JLabel statusLabel;
    private JButton hostBtn;
    private JButton joinBtn;
    private JButton settingsBtn;
    private JButton aboutBtn;

    private GameServer server;          // only when hosting
    private GameFrame gameFrame;
    private ClientController client;

    public LobbyFrame() {
        super("坦克大战 - Lobby");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(GameConfig.VIEW_W, GameConfig.VIEW_H);
        setLocationRelativeTo(null);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                shutdownAll();
            }
        });

        showMainMenu();
    }

    private void showMainMenu() {
        menuPanel = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setPaint(new GradientPaint(
                        0, 0, new Color(18, 20, 32),
                        0, getHeight(), new Color(34, 38, 58)
                ));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        menuPanel.setOpaque(true);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.fill = GridBagConstraints.NONE;

        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));

        JLabel titleLabel = new JLabel("坦克大战");
        titleLabel.setFont(new Font("Microsoft YaHei", Font.BOLD, 54));
        titleLabel.setForeground(new Color(255, 200, 50));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitleLabel = new JLabel("TANK BATTLE");
        subtitleLabel.setFont(new Font("Arial", Font.BOLD, 22));
        subtitleLabel.setForeground(new Color(220, 230, 255));
        subtitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel tip = new JLabel("WASD/方向键移动  空格开火  ESC返回大厅");
        tip.setFont(new Font("Microsoft YaHei", Font.PLAIN, 14));
        tip.setForeground(new Color(160, 170, 200));
        tip.setAlignmentX(Component.CENTER_ALIGNMENT);

        header.add(Box.createVerticalStrut(8));
        header.add(titleLabel);
        header.add(Box.createVerticalStrut(6));
        header.add(subtitleLabel);
        header.add(Box.createVerticalStrut(10));
        header.add(tip);

        gbc.gridy = 0;
        gbc.insets = new Insets(18, 18, 10, 18);
        menuPanel.add(header, gbc);

        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(new Color(34, 38, 58));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(70, 80, 120), 2, true),
                BorderFactory.createEmptyBorder(16, 16, 16, 16)
        ));
        card.setPreferredSize(new Dimension(620, 420));

        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.gridy = 0;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(8, 8, 8, 8);

        JPanel inputRow = new JPanel(new GridBagLayout());
        inputRow.setOpaque(false);

        GridBagConstraints ic = new GridBagConstraints();
        ic.gridy = 0;
        ic.insets = new Insets(0, 6, 0, 6);
        ic.anchor = GridBagConstraints.WEST;

        JLabel ipLabel = new JLabel("服务器 IP");
        ipLabel.setForeground(new Color(220, 230, 255));

        ipField = new JTextField("127.0.0.1");
        ipField.setForeground(new Color(255, 255, 255));
        ipField.setBackground(new Color(50, 55, 80));
        ipField.setCaretColor(Color.WHITE);

        JLabel portLabel = new JLabel("端口");
        portLabel.setForeground(new Color(220, 230, 255));

        portField = new JTextField("8888");
        portField.setForeground(new Color(255, 255, 255));
        portField.setBackground(new Color(50, 55, 80));
        portField.setCaretColor(Color.WHITE);

        ic.gridx = 0; inputRow.add(ipLabel, ic);
        ic.gridx = 1; inputRow.add(ipField, ic);
        ic.gridx = 2; inputRow.add(portLabel, ic);
        ic.gridx = 3; inputRow.add(portField, ic);
        card.add(inputRow, c);

        c.gridy++;
        JPanel btnCol = new JPanel();
        btnCol.setOpaque(false);
        btnCol.setLayout(new BoxLayout(btnCol, BoxLayout.Y_AXIS));
        btnCol.setAlignmentX(Component.CENTER_ALIGNMENT);

        hostBtn = createMenuButton("创建主机 (Host)", e -> startHost(), ButtonStyle.PRIMARY);
        joinBtn = createMenuButton("加入主机 (Join)", e -> join(), ButtonStyle.ACCENT);
        settingsBtn = createMenuButton("游戏设置 (Settings)", e -> openSettings(), ButtonStyle.ACCENT);
        aboutBtn = createMenuButton("关于游戏 (About)", e -> showAbout(), ButtonStyle.ACCENT);
        JButton exitBtn = createMenuButton("退出游戏 (Exit)", e -> {
            shutdownAll();
            System.exit(0);
        }, ButtonStyle.DANGER);

        btnCol.add(Box.createVerticalStrut(6));
        btnCol.add(hostBtn);
        btnCol.add(Box.createVerticalStrut(12));
        btnCol.add(joinBtn);
        btnCol.add(Box.createVerticalStrut(12));
        btnCol.add(settingsBtn);
        btnCol.add(Box.createVerticalStrut(12));
        btnCol.add(aboutBtn);
        btnCol.add(Box.createVerticalStrut(12));
        btnCol.add(exitBtn);

        card.add(btnCol, c);

        c.gridy++;
        statusLabel = new JLabel(" ");
        statusLabel.setForeground(new Color(200, 210, 240));
        statusLabel.setFont(new Font("Microsoft YaHei", Font.PLAIN, 13));
        statusLabel.setHorizontalAlignment(SwingConstants.CENTER);
        card.add(statusLabel, c);

        gbc.gridy = 1;
        gbc.insets = new Insets(8, 18, 18, 18);
        menuPanel.add(card, gbc);

        ipField.addActionListener(e -> joinBtn.doClick());
        portField.addActionListener(e -> joinBtn.doClick());

        setContentPane(menuPanel);
        revalidate();
        repaint();
        setVisible(true);
    }

    private JButton createMenuButton(String text, ActionListener listener, ButtonStyle style) {
        Color bg, hover, press;
        switch (style) {
            case PRIMARY -> {
                bg = new Color(60, 120, 220);
                hover = new Color(80, 145, 245);
                press = new Color(45, 95, 190);
            }
            case ACCENT -> {
                bg = new Color(40, 170, 130);
                hover = new Color(60, 195, 155);
                press = new Color(30, 140, 110);
            }
            case DANGER -> {
                bg = new Color(200, 70, 80);
                hover = new Color(225, 90, 100);
                press = new Color(170, 55, 65);
            }
            default -> {
                bg = new Color(120, 120, 140);
                hover = new Color(145, 145, 165);
                press = new Color(100, 100, 120);
            }
        }

        final int BTN_W = 360;
        final int BTN_H = 54;

        JButton btn = new JButton(text) {
            private Color cur = bg;

            {
                setFont(new Font("Microsoft YaHei", Font.BOLD, 18));
                setPreferredSize(new Dimension(BTN_W, BTN_H));
                setMaximumSize(new Dimension(BTN_W, BTN_H));
                setMinimumSize(new Dimension(BTN_W, BTN_H));
                setForeground(Color.WHITE);
                setFocusPainted(false);
                setBorderPainted(false);
                setContentAreaFilled(false);
                setOpaque(false);
                setCursor(new Cursor(Cursor.HAND_CURSOR));
                setAlignmentX(Component.CENTER_ALIGNMENT);

                addMouseListener(new MouseAdapter() {
                    @Override
                    public void mouseEntered(MouseEvent e) {
                        if (isEnabled()) {
                            cur = hover;
                            repaint();
                        }
                    }

                    @Override
                    public void mouseExited(MouseEvent e) {
                        cur = bg;
                        repaint();
                    }

                    @Override
                    public void mousePressed(MouseEvent e) {
                        if (isEnabled()) {
                            cur = press;
                            repaint();
                        }
                    }

                    @Override
                    public void mouseReleased(MouseEvent e) {
                        if (isEnabled()) {
                            cur = hover;
                            repaint();
                        }
                    }
                });
            }

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int w = getWidth();
                int h = getHeight();

                Color drawColor = isEnabled() ? cur : new Color(90, 95, 110);
                g2.setColor(drawColor);
                g2.fillRoundRect(0, 0, w, h, 16, 16);

                g2.setColor(new Color(0, 0, 0, 80));
                g2.drawRoundRect(0, 0, w - 1, h - 1, 16, 16);
                g2.dispose();

                super.paintComponent(g);
            }
        };

        btn.addActionListener(listener);
        return btn;
    }

    private int parsePortOrWarn() {
        try {
            int port = Integer.parseInt(portField.getText().trim());
            if (port < 1 || port > 65535) {
                throw new NumberFormatException();
            }
            return port;
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "端口不合法（1~65535）", "错误", JOptionPane.ERROR_MESSAGE);
            return -1;
        }
    }

    private void setMenuBusy(boolean busy, String msg) {
        statusLabel.setText(msg == null || msg.isBlank() ? " " : msg);

        hostBtn.setEnabled(!busy);
        joinBtn.setEnabled(!busy);
        settingsBtn.setEnabled(!busy);
        aboutBtn.setEnabled(!busy);
        ipField.setEnabled(!busy);
        portField.setEnabled(!busy);
    }

    private void startHost() {
        int port = parsePortOrWarn();
        if (port <= 0) {
            return;
        }

        // 防止上一次遗留资源
        safeDisconnectClient();
        safeDisposeGameFrame();
        safeCloseServer();

        setMenuBusy(true, "正在创建主机（启动服务器 " + port + "）...");

        try {
            server = new GameServer();
            server.start(port);

            String lanIp = getLanIPv4();
            ipField.setText(lanIp);

            openGameAndConnect("127.0.0.1", port);

            SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(
                    this,
                    "主机已创建！\n\n本机加入：127.0.0.1:" + port +
                            "\n局域网别人加入：" + lanIp + ":" + port,
                    "Host 信息",
                    JOptionPane.INFORMATION_MESSAGE
            ));
        } catch (Exception e) {
            safeCloseServer();
            setMenuBusy(false, "创建主机失败：" + e.getMessage());
            JOptionPane.showMessageDialog(this, "创建主机失败：" + e.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void join() {
        int port = parsePortOrWarn();
        if (port <= 0) {
            return;
        }

        String ip = ipField.getText().trim();
        if (ip.isEmpty()) {
            ip = "127.0.0.1";
        }

        // 加入别人前，也清理自己的旧资源
        safeDisconnectClient();
        safeDisposeGameFrame();
        safeCloseServer();

        setMenuBusy(true, "连接中 " + ip + ":" + port + " ...（超时1.5秒）");
        openGameAndConnect(ip, port);
    }

    private void openGameAndConnect(String host, int port) {
        ClientState cs = new ClientState();
        ClientController newClient = new ClientController(cs);
        GameFrame newGameFrame = new GameFrame(cs);

        client = newClient;
        gameFrame = newGameFrame;

        installGameFrameHooks(newGameFrame);

        newGameFrame.setVisible(true);
        this.setVisible(false);

        newClient.connectAsync(
                host,
                port,
                () -> SwingUtilities.invokeLater(() -> {
                    // 防止旧连接回调干扰当前界面
                    if (client != newClient) {
                        return;
                    }
                    setMenuBusy(false, "连接成功");
                    if (newGameFrame.panel() != null) {
                        newGameFrame.panel().requestFocusInWindow();
                    }
                }),
                err -> SwingUtilities.invokeLater(() -> {
                    if (client != newClient) {
                        return;
                    }
                    JOptionPane.showMessageDialog(this, "连接失败：" + err, "连接失败", JOptionPane.ERROR_MESSAGE);
                    cleanupAndBackToMenu("连接失败：" + err);
                })
        );
    }

    private void installGameFrameHooks(GameFrame frame) {
        frame.setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);

        frame.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                cleanupAndBackToMenu("已返回大厅");
            }
        });

        JRootPane root = frame.getRootPane();
        InputMap inputMap = root.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        ActionMap actionMap = root.getActionMap();

        inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "backToLobby");
        actionMap.put("backToLobby", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                cleanupAndBackToMenu("已返回大厅");
            }
        });
    }

    private void cleanupAndBackToMenu(String msg) {
        safeDisconnectClient();
        safeDisposeGameFrame();
        safeCloseServer();

        this.setVisible(true);
        this.toFront();
        this.requestFocus();
        setMenuBusy(false, msg);
    }

    private void safeDisconnectClient() {
        ClientController oldClient = client;
        client = null;

        if (oldClient != null) {
            try {
                oldClient.disconnect();
            } catch (Exception ignored) {
            }
        }
    }

    private void safeDisposeGameFrame() {
        GameFrame oldFrame = gameFrame;
        gameFrame = null;

        if (oldFrame != null) {
            try {
                oldFrame.dispose();
            } catch (Exception ignored) {
            }
        }
    }

    private void safeCloseServer() {
        GameServer oldServer = server;
        server = null;

        if (oldServer != null) {
            try {
                oldServer.close();
            } catch (Exception ignored) {
            }
        }
    }

    private void shutdownAll() {
        safeDisconnectClient();
        safeDisposeGameFrame();
        safeCloseServer();
    }

    private void openSettings() {
        JOptionPane.showMessageDialog(
                this,
                "游戏设置\n\n控制：\n- WASD 或 方向键：移动坦克\n- 空格键：开火\n- ESC：返回大厅\n\n其他功能敬请期待！",
                "游戏设置",
                JOptionPane.INFORMATION_MESSAGE
        );
    }

    private void showAbout() {
        JOptionPane.showMessageDialog(
                this,
                "坦克大战\nTANK BATTLE\n\n版本：1.0.0\n\n一款经典的坦克对战游戏\n支持局域网联机\n\n© 2026 版权所有",
                "关于游戏",
                JOptionPane.INFORMATION_MESSAGE
        );
    }

    private String getLanIPv4() {
        try {
            String fallback = null;
            Enumeration<NetworkInterface> nis = NetworkInterface.getNetworkInterfaces();

            while (nis.hasMoreElements()) {
                NetworkInterface ni = nis.nextElement();
                if (!ni.isUp() || ni.isLoopback() || ni.isVirtual()) {
                    continue;
                }

                Enumeration<InetAddress> addrs = ni.getInetAddresses();
                while (addrs.hasMoreElements()) {
                    InetAddress addr = addrs.nextElement();
                    if (addr instanceof Inet4Address && !addr.isLoopbackAddress()) {
                        String ip = addr.getHostAddress();
                        if (addr.isSiteLocalAddress()) {
                            return ip; // 优先返回局域网地址
                        }
                        if (fallback == null) {
                            fallback = ip;
                        }
                    }
                }
            }

            if (fallback != null) {
                return fallback;
            }
        } catch (Exception ignored) {
        }

        return "127.0.0.1";
    }
}