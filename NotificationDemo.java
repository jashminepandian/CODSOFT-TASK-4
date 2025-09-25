// NotificationDemo.java
// Java 11+; Works on Windows/macOS/Linux. Uses Swing (window pop-up) and AWT (SystemTray) if available.
//
// How to compile & run (no build tools needed):
//   cd java-notification-demo
//   javac NotificationDemo.java
//   java NotificationDemo
//
// If you see errors about SystemTray, it just means your OS/DE doesn't support it; the Swing window still works.
//
// Author: ChatGPT (Task 4 Helper)

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.File;
import java.net.URL;

public class NotificationDemo {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                // Use system look & feel for a native appearance
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignore) {}
            new NotificationDemo().createAndShowUI();
        });
    }

    private JFrame frame;
    private JTextField titleField;
    private JTextArea messageArea;
    private JLabel iconPreview;
    private File chosenIconFile = null;

    private void createAndShowUI() {
        frame = new JFrame("Window Notification Demo — Task 4");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel root = new JPanel(new BorderLayout(12,12));
        root.setBorder(new EmptyBorder(12,12,12,12));

        // Top: Instructions
        JTextArea help = new JTextArea("""
                Fill title & message, optionally pick an icon, then click one of the buttons:
                • Show Swing Notification — cross‑platform window popup with actions
                • Show SystemTray Notification — native balloon (if supported by OS)
                """);
        help.setEditable(false);
        help.setLineWrap(true);
        help.setWrapStyleWord(true);
        help.setOpaque(false);
        root.add(help, BorderLayout.NORTH);

        // Center: form
        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));

        titleField = new JTextField("Task 4: Hello from Java!");
        messageArea = new JTextArea(5, 30);
        messageArea.setText("This is a sample notification message. Click buttons to interact.\n" +
                "You can change fonts/colors, choose an icon, and test exceptions.");
        messageArea.setLineWrap(true);
        messageArea.setWrapStyleWord(true);

        JPanel titleRow = new JPanel(new BorderLayout(8,8));
        titleRow.add(new JLabel("Title:"), BorderLayout.WEST);
        titleRow.add(titleField, BorderLayout.CENTER);
        form.add(titleRow);
        form.add(Box.createVerticalStrut(8));

        JPanel msgRow = new JPanel(new BorderLayout(8,8));
        msgRow.add(new JLabel("Message:"), BorderLayout.WEST);
        msgRow.add(new JScrollPane(messageArea), BorderLayout.CENTER);
        form.add(msgRow);
        form.add(Box.createVerticalStrut(8));

        JPanel iconRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        JButton chooseIcon = new JButton("Choose Image/Icon…");
        iconPreview = new JLabel();
        iconPreview.setPreferredSize(new Dimension(48,48));
        iconPreview.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));
        // Load default icon from working dir if present
        setIconPreview(new File("icon.png"));

        chooseIcon.addActionListener(e -> {
            JFileChooser chooser = new JFileChooser();
            chooser.setDialogTitle("Pick a PNG/JPG icon");
            if (chooser.showOpenDialog(frame) == JFileChooser.APPROVE_OPTION) {
                File f = chooser.getSelectedFile();
                setIconPreview(f);
            }
        });
        iconRow.add(chooseIcon);
        iconRow.add(iconPreview);
        form.add(iconRow);
        form.add(Box.createVerticalStrut(12));

        // Buttons
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        JButton showSwing = new JButton("Show Swing Notification");
        JButton showTray  = new JButton("Show SystemTray Notification");
        JButton throwErr  = new JButton("Test Exception Handling");

        showSwing.addActionListener(this::onShowSwing);
        showTray.addActionListener(this::onShowTray);
        throwErr.addActionListener(e -> {
            try {
                // Intentionally throw to test error dialog
                throw new IllegalStateException("Simulated error to demonstrate exception handling.");
            } catch (Exception ex) {
                showError("Error while displaying notification", ex);
            }
        });

        buttons.add(showSwing);
        buttons.add(showTray);
        buttons.add(throwErr);

        form.add(buttons);

        root.add(form, BorderLayout.CENTER);

        // Status bar
        JLabel status = new JLabel("Ready. Tip: Move this window aside and try notifications multiple times.");
        root.add(status, BorderLayout.SOUTH);

        frame.setContentPane(root);
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    // === ACTIONS ===

    private void onShowSwing(ActionEvent e) {
        String title = titleField.getText().trim();
        String message = messageArea.getText().trim();
        Image icon = loadIconImage();

        try {
            NotificationWindow win = new NotificationWindow(frame, title, message, icon);
            win.showAtBottomRight();
        } catch (Exception ex) {
            showError("Failed to show Swing notification", ex);
        }
    }

    private void onShowTray(ActionEvent e) {
        String title = titleField.getText().trim();
        String message = messageArea.getText().trim();
        Image icon = loadIconImage();
        try {
            if (!SystemTray.isSupported()) {
                JOptionPane.showMessageDialog(frame,
                        "SystemTray is not supported on this system.\n" +
                        "Use the Swing notification instead.",
                        "Not Supported",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }
            SystemTray tray = SystemTray.getSystemTray();
            TrayIcon trayIcon = new TrayIcon(icon != null ? icon : getDefaultAwtIcon(), "Java Notification Demo");
            trayIcon.setImageAutoSize(true);

            PopupMenu menu = new PopupMenu();
            MenuItem openItem = new MenuItem("Open Demo Window");
            openItem.addActionListener(ev -> SwingUtilities.invokeLater(() -> frame.toFront()));
            MenuItem exitItem = new MenuItem("Exit");
            exitItem.addActionListener(ev -> System.exit(0));
            menu.add(openItem);
            menu.add(exitItem);
            trayIcon.setPopupMenu(menu);

            tray.add(trayIcon);
            trayIcon.displayMessage(title.isEmpty() ? "Notification" : title, message, TrayIcon.MessageType.INFO);

            // Remove the icon after a short delay to keep tray clean
            new Timer(5000, ev -> tray.remove(trayIcon)).start();
        } catch (Exception ex) {
            showError("Failed to show SystemTray notification", ex);
        }
    }

    // === UTIL ===

    private void setIconPreview(File f) {
        if (f != null && f.exists()) {
            chosenIconFile = f;
            ImageIcon img = new ImageIcon(f.getAbsolutePath());
            Image scaled = img.getImage().getScaledInstance(48,48, Image.SCALE_SMOOTH);
            iconPreview.setIcon(new ImageIcon(scaled));
        } else {
            chosenIconFile = null;
            iconPreview.setIcon(null);
        }
    }

    private Image loadIconImage() {
        try {
            if (chosenIconFile != null && chosenIconFile.exists()) {
                return new ImageIcon(chosenIconFile.getAbsolutePath()).getImage();
            }
            // Try local icon.png
            File f = new File("icon.png");
            if (f.exists()) return new ImageIcon(f.getAbsolutePath()).getImage();

            // Try default from classpath (none in this single-file demo)
            URL u = getClass().getResource("/icon.png");
            if (u != null) return new ImageIcon(u).getImage();
        } catch (Exception ignore) {}
        return getDefaultAwtIcon();
    }

    private Image getDefaultAwtIcon() {
        // Simple default: a plain gray square
        Image img = frame.createImage(48, 48);
        Graphics g = img.getGraphics();
        g.setColor(Color.LIGHT_GRAY);
        g.fillRect(0,0,48,48);
        g.setColor(Color.DARK_GRAY);
        g.drawRect(1,1,46,46);
        g.drawString("J", 20, 28);
        g.dispose();
        return img;
    }

    private void showError(String title, Exception ex) {
        ex.printStackTrace();
        JTextArea area = new JTextArea(10, 50);
        area.setText(ex.toString());
        for (StackTraceElement el : ex.getStackTrace()) {
            area.append("\n    at " + el.toString());
        }
        area.setEditable(false);
        area.setCaretPosition(0);
        JScrollPane sp = new JScrollPane(area);
        JOptionPane.showMessageDialog(frame, sp, title, JOptionPane.ERROR_MESSAGE);
    }
}

