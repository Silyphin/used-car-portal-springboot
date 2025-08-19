-- phpMyAdmin SQL Dump
-- version 5.2.1
-- https://www.phpmyadmin.net/
--
-- Host: 127.0.0.1
-- Generation Time: Aug 19, 2025 at 08:51 AM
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
-- Database: `used_car_portal`
--

-- --------------------------------------------------------

--
-- Stand-in structure for view `active_cars_view`
-- (See below for the actual view)
--
CREATE TABLE `active_cars_view` (
`id` bigint(20)
,`make` varchar(255)
,`model` varchar(255)
,`registration_year` int(11)
,`price` double
,`image_path` varchar(255)
,`created_at` timestamp
,`seller_username` varchar(50)
,`seller_email` varchar(255)
);

-- --------------------------------------------------------

--
-- Table structure for table `appointments`
--

CREATE TABLE `appointments` (
  `id` bigint(20) NOT NULL,
  `appointment_date` date NOT NULL,
  `appointment_time` time NOT NULL,
  `status` varchar(255) NOT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `updated_at` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp(),
  `car_id` bigint(20) NOT NULL,
  `user_id` bigint(20) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `appointments`
--

INSERT INTO `appointments` (`id`, `appointment_date`, `appointment_time`, `status`, `created_at`, `updated_at`, `car_id`, `user_id`) VALUES
(2, '2025-06-10', '19:38:00', 'APPROVED', '2025-06-01 05:33:35', '2025-06-01 05:33:35', 2, 3),
(4, '2025-06-17', '15:59:00', 'APPROVED', '2025-06-01 20:56:09', '2025-06-01 22:42:21', 2, 1),
(5, '2025-06-08', '17:34:00', 'APPROVED', '2025-06-01 22:36:16', '2025-06-01 22:42:26', 2, 5),
(6, '2025-06-09', '18:46:00', 'DENIED', '2025-06-01 22:43:50', '2025-06-01 22:43:54', 7, 1),
(7, '2025-06-02', '10:53:00', 'APPROVED', '2025-06-01 22:48:03', '2025-06-01 22:49:13', 2, 1),
(8, '2025-06-03', '17:00:00', 'DENIED', '2025-06-01 23:00:38', '2025-06-04 23:12:05', 2, 1),
(9, '2025-06-03', '16:01:00', 'APPROVED', '2025-06-01 23:01:11', '2025-06-01 23:02:05', 3, 5),
(10, '2025-06-24', '17:03:00', 'DENIED', '2025-06-01 23:01:28', '2025-06-01 23:02:08', 5, 5);

-- --------------------------------------------------------

--
-- Table structure for table `bids`
--

CREATE TABLE `bids` (
  `id` bigint(20) NOT NULL,
  `amount` double NOT NULL,
  `status` varchar(255) NOT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `updated_at` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp(),
  `car_id` bigint(20) NOT NULL,
  `bidder_id` bigint(20) NOT NULL
) ;

--
-- Dumping data for table `bids`
--

INSERT INTO `bids` (`id`, `amount`, `status`, `created_at`, `updated_at`, `car_id`, `bidder_id`) VALUES
(4, 200000, 'ACCEPTED', '2025-06-01 22:42:06', '2025-06-01 22:44:03', 3, 5),
(5, 20000, 'REJECTED', '2025-06-01 22:42:54', '2025-06-01 22:44:05', 5, 5),
(6, 30000, 'REJECTED', '2025-06-01 22:47:31', '2025-06-04 23:11:10', 2, 1),
(7, 20000, 'ACCEPTED', '2025-06-01 23:05:19', '2025-06-04 23:11:13', 2, 1),
(8, 20000, 'ACCEPTED', '2025-06-01 23:05:23', '2025-06-04 23:11:24', 2, 1),
(9, 15000, 'ACCEPTED', '2025-06-01 23:06:37', '2025-06-04 23:08:46', 7, 3),
(10, 50000, 'ACCEPTED', '2025-06-01 23:06:58', '2025-06-01 23:10:32', 5, 3),
(11, 30000, 'ACCEPTED', '2025-06-01 23:09:14', '2025-06-01 23:10:34', 4, 5),
(12, 20000, 'PENDING', '2025-06-02 05:26:07', '2025-06-02 05:26:07', 2, 1),
(13, 200000, 'PENDING', '2025-06-02 18:15:30', '2025-06-02 18:15:30', 2, 1),
(14, 50000, 'PENDING', '2025-06-04 23:07:27', '2025-06-04 23:07:27', 2, 5);

-- --------------------------------------------------------

--
-- Table structure for table `cars`
--

CREATE TABLE `cars` (
  `id` bigint(20) NOT NULL,
  `make` varchar(255) NOT NULL,
  `model` varchar(255) NOT NULL,
  `registration_year` int(11) NOT NULL,
  `price` double NOT NULL,
  `image_path` varchar(255) DEFAULT NULL,
  `active` tinyint(1) NOT NULL DEFAULT 1,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `updated_at` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp(),
  `user_id` bigint(20) NOT NULL
) ;

--
-- Dumping data for table `cars`
--

INSERT INTO `cars` (`id`, `make`, `model`, `registration_year`, `price`, `image_path`, `active`, `created_at`, `updated_at`, `user_id`) VALUES
(2, 'Toyota', 'Veloz', 2023, 20000, '/uploads/0d3b7558-556e-4248-a231-c80275959990.jpg', 1, '2025-05-31 21:31:00', '2025-06-01 02:35:35', 3),
(3, 'Perodua', 'Bezza', 2017, 12000, '/uploads/4b139af1-81d4-41dc-a211-910d852f4a74.webp', 1, '2025-05-31 23:14:19', '2025-06-02 18:16:23', 1),
(4, 'BYD', 'Seals', 2024, 50000, '/uploads/88e81426-a691-4c93-b6a5-96d3255ae3ce.jpg', 1, '2025-06-01 20:36:59', '2025-06-01 20:36:59', 1),
(5, 'Tesla', 'Y', 2024, 70000, '/uploads/705fa86a-72c8-4d52-b191-4591e2818b97.jpg', 1, '2025-06-01 20:37:31', '2025-06-01 20:37:31', 1),
(7, 'Perodua', 'Myvi', 2019, 20000, '/uploads/55f04c8e-c5ec-4aae-99f5-e74dc6043ec0.webp', 0, '2025-06-01 20:38:56', '2025-06-01 20:38:56', 5);

-- --------------------------------------------------------

--
-- Table structure for table `users`
--

CREATE TABLE `users` (
  `id` bigint(20) NOT NULL,
  `username` varchar(50) NOT NULL,
  `password` varchar(255) NOT NULL,
  `email` varchar(255) NOT NULL,
  `role` varchar(255) NOT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `updated_at` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp(),
  `phone` varchar(255) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `users`
--

INSERT INTO `users` (`id`, `username`, `password`, `email`, `role`, `created_at`, `updated_at`, `phone`) VALUES
(1, 'admin', '$2a$10$Vzp4//iuojtpFSd/2gBbjuDYITT5SXfFtNvMbJ.3gk/2iR62LFZ4S', 'admin@autoxpress.com', 'ROLE_ADMIN', '2025-05-30 06:12:40', '2025-05-30 08:00:41', '010-333-2222'),
(2, 'testuser', '$2a$10$Vzp4//iuojtpFSd/2gBbjuDYITT5SXfFtNvMbJ.3gk/2iR62LFZ4S', 'user@example.com', 'ROLE_ADMIN', '2025-05-30 06:12:57', '2025-05-30 11:47:35', '010-222-9999'),
(3, 'abc', '$2a$10$du0bHiNwQwxuqsHXrNfcXOCUyEmNYuhZf1Y/o9d2PMgApA.H8uit6', 'abc@example.com', 'ROLE_USER', '2025-05-30 05:44:12', '2025-05-30 05:44:12', '011-111-3333'),
(4, 'abcd', '$2a$10$m8.fjvK/8BnO0BoC1BuDAe3bCzPJYMJ8lqk/3gUFeIZusDDUW6tCm', 'abcd@example.com', 'ROLE_USER', '2025-06-01 05:31:35', '2025-06-01 05:31:35', '011-000-1111'),
(5, 'Silyphin', '$2a$10$BgQvZRefg6UsnFjJ6.LLy.dhHDrfJkhy1X7GqJqn.ieEdAUnOjAIq', 'thambridget@gmail.com', 'ROLE_USER', '2025-06-01 15:29:00', '2025-06-01 15:29:00', '018-467-1111');

-- --------------------------------------------------------

--
-- Structure for view `active_cars_view`
--
DROP TABLE IF EXISTS `active_cars_view`;

CREATE ALGORITHM=UNDEFINED DEFINER=`root`@`localhost` SQL SECURITY DEFINER VIEW `active_cars_view`  AS SELECT `c`.`id` AS `id`, `c`.`make` AS `make`, `c`.`model` AS `model`, `c`.`registration_year` AS `registration_year`, `c`.`price` AS `price`, `c`.`image_path` AS `image_path`, `c`.`created_at` AS `created_at`, `u`.`username` AS `seller_username`, `u`.`email` AS `seller_email` FROM (`cars` `c` join `users` `u` on(`c`.`user_id` = `u`.`id`)) WHERE `c`.`active` = 1 ORDER BY `c`.`created_at` DESC ;

--
-- Indexes for dumped tables
--

--
-- Indexes for table `appointments`
--
ALTER TABLE `appointments`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `UKhclj16ujq6ytcnyh1gme7ae10` (`user_id`,`car_id`,`appointment_date`),
  ADD KEY `idx_appointment_date` (`appointment_date`),
  ADD KEY `idx_appointment_time` (`appointment_time`),
  ADD KEY `idx_status` (`status`),
  ADD KEY `idx_created_at` (`created_at`),
  ADD KEY `FKr9crwg4o6snwxbdfvag80fo4p` (`car_id`);

--
-- Indexes for table `bids`
--
ALTER TABLE `bids`
  ADD PRIMARY KEY (`id`),
  ADD KEY `idx_amount` (`amount`),
  ADD KEY `idx_status` (`status`),
  ADD KEY `idx_car_id` (`car_id`),
  ADD KEY `idx_bidder_id` (`bidder_id`),
  ADD KEY `idx_created_at` (`created_at`);

--
-- Indexes for table `cars`
--
ALTER TABLE `cars`
  ADD PRIMARY KEY (`id`),
  ADD KEY `idx_make` (`make`),
  ADD KEY `idx_model` (`model`),
  ADD KEY `idx_year` (`registration_year`),
  ADD KEY `idx_price` (`price`),
  ADD KEY `idx_active` (`active`),
  ADD KEY `idx_created_at` (`created_at`),
  ADD KEY `idx_user_id` (`user_id`);

--
-- Indexes for table `users`
--
ALTER TABLE `users`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `username` (`username`),
  ADD UNIQUE KEY `email` (`email`),
  ADD KEY `idx_username` (`username`),
  ADD KEY `idx_email` (`email`),
  ADD KEY `idx_role` (`role`);

--
-- AUTO_INCREMENT for dumped tables
--

--
-- AUTO_INCREMENT for table `appointments`
--
ALTER TABLE `appointments`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=11;

--
-- AUTO_INCREMENT for table `bids`
--
ALTER TABLE `bids`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `cars`
--
ALTER TABLE `cars`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `users`
--
ALTER TABLE `users`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=6;

--
-- Constraints for dumped tables
--

--
-- Constraints for table `appointments`
--
ALTER TABLE `appointments`
  ADD CONSTRAINT `FK886ced1atxgvnf1o3oxtj5m4s` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`),
  ADD CONSTRAINT `FKr9crwg4o6snwxbdfvag80fo4p` FOREIGN KEY (`car_id`) REFERENCES `cars` (`id`) ON DELETE CASCADE;

--
-- Constraints for table `bids`
--
ALTER TABLE `bids`
  ADD CONSTRAINT `fk_bids_bidder` FOREIGN KEY (`bidder_id`) REFERENCES `users` (`id`) ON DELETE CASCADE,
  ADD CONSTRAINT `fk_bids_car` FOREIGN KEY (`car_id`) REFERENCES `cars` (`id`) ON DELETE CASCADE;

--
-- Constraints for table `cars`
--
ALTER TABLE `cars`
  ADD CONSTRAINT `fk_cars_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE CASCADE;
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
