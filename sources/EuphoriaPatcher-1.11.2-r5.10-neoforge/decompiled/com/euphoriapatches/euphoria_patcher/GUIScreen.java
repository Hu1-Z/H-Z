package com.euphoriapatches.euphoria_patcher;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Desktop;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Desktop.Action;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.net.URI;
import java.util.Locale;
import java.util.Objects;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.UIManager;
import javax.swing.border.EmptyBorder;

public class GUIScreen {
   private static final String URL = "https://www.euphoriapatches.com/how-to-install/";
   private static final Color BACKGROUND_COLOR = new Color(43, 43, 43);
   private static final Color TEXT_COLOR = new Color(220, 220, 220);
   private static final Color ACCENT_COLOR = new Color(232, 69, 198);
   private static final Color BUTTON_COLOR = new Color(75, 75, 75);
   private static final Color BUTTON_HOVER_COLOR = new Color(90, 90, 90);

   public static void launch() {
      if (System.getProperty("os.name").toLowerCase(Locale.ROOT).contains("mac")) {
         System.setProperty("apple.laf.useScreenMenuBar", "true");
      }

      if (!System.getProperty("java.version").startsWith("1.8")) {
         System.setProperty("sun.java2d.uiScale", "1.0");
      }

      try {
         UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
      } catch (Exception var8) {
      }

      JFrame dialog = new JFrame("Euphoria Patcher");
      dialog.setDefaultCloseOperation(2);
      dialog.setSize(350, 200);
      dialog.setResizable(false);
      dialog.setLocationRelativeTo(null);
      ImageIcon icon = null;

      try {
         icon = new ImageIcon(Objects.requireNonNull(GUIScreen.class.getResource("/icon32x.png")));
         dialog.setIconImage(icon.getImage());
      } catch (Exception var7) {
      }

      JPanel mainPanel = new JPanel(new BorderLayout(15, 15));
      mainPanel.setBackground(BACKGROUND_COLOR);
      mainPanel.setBorder(new EmptyBorder(20, 20, 5, 20));
      JPanel contentPanel = new JPanel(new BorderLayout(0, 10));
      contentPanel.setBackground(BACKGROUND_COLOR);
      if (icon != null) {
         JLabel iconLabel = new JLabel(icon);
         iconLabel.setVerticalAlignment(1);
         mainPanel.add(iconLabel, "West");
      }

      JLabel message = getJLabel(dialog);
      message.setFont(new Font("Dialog", 0, 14));
      contentPanel.add(message, "Center");
      JPanel bottomPanel = new JPanel(new FlowLayout(1));
      bottomPanel.setBackground(BACKGROUND_COLOR);
      bottomPanel.setPreferredSize(new Dimension(0, 40));
      JButton okButton = getJButton(dialog);
      okButton.setFont(new Font("Dialog", 0, 14));
      bottomPanel.add(okButton);
      mainPanel.add(contentPanel, "Center");
      mainPanel.add(bottomPanel, "South");
      dialog.add(mainPanel);
      dialog.setVisible(true);
   }

   private static JLabel getJLabel(final JFrame dialog) {
      JLabel message = getMessage();
      message.addMouseListener(new MouseAdapter() {
         @Override
         public void mouseClicked(MouseEvent e) {
            try {
               if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Action.BROWSE)) {
                  Desktop.getDesktop().browse(new URI("https://www.euphoriapatches.com/how-to-install/"));
               } else {
                  JOptionPane.showMessageDialog(dialog, "Could not open browser. Please visit: https://www.euphoriapatches.com/how-to-install/", "Error", 0);
               }
            } catch (Exception ex) {
               JOptionPane.showMessageDialog(dialog, "Could not open website. Please visit: https://www.euphoriapatches.com/how-to-install/", "Error", 0);
            }
         }
      });
      return message;
   }

   private static JLabel getMessage() {
      JLabel message = new JLabel(
         "<html><div style='color: rgb(220,220,220); line-height: 1.5;'>This is a Minecraft mod!<br>Please put it in your mods folder.<br><span style='color: "
            + String.format("rgb(%d,%d,%d)", ACCENT_COLOR.getRed(), ACCENT_COLOR.getGreen(), ACCENT_COLOR.getBlue())
            + ";'><u>Click here for installation instructions</u></span></div></html>"
      );
      message.setForeground(TEXT_COLOR);
      message.setCursor(new Cursor(12));
      return message;
   }

   private static JButton getJButton(JFrame dialog) {
      JButton okButton = new JButton("OK") {
         @Override
         protected void paintComponent(Graphics g) {
            Graphics2D g2d = (Graphics2D)g.create();
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            if (this.getModel().isPressed()) {
               g2d.setColor(GUIScreen.BUTTON_COLOR.darker());
            } else if (this.getModel().isRollover()) {
               g2d.setColor(GUIScreen.BUTTON_HOVER_COLOR);
            } else {
               g2d.setColor(GUIScreen.BUTTON_COLOR);
            }

            g2d.fillRoundRect(0, 0, this.getWidth(), this.getHeight(), 10, 10);
            g2d.setColor(GUIScreen.TEXT_COLOR);
            FontMetrics fm = g2d.getFontMetrics();
            int x = (this.getWidth() - fm.stringWidth(this.getText())) / 2;
            int y = (this.getHeight() - fm.getHeight()) / 2 + fm.getAscent();
            g2d.drawString(this.getText(), x, y);
            g2d.dispose();
         }
      };
      okButton.setPreferredSize(new Dimension(80, 30));
      okButton.setForeground(TEXT_COLOR);
      okButton.setBackground(BUTTON_COLOR);
      okButton.setFocusPainted(false);
      okButton.setBorderPainted(false);
      okButton.setContentAreaFilled(false);
      okButton.addActionListener(e -> dialog.dispose());
      return okButton;
   }
}
