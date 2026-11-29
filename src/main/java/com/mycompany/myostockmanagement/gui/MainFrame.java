
package com.mycompany.myostockmanagement.gui;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.JScrollPane;
import javax.swing.JTable;

import com.mycompany.myostockmanagement.dao.StockMovementDAO;
import com.mycompany.myostockmanagement.dao.InventoryDAO;
import com.mycompany.myostockmanagement.dao.DashboardDAO;
import javax.swing.JOptionPane;
import javax.swing.Timer;
import javax.swing.table.DefaultTableModel;

public class MainFrame extends javax.swing.JFrame {

    private Timer clockTimer;
    private final String fullName;
    private final String role;
    private String currentEmployeeId = "";

    private static final java.util.logging.Logger logger =
            java.util.logging.Logger.getLogger(MainFrame.class.getName());

    // Constructor: initialize the GUI first
    public MainFrame(String f_name, String role, String employee_id) {

        initComponents();

        this.fullName = f_name == null || f_name.trim().isEmpty() ? "User" : f_name;
        this.role = role == null ? "User" : role;

        // Display the signed-in user's information
        lblUsername.setText(
                f_name == null || f_name.trim().isEmpty()
                        ? "User"
                        : f_name
        );

        lblUsers.setText(
                (role == null ? "User" : role)
                + " | "
                + (employee_id == null ? "" : employee_id)
        );

        currentEmployeeId = employee_id == null ? "" : employee_id;
        startClock();
        wireNavigationButtons();
        loadRestockingData();
        loadLatestMovements();

        setLocationRelativeTo(null);
    }

    // Display the current date and time
    private void startClock() {

        DateTimeFormatter timeFormat =
                DateTimeFormatter.ofPattern("HH:mm:ss");

        DateTimeFormatter dateFormat =
                DateTimeFormatter.ofPattern("EEE dd MMM yyyy", Locale.ENGLISH);

        Runnable updateClock = () -> {
            LocalDateTime now = LocalDateTime.now();

            clock.setText(now.format(timeFormat));
            lbldate.setText(now.format(dateFormat));
        };

        updateClock.run();

        clockTimer = new Timer(1000, e -> updateClock.run());
        clockTimer.start();
    }

