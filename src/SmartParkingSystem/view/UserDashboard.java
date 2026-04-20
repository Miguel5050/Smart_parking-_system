package SmartParkingSystem.view;

import SmartParkingSystem.controller.ParkingController;
import SmartParkingSystem.controller.ReservationController;
import SmartParkingSystem.model.ParkingSlot;
import SmartParkingSystem.model.Reservation;
import SmartParkingSystem.model.User;
import SmartParkingSystem.socket.ParkingClient;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class UserDashboard extends JFrame {
    private ParkingClient client;
    private ParkingController parkingCtrl;
    private ReservationController resCtrl;
    private User driver;

    private JPanel slotsPanel;
    private DefaultTableModel resTableModel;

    public UserDashboard(ParkingClient client, User driver) {
        this.client = client;
        this.driver = driver;
        this.parkingCtrl = new ParkingController(client);
        this.resCtrl = new ReservationController(client);

        setTitle("Driver Dashboard - " + driver.getName());
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.add("Available Slots", createSlotsPanel());
        tabbedPane.add("My Reservations", createMyReservationsPanel());

        add(tabbedPane, BorderLayout.CENTER);

        JButton logoutBtn = new JButton("Logout");
        logoutBtn.addActionListener(e -> {
            client.close();
            new LoginForm().setVisible(true);
            this.dispose();
        });
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        topPanel.add(logoutBtn);
        add(topPanel, BorderLayout.NORTH);
    }

    private JPanel createSlotsPanel() {
        JPanel viewPanel = new JPanel(new BorderLayout());

        slotsPanel = new JPanel(new GridLayout(0, 5, 10, 10));
        slotsPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        refreshSlotsGui();

        JButton refreshBtn = new JButton("Refresh Slots");
        refreshBtn.addActionListener(e -> refreshSlotsGui());

        viewPanel.add(new JScrollPane(slotsPanel), BorderLayout.CENTER);
        viewPanel.add(refreshBtn, BorderLayout.SOUTH);

        return viewPanel;
    }

    private void refreshSlotsGui() {
        slotsPanel.removeAll();
        List<ParkingSlot> slots = parkingCtrl.getAllSlots();
        for (ParkingSlot s : slots) {
            String slotText = s.getSlotNumber();
            JButton btn = new JButton(slotText);
            
            if (s.getStatus().equalsIgnoreCase("available")) {
                btn.setBackground(Color.GREEN);
                btn.setToolTipText("Click to Reserve");
                btn.addActionListener(e -> {
                    int confirm = JOptionPane.showConfirmDialog(this, "Reserve Slot " + slotText + "?", "Confirm", JOptionPane.YES_NO_OPTION);
                    if (confirm == JOptionPane.YES_OPTION) {
                        boolean ok = resCtrl.reserveSlot(driver.getId(), s.getSlotId());
                        if (ok) {
                            JOptionPane.showMessageDialog(this, "Reserved Successfully!");
                            refreshSlotsGui();
                            loadReservations();
                        } else {
                            JOptionPane.showMessageDialog(this, "Failed to reserve slot.");
                        }
                    }
                });
            } else {
                btn.setBackground(Color.RED);
                btn.setEnabled(false);
            }
            slotsPanel.add(btn);
        }
        slotsPanel.revalidate();
        slotsPanel.repaint();
    }

    private JPanel createMyReservationsPanel() {
        JPanel resPanel = new JPanel(new BorderLayout());
        String[] columns = {"Res ID", "Slot ID", "Time In", "Time Out", "Action"};
        resTableModel = new DefaultTableModel(columns, 0);
        JTable table = new JTable(resTableModel);

        JButton releaseBtn = new JButton("End Reservation (Release)");
        releaseBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0) {
                int resId = (int) resTableModel.getValueAt(row, 0);
                Object timeOut = resTableModel.getValueAt(row, 3);
                if (timeOut == null) {
                    boolean ok = resCtrl.releaseSlot(resId);
                    if (ok) {
                        JOptionPane.showMessageDialog(this, "Slot released! Thank you.");
                        loadReservations();
                        refreshSlotsGui();
                    } else {
                        JOptionPane.showMessageDialog(this, "Failed to release.");
                    }
                } else {
                    JOptionPane.showMessageDialog(this, "Already released!");
                }
            } else {
                JOptionPane.showMessageDialog(this, "Select a reservation first.");
            }
        });

        JButton refreshBtn = new JButton("Refresh History");
        refreshBtn.addActionListener(e -> loadReservations());

        JPanel bottom = new JPanel();
        bottom.add(releaseBtn);
        bottom.add(refreshBtn);

        resPanel.add(new JScrollPane(table), BorderLayout.CENTER);
        resPanel.add(bottom, BorderLayout.SOUTH);

        loadReservations();
        return resPanel;
    }

    private void loadReservations() {
        resTableModel.setRowCount(0);
        List<Reservation> list = resCtrl.getUserReservations(driver.getId());
        for(Reservation r : list) {
            resTableModel.addRow(new Object[]{
                    r.getReservationId(), r.getSlotId(), r.getTimeIn(), r.getTimeOut()
            });
        }
    }
}
