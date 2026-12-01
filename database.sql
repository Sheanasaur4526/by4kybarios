-- phpMyAdmin SQL Dump
-- version 5.2.1
-- https://www.phpmyadmin.net/
--
-- Host: 127.0.0.1
-- Generation Time: Nov 30, 2026 at 04:26 AM
-- Server version: 10.4.32-MariaDB
-- PHP Version: 8.0.30

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Database: `database`
--

-- --------------------------------------------------------

--
-- Table structure for table `inventory`
--

CREATE TABLE `inventory` (
  `inventory_id` int(11) NOT NULL,
  `product_id` int(11) NOT NULL,
  `rack_id` int(11) NOT NULL,
  `quantity` int(11) NOT NULL DEFAULT 0,
  `updated_at` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp()
) ;

--
-- Dumping data for table `inventory`
--

INSERT INTO `inventory` (`inventory_id`, `product_id`, `rack_id`, `quantity`, `updated_at`) VALUES
(1, 3, 1, 5, '2026-10-21 19:55:00'),
(2, 4, 4, 20, '2026-10-22 04:06:17'),
(3, 1, 33, 50, '2026-10-22 04:03:01'),
(4, 2, 1, 17, '2026-10-22 04:36:10'),
(5, 5, 31, 18, '2026-10-22 04:05:46'),
(7, 3, 2, 20, '2026-10-22 04:06:16'),
(12, 10, 1, 15, '2026-10-27 04:14:39'),
(19, 1, 2, 3, '2026-10-27 04:16:57');

-- --------------------------------------------------------

--
-- Table structure for table `products`
--