    // Dashboard data is loaded through DAO classes.
    private void loadLatestMovements() {
        DefaultTableModel model = (DefaultTableModel) tblmovements.getModel();
        model.setRowCount(0);
        try {
            for (Object[] row : new StockMovementDAO().findLatest(10)) {
                model.addRow(row);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Unable to load latest movements:\n" + ex.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadRestockingData() {
        DefaultTableModel model = (DefaultTableModel) jTable1.getModel();
        model.setRowCount(0);
        try {
            for (Object[] row : new DashboardDAO().findRestockingProducts()) {
                model.addRow(row);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Unable to load restocking data:\n" + ex.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        sidebarPanel = new javax.swing.JPanel();
        btndashboard = new javax.swing.JButton();
        btnPRODUCTS = new javax.swing.JButton();
        btnSUPPLIERS = new javax.swing.JButton();
        btnledger = new javax.swing.JButton();
        btnusers = new javax.swing.JButton();
        btnSignout = new javax.swing.JButton();
        lblTitle1 = new javax.swing.JLabel();
        datetimePanel = new javax.swing.JPanel();
        lblClock = new javax.swing.JLabel();
        lblDateTimeTitle = new javax.swing.JLabel();
        lbldate = new javax.swing.JLabel();
        clock = new javax.swing.JLabel();
        lblSignedinas = new javax.swing.JLabel();
        lblUsername = new javax.swing.JLabel();
        btnadjustment = new javax.swing.JButton();
        btngoodsreceiving = new javax.swing.JButton();
        btnstockissuance = new javax.swing.JButton();
        btnadjustment3 = new javax.swing.JButton();
        lblSubtitle1 = new javax.swing.JLabel();
        lblSubtitle3 = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblmovements = new javax.swing.JTable();
        lblSubtitle4 = new javax.swing.JLabel();
        lblSubtitle5 = new javax.swing.JLabel();
        lblSubtitle6 = new javax.swing.JLabel();
        contentPanel = new javax.swing.JPanel();
        panelContent = new javax.swing.JPanel();
        dashboard = new javax.swing.JPanel();
        lbllatestmovements = new javax.swing.JLabel();
        needsrestockingpanel = new javax.swing.JPanel();
        lblforRestocking = new javax.swing.JLabel();
        jScrollPane2 = new javax.swing.JScrollPane();
        latestmovements = new javax.swing.JTable();
        lblSubtitle2 = new javax.swing.JLabel();
        tblrestocking = new javax.swing.JScrollPane();
        jTable1 = new javax.swing.JTable();
        btnStockOut = new javax.swing.JButton();
        btnStockIn1 = new javax.swing.JButton();
        lblTitle = new javax.swing.JLabel();
        lblSubtitle = new javax.swing.JLabel();
        lblUsers = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        sidebarPanel.setBackground(new java.awt.Color(51, 153, 255));
        sidebarPanel.setMinimumSize(new java.awt.Dimension(250, 0));
        sidebarPanel.setPreferredSize(new java.awt.Dimension(250, 0));

        btndashboard.setText("DASHBOARD");
        btndashboard.setFocusPainted(false);
        btndashboard.setMargin(new java.awt.Insets(5, 12, 5, 5));
        btndashboard.setPreferredSize(new java.awt.Dimension(220, 40));

        btnPRODUCTS.setText("PRODUCTS");

        btnSUPPLIERS.setText("SUPPLIERS");
        btnSUPPLIERS.addActionListener(this::btnSUPPLIERSActionPerformed);

        btnledger.setText("REPORTS");
        btnledger.addActionListener(this::btnledgerActionPerformed);

        btnusers.setText("USERS");
        btnusers.addActionListener(this::btnusersActionPerformed);

        btnSignout.setText("SIGN OUT");
        btnSignout.addActionListener(this::btnSignoutActionPerformed);

        lblTitle1.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        lblTitle1.setText("JMMS_Hardware");
        lblTitle1.setPreferredSize(new java.awt.Dimension(250, 32));

        datetimePanel.setPreferredSize(new java.awt.Dimension(230, 125));

        lblDateTimeTitle.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblDateTimeTitle.setText("Date and Time:");

        lbldate.setText("date");

        clock.setText("time");

        javax.swing.GroupLayout datetimePanelLayout = new javax.swing.GroupLayout(datetimePanel);
        datetimePanel.setLayout(datetimePanelLayout);
        datetimePanelLayout.setHorizontalGroup(
            datetimePanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(datetimePanelLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(datetimePanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(lblClock)
                    .addComponent(lblDateTimeTitle, javax.swing.GroupLayout.PREFERRED_SIZE, 126, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(clock, javax.swing.GroupLayout.DEFAULT_SIZE, 202, Short.MAX_VALUE)
                    .addComponent(lbldate, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        datetimePanelLayout.setVerticalGroup(
            datetimePanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(datetimePanelLayout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(lblDateTimeTitle, javax.swing.GroupLayout.PREFERRED_SIZE, 16, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lbldate, javax.swing.GroupLayout.PREFERRED_SIZE, 22, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(clock, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(72, 72, 72)
                .addComponent(lblClock))
        );

        lblSignedinas.setText("Signed In As:");

        lblUsername.setText("name");

        btnadjustment.setText("STOCK ADJUSTMENT");
        btnadjustment.addActionListener(this::btnadjustmentActionPerformed);

        btngoodsreceiving.setText("GOODS RECEIVING");
        btngoodsreceiving.addActionListener(this::btngoodsreceivingActionPerformed);

        btnstockissuance.setText("STOCK ISSUANCE");
        btnstockissuance.addActionListener(this::btnstockissuanceActionPerformed);

        btnadjustment3.setText("STOCK TRANSFER");
        btnadjustment3.addActionListener(this::btnadjustment3ActionPerformed);

        lblSubtitle1.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lblSubtitle1.setText("Overview");

        lblSubtitle3.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lblSubtitle3.setText("Registry");

        tblmovements.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null}
            },
            new String [] {
                "Date", "Time", "StockMovement", "Product", "QTY", "Rack", "Employee"
            }
        ));
        jScrollPane1.setViewportView(tblmovements);

        lblSubtitle4.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lblSubtitle4.setText("Admins");

        lblSubtitle5.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lblSubtitle5.setText("Reports");

        lblSubtitle6.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lblSubtitle6.setText("Inventory");

        javax.swing.GroupLayout sidebarPanelLayout = new javax.swing.GroupLayout(sidebarPanel);
        sidebarPanel.setLayout(sidebarPanelLayout);
        sidebarPanelLayout.setHorizontalGroup(
            sidebarPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(sidebarPanelLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(sidebarPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblTitle1, javax.swing.GroupLayout.PREFERRED_SIZE, 281, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblSubtitle1)
                    .addComponent(lblSubtitle3)
                    .addGroup(sidebarPanelLayout.createSequentialGroup()
                        .addGroup(sidebarPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(sidebarPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                .addComponent(datetimePanel, javax.swing.GroupLayout.DEFAULT_SIZE, 220, Short.MAX_VALUE)
                                .addComponent(btnusers, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(btnadjustment3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(btnadjustment, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(btnledger, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(btnSUPPLIERS, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(btnPRODUCTS, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(btndashboard, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(btnstockissuance, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(btngoodsreceiving, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                            .addComponent(btnSignout, javax.swing.GroupLayout.PREFERRED_SIZE, 220, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(lblSignedinas, javax.swing.GroupLayout.PREFERRED_SIZE, 108, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(lblUsername, javax.swing.GroupLayout.PREFERRED_SIZE, 208, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(lblSubtitle4)
                            .addComponent(lblSubtitle5)
                            .addComponent(lblSubtitle6))
                        .addGap(18, 18, 18)
                        .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 601, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(0, 0, Short.MAX_VALUE))
        );
        sidebarPanelLayout.setVerticalGroup(
            sidebarPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(sidebarPanelLayout.createSequentialGroup()
                .addGap(5, 5, 5)
                .addComponent(lblTitle1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblSubtitle1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btndashboard, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblSubtitle3)
                .addGroup(sidebarPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(sidebarPanelLayout.createSequentialGroup()
                        .addGap(2, 2, 2)
                        .addComponent(btnPRODUCTS, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnSUPPLIERS, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(lblSubtitle6)
                        .addGap(4, 4, 4)
                        .addComponent(btngoodsreceiving, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnstockissuance, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnadjustment3, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnadjustment, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(lblSubtitle5)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnledger, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(lblSubtitle4)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnusers, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 50, Short.MAX_VALUE)
                        .addComponent(datetimePanel, javax.swing.GroupLayout.PREFERRED_SIZE, 99, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(lblSignedinas)
                        .addGap(34, 34, 34)
                        .addComponent(lblUsername, javax.swing.GroupLayout.PREFERRED_SIZE, 18, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(24, 24, 24)
                        .addComponent(btnSignout)
                        .addContainerGap())
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, sidebarPanelLayout.createSequentialGroup()
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jScrollPane1)
                        .addGap(14, 14, 14))))
        );

        contentPanel.setPreferredSize(new java.awt.Dimension(1200, 750));

        lbllatestmovements.setFont(new java.awt.Font("Segoe UI Black", 2, 14)); // NOI18N

        javax.swing.GroupLayout needsrestockingpanelLayout = new javax.swing.GroupLayout(needsrestockingpanel);
        needsrestockingpanel.setLayout(needsrestockingpanelLayout);
        needsrestockingpanelLayout.setHorizontalGroup(
            needsrestockingpanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 434, Short.MAX_VALUE)
        );
        needsrestockingpanelLayout.setVerticalGroup(
            needsrestockingpanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 0, Short.MAX_VALUE)
        );

        lblforRestocking.setFont(new java.awt.Font("Segoe UI Black", 2, 14)); // NOI18N
        lblforRestocking.setText("for RESTOCKING");

        latestmovements.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null}
            },
            new String [] {
                "Date & Time", "Type", "Product", "QTY", "Reference", "Employee/User"
            }
        ));
        jScrollPane2.setViewportView(latestmovements);

        lblSubtitle2.setFont(new java.awt.Font("Segoe UI", 3, 18)); // NOI18N
        lblSubtitle2.setText("Latest Movements");

        jTable1.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Product", "Supplier", "Onhand", "Status"
            }
        ));
        tblrestocking.setViewportView(jTable1);

        btnStockOut.setBackground(new java.awt.Color(204, 0, 0));
        btnStockOut.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnStockOut.setForeground(new java.awt.Color(255, 255, 255));
        btnStockOut.setText("STOCK OUT / Stock Issuance");
        btnStockOut.setBorderPainted(false);
        btnStockOut.setFocusPainted(false);
        btnStockOut.addActionListener(this::btnStockOutActionPerformed);

        btnStockIn1.setBackground(new java.awt.Color(51, 204, 255));
        btnStockIn1.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnStockIn1.setForeground(new java.awt.Color(255, 255, 255));
        btnStockIn1.setText("STOCK IN/Good Receiving");
        btnStockIn1.setBorderPainted(false);
        btnStockIn1.setFocusPainted(false);
        btnStockIn1.addActionListener(this::btnStockIn1ActionPerformed);

        lblTitle.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        lblTitle.setText("DASHBOARD ");

        lblSubtitle.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lblSubtitle.setText("Welcome to JMMS_Hardware");

        lblUsers.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblUsers.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        lblUsers.setText("Admin | ADM-404");

        javax.swing.GroupLayout dashboardLayout = new javax.swing.GroupLayout(dashboard);
        dashboard.setLayout(dashboardLayout);
        dashboardLayout.setHorizontalGroup(
            dashboardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(dashboardLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(dashboardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(dashboardLayout.createSequentialGroup()
                        .addComponent(btnStockIn1, javax.swing.GroupLayout.PREFERRED_SIZE, 228, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnStockOut, javax.swing.GroupLayout.PREFERRED_SIZE, 243, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(lblSubtitle2)
                    .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 777, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(dashboardLayout.createSequentialGroup()
                        .addComponent(lblTitle)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(lblSubtitle)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(lblUsers)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(dashboardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(dashboardLayout.createSequentialGroup()
                        .addGroup(dashboardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(dashboardLayout.createSequentialGroup()
                                .addGap(448, 448, 448)
                                .addComponent(lbllatestmovements, javax.swing.GroupLayout.PREFERRED_SIZE, 182, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addComponent(tblrestocking, javax.swing.GroupLayout.PREFERRED_SIZE, 385, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(needsrestockingpanel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(lblforRestocking, javax.swing.GroupLayout.PREFERRED_SIZE, 309, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        dashboardLayout.setVerticalGroup(
            dashboardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(dashboardLayout.createSequentialGroup()
                .addGroup(dashboardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(dashboardLayout.createSequentialGroup()
                        .addGap(106, 106, 106)
                        .addComponent(lbllatestmovements)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(needsrestockingpanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(dashboardLayout.createSequentialGroup()
                        .addContainerGap()
                        .addGroup(dashboardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(lblTitle)
                            .addComponent(lblSubtitle)
                            .addComponent(lblUsers))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(dashboardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(btnStockIn1, javax.swing.GroupLayout.PREFERRED_SIZE, 50, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(btnStockOut, javax.swing.GroupLayout.PREFERRED_SIZE, 50, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(18, 18, 18)
                        .addGroup(dashboardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(dashboardLayout.createSequentialGroup()
                                .addComponent(lblSubtitle2)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED))
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, dashboardLayout.createSequentialGroup()
                                .addComponent(lblforRestocking)
                                .addGap(4, 4, 4)))
                        .addGroup(dashboardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jScrollPane2)
                            .addComponent(tblrestocking))))
                .addContainerGap())
        );

        javax.swing.GroupLayout panelContentLayout = new javax.swing.GroupLayout(panelContent);
        panelContent.setLayout(panelContentLayout);
        panelContentLayout.setHorizontalGroup(
            panelContentLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelContentLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(dashboard, javax.swing.GroupLayout.PREFERRED_SIZE, 1175, Short.MAX_VALUE)
                .addContainerGap())
        );
        panelContentLayout.setVerticalGroup(
            panelContentLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelContentLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(dashboard, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );

        javax.swing.GroupLayout contentPanelLayout = new javax.swing.GroupLayout(contentPanel);
        contentPanel.setLayout(contentPanelLayout);
        contentPanelLayout.setHorizontalGroup(
            contentPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(contentPanelLayout.createSequentialGroup()
                .addComponent(panelContent, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 57, Short.MAX_VALUE))
        );
        contentPanelLayout.setVerticalGroup(
            contentPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(contentPanelLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(panelContent, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(sidebarPanel, javax.swing.GroupLayout.PREFERRED_SIZE, 230, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(contentPanel, javax.swing.GroupLayout.PREFERRED_SIZE, 1244, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(639, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(sidebarPanel, javax.swing.GroupLayout.DEFAULT_SIZE, 820, Short.MAX_VALUE)
                .addContainerGap())
            .addComponent(contentPanel, javax.swing.GroupLayout.DEFAULT_SIZE, 826, Short.MAX_VALUE)
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void wireNavigationButtons() {
        btndashboard.addActionListener(e -> {
            loadRestockingData();
            loadLatestMovements();
        });
        btnPRODUCTS.addActionListener(e -> new InventoryManagerDialog(this, currentEmployeeId).setVisible(true));
        btnstockin.addActionListener(e -> openStockMovement("IN"));
        btnstockout.addActionListener(e -> openStockMovement("OUT"));
        btnusers.addActionListener(e -> new UserManagerDialog(this).setVisible(true));
        btnSUPPLIERS.addActionListener(e -> showRackMap());
        btnledger.addActionListener(e -> showLedger());
    }

    private void openStockMovement(String type) {
        StockMovementDialog dialog = new StockMovementDialog(this, type, currentEmployeeId);
        dialog.setVisible(true);
        loadRestockingData();
        loadLatestMovements();
    }

     private void showTableDialog(String title, javax.swing.JTable table) {
        table.setRowHeight(26);
        table.setFont(table.getFont().deriveFont(14f));
        table.getTableHeader().setFont(table.getTableHeader().getFont().deriveFont(java.awt.Font.BOLD, 14f));
        table.setFillsViewportHeight(true);
        table.setAutoResizeMode(javax.swing.JTable.AUTO_RESIZE_ALL_COLUMNS);

        // Size each column to fit its content
        for (int c = 0; c < table.getColumnCount(); c++) {
            javax.swing.table.TableColumn col = table.getColumnModel().getColumn(c);
            int max = table.getTableHeader().getDefaultRenderer()
                    .getTableCellRendererComponent(table, col.getHeaderValue(), false, false, 0, c).getPreferredSize().width;
            for (int r = 0; r < table.getRowCount(); r++) {
                max = Math.max(max, table.getCellRenderer(r, c)
                        .getTableCellRendererComponent(table, table.getValueAt(r, c), false, false, r, c).getPreferredSize().width);
            }
            col.setPreferredWidth(max + 30);
        }

        java.awt.Dimension screen = java.awt.Toolkit.getDefaultToolkit().getScreenSize();
        javax.swing.JDialog dialog = new javax.swing.JDialog(this, title, true);
        dialog.setLayout(new java.awt.BorderLayout());
        dialog.add(new javax.swing.JScrollPane(table), java.awt.BorderLayout.CENTER);
        javax.swing.JButton ok = new javax.swing.JButton("OK");
        ok.addActionListener(e -> dialog.dispose());
        javax.swing.JPanel south = new javax.swing.JPanel();
        south.add(ok);
        dialog.add(south, java.awt.BorderLayout.SOUTH);
        dialog.setSize((int) (screen.width * 0.8), (int) (screen.height * 0.7));
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }
    
    private void showRackMap() {
        try {
            java.util.List<Object[]> inventoryRows = new InventoryDAO().findAll();
            DefaultTableModel model = new DefaultTableModel(
                    new Object[]{"Inventory ID", "Product ID", "Product", "Rack", "Quantity", "Updated At"}, 0) {
                @Override public boolean isCellEditable(int row, int column) { return false; }
            };
            for (Object[] row : inventoryRows) model.addRow(row);
            
            JTable table = new JTable(model);
            table.setAutoCreateRowSorter(true);
            showTableDialog("Stock by Rack", table);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Rack Map Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showLedger() {
        try {
            Object[][] rows = new StockMovementDAO().findLatest(200);
            DefaultTableModel model = new DefaultTableModel(
                    new Object[]{"Date", "Time", "Movement", "Product", "Quantity", "Rack", "Employee"}, 0) {
                @Override public boolean isCellEditable(int row, int column) { return false; }
            };
            for (Object[] row : rows) model.addRow(row);
            JTable table = new JTable(model);
            table.setAutoCreateRowSorter(true);
            showTableDialog("Stock Movement Ledger", table);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Ledger Error", JOptionPane.ERROR_MESSAGE);
        }
    }

       
    private void btnSignoutActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSignoutActionPerformed
        if (clockTimer != null) {
        clockTimer.stop();
    }
    LoginFrame login = new LoginFrame();
    login.setLocationRelativeTo(null);
    login.setVisible(true);
    this.dispose();
    }//GEN-LAST:event_btnSignoutActionPerformed

    private void btnusersActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnusersActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_btnusersActionPerformed

    private void btnledgerActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnledgerActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_btnledgerActionPerformed

    // Entry point for Stock Adjustment: new StockAdjustmentFrame(fullName, role, employeeId).setVisible(true)
    private void btnadjustmentActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnadjustmentActionPerformed
        StockAdjustmentFrame frame = new StockAdjustmentFrame(fullName, role, currentEmployeeId);
        frame.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                loadRestockingData();
                loadLatestMovements();
            }
        });
        frame.setVisible(true);
    }//GEN-LAST:event_btnadjustmentActionPerformed

    private void btngoodsreceivingActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btngoodsreceivingActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_btngoodsreceivingActionPerformed

    private void btnstockissuanceActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnstockissuanceActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_btnstockissuanceActionPerformed

    private void btnadjustment3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnadjustment3ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_btnadjustment3ActionPerformed

    private void btnSUPPLIERSActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSUPPLIERSActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_btnSUPPLIERSActionPerformed

    private void btnStockOutActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnStockOutActionPerformed
        openStockMovement("OUT");
    }//GEN-LAST:event_btnStockOutActionPerformed

    private void btnStockIn1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnStockIn1ActionPerformed
        openStockMovement("IN");
    }//GEN-LAST:event_btnStockIn1ActionPerformed

    public static void main(String args[]) {
        java.awt.EventQueue.invokeLater(() -> { new LoginFrame().setVisible(true); });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnPRODUCTS;
    private javax.swing.JButton btnSUPPLIERS;
    private javax.swing.JButton btnSignout;
    private javax.swing.JButton btnStockIn1;
    private javax.swing.JButton btnStockOut;
    private javax.swing.JButton btnadjustment;
    private javax.swing.JButton btnadjustment3;
    private javax.swing.JButton btndashboard;
    private javax.swing.JButton btngoodsreceiving;
    private javax.swing.JButton btnledger;
    private javax.swing.JButton btnstockissuance;
    private javax.swing.JButton btnusers;
    private javax.swing.JLabel clock;
    private javax.swing.JPanel contentPanel;
    private javax.swing.JPanel dashboard;
    private javax.swing.JPanel datetimePanel;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JTable jTable1;
    private javax.swing.JTable latestmovements;
    private javax.swing.JLabel lblClock;
    private javax.swing.JLabel lblDateTimeTitle;
    private javax.swing.JLabel lblSignedinas;
    private javax.swing.JLabel lblSubtitle;
    private javax.swing.JLabel lblSubtitle1;
    private javax.swing.JLabel lblSubtitle2;
    private javax.swing.JLabel lblSubtitle3;
    private javax.swing.JLabel lblSubtitle4;
    private javax.swing.JLabel lblSubtitle5;
    private javax.swing.JLabel lblSubtitle6;
    private javax.swing.JLabel lblTitle;
    private javax.swing.JLabel lblTitle1;
    private javax.swing.JLabel lblUsername;
    private javax.swing.JLabel lblUsers;
    private javax.swing.JLabel lbldate;
    private javax.swing.JLabel lblforRestocking;
    private javax.swing.JLabel lbllatestmovements;
    private javax.swing.JPanel needsrestockingpanel;
    private javax.swing.JPanel panelContent;
    private javax.swing.JPanel sidebarPanel;
    private javax.swing.JTable tblmovements;
    private javax.swing.JScrollPane tblrestocking;
    // End of variables declaration//GEN-END:variables
}
