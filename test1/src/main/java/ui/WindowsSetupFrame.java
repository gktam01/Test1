package ui;

import service.WindowsAdminService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class WindowsSetupFrame extends JFrame {

    private final WindowsAdminService service = new WindowsAdminService();

    private final JCheckBox chkTimeZone = new JCheckBox("Đặt múi giờ GMT+7");
    private final JCheckBox chkThisPc = new JCheckBox("Thiết lập mở This PC");
    private final JCheckBox chkDateFormat = new JCheckBox("Đặt định dạng ngày dd/MM/yyyy");

    private final JTextField txtSleep = new JTextField();
    private final JTextField txtDisplayOff = new JTextField();
    private final JTextField txtUser = new JTextField();
    private final JTextField txtPcName = new JTextField();
    private final JTextField txtWorkgroup = new JTextField();

    private final JTextArea outputArea = new JTextArea();

    public WindowsSetupFrame() {
        setTitle("Thiết lập Windows");
        setSize(760, 620);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel root = new JPanel(new BorderLayout(10, 10));
        root.setBorder(new EmptyBorder(12, 12, 12, 12));
        setContentPane(root);

        JLabel title = new JLabel("🪟 Thiết lập Windows");
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        root.add(title, BorderLayout.NORTH);

        JPanel center = new JPanel();
        center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));

        JPanel quickPanel = new JPanel(new GridLayout(0, 2, 8, 8));
        quickPanel.setBorder(BorderFactory.createTitledBorder("Tùy chọn nhanh"));
        configCheckBox(chkTimeZone);
        configCheckBox(chkThisPc);
        configCheckBox(chkDateFormat);
        quickPanel.add(chkTimeZone);
        quickPanel.add(chkThisPc);
        quickPanel.add(chkDateFormat);

        JPanel advanced = new JPanel(new GridBagLayout());
        advanced.setBorder(BorderFactory.createTitledBorder("Thiết lập nâng cao"));

        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6, 6, 6, 6);
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1;

        addRow(advanced, c, 0, "⏱ Sleep (phút):", txtSleep);
        addRow(advanced, c, 1, "🖥 Tắt màn hình (phút):", txtDisplayOff);
        addRow(advanced, c, 2, "👤 Đổi tên User:", txtUser);
        addRow(advanced, c, 3, "💻 Đổi tên PC:", txtPcName);
        addRow(advanced, c, 4, "🌐 Đổi tên Workgroup:", txtWorkgroup);

        JButton btnStart = new JButton("🚀 Bắt đầu");
        btnStart.setFont(new Font("Segoe UI", Font.BOLD, 15));
        btnStart.addActionListener(e -> applySettings());

        outputArea.setEditable(false);
        outputArea.setFont(new Font("Consolas", Font.PLAIN, 13));
        JScrollPane scrollPane = new JScrollPane(outputArea);
        scrollPane.setPreferredSize(new Dimension(700, 180));

        center.add(quickPanel);
        center.add(Box.createVerticalStrut(10));
        center.add(advanced);
        center.add(Box.createVerticalStrut(10));
        center.add(btnStart);
        center.add(Box.createVerticalStrut(10));
        center.add(scrollPane);

        root.add(center, BorderLayout.CENTER);
    }

    private void configCheckBox(JCheckBox cb) {
        cb.setFont(new Font("Segoe UI", Font.PLAIN, 14));
    }

    private void addRow(JPanel panel, GridBagConstraints c, int row, String label, JTextField field) {
        c.gridx = 0;
        c.gridy = row;
        c.weightx = 0;
        panel.add(new JLabel(label), c);

        c.gridx = 1;
        c.weightx = 1;
        panel.add(field, c);
    }

    private void applySettings() {
        StringBuilder log = new StringBuilder();

        try {
            if (chkTimeZone.isSelected()) {
                service.setTimeZoneGmt7();
                log.append("✅ Đã đặt múi giờ GMT+7\n");
            }

            if (chkThisPc.isSelected()) {
                service.showThisPcIcon();
                log.append("✅ Đã bật biểu tượng This PC\n");
            }

            if (chkDateFormat.isSelected()) {
                service.setDateFormatDdMMyyyy();
                log.append("✅ Đã đặt định dạng ngày dd/MM/yyyy\n");
            }

            if (!txtSleep.getText().isBlank()) {
                service.setSleepMinutes(Integer.parseInt(txtSleep.getText().trim()));
                log.append("✅ Đã đặt Sleep: ").append(txtSleep.getText().trim()).append(" phút\n");
            }

            if (!txtDisplayOff.getText().isBlank()) {
                service.setDisplayOffMinutes(Integer.parseInt(txtDisplayOff.getText().trim()));
                log.append("✅ Đã đặt tắt màn hình: ").append(txtDisplayOff.getText().trim()).append(" phút\n");
            }

            if (!txtUser.getText().isBlank()) {
                service.renameUserDisplay(txtUser.getText().trim());
                log.append("✅ Đã đổi tên User hiển thị\n");
            }

            if (!txtPcName.getText().isBlank()) {
                service.renamePc(txtPcName.getText().trim());
                log.append("✅ Đã đổi tên PC\n");
                log.append("ℹ Có thể cần khởi động lại máy.\n");
            }

            if (!txtWorkgroup.getText().isBlank()) {
                service.setWorkgroup(txtWorkgroup.getText().trim());
                log.append("✅ Đã đổi Workgroup\n");
                log.append("ℹ Có thể cần khởi động lại máy.\n");
            }

            if (log.length() == 0) {
                log.append("⚠ Chưa chọn thiết lập nào.\n");
            }

        } catch (Exception ex) {
            log.append("❌ Lỗi: ").append(ex.getMessage()).append("\n");
        }

        outputArea.setText(log.toString());
    }
}