/**
 * Cross‑platform popup window for notifications.
 * Features:
 *  • Title, message, (optional) icon
 *  • Action buttons: "Open" & "Dismiss"
 *  • Customizable fonts/colors
 *  • Auto-dismiss after a few seconds
 *  • Fade‑in / fade‑out when supported
 */
class NotificationWindow extends JDialog {
    private final String titleText;
    private final String messageText;
    private final Image iconImage;
    private final JPanel content;
    private Timer autoCloseTimer;
    private float opacityTarget = 0.95f;

    public NotificationWindow(Window owner, String title, String message, Image icon) {
        super(owner);
        this.titleText = (title == null || title.isBlank()) ? "Notification" : title;
        this.messageText = (message == null || message.isBlank()) ? "Hello from Java!" : message;
        this.iconImage = icon;

        setUndecorated(true);
        setAlwaysOnTop(true);
        setFocusableWindowState(false);
        setType(Type.POPUP);

        content = buildContent();
        setContentPane(content);
        pack();

        // Auto close after 8 seconds
        autoCloseTimer = new Timer(8000, e -> fadeOutAndClose());
        autoCloseTimer.setRepeats(false);

        // Close on window deactivation (optional)
        addWindowFocusListener(new java.awt.event.WindowAdapter() {
            @Override public void windowLostFocus(java.awt.event.WindowEvent e) {
                // keep it open; comment-in next line if you want auto-close on focus loss
                // fadeOutAndClose();
            }
        });
    }

    private JPanel buildContent() {
        JPanel panel = new JPanel(new BorderLayout(10,10));
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0xD0D0D0)),
                BorderFactory.createEmptyBorder(12,12,12,12)
        ));
        panel.setBackground(new Color(255, 255, 255, 240));

        // Left: Icon
        if (iconImage != null) {
            JLabel icon = new JLabel(new ImageIcon(iconImage.getScaledInstance(48,48, Image.SCALE_SMOOTH)));
            panel.add(icon, BorderLayout.WEST);
        }

        // Center: Text
        JPanel text = new JPanel();
        text.setOpaque(false);
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));

        JLabel titleLbl = new JLabel(titleText);
        titleLbl.setFont(titleLbl.getFont().deriveFont(Font.BOLD, 15f));
        titleLbl.setForeground(new Color(30,30,30));

        JTextArea msgLbl = new JTextArea(messageText);
        msgLbl.setOpaque(false);
        msgLbl.setEditable(false);
        msgLbl.setLineWrap(true);
        msgLbl.setWrapStyleWord(true);
        msgLbl.setFont(msgLbl.getFont().deriveFont(13f));
        msgLbl.setForeground(new Color(50,50,50));

        text.add(titleLbl);
        text.add(Box.createVerticalStrut(4));
        text.add(msgLbl);

        panel.add(text, BorderLayout.CENTER);

        // Bottom: Buttons
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttons.setOpaque(false);

        JButton openBtn = new JButton("Open");
        JButton dismissBtn = new JButton("Dismiss");

        openBtn.addActionListener(e -> {
            JOptionPane.showMessageDialog(this,
                    "You clicked Open — handle your app action here (e.g., open a link/window).",
                    "Action", JOptionPane.INFORMATION_MESSAGE);
            fadeOutAndClose();
        });

        dismissBtn.addActionListener(e -> fadeOutAndClose());

        buttons.add(openBtn);
        buttons.add(dismissBtn);
        panel.add(buttons, BorderLayout.SOUTH);

        return panel;
    }

    public void showAtBottomRight() {
        // Size and position: bottom-right of primary screen, above taskbar/dock
        Dimension size = getPreferredSize();
        Insets insets = Toolkit.getDefaultToolkit().getScreenInsets(getGraphicsConfiguration());
        Rectangle bounds = GraphicsEnvironment.getLocalGraphicsEnvironment().getDefaultScreenDevice().getDefaultConfiguration().getBounds();

        int x = bounds.x + bounds.width - size.width - 20 - insets.right;
        int y = bounds.y + bounds.height - size.height - 20 - insets.bottom;

        setLocation(x, y);
        setVisible(true);
        fadeIn();
        autoCloseTimer.start();
    }

    private void fadeIn() {
        // Not all platforms support per-window opacity; ignore if unsupported
        try {
            setOpacity(0f);
            Timer t = new Timer(15, null);
            t.addActionListener(e -> {
                float o = getOpacity() + 0.05f;
                if (o >= opacityTarget) {
                    setOpacity(opacityTarget);
                    t.stop();
                } else setOpacity(o);
            });
            t.start();
        } catch (Throwable ignore) {}
    }

    private void fadeOutAndClose() {
        try {
            Timer t = new Timer(15, null);
            t.addActionListener(e -> {
                float o = getOpacity() - 0.05f;
                if (o <= 0.05f) {
                    t.stop();
                    dispose();
                } else setOpacity(o);
            });
            t.start();
        } catch (Throwable th) {
            dispose();
        }
    }
}
