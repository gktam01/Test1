package ui;

import java.util.Set;

import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.JTextField;

public class FreeKeyFrame extends javax.swing.JFrame {
    private final JTextArea txtInfo = new JTextArea();
    private final JTextField txtAdapter = new JTextField();
    private final JTextField txtIp = new JTextField();
    private final JTextField txtSubnet = new JTextField();
    private final JTextField txtGateway = new JTextField();

    public FreeKeyFrame() {
        setTitle("Key Free");
        setSize(820, 620);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JPanel root = new JPanel(new java.awt.BorderLayout(10, 10));
        root.setBorder(new javax.swing.border.EmptyBorder(12, 12, 12, 12));
        setContentPane(root);

        JLabel title = new JLabel("🔑 Key miễn phí");
        title.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 24));
        root.add(title, java.awt.BorderLayout.NORTH);

        txtInfo.setEditable(false);
        txtInfo.setFont(new java.awt.Font("Consolas", java.awt.Font.PLAIN, 13));
        javax.swing.JScrollPane infoScroll = new javax.swing.JScrollPane(txtInfo);      
        infoScroll.setBorder(javax.swing.BorderFactory.createTitledBorder("Danh sách key miễn phí"));
        root.add(infoScroll, java.awt.BorderLayout.CENTER);
    }

}
