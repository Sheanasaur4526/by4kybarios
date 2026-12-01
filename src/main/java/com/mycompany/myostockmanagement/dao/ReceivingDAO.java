
package com.mycompany.myostockmanagement.dao;

import com.mycompany.myostockmanagement.db.DBConnection;
import com.mycompany.myostockmanagement.model.ReceivingModel;
import com.mycompany.myostockmanagement.model.ReceivingItemModel;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ReceivingDAO {

    // Save receiving record and items
    public boolean saveReceiving(ReceivingModel receiving,
                                 List<ReceivingItemModel> items) {

        String sql = "INSERT INTO goods_receiving "
                + "(reference_no, supplier_name, delivery_reference, "
                + "delivery_date, rack_id, received_by, status) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";

        Connection conn = null;

        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);

            PreparedStatement pst = conn.prepareStatement(
                    sql, PreparedStatement.RETURN_GENERATED_KEYS);

            pst.setString(1, receiving.getReferenceNo());
            pst.setString(2, receiving.getSupplier());
            pst.setString(3, receiving.getDeliveryReference());
            pst.setDate(4, java.sql.Date.valueOf(receiving.getDeliveryDate()));
            pst.setInt(5, receiving.getRackId());
            pst.setInt(6, receiving.getReceivedBy());
            pst.setString(7, receiving.getStatus());

            pst.executeUpdate();

            ResultSet rs = pst.getGeneratedKeys();

            if (rs.next()) {

                int receivingId = rs.getInt(1);
                receiving.setReceivingId(receivingId);

                String itemSql = "INSERT INTO goods_receiving_items "
                        + "(receiving_id, product_id, delivered_qty, "
                        + "accepted_qty, rejected_qty, remarks) "
                        + "VALUES (?, ?, ?, ?, ?, ?)";

                PreparedStatement itemPst = conn.prepareStatement(itemSql);

                for (ReceivingItemModel item : items) {

                    itemPst.setInt(1, receivingId);
                    itemPst.setInt(2, item.getProductId());
                    itemPst.setInt(3, item.getDeliveredQty());
                    itemPst.setInt(4, item.getAcceptedQty());
                    itemPst.setInt(5, item.getRejectedQty());
                    itemPst.setString(6, item.getRemarks());

                    itemPst.executeUpdate();
                }

                conn.commit();
                return true;
            }

            conn.rollback();
            return false;

        } catch (SQLException e) {

            try {
                if (conn != null) {
                    conn.rollback();
                }
            } catch (SQLException error) {
                error.printStackTrace();
            }

            e.printStackTrace();
            return false;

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
    }

    // Get all receiving records
    public List<ReceivingModel> getAllReceiving() {

        List<ReceivingModel> receivingList = new ArrayList<>();

        String sql = "SELECT * FROM goods_receiving "
                + "ORDER BY receiving_id DESC";

        try (Connection conn = DBConnection.getConnection()) {

            PreparedStatement pst = conn.prepareStatement(sql);
            ResultSet rs = pst.executeQuery();

            while (rs.next()) {

                ReceivingModel receiving = new ReceivingModel();

                receiving.setReceivingId(rs.getInt("receiving_id"));
                receiving.setReferenceNo(rs.getString("reference_no"));
                receiving.setSupplier(rs.getString("supplier_name"));
                receiving.setDeliveryReference(rs.getString("delivery_reference"));
                receiving.setDeliveryDate(rs.getString("delivery_date"));
                receiving.setRackId(rs.getInt("rack_id"));
                receiving.setReceivedBy(rs.getInt("received_by"));
                receiving.setStatus(rs.getString("status"));

                receivingList.add(receiving);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return receivingList;
    }

    // Get items from one receiving record
    public List<ReceivingItemModel> getReceivingItems(int receivingId) {

        List<ReceivingItemModel> items = new ArrayList<>();

        String sql = "SELECT ri.*, p.product_name "
                + "FROM goods_receiving_items ri "
                + "JOIN products p ON ri.product_id = p.product_id "
                + "WHERE ri.receiving_id = ?";

        try (Connection conn = DBConnection.getConnection()) {

            PreparedStatement pst = conn.prepareStatement(sql);
            pst.setInt(1, receivingId);

            ResultSet rs = pst.executeQuery();

            while (rs.next()) {

                ReceivingItemModel item = new ReceivingItemModel();

                item.setProductId(rs.getInt("product_id"));
                item.setProductName(rs.getString("product_name"));
                item.setDeliveredQty(rs.getInt("delivered_qty"));
                item.setAcceptedQty(rs.getInt("accepted_qty"));
                item.setRejectedQty(rs.getInt("rejected_qty"));
                item.setRemarks(rs.getString("remarks"));

                items.add(item);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return items;
    }

    // Submit receiving record for review
    public boolean submitReceiving(int receivingId) {

        String sql = "UPDATE goods_receiving "
                + "SET status = 'Pending Review' "
                + "WHERE receiving_id = ? AND status = 'Draft'";

        try (Connection conn = DBConnection.getConnection()) {

            PreparedStatement pst = conn.prepareStatement(sql);
            pst.setInt(1, receivingId);

            int result = pst.executeUpdate();

            return result > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Approve receiving record
    public boolean approveReceiving(int receivingId) {

        String sql = "UPDATE goods_receiving "
                + "SET status = 'Approved' "
                + "WHERE receiving_id = ? AND status = 'Pending Review'";

        try (Connection conn = DBConnection.getConnection()) {

            PreparedStatement pst = conn.prepareStatement(sql);
            pst.setInt(1, receivingId);

            int result = pst.executeUpdate();

            return result > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Reject receiving record
    public boolean rejectReceiving(int receivingId, String note) {

        String sql = "UPDATE goods_receiving "
                + "SET status = 'Rejected', review_note = ? "
                + "WHERE receiving_id = ? AND status = 'Pending Review'";

        try (Connection conn = DBConnection.getConnection()) {

            PreparedStatement pst = conn.prepareStatement(sql);

            pst.setString(1, note);
            pst.setInt(2, receivingId);

            int result = pst.executeUpdate();

            return result > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Post approved receiving record and update stock
    public boolean postReceiving(int receivingId) {

        Connection conn = null;

        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);

            // Check receiving record
            String checkSql = "SELECT rack_id, received_by, reference_no, status "
                    + "FROM goods_receiving "
                    + "WHERE receiving_id = ? FOR UPDATE";

            PreparedStatement checkPst = conn.prepareStatement(checkSql);
            checkPst.setInt(1, receivingId);

            ResultSet checkRs = checkPst.executeQuery();

            if (!checkRs.next()
                    || !"Approved".equals(checkRs.getString("status"))) {

                conn.rollback();
                return false;
            }

            int rackId = checkRs.getInt("rack_id");
            int userId = checkRs.getInt("received_by");
            String referenceNo = checkRs.getString("reference_no");

            // Get accepted items
            String itemSql = "SELECT product_id, accepted_qty, remarks "
                    + "FROM goods_receiving_items WHERE receiving_id = ?";

            PreparedStatement itemPst = conn.prepareStatement(itemSql);
            itemPst.setInt(1, receivingId);

            ResultSet itemRs = itemPst.executeQuery();

            while (itemRs.next()) {

                int productId = itemRs.getInt("product_id");
                int acceptedQty = itemRs.getInt("accepted_qty");
                String remarks = itemRs.getString("remarks");

                if (acceptedQty > 0) {

                    // Update rack inventory
                    String inventorySql = "INSERT INTO inventory "
                            + "(product_id, rack_id, quantity) "
                            + "VALUES (?, ?, ?) "
                            + "ON DUPLICATE KEY UPDATE "
                            + "quantity = quantity + VALUES(quantity)";

                    PreparedStatement inventoryPst =
                            conn.prepareStatement(inventorySql);

                    inventoryPst.setInt(1, productId);
                    inventoryPst.setInt(2, rackId);
                    inventoryPst.setInt(3, acceptedQty);

                    inventoryPst.executeUpdate();

                    // Update total product quantity
                    String productSql = "UPDATE products "
                            + "SET quantity = quantity + ? "
                            + "WHERE product_id = ?";

                    PreparedStatement productPst =
                            conn.prepareStatement(productSql);

                    productPst.setInt(1, acceptedQty);
                    productPst.setInt(2, productId);

                    int productResult = productPst.executeUpdate();

                    if (productResult == 0) {
                        throw new SQLException("Product not found.");
                    }

                    // Record stock movement
                    String movementSql = "INSERT INTO stock_movements "
                            + "(product_id, rack_id, user_id, movement_type, "
                            + "quantity, reference_no, remarks) "
                            + "VALUES (?, ?, ?, 'IN', ?, ?, ?)";

                    PreparedStatement movementPst =
                            conn.prepareStatement(movementSql);

                    movementPst.setInt(1, productId);
                    movementPst.setInt(2, rackId);
                    movementPst.setInt(3, userId);
                    movementPst.setInt(4, acceptedQty);
                    movementPst.setString(5, referenceNo);
                    movementPst.setString(6, remarks);

                    movementPst.executeUpdate();
                }
            }

            // Change status to Posted
            String updateSql = "UPDATE goods_receiving "
                    + "SET status = 'Posted', posted_at = CURRENT_TIMESTAMP "
                    + "WHERE receiving_id = ? AND status = 'Approved'";

            PreparedStatement updatePst = conn.prepareStatement(updateSql);
            updatePst.setInt(1, receivingId);

            int updateResult = updatePst.executeUpdate();

            if (updateResult == 0) {
                throw new SQLException("Receiving record could not be posted.");
            }

            conn.commit();
            return true;

        } catch (SQLException e) {

            try {
                if (conn != null) {
                    conn.rollback();
                }
            } catch (SQLException error) {
                error.printStackTrace();
            }

            e.printStackTrace();
            return false;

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
    }
}
