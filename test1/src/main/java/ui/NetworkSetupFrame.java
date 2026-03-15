package ui;

import service.NetworkAdminService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class NetworkSetupFrame extends JFrame {

    private final NetworkAdminService service = new NetworkAdminService();

    private final JTextArea txtInfo = new JTextArea();
    private final JTextField txtAdapter = new JTextField();
    private final JTextField txtIp = new JTextField();
    private final JTextField txtSubnet = new JTextField();
    private final JTextField txtGateway = new JTextField();

    public NetworkSetupFrame() {
        setTitle("Thiết lập mạng");
        setSize(820, 620);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel root = new JPanel(new BorderLayout(10, 10));
        root.setBorder(new EmptyBorder(12, 12, 12, 12));
        setContentPane(root);

        JLabel title = new JLabel("🌐 Thiết lập mạng");
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        root.add(title, BorderLayout.NORTH);

        txtInfo.setEditable(false);
        txtInfo.setFont(new Font("Consolas", Font.PLAIN, 13));
        JScrollPane infoScroll = new JScrollPane(txtInfo);
        infoScroll.setBorder(BorderFactory.createTitledBorder("Thông tin mạng"));

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder("Thiết lập IP"));

        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6, 6, 6, 6);
        c.fill = GridBagConstraints.HORIZONTAL;

        addRow(form, c, 0, "Adapter:", txtAdapter);
        addRow(form, c, 1, "IP tĩnh:", txtIp);
        addRow(form, c, 2, "Subnet Mask:", txtSubnet);
        addRow(form, c, 3, "Default Gateway:", txtGateway);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnStatic = new JButton("☑ Đặt IP tĩnh");
        JButton btnDhcp = new JButton("🔄 Reset IP động");
        JButton btnRefresh = new JButton("↻ Làm mới");

        btnStatic.addActionListener(e -> setStaticIp());
        btnDhcp.addActionListener(e -> resetDhcp());
        btnRefresh.addActionListener(e -> loadNetworkInfo());

        buttons.add(btnStatic);
        buttons.add(btnDhcp);
        buttons.add(btnRefresh);

        JPanel south = new JPanel(new BorderLayout());
        south.add(form, BorderLayout.CENTER);
        south.add(buttons, BorderLayout.SOUTH);

        root.add(infoScroll, BorderLayout.CENTER);
        root.add(south, BorderLayout.SOUTH);

        loadNetworkInfo();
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

    private void loadNetworkInfo() {
        try {
            txtInfo.setText(service.getIpConfig());
            if (txtAdapter.getText().isBlank()) {
                txtAdapter.setText(service.getRecommendedAdapterName());
            }
        } catch (Exception e) {
            txtInfo.setText("Lỗi đọc thông tin mạng:\n" + e.getMessage());
        }
    }

    private void setStaticIp() {
        try {
            service.setStaticIp(
                    txtAdapter.getText().trim(),
                    txtIp.getText().trim(),
                    txtSubnet.getText().trim(),
                    txtGateway.getText().trim()
            );
            JOptionPane.showMessageDialog(this, "Đã đặt IP tĩnh thành công.");
            loadNetworkInfo();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void resetDhcp() {
        try {
            service.setDhcp(txtAdapter.getText().trim());
            service.setDnsDhcp(txtAdapter.getText().trim());
            JOptionPane.showMessageDialog(this, "Đã chuyển về DHCP.");
            loadNetworkInfo();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }
}