CREATE TABLE `products` (
  `product_id` int(11) NOT NULL,
  `product_code` varchar(20) NOT NULL,
  `product_name` varchar(100) NOT NULL,
  `description` text DEFAULT NULL,
  `category` varchar(50) DEFAULT NULL,
  `unit` varchar(20) NOT NULL DEFAULT 'pcs',
  `quantity` int(11) NOT NULL DEFAULT 0,
  `reorder_level` int(11) NOT NULL DEFAULT 10,
  `rack_location` varchar(20) DEFAULT NULL,
  `unit_price` decimal(10,2) NOT NULL DEFAULT 0.00,
  `unit_cost` decimal(10,2) NOT NULL DEFAULT 0.00,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `updated_at` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `products`
--

INSERT INTO `products` (`product_id`, `product_code`, `product_name`, `description`, `category`, `unit`, `quantity`, `reorder_level`, `rack_location`, `unit_price`, `unit_cost`, `created_at`, `updated_at`) VALUES
(1, 'SKU-001', 'Safety Helmet', NULL, 'Safety Equipment', 'pcs', 53, 10, 'C-03-3', 350.00, 280.00, '2026-10-21 14:45:46', '2026-11-29 08:57:52'),
(2, 'SKU-002', 'Cordless Drill 18V', NULL, 'Power Tools', 'pcs', 17, 5, 'A-01-1', 2500.00, 2100.00, '2026-10-21 14:45:46', '2026-11-29 08:57:52'),
(3, 'SKU-003', 'Hex Bolt M8 (box of 100)', NULL, 'Fasteners', 'box', 25, 25, 'A-01-2', 180.00, 140.00, '2026-10-21 14:45:46', '2026-11-29 08:57:52'),
(4, 'SKU-004', 'Safety Gloves, Large', NULL, 'Safety Equipment', 'pair', 20, 15, 'A-02-1', 120.00, 90.00, '2026-10-21 14:45:46', '2026-11-29 08:57:52'),
(5, 'SKU-005', 'Extension Cord 10m', NULL, 'Electrical', 'pcs', 18, 20, 'C-03-1', 450.00, 350.00, '2026-10-21 14:45:46', '2026-11-29 08:57:52'),
(10, 'SKU-010', 'Foil', NULL, NULL, 'pcs', 15, 5, 'A-01-1', 0.00, 25.00, '2026-10-27 02:54:11', '2026-11-29 08:58:26');

-- --------------------------------------------------------

--
-- Table structure for table `racks`
--

CREATE TABLE `racks` (
  `rack_id` int(11) NOT NULL,
  `rack_code` varchar(20) NOT NULL,
  `zone` varchar(20) NOT NULL,
  `rack_name` varchar(100) DEFAULT NULL,
  `description` text DEFAULT NULL,
  `status` enum('Active','Inactive') DEFAULT 'Active',
  `created_at` timestamp NOT NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `racks`
--

INSERT INTO `racks` (`rack_id`, `rack_code`, `zone`, `rack_name`, `description`, `status`, `created_at`) VALUES
(1, 'A-01-1', 'A', 'Rack A01 - Shelf 1', NULL, 'Active', '2026-10-21 14:48:03'),
(2, 'A-01-2', 'A', 'Rack A01 - Shelf 2', NULL, 'Active', '2026-10-21 14:48:03'),
(3, 'A-01-3', 'A', 'Rack A01 - Shelf 3', NULL, 'Active', '2026-10-21 14:48:03'),
(4, 'A-02-1', 'A', 'Rack A02 - Shelf 1', NULL, 'Active', '2026-10-21 14:48:03'),
(5, 'A-02-2', 'A', 'Rack A02 - Shelf 2', NULL, 'Active', '2026-10-21 14:48:03'),
(6, 'A-02-3', 'A', 'Rack A02 - Shelf 3', NULL, 'Active', '2026-10-21 14:48:03'),
(7, 'A-03-1', 'A', 'Rack A03 - Shelf 1', NULL, 'Active', '2026-10-21 14:48:03'),
(8, 'A-03-2', 'A', 'Rack A03 - Shelf 2', NULL, 'Active', '2026-10-21 14:48:03'),
(9, 'A-03-3', 'A', 'Rack A03 - Shelf 3', NULL, 'Active', '2026-10-21 14:48:03'),
(10, 'A-04-1', 'A', 'Rack A04 - Shelf 1', NULL, 'Active', '2026-10-21 14:48:03'),
(11, 'A-04-2', 'A', 'Rack A04 - Shelf 2', NULL, 'Active', '2026-10-21 14:48:03'),
(12, 'A-04-3', 'A', 'Rack A04 - Shelf 3', NULL, 'Active', '2026-10-21 14:48:03'),
(13, 'B-01-1', 'B', 'Rack B01 - Shelf 1', NULL, 'Active', '2026-10-21 14:48:03'),
(14, 'B-01-2', 'B', 'Rack B01 - Shelf 2', NULL, 'Active', '2026-10-21 14:48:03'),
(15, 'B-01-3', 'B', 'Rack B01 - Shelf 3', NULL, 'Active', '2026-10-21 14:48:03'),
(16, 'B-02-1', 'B', 'Rack B02 - Shelf 1', NULL, 'Active', '2026-10-21 14:48:03'),
(17, 'B-02-2', 'B', 'Rack B02 - Shelf 2', NULL, 'Active', '2026-10-21 14:48:03'),
(18, 'B-02-3', 'B', 'Rack B02 - Shelf 3', NULL, 'Active', '2026-10-21 14:48:03'),
(19, 'B-03-1', 'B', 'Rack B03 - Shelf 1', NULL, 'Active', '2026-10-21 14:48:03'),
(20, 'B-03-2', 'B', 'Rack B03 - Shelf 2', NULL, 'Active', '2026-10-21 14:48:03'),
(21, 'B-03-3', 'B', 'Rack B03 - Shelf 3', NULL, 'Active', '2026-10-21 14:48:03'),
(22, 'B-04-1', 'B', 'Rack B04 - Shelf 1', NULL, 'Active', '2026-10-21 14:48:03'),
(23, 'B-04-2', 'B', 'Rack B04 - Shelf 2', NULL, 'Active', '2026-10-21 14:48:03'),
(24, 'B-04-3', 'B', 'Rack B04 - Shelf 3', NULL, 'Active', '2026-10-21 14:48:03'),
(25, 'C-01-1', 'C', 'Rack C01 - Shelf 1', NULL, 'Active', '2026-10-21 14:48:03'),
(26, 'C-01-2', 'C', 'Rack C01 - Shelf 2', NULL, 'Active', '2026-10-21 14:48:03'),
(27, 'C-01-3', 'C', 'Rack C01 - Shelf 3', NULL, 'Active', '2026-10-21 14:48:03'),
(28, 'C-02-1', 'C', 'Rack C02 - Shelf 1', NULL, 'Active', '2026-10-21 14:48:03'),
(29, 'C-02-2', 'C', 'Rack C02 - Shelf 2', NULL, 'Active', '2026-10-21 14:48:03'),
(30, 'C-02-3', 'C', 'Rack C02 - Shelf 3', NULL, 'Active', '2026-10-21 14:48:03'),
(31, 'C-03-1', 'C', 'Rack C03 - Shelf 1', NULL, 'Active', '2026-10-21 14:48:03'),
(32, 'C-03-2', 'C', 'Rack C03 - Shelf 2', NULL, 'Active', '2026-10-21 14:48:03'),
(33, 'C-03-3', 'C', 'Rack C03 - Shelf 3', NULL, 'Active', '2026-10-21 14:48:03'),
(34, 'C-04-1', 'C', 'Rack C04 - Shelf 1', NULL, 'Active', '2026-10-21 14:48:03'),
(35, 'C-04-2', 'C', 'Rack C04 - Shelf 2', NULL, 'Active', '2026-10-21 14:48:03'),
(36, 'C-04-3', 'C', 'Rack C04 - Shelf 3', NULL, 'Active', '2026-10-21 14:48:03');

-- --------------------------------------------------------

--
-- Table structure for table `stock_transfers`
--

CREATE TABLE `stock_transfers` (
  `transfer_id` int(11) NOT NULL,
  `transfer_no` varchar(30) NOT NULL,
  `source_warehouse_id` int(11) NOT NULL,
  `destination_warehouse_id` int(11) NOT NULL,
  `transfer_date` datetime DEFAULT current_timestamp(),
  `requested_by` varchar(100) NOT NULL,
  `approved_by` varchar(100) DEFAULT NULL,
  `status` enum('DRAFT','PENDING','APPROVED','IN TRANSIT','COMPLETED','REJECTED','CANCELLED') DEFAULT 'PENDING',
  `remarks` text DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `updated_at` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp(),
  `total_products` int(11) NOT NULL DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `stock_transfers`
--

INSERT INTO `stock_transfers` (`transfer_id`, `transfer_no`, `source_warehouse_id`, `destination_warehouse_id`, `transfer_date`, `requested_by`, `approved_by`, `status`, `remarks`, `created_at`, `updated_at`, `total_products`) VALUES
(1, 'TRF-001', 1, 2, '2026-11-25 09:00:00', 'Sansan', 'Admin', 'COMPLETED', 'Transfer of construction materials to Warehouse 2', '2026-11-29 07:00:10', '2026-11-29 12:53:00', 3),
(2, 'TRF-002', 1, 3, '2026-11-26 10:30:00', 'Sansan', 'Admin', 'COMPLETED', 'Restocking hardware supplies at Warehouse 3', '2026-11-29 07:00:10', '2026-11-29 07:03:45', 2),
(3, 'TRF-003', 2, 3, '2026-11-27 13:45:00', 'Sansan', 'Admin', 'COMPLETED', 'Transfer of electrical supplies to Warehouse 3', '2026-11-29 07:00:10', '2026-11-29 12:56:50', 4),
(7, 'TRF-004', 1, 2, '2026-11-29 18:54:52', 'Shean', NULL, 'DRAFT', 'GOod', '2026-11-29 10:55:24', '2026-11-29 10:55:24', 2),
(8, 'TRF-008', 1, 2, '2026-11-29 18:54:52', 'Shean', NULL, 'IN TRANSIT', 'Lezzgoo', '2026-11-29 12:14:58', '2026-11-29 12:34:12', 2);

-- --------------------------------------------------------

--
-- Table structure for table `stock_transfer_items`
--

CREATE TABLE `stock_transfer_items` (
  `transfer_item_id` int(11) NOT NULL,
  `transfer_id` int(11) NOT NULL,
  `product_id` int(11) NOT NULL,
  `quantity` int(11) NOT NULL,
  `received_quantity` int(11) DEFAULT 0,
  `unit_cost` decimal(12,2) DEFAULT 0.00,
  `subtotal` decimal(12,2) DEFAULT 0.00,
  `remarks` text DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `stock_transfer_items`
--

INSERT INTO `stock_transfer_items` (`transfer_item_id`, `transfer_id`, `product_id`, `quantity`, `received_quantity`, `unit_cost`, `subtotal`, `remarks`) VALUES
(1, 1, 1, 10, 0, 150.00, 1500.00, NULL),
(2, 1, 2, 5, 0, 250.00, 1250.00, NULL),
(3, 1, 3, 8, 0, 75.00, 600.00, NULL),
(4, 2, 4, 15, 15, 100.00, 1500.00, NULL),
(5, 2, 5, 10, 10, 200.00, 2000.00, NULL),
(6, 3, 1, 20, 0, 150.00, 3000.00, NULL),
(7, 3, 3, 12, 0, 75.00, 900.00, NULL),
(8, 3, 5, 6, 0, 200.00, 1200.00, NULL),
(9, 1, 1, 10, 0, 350.00, 3500.00, NULL),
(10, 1, 2, 3, 0, 2500.00, 7500.00, NULL),
(11, 1, 3, 5, 0, 180.00, 900.00, NULL),
(12, 2, 4, 5, 5, 120.00, 600.00, NULL),
(13, 2, 5, 4, 4, 450.00, 1800.00, NULL),
(14, 3, 1, 8, 0, 350.00, 2800.00, NULL),
(15, 3, 3, 10, 0, 180.00, 1800.00, NULL),
(16, 3, 10, 5, 0, 0.00, 0.00, NULL),
(17, 7, 4, 2, 0, 120.00, 240.00, NULL),
(18, 7, 1, 1, 0, 350.00, 350.00, NULL),
(20, 8, 4, 2, 0, 120.00, 240.00, NULL),
(21, 8, 1, 1, 0, 350.00, 350.00, NULL);

-- --------------------------------------------------------

--
-- Table structure for table `users`
--

CREATE TABLE `users` (
  `user_id` int(11) NOT NULL,
  `employee_id` varchar(20) NOT NULL,
  `username` varchar(50) NOT NULL,
  `password` varchar(255) NOT NULL,
  `f_name` varchar(100) NOT NULL,
  `role` enum('Admin','Employee') DEFAULT 'Employee',
  `created_at` timestamp NOT NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `users`
--

INSERT INTO `users` (`user_id`, `employee_id`, `username`, `password`, `f_name`, `role`, `created_at`) VALUES
(1, 'ADM-001', 'admin', 'admin123', 'Angelee Tabia', 'Admin', '2026-10-21 14:50:56'),
(2, 'EMP-001', 'employee1', 'emp123', 'Dayniel Baitan', 'Employee', '2026-10-21 14:50:56'),
(3, 'EMP-002', 'employee2', 'emp123', 'Emmarie Salabia', 'Employee', '2026-10-21 14:50:56'),
(4, 'EMP-003', 'employee3', 'emp123', 'Adrian Mallorca', 'Employee', '2026-10-21 14:50:56'),
(5, 'ADM-006', 'admin6', 'Sansan', 'Shean Michael Muzones', 'Admin', '2026-11-28 21:17:18');

-- --------------------------------------------------------

--
-- Table structure for table `warehouses`
--

CREATE TABLE `warehouses` (
  `warehouse_id` int(11) NOT NULL,
  `warehouse_name` varchar(100) NOT NULL,
  `location` varchar(255) DEFAULT NULL,
  `status` enum('ACTIVE','INACTIVE') DEFAULT 'ACTIVE'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `warehouses`
--

INSERT INTO `warehouses` (`warehouse_id`, `warehouse_name`, `location`, `status`) VALUES
(1, 'Main Warehouse', 'Iloilo City', 'ACTIVE'),
(2, 'Branch Warehouse 1', 'Pavia', 'ACTIVE'),
(3, 'Branch Warehouse 2', 'Oton', 'ACTIVE');

--
-- Indexes for dumped tables
--

--
-- Indexes for table `inventory`
--
ALTER TABLE `inventory`
  ADD PRIMARY KEY (`inventory_id`),
  ADD UNIQUE KEY `uq_product_rack` (`product_id`,`rack_id`),
  ADD KEY `fk_inventory_rack` (`rack_id`);

--
-- Indexes for table `products`
--
ALTER TABLE `products`
  ADD PRIMARY KEY (`product_id`),
  ADD UNIQUE KEY `product_code` (`product_code`),
  ADD UNIQUE KEY `uq_product_name` (`product_name`);

--
-- Indexes for table `racks`
--
ALTER TABLE `racks`
  ADD PRIMARY KEY (`rack_id`),
  ADD UNIQUE KEY `rack_code` (`rack_code`);

--
-- Indexes for table `stock_transfers`
--
ALTER TABLE `stock_transfers`
  ADD PRIMARY KEY (`transfer_id`),
  ADD UNIQUE KEY `transfer_no` (`transfer_no`);

--
-- Indexes for table `stock_transfer_items`
--
ALTER TABLE `stock_transfer_items`
  ADD PRIMARY KEY (`transfer_item_id`),
  ADD KEY `fk_transfer_items` (`transfer_id`);

--
-- Indexes for table `users`
--
ALTER TABLE `users`
  ADD PRIMARY KEY (`user_id`),
  ADD UNIQUE KEY `employee_id` (`employee_id`),
  ADD UNIQUE KEY `username` (`username`);

--
-- Indexes for table `warehouses`
--
ALTER TABLE `warehouses`
  ADD PRIMARY KEY (`warehouse_id`);

--
-- AUTO_INCREMENT for dumped tables
--

--
-- AUTO_INCREMENT for table `inventory`
--
ALTER TABLE `inventory`
  MODIFY `inventory_id` int(11) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `products`
--
ALTER TABLE `products`
  MODIFY `product_id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=13;

--
-- AUTO_INCREMENT for table `racks`
--
ALTER TABLE `racks`
  MODIFY `rack_id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=37;

--
-- AUTO_INCREMENT for table `stock_transfers`
--
ALTER TABLE `stock_transfers`
  MODIFY `transfer_id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=9;

--
-- AUTO_INCREMENT for table `stock_transfer_items`
--
ALTER TABLE `stock_transfer_items`
  MODIFY `transfer_item_id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=22;

--
-- AUTO_INCREMENT for table `users`
--
ALTER TABLE `users`
  MODIFY `user_id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=6;

--
-- AUTO_INCREMENT for table `warehouses`
--
ALTER TABLE `warehouses`
  MODIFY `warehouse_id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=4;

--
-- Constraints for dumped tables
--

--
-- Constraints for table `inventory`
--
ALTER TABLE `inventory`
  ADD CONSTRAINT `fk_inventory_product` FOREIGN KEY (`product_id`) REFERENCES `products` (`product_id`),
  ADD CONSTRAINT `fk_inventory_rack` FOREIGN KEY (`rack_id`) REFERENCES `racks` (`rack_id`);

--
-- Constraints for table `stock_transfer_items`
--
ALTER TABLE `stock_transfer_items`
  ADD CONSTRAINT `fk_transfer_items` FOREIGN KEY (`transfer_id`) REFERENCES `stock_transfers` (`transfer_id`) ON DELETE CASCADE;
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
