package ui;

import model.SoftwareItem;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.net.URL;
import java.util.function.Consumer;

public class SoftwareCard extends JPanel {

    private final SoftwareItem item;

    public SoftwareCard(SoftwareItem item, Consumer<SoftwareItem> onClick) {
        this.item = item;

        setLayout(new BorderLayout(6, 6));
        setBackground(new Color(29, 23, 68));
        setBorder(new EmptyBorder(10, 10, 10, 10));
        setPreferredSize(new Dimension(110, 105));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        JLabel iconLabel = new JLabel();
        iconLabel.setHorizontalAlignment(SwingConstants.CENTER);
        iconLabel.setVerticalAlignment(SwingConstants.CENTER);

        ImageIcon icon = loadIcon(item.getIconPath(), 48, 48);
        iconLabel.setIcon(icon);

        JLabel nameLabel = new JLabel(item.getName(), SwingConstants.CENTER);
        nameLabel.setForeground(Color.WHITE);
        nameLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));

        add(iconLabel, BorderLayout.CENTER);
        add(nameLabel, BorderLayout.SOUTH);

        addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                onClick.accept(item);
            }
        });

        iconLabel.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                onClick.accept(item);
            }
        });

        nameLabel.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                onClick.accept(item);
            }
        });
    }

    private ImageIcon loadIcon(String path, int width, int height) {
        try {
            URL url = getClass().getResource(path);
            if (url == null) {
                URL fallback = getClass().getResource("/icon/default.png");
                if (fallback == null) {
                    return new ImageIcon();
                }
                Image img = new ImageIcon(fallback).getImage()
                        .getScaledInstance(width, height, Image.SCALE_SMOOTH);
                return new ImageIcon(img);
            }

            Image img = new ImageIcon(url).getImage()
                    .getScaledInstance(width, height, Image.SCALE_SMOOTH);
            return new ImageIcon(img);
        } catch (Exception e) {
            return new ImageIcon();
        }
    }
}