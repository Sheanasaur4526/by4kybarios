/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package com.mycompany.myostockmanagement.gui;
import com.mycompany.myostockmanagement.db.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import javax.swing.JOptionPane;
import javax.swing.JTable;
import javax.swing.JScrollPane;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 *
 * @author acer
 */
public class CreateStockTransfer extends javax.swing.JFrame {
    
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(CreateStockTransfer.class.getName());

    /**
     * Creates new form CreateStockTransfer
     */
private StockTransfer stockTransferWindow;
public CreateStockTransfer(StockTransfer window,String transferNo) {
    initComponents();

    this.stockTransferWindow = window;

        setupTransferProductTable();

    if (transferNo == null) {
        generateTransferNo();
        setTransferDate();
    } else {
        txtTransferNo.setText(transferNo);
        loadDraftDetails(transferNo);
    }
    

    txtTransferNo.setEditable(false);
    txtTransferNo.setFocusable(false);

    GrandTotal.setText("₱ 0.00");
      
}
public CreateStockTransfer() {
    this(null, null);
}
private void loadDraftDetails(String transferNo) {

    String sql =
        "SELECT st.transfer_no, st.transfer_date, st.requested_by, st.remarks, " +
        "ws.warehouse_name AS source_warehouse, " +
        "wd.warehouse_name AS destination_warehouse " +
        "FROM stock_transfers st " +
        "JOIN warehouses ws ON st.source_warehouse_id = ws.warehouse_id " +
        "JOIN warehouses wd ON st.destination_warehouse_id = wd.warehouse_id " +
        "WHERE st.transfer_no = ? AND st.status = 'DRAFT'";

    String itemSQL =
        "SELECT p.product_id, p.product_code, p.product_name, " +
        "p.quantity AS available_stock, sti.quantity, " +
        "sti.unit_cost, sti.subtotal " +
        "FROM stock_transfer_items sti " +
        "JOIN products p ON sti.product_id = p.product_id " +
        "JOIN stock_transfers st ON sti.transfer_id = st.transfer_id " +
        "WHERE st.transfer_no = ? AND st.status = 'DRAFT'";

    try (Connection conn = DBConnection.getConnection();
         PreparedStatement pst = conn.prepareStatement(sql)) {

        pst.setString(1, transferNo);

        try (ResultSet rs = pst.executeQuery()) {

            if (rs.next()) {

                cmbSourceWarehouse.setSelectedItem(
                    rs.getString("source_warehouse"));

                cmbDestinationWarehouse.setSelectedItem(
                    rs.getString("destination_warehouse"));

                txtRequestedBy.setText(
                    rs.getString("requested_by"));

                txtRemarks.setText(
                    rs.getString("remarks"));

                dateTransfer.setText(
                    rs.getTimestamp("transfer_date").toString());

            } else {
                JOptionPane.showMessageDialog(this,
                    "Draft not found: " + transferNo);
                return;
            }
        }

        DefaultTableModel model =
            (DefaultTableModel) tblTransferProducts.getModel();

        model.setRowCount(0);

        try (PreparedStatement itemPst =
                conn.prepareStatement(itemSQL)) {

            itemPst.setString(1, transferNo);

            try (ResultSet rs = itemPst.executeQuery()) {

                while (rs.next()) {

                    model.addRow(new Object[]{
                        rs.getInt("product_id"),
                        rs.getString("product_code"),
                        rs.getString("product_name"),
                        rs.getInt("available_stock"),
                        rs.getInt("quantity"),
                        rs.getBigDecimal("unit_cost"),
                        rs.getBigDecimal("subtotal")
                    });
                }
            }
        }

        calculateGrandTotal();

    } catch (SQLException e) {

        JOptionPane.showMessageDialog(this,
            "Error loading draft details: " + e.getMessage(),
            "Database Error",
            JOptionPane.ERROR_MESSAGE);
    }
}
    
    private void setupTransferProductTable() {

    DefaultTableModel model = new DefaultTableModel(
        new Object[]{
            "Product ID",
            "Product Code",
            "Product Name",
            "Available Stock",
            "Transfer Quantity",
            "Unit Cost",
            "Total Cost"
        }, 0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    tblTransferProducts.setModel(model);

    // Hide Product ID column
    tblTransferProducts.removeColumn(
        tblTransferProducts.getColumnModel().getColumn(0)
    );
}
    
  
private void calculateGrandTotal() {
    DefaultTableModel model =
            (DefaultTableModel) tblTransferProducts.getModel();

    BigDecimal grandTotal = BigDecimal.ZERO;

    for (int i = 0; i < model.getRowCount(); i++) {
        Object value = model.getValueAt(i, 6);

        if (value != null && !value.toString().trim().isEmpty()) {
            grandTotal = grandTotal.add(
                    new BigDecimal(value.toString())
            );
        }
    }

    GrandTotal.setText("₱ " +
            grandTotal.setScale(2, RoundingMode.HALF_UP).toPlainString());
}
private void generateTransferNo() {

    String sql =
        "SELECT MAX(CAST(SUBSTRING(transfer_no, 5) AS UNSIGNED)) " +
        "AS last_number FROM stock_transfers";

    try (Connection conn = DBConnection.getConnection();
         PreparedStatement pst = conn.prepareStatement(sql);
         ResultSet rs = pst.executeQuery()) {

        int nextNumber = 1;

        if (rs.next()) {
            nextNumber = rs.getInt("last_number") + 1;
        }

        txtTransferNo.setText(
            String.format("TRF-%03d", nextNumber)
        );

    } catch (SQLException e) {
        JOptionPane.showMessageDialog(this,
            "Error generating transfer number: " + e.getMessage());
    }
}
    private void setTransferDate() {
    java.text.SimpleDateFormat sdf =
        new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

    dateTransfer.setText(sdf.format(new java.util.Date()));
    dateTransfer.setEditable(false);
    dateTransfer.setFocusable(false);
}
    private int getWarehouseId(Connection conn, String warehouseName)
        throws SQLException {

    String sql = "SELECT warehouse_id FROM warehouses WHERE warehouse_name = ?";

    try (PreparedStatement pst = conn.prepareStatement(sql)) {
        pst.setString(1, warehouseName);

        try (ResultSet rs = pst.executeQuery()) {
            if (rs.next()) {
                return rs.getInt("warehouse_id");
            }
        }
    }

    throw new SQLException("Warehouse not found: " + warehouseName);
}

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel2 = new javax.swing.JPanel();
        jLabel7 = new javax.swing.JLabel();
        jLabel8 = new javax.swing.JLabel();
        jLabel9 = new javax.swing.JLabel();
        jLabel10 = new javax.swing.JLabel();
        jLabel11 = new javax.swing.JLabel();
        jSeparator2 = new javax.swing.JSeparator();
        jButton7 = new javax.swing.JButton();
        jPanel3 = new javax.swing.JPanel();
        jLabel12 = new javax.swing.JLabel();
        txtTransferNo = new javax.swing.JTextField();
        jLabel13 = new javax.swing.JLabel();
        dateTransfer = new javax.swing.JTextField();
        jLabel14 = new javax.swing.JLabel();
        cmbSourceWarehouse = new javax.swing.JComboBox<>();
        jLabel15 = new javax.swing.JLabel();
        cmbDestinationWarehouse = new javax.swing.JComboBox<>();
        jLabel16 = new javax.swing.JLabel();
        jLabel17 = new javax.swing.JLabel();
        txtRequestedBy = new javax.swing.JTextField();
        txtRemarks = new javax.swing.JTextField();
        jLabel18 = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblTransferProducts = new javax.swing.JTable();
        jButton9 = new javax.swing.JButton();
        jLabel19 = new javax.swing.JLabel();
        GrandTotal = new javax.swing.JLabel();
        SaveDraft = new javax.swing.JButton();
        Save = new javax.swing.JButton();
        Remove = new javax.swing.JButton();
        sidebarPanel = new javax.swing.JPanel();
        btndashboard = new javax.swing.JButton();
        btnPRODUCTS1 = new javax.swing.JButton();
        btnSUPPLIERS1 = new javax.swing.JButton();
        btnREPORTS1 = new javax.swing.JButton();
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
        btnstockdjustment = new javax.swing.JButton();
        btngoodsreceiving = new javax.swing.JButton();
        btnstockissuance = new javax.swing.JButton();
        btnastocktransfer = new javax.swing.JButton();
        lblSubtitle1 = new javax.swing.JLabel();
        lblSubtitle3 = new javax.swing.JLabel();
        jScrollPane8 = new javax.swing.JScrollPane();
        tblmovements = new javax.swing.JTable();
        lblSubtitle4 = new javax.swing.JLabel();
        lblSubtitle5 = new javax.swing.JLabel();
        lblSubtitle6 = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jLabel7.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel7.setText("NEW TRANSFER");

        jLabel8.setFont(new java.awt.Font("Segoe UI", 0, 8)); // NOI18N
        jLabel8.setForeground(new java.awt.Color(102, 102, 102));
        jLabel8.setText("Correct the system quality when a physical count differs, or when stock must be written off for a documented reason.");

        jLabel9.setFont(new java.awt.Font("Segoe UI", 0, 10)); // NOI18N
        jLabel9.setForeground(new java.awt.Color(102, 102, 102));
        jLabel9.setText("Transactions ");

        jLabel10.setFont(new java.awt.Font("Segoe UI", 0, 10)); // NOI18N
        jLabel10.setText("/");

        jLabel11.setFont(new java.awt.Font("Segoe UI", 1, 10)); // NOI18N
        jLabel11.setText("Stock Transfer");

        jButton7.setText("Back");
        jButton7.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton7ActionPerformed(evt);
            }
        });

        jLabel12.setText("Transfer No.");

        txtTransferNo.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtTransferNoActionPerformed(evt);
            }
        });

        jLabel13.setText("Transfer Date.");

        dateTransfer.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                dateTransferActionPerformed(evt);
            }
        });

        jLabel14.setText("Source");

        cmbSourceWarehouse.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Main Warehouse", "Branch Warehouse 1", "Branch Warehouse 2" }));

        jLabel15.setText("Destination");

        cmbDestinationWarehouse.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Main Warehouse", "Branch Warehouse 1", "Branch Warehouse 2" }));

        jLabel16.setText("Requested By");

        jLabel17.setText("Remarks");

        txtRequestedBy.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtRequestedByActionPerformed(evt);
            }
        });

        txtRemarks.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtRemarksActionPerformed(evt);
            }
        });

        jLabel18.setText("Products");

        tblTransferProducts.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null}
            },
            new String [] {
                "Product Code", "Product Name", "Quantity", "Unit cost", "Total Cost"
            }
        ));
        tblTransferProducts.setPreferredSize(new java.awt.Dimension(300, 50));
        jScrollPane1.setViewportView(tblTransferProducts);

        jButton9.setText("+ Add Product");
        jButton9.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton9ActionPerformed(evt);
            }
        });

        jLabel19.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel19.setText("Grand Total");

        GrandTotal.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        GrandTotal.setForeground(new java.awt.Color(0, 153, 0));

        SaveDraft.setBackground(new java.awt.Color(255, 0, 0));
        SaveDraft.setText("Save Draft");
        SaveDraft.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                SaveDraftActionPerformed(evt);
            }
        });

        Save.setBackground(new java.awt.Color(51, 255, 0));
        Save.setText("Save");
        Save.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                SaveActionPerformed(evt);
            }
        });

        Remove.setText("Remove Product");
        Remove.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                RemoveActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel12)
                            .addComponent(txtTransferNo, javax.swing.GroupLayout.PREFERRED_SIZE, 250, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel14)
                            .addComponent(cmbSourceWarehouse, javax.swing.GroupLayout.PREFERRED_SIZE, 250, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel16)
                            .addComponent(txtRequestedBy, javax.swing.GroupLayout.PREFERRED_SIZE, 250, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel3Layout.createSequentialGroup()
                                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jLabel15)
                                    .addComponent(dateTransfer, javax.swing.GroupLayout.PREFERRED_SIZE, 250, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(jLabel13))
                                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                            .addGroup(jPanel3Layout.createSequentialGroup()
                                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(txtRemarks, javax.swing.GroupLayout.PREFERRED_SIZE, 250, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(jLabel17)
                                    .addComponent(cmbDestinationWarehouse, javax.swing.GroupLayout.PREFERRED_SIZE, 250, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addGap(0, 0, Short.MAX_VALUE))))
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addComponent(jLabel18)
                        .addGap(0, 0, Short.MAX_VALUE))
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addComponent(jScrollPane1)
                        .addContainerGap())
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel3Layout.createSequentialGroup()
                        .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel3Layout.createSequentialGroup()
                                .addComponent(jLabel19)
                                .addGap(0, 0, Short.MAX_VALUE))
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel3Layout.createSequentialGroup()
                                .addGap(0, 0, Short.MAX_VALUE)
                                .addComponent(Remove)))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel3Layout.createSequentialGroup()
                                .addGap(6, 6, 6)
                                .addComponent(GrandTotal))
                            .addComponent(jButton9)))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel3Layout.createSequentialGroup()
                        .addGap(0, 0, Short.MAX_VALUE)
                        .addComponent(SaveDraft)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(Save)
                        .addGap(15, 15, 15))))
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel12)
                    .addComponent(jLabel13))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtTransferNo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(dateTransfer, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel14)
                    .addComponent(jLabel15))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(cmbSourceWarehouse, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cmbDestinationWarehouse, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel16)
                    .addComponent(jLabel17))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtRequestedBy, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtRemarks, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel18)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 9, Short.MAX_VALUE)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 125, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jButton9)
                    .addComponent(Remove))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel19)
                    .addComponent(GrandTotal))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(SaveDraft)
                    .addComponent(Save))
                .addGap(129, 129, 129))
        );

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jSeparator2, javax.swing.GroupLayout.PREFERRED_SIZE, 678, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(182, Short.MAX_VALUE))
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel2Layout.createSequentialGroup()
                                .addGap(30, 30, 30)
                                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                    .addComponent(jLabel8, javax.swing.GroupLayout.PREFERRED_SIZE, 629, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addGroup(jPanel2Layout.createSequentialGroup()
                                        .addComponent(jLabel7)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                        .addComponent(jButton7))))
                            .addGroup(jPanel2Layout.createSequentialGroup()
                                .addGap(17, 17, 17)
                                .addComponent(jLabel9)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(jLabel10)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(jLabel11)))
                        .addGap(0, 0, Short.MAX_VALUE))
                    .addComponent(jPanel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap())
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(19, 19, 19)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel9)
                    .addComponent(jLabel10)
                    .addComponent(jLabel11))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jSeparator2, javax.swing.GroupLayout.PREFERRED_SIZE, 10, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(10, 10, 10)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel7)
                    .addComponent(jButton7))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel8)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(64, Short.MAX_VALUE))
        );

        sidebarPanel.setBackground(new java.awt.Color(51, 153, 255));
        sidebarPanel.setMinimumSize(new java.awt.Dimension(250, 0));

        btndashboard.setText("DASHBOARD");
        btndashboard.setFocusPainted(false);
        btndashboard.setMargin(new java.awt.Insets(5, 12, 5, 5));
        btndashboard.setPreferredSize(new java.awt.Dimension(220, 40));

        btnPRODUCTS1.setText("PRODUCTS");

        btnSUPPLIERS1.setText("SUPPLIERS");
        btnSUPPLIERS1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSUPPLIERS1ActionPerformed(evt);
            }
        });

        btnREPORTS1.setText("REPORTS");
        btnREPORTS1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnREPORTS1ActionPerformed(evt);
            }
        });

        btnusers.setText("USERS");
        btnusers.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnusersActionPerformed(evt);
            }
        });

        btnSignout.setText("SIGN OUT");
        btnSignout.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSignoutActionPerformed(evt);
            }
        });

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

        btnstockdjustment.setText("STOCK ADJUSTMENT");
        btnstockdjustment.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnstockdjustmentActionPerformed(evt);
            }
        });

        btngoodsreceiving.setText("GOODS RECEIVING");
        btngoodsreceiving.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btngoodsreceivingActionPerformed(evt);
            }
        });

        btnstockissuance.setText("STOCK ISSUANCE");
        btnstockissuance.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnstockissuanceActionPerformed(evt);
            }
        });

        btnastocktransfer.setText("STOCK TRANSFER");
        btnastocktransfer.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnastocktransferActionPerformed(evt);
            }
        });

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
        jScrollPane8.setViewportView(tblmovements);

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
                                .addComponent(btnastocktransfer, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(btnstockdjustment, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(btnREPORTS1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(btnSUPPLIERS1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(btnPRODUCTS1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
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
                        .addComponent(jScrollPane8, javax.swing.GroupLayout.PREFERRED_SIZE, 601, javax.swing.GroupLayout.PREFERRED_SIZE)))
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
                        .addComponent(btnPRODUCTS1, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnSUPPLIERS1, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(lblSubtitle6)
                        .addGap(4, 4, 4)
                        .addComponent(btngoodsreceiving, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnstockissuance, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnastocktransfer, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnstockdjustment, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(lblSubtitle5)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnREPORTS1, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(lblSubtitle4)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnusers, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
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
                        .addComponent(jScrollPane8)
                        .addGap(14, 14, 14))))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(sidebarPanel, javax.swing.GroupLayout.PREFERRED_SIZE, 230, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addGap(0, 0, Short.MAX_VALUE)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(sidebarPanel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void txtTransferNoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtTransferNoActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtTransferNoActionPerformed

    private void dateTransferActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_dateTransferActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_dateTransferActionPerformed

    private void txtRequestedByActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtRequestedByActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtRequestedByActionPerformed

    private void txtRemarksActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtRemarksActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtRemarksActionPerformed

    private void SaveActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_SaveActionPerformed
    
        String transferNo = txtTransferNo.getText().trim();
        System.out.println("Transfer No: " + transferNo);

if (transferNo.isEmpty()) {
    JOptionPane.showMessageDialog(this,
        "Transfer number is missing.");
    return;
}

if (tblTransferProducts.getRowCount() == 0) {
    JOptionPane.showMessageDialog(this,
        "Please add at least one product.");
    return;
}

int confirm = JOptionPane.showConfirmDialog(this,
    "Are you sure you want to submit this stock transfer?",
    "Confirm Transfer",
    JOptionPane.YES_NO_OPTION);

if (confirm != JOptionPane.YES_OPTION) {
    return;
}

String sql =
    "UPDATE stock_transfers SET status = 'PENDING' " +
    "WHERE transfer_no = ? AND status = 'DRAFT'";

try (Connection conn = DBConnection.getConnection();
     PreparedStatement pst = conn.prepareStatement(sql)) {

    pst.setString(1, transferNo);

    int updated = pst.executeUpdate();

    if (updated > 0) {

        JOptionPane.showMessageDialog(this,
            "Stock transfer submitted successfully!\n" +
            "Transfer No: " + transferNo +
            "\nStatus: PENDING");

        // Refresh both tables
        if (stockTransferWindow != null) {
            stockTransferWindow.loadDraftTransfers();
            stockTransferWindow.loadStockTransfers();
        }

        this.dispose();

    } else {

        JOptionPane.showMessageDialog(this,
            "Draft not found or it has already been submitted.",
            "Submission Error",
            JOptionPane.WARNING_MESSAGE);
    }

} catch (SQLException e) {

    JOptionPane.showMessageDialog(this,
        "Error submitting transfer: " + e.getMessage(),
        "Database Error",
        JOptionPane.ERROR_MESSAGE);
}
    }//GEN-LAST:event_SaveActionPerformed

    private void SaveDraftActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_SaveDraftActionPerformed
    
    if (cmbSourceWarehouse.getSelectedItem() == null ||
        cmbDestinationWarehouse.getSelectedItem() == null) {

        JOptionPane.showMessageDialog(this,
            "Please select the source and destination warehouses.");
        return;
    }

    String source = cmbSourceWarehouse.getSelectedItem().toString();
    String destination = cmbDestinationWarehouse.getSelectedItem().toString();

    if (source.equals(destination)) {
        JOptionPane.showMessageDialog(this,
            "Source and destination warehouses cannot be the same.");
        return;
    }

    if (tblTransferProducts.getRowCount() == 0) {
        JOptionPane.showMessageDialog(this,
            "Please add at least one product.");
        return;
    }

    String transferNo = txtTransferNo.getText();
    String requestedBy = txtRequestedBy.getText().trim();
    String remarks = txtRemarks.getText().trim();

    if (requestedBy.isEmpty()) {
        JOptionPane.showMessageDialog(this,
            "Please enter the requester.");
        return;
    }

    Connection conn = null;

    try {
        conn = DBConnection.getConnection();
        conn.setAutoCommit(false);

        int sourceId = getWarehouseId(conn,
    cmbSourceWarehouse.getSelectedItem().toString());

int destinationId = getWarehouseId(conn,
    cmbDestinationWarehouse.getSelectedItem().toString());  

        // Calculate number of products
        int totalProducts = tblTransferProducts.getRowCount();

        // Insert transfer header
        String headerSQL =
            "INSERT INTO stock_transfers " +
            "(transfer_no, source_warehouse_id, destination_warehouse_id, " +
            "transfer_date, requested_by, status, remarks, total_products) " +
            "VALUES (?, ?, ?, ?, ?, 'DRAFT', ?, ?)";

        int transferId;

        try (PreparedStatement pst = conn.prepareStatement(
                headerSQL, PreparedStatement.RETURN_GENERATED_KEYS)) {

            pst.setString(1, transferNo);
            pst.setInt(2, sourceId);
            pst.setInt(3, destinationId);
            pst.setTimestamp(4,
                java.sql.Timestamp.valueOf(dateTransfer.getText()));
            pst.setString(5, requestedBy);
            pst.setString(6, remarks);
            pst.setInt(7, totalProducts);

            pst.executeUpdate();

            try (ResultSet rs = pst.getGeneratedKeys()) {
                if (!rs.next()) {
                    throw new SQLException("Failed to generate transfer ID.");
                }

                transferId = rs.getInt(1);
            }
        }

        // Insert transfer products
String itemSQL =
    "INSERT INTO stock_transfer_items " +
    "(transfer_id, product_id, quantity, received_quantity, " +
    "unit_cost, subtotal) VALUES (?, ?, ?, 0, ?, ?)";

String stockSQL =
    "SELECT quantity FROM products WHERE product_id = ?";

DefaultTableModel model =
    (DefaultTableModel) tblTransferProducts.getModel();

try (PreparedStatement pst = conn.prepareStatement(itemSQL);
     PreparedStatement stockPst = conn.prepareStatement(stockSQL)) {

    for (int i = 0; i < model.getRowCount(); i++) {

        // Read directly from the table MODEL, not the visible JTable
        int productId = Integer.parseInt(
            model.getValueAt(i, 0).toString()
        );

        int quantity = Integer.parseInt(
            model.getValueAt(i, 4).toString()
        );

        java.math.BigDecimal unitCost =
            new java.math.BigDecimal(
                model.getValueAt(i, 5).toString()
            );

        java.math.BigDecimal subtotal =
            new java.math.BigDecimal(
                model.getValueAt(i, 6).toString()
            );

        // Validate stock
        stockPst.setInt(1, productId);

        try (ResultSet stockRS = stockPst.executeQuery()) {

            if (!stockRS.next()) {
                throw new SQLException(
                    "Product not found: " + productId
                );
            }

            int availableStock = stockRS.getInt("quantity");

            if (quantity <= 0 || quantity > availableStock) {
                throw new SQLException(
                    "Insufficient stock. Available: " + availableStock
                );
            }
        }

        pst.setInt(1, transferId);
        pst.setInt(2, productId);
        pst.setInt(3, quantity);
        pst.setBigDecimal(4, unitCost);
        pst.setBigDecimal(5, subtotal);

        pst.addBatch();
    }

    pst.executeBatch();

}

      conn.commit();

JOptionPane.showMessageDialog(this,
    "Transfer draft saved successfully!\nTransfer No: " + transferNo);

// Refresh the Draft Transfers table in StockTransfer
if (stockTransferWindow != null) {
    stockTransferWindow.loadDraftTransfers();
}

this.dispose();

    } catch (Exception e) {

        try {
            if (conn != null) {
                conn.rollback();
            }
        } catch (SQLException rollbackError) {
            rollbackError.printStackTrace();
        }

        JOptionPane.showMessageDialog(this,
            "Error saving draft: " + e.getMessage(),
            "Save Error",
            JOptionPane.ERROR_MESSAGE);

    } finally {

        try {
            if (conn != null) {
                conn.setAutoCommit(true);
                conn.close();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    }//GEN-LAST:event_SaveDraftActionPerformed

    private void jButton9ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton9ActionPerformed
    
    String sql = "SELECT product_id, product_code, product_name, "
               + "quantity, unit_price "
               + "FROM products "
               + "WHERE quantity > 0 "
               + "ORDER BY product_name";

    try (
        Connection conn = DBConnection.getConnection();
        PreparedStatement pst = conn.prepareStatement(sql);
        ResultSet rs = pst.executeQuery()
    ) {

        DefaultTableModel productModel = new DefaultTableModel(
            new Object[]{
                "Product ID",
                "Product Code",
                "Product Name",
                "Available Stock",
                "Unit Cost"
            }, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        while (rs.next()) {

            productModel.addRow(new Object[]{
                rs.getInt("product_id"),
                rs.getString("product_code"),
                rs.getString("product_name"),
                rs.getInt("quantity"),
                rs.getBigDecimal("unit_price")
            });
        }

        if (productModel.getRowCount() == 0) {
            JOptionPane.showMessageDialog(
                this,
                "No available products in inventory."
            );
            return;
        }

        JTable productTable = new JTable(productModel);
        productTable.setSelectionMode(
            ListSelectionModel.SINGLE_SELECTION
        );

        // Hide Product ID column
        productTable.removeColumn(
            productTable.getColumnModel().getColumn(0)
        );

        JScrollPane scrollPane = new JScrollPane(productTable);
        scrollPane.setPreferredSize(new java.awt.Dimension(650, 250));

        int choice = JOptionPane.showConfirmDialog(
            this,
            scrollPane,
            "Select Product",
            JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.PLAIN_MESSAGE
        );

        if (choice != JOptionPane.OK_OPTION) {
            return;
        }

        int selectedRow = productTable.getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(
                this,
                "Please select a product."
            );
            return;
        }

        // Retrieve selected product information
        int modelRow = productTable.convertRowIndexToModel(selectedRow);

        int productId = (int) productModel.getValueAt(modelRow, 0);
        String productCode = productModel.getValueAt(modelRow, 1).toString();
        String productName = productModel.getValueAt(modelRow, 2).toString();
        int availableStock = (int) productModel.getValueAt(modelRow, 3);

        java.math.BigDecimal unitCost =
            (java.math.BigDecimal) productModel.getValueAt(modelRow, 4);

        // Ask user for transfer quantity
        String input = JOptionPane.showInputDialog(
            this,
            "Product: " + productName
            + "\nAvailable Stock: " + availableStock
            + "\n\nEnter transfer quantity:"
        );

        if (input == null) {
            return;
        }

        int transferQuantity;

        try {
            transferQuantity = Integer.parseInt(input.trim());

            if (transferQuantity <= 0) {
                JOptionPane.showMessageDialog(
                    this,
                    "Quantity must be greater than zero."
                );
                return;
            }

            if (transferQuantity > availableStock) {
                JOptionPane.showMessageDialog(
                    this,
                    "Insufficient stock!\n"
                    + "Available: " + availableStock
                    + "\nRequested: " + transferQuantity,
                    "Invalid Quantity",
                    JOptionPane.WARNING_MESSAGE
                );
                return;
            }

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(
                this,
                "Please enter a valid whole number."
            );
            return;
        }

        // Check if product already exists in transfer table
        DefaultTableModel transferModel =
            (DefaultTableModel) tblTransferProducts.getModel();

        for (int i = 0; i < transferModel.getRowCount(); i++) {

            int existingProductId =
                Integer.parseInt(transferModel.getValueAt(i, 0).toString());

            if (existingProductId == productId) {
                JOptionPane.showMessageDialog(
                    this,
                    "This product is already added to the transfer."
                );
                return;
            }
        }

        // Calculate total cost
        java.math.BigDecimal totalCost = unitCost.multiply(
            java.math.BigDecimal.valueOf(transferQuantity)
        );

        // Add selected product to transfer JTable
        transferModel.addRow(new Object[]{
            productId,
            productCode,
            productName,
            availableStock,
            transferQuantity,
            unitCost,
            totalCost
        });
        calculateGrandTotal();

        JOptionPane.showMessageDialog(
            this,
            "Product successfully added!"
        );

    } catch (SQLException ex) {

        JOptionPane.showMessageDialog(
            this,
            "Unable to retrieve products:\n" + ex.getMessage(),
            "Database Error",
            JOptionPane.ERROR_MESSAGE
        );

        ex.printStackTrace();
    }
    }//GEN-LAST:event_jButton9ActionPerformed

    private void RemoveActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_RemoveActionPerformed
       int selectedRow = tblTransferProducts.getSelectedRow();

    if (selectedRow == -1) {
        JOptionPane.showMessageDialog(this,
            "Please select a product to remove.");
        return;
    }

    DefaultTableModel model =
        (DefaultTableModel) tblTransferProducts.getModel();

    model.removeRow(selectedRow);

    calculateGrandTotal();
    }//GEN-LAST:event_RemoveActionPerformed

    private void jButton7ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton7ActionPerformed
    this.dispose();

    if (stockTransferWindow != null) {
        stockTransferWindow.setVisible(true);
        stockTransferWindow.loadDraftTransfers();
        stockTransferWindow.loadStockTransfers();
    }
    }//GEN-LAST:event_jButton7ActionPerformed

    private void btnSUPPLIERS1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSUPPLIERS1ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_btnSUPPLIERS1ActionPerformed

    private void btnREPORTS1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnREPORTS1ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_btnREPORTS1ActionPerformed

    private void btnusersActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnusersActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_btnusersActionPerformed

    private void btnSignoutActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSignoutActionPerformed

    }//GEN-LAST:event_btnSignoutActionPerformed

    private void btnstockdjustmentActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnstockdjustmentActionPerformed

    }//GEN-LAST:event_btnstockdjustmentActionPerformed

    private void btngoodsreceivingActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btngoodsreceivingActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_btngoodsreceivingActionPerformed

    private void btnstockissuanceActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnstockissuanceActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_btnstockissuanceActionPerformed

    private void btnastocktransferActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnastocktransferActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_btnastocktransferActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ex) {
            logger.log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
       java.awt.EventQueue.invokeLater(() -> new CreateStockTransfer().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel GrandTotal;
    private javax.swing.JButton Remove;
    private javax.swing.JButton Save;
    private javax.swing.JButton SaveDraft;
    private javax.swing.JButton btnPRODUCTS1;
    private javax.swing.JButton btnREPORTS1;
    private javax.swing.JButton btnSUPPLIERS1;
    private javax.swing.JButton btnSignout;
    private javax.swing.JButton btnastocktransfer;
    private javax.swing.JButton btndashboard;
    private javax.swing.JButton btngoodsreceiving;
    private javax.swing.JButton btnstockdjustment;
    private javax.swing.JButton btnstockissuance;
    private javax.swing.JButton btnusers;
    private javax.swing.JLabel clock;
    private javax.swing.JComboBox<String> cmbDestinationWarehouse;
    private javax.swing.JComboBox<String> cmbSourceWarehouse;
    private javax.swing.JTextField dateTransfer;
    private javax.swing.JPanel datetimePanel;
    private javax.swing.JButton jButton7;
    private javax.swing.JButton jButton9;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel14;
    private javax.swing.JLabel jLabel15;
    private javax.swing.JLabel jLabel16;
    private javax.swing.JLabel jLabel17;
    private javax.swing.JLabel jLabel18;
    private javax.swing.JLabel jLabel19;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane8;
    private javax.swing.JSeparator jSeparator2;
    private javax.swing.JLabel lblClock;
    private javax.swing.JLabel lblDateTimeTitle;
    private javax.swing.JLabel lblSignedinas;
    private javax.swing.JLabel lblSubtitle1;
    private javax.swing.JLabel lblSubtitle3;
    private javax.swing.JLabel lblSubtitle4;
    private javax.swing.JLabel lblSubtitle5;
    private javax.swing.JLabel lblSubtitle6;
    private javax.swing.JLabel lblTitle1;
    private javax.swing.JLabel lblUsername;
    private javax.swing.JLabel lbldate;
    private javax.swing.JPanel sidebarPanel;
    private javax.swing.JTable tblTransferProducts;
    private javax.swing.JTable tblmovements;
    private javax.swing.JTextField txtRemarks;
    private javax.swing.JTextField txtRequestedBy;
    private javax.swing.JTextField txtTransferNo;
    // End of variables declaration//GEN-END:variables
}
