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

public class AdminDashboard extends JFrame {
    private ParkingClient client;
    private ParkingController parkingCtrl;
    private ReservationController resCtrl;
    private User admin;

    private JPanel slotsPanel;
    private DefaultTableModel resTableModel;

    public AdminDashboard(ParkingClient client, User admin) {
        this.client = client;
        this.admin = admin;
        this.parkingCtrl = new ParkingController(client);
        this.resCtrl = new ReservationController(client);

        setTitle("Admin Dashboard - Welcome " + admin.getName());
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.add("Manage Slots", createManageSlotsPanel());
        tabbedPane.add("View Reservations", createReservationsPanel());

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

    private JPanel createManageSlotsPanel() {
        JPanel managePanel = new JPanel(new BorderLayout());

        slotsPanel = new JPanel(new GridLayout(0, 5, 10, 10));
        slotsPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        refreshSlotsGui();

        JPanel controlPanel = new JPanel();
        JButton addBtn = new JButton("Add Slot");
        JButton delBtn = new JButton("Delete Slot");
        JButton refreshBtn = new JButton("Refresh Slots");

        controlPanel.add(addBtn);
        controlPanel.add(delBtn);
        controlPanel.add(refreshBtn);

        addBtn.addActionListener(e -> {
            String slotNum = JOptionPane.showInputDialog(this, "Enter Slot Number (e.g. A1, B2):");
            if (slotNum != null && !slotNum.trim().isEmpty()) {
                if(parkingCtrl.addSlot(slotNum.trim())) {
                    JOptionPane.showMessageDialog(this, "Slot Added!");
                    refreshSlotsGui();
                } else {
                    JOptionPane.showMessageDialog(this, "Failed to add slot.");
                }
            }
        });

        delBtn.addActionListener(e -> {
            String idStr = JOptionPane.showInputDialog(this, "Enter Slot ID to delete:");
            if (idStr != null && !idStr.trim().isEmpty()) {
                try {
                    int slotId = Integer.parseInt(idStr);
                    if (parkingCtrl.deleteSlot(slotId)) {
                        JOptionPane.showMessageDialog(this, "Slot Deleted!");
                        refreshSlotsGui();
                    } else {
                        JOptionPane.showMessageDialog(this, "Cannot delete, slot might be in use.");
                    }
                } catch(Exception ex) {
                    JOptionPane.showMessageDialog(this, "Invalid ID.");
                }
            }
        });

        refreshBtn.addActionListener(e -> refreshSlotsGui());

        managePanel.add(new JScrollPane(slotsPanel), BorderLayout.CENTER);
        managePanel.add(controlPanel, BorderLayout.SOUTH);

        return managePanel;
    }

    private void refreshSlotsGui() {
        slotsPanel.removeAll();
        List<ParkingSlot> slots = parkingCtrl.getAllSlots();
        for (ParkingSlot s : slots) {
            JButton btn = new JButton("ID: " + s.getSlotId() + " [" + s.getSlotNumber() + "]");
            if (s.getStatus().equalsIgnoreCase("available")) {
                btn.setBackground(Color.GREEN);
            } else {
                btn.setBackground(Color.RED);
            }
            slotsPanel.add(btn);
        }
        slotsPanel.revalidate();
        slotsPanel.repaint();
    }

    private JPanel createReservationsPanel() {
        JPanel resPanel = new JPanel(new BorderLayout());
        String[] columns = {"Res ID", "User ID", "Slot ID", "Time In", "Time Out"};
        resTableModel = new DefaultTableModel(columns, 0);
        JTable table = new JTable(resTableModel);

        JButton refreshResBtn = new JButton("Refresh Reservations");
        refreshResBtn.addActionListener(e -> loadReservations());

        resPanel.add(new JScrollPane(table), BorderLayout.CENTER);
        resPanel.add(refreshResBtn, BorderLayout.SOUTH);

        loadReservations();
        return resPanel;
    }

    private void loadReservations() {
        resTableModel.setRowCount(0);
        List<Reservation> list = resCtrl.getAllReservations();
        for(Reservation r : list) {
            resTableModel.addRow(new Object[]{
                    r.getReservationId(), r.getUserId(), r.getSlotId(), r.getTimeIn(), r.getTimeOut()
            });
        }
    }
}
