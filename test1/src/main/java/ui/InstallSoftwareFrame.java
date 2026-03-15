package ui;

import link.ListDownload;
import model.SoftwareItem;
import service.CmdLauncherService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.util.List;
import java.util.stream.Collectors;

public class InstallSoftwareFrame extends JFrame {

    private final CmdLauncherService cmdLauncherService = new CmdLauncherService();

    private final JTextField searchField = new JTextField();
    private final JPanel gridPanel = new JPanel();
    private final List<SoftwareItem> allSoftware = ListDownload.getAllSoftware();

    public InstallSoftwareFrame() {
        setTitle("Cài phần mềm");
        setSize(980, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel root = new JPanel(new BorderLayout(12, 12));
        root.setBackground(new Color(16, 12, 40));
        root.setBorder(new EmptyBorder(16, 16, 16, 16));
        setContentPane(root);

        JPanel topPanel = new JPanel(new BorderLayout(10, 10));
        topPanel.setBackground(new Color(16, 12, 40));

        JLabel title = new JLabel("Cài phần mềm");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));

        searchField.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        searchField.setPreferredSize(new Dimension(250, 38));
        searchField.setText("");

        JPanel searchWrap = new JPanel(new BorderLayout());
        searchWrap.setBackground(new Color(29, 23, 68));
        searchWrap.setBorder(new EmptyBorder(8, 8, 8, 8));
        searchWrap.add(searchField, BorderLayout.CENTER);

        topPanel.add(title, BorderLayout.NORTH);
        topPanel.add(searchWrap, BorderLayout.SOUTH);

        root.add(topPanel, BorderLayout.NORTH);

        gridPanel.setBackground(new Color(16, 12, 40));
        gridPanel.setLayout(new GridLayout(0, 7, 10, 10));

        JScrollPane scrollPane = new JScrollPane(gridPanel);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getViewport().setBackground(new Color(16, 12, 40));

        root.add(scrollPane, BorderLayout.CENTER);

        renderSoftware(allSoftware);
        bindSearch();
    }

    private void bindSearch() {
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                filterSoftware();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                filterSoftware();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                filterSoftware();
            }
        });
    }

    private void filterSoftware() {
        String keyword = searchField.getText().trim().toLowerCase();

        List<SoftwareItem> filtered = allSoftware.stream()
                .filter(item -> item.getName().toLowerCase().contains(keyword))
                .collect(Collectors.toList());

        renderSoftware(filtered);
    }

    private void renderSoftware(List<SoftwareItem> softwareList) {
        gridPanel.removeAll();

        for (SoftwareItem item : softwareList) {
            SoftwareCard card = new SoftwareCard(item, this::confirmInstall);
            gridPanel.add(card);
        }

        gridPanel.revalidate();
        gridPanel.repaint();
    }

    private void confirmInstall(SoftwareItem item) {
        int result = JOptionPane.showConfirmDialog(
                this,
                "Bạn có muốn cài đặt " + item.getName() + " không?",
                "Xác nhận cài đặt",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );

        if (result == JOptionPane.YES_OPTION) {
            installSoftware(item);
        }
    }

private void installSoftware(SoftwareItem item) {
    try {
        cmdLauncherService.launchInstallInNewCmd(item);

        JOptionPane.showMessageDialog(
                this,
                "Đã mở cửa sổ CMD để tải và cài đặt " + item.getName() + ".",
                "Thông báo",
                JOptionPane.INFORMATION_MESSAGE
        );
    } catch (Exception ex) {
        JOptionPane.showMessageDialog(
                this,
                "Lỗi khi cài " + item.getName() + ":\n" + ex.getMessage(),
                "Lỗi",
                JOptionPane.ERROR_MESSAGE
        );
    }
}
}