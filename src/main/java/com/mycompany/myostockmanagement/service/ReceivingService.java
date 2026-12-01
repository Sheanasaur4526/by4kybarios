
package com.mycompany.myostockmanagement.service;

import com.mycompany.myostockmanagement.dao.ReceivingDAO;
import com.mycompany.myostockmanagement.model.ReceivingModel;
import com.mycompany.myostockmanagement.model.ReceivingItemModel;

import java.util.List;

public class ReceivingService {

    private final ReceivingDAO dao = new ReceivingDAO();

    // Save receiving record
    public boolean saveReceiving(ReceivingModel receiving,
                                 List<ReceivingItemModel> items) {

        if (receiving == null) {
            throw new IllegalArgumentException("Receiving information is required.");
        }

        if (receiving.getSupplier() == null
                || receiving.getSupplier().isBlank()) {
            throw new IllegalArgumentException("Supplier is required.");
        }

        if (receiving.getReferenceNo() == null
                || receiving.getReferenceNo().isBlank()) {
            throw new IllegalArgumentException("Reference number is required.");
        }

        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException("Add at least one item.");
        }

        return dao.saveReceiving(receiving, items);
    }

    // Get all receiving records
    public List<ReceivingModel> getAllReceiving() {
        return dao.getAllReceiving();
    }

    // Get items from one receiving record
    public List<ReceivingItemModel> getReceivingItems(int receivingId) {

        if (receivingId <= 0) {
            throw new IllegalArgumentException("Invalid receiving record.");
        }

        return dao.getReceivingItems(receivingId);
    }

    // Submit receiving record for review
    public boolean submitReceiving(int receivingId) {

        if (receivingId <= 0) {
            throw new IllegalArgumentException("Invalid receiving record.");
        }

        return dao.submitReceiving(receivingId);
    }

    // Approve receiving record
    public boolean approveReceiving(int receivingId) {

        if (receivingId <= 0) {
            throw new IllegalArgumentException("Invalid receiving record.");
        }

        return dao.approveReceiving(receivingId);
    }

    // Reject receiving record
    public boolean rejectReceiving(int receivingId, String note) {

        if (receivingId <= 0) {
            throw new IllegalArgumentException("Invalid receiving record.");
        }

        if (note == null || note.isBlank()) {
            throw new IllegalArgumentException("Rejection note is required.");
        }

        return dao.rejectReceiving(receivingId, note);
    }

    // Post approved receiving record
    public boolean postReceiving(int receivingId) {

        if (receivingId <= 0) {
            throw new IllegalArgumentException("Invalid receiving record.");
        }

        return dao.postReceiving(receivingId);
    }
}
