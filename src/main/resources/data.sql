-- Phase 1.3: Data Seeding
-- This file contains SQL INSERT statements that Spring Boot automatically executes
-- against the PostgreSQL database after the schema (tables) is created by Hibernate.

-- Note: The 'flight' table is created automatically by Hibernate because of the 'Flight.java' @Entity.

-- Insert 10 sample flights (Domestic and International Routes)

-- Domestic Indian Routes (5 Existing)
INSERT INTO flight (flight_number, origin, destination, departure_time, arrival_time, total_seats, available_seats, base_price) VALUES
('IA101', 'DEL', 'MUM', '2025-11-15T08:00:00', '2025-11-15T10:00:00', 180, 180, 5500.00),
('IA202', 'MUM', 'BLR', '2025-11-15T11:30:00', '2025-11-15T13:30:00', 160, 160, 4200.00),
('IA303', 'BLR', 'DEL', '2025-11-16T14:00:00', '2025-11-16T16:30:00', 200, 200, 6800.00),
('IA404', 'DEL', 'HYD', '2025-11-16T18:00:00', '2025-11-16T20:00:00', 150, 150, 4800.00),
('IA505', 'HYD', 'CCU', '2025-11-17T06:00:00', '2025-11-17T08:30:00', 140, 140, 3900.00);

-- International Routes (5 New)
INSERT INTO flight (flight_number, origin, destination, departure_time, arrival_time, total_seats, available_seats, base_price) VALUES
('IA707', 'DEL', 'DXB', '2025-11-18T22:00:00', '2025-11-19T01:00:00', 250, 250, 18500.00), -- Delhi to Dubai
('IA808', 'MUM', 'SIN', '2025-11-19T09:30:00', '2025-11-19T16:30:00', 220, 220, 25000.00), -- Mumbai to Singapore
('IA909', 'BLR', 'LHR', '2025-11-20T02:00:00', '2025-11-20T08:30:00', 300, 300, 45000.00), -- Bengaluru to London
('IA601', 'DEL', 'MAA', '2025-11-21T15:00:00', '2025-11-21T17:30:00', 170, 170, 5100.00), -- Delhi to Chennai
('IA602', 'MAA', 'MUM', '2025-11-21T18:30:00', '2025-11-21T20:30:00', 170, 170, 4900.00); -- Chennai to Mumbai

-- Insert Roles
INSERT INTO role (name) VALUES ('ROLE_USER'), ('ROLE_ADMIN');

-- Insert an Admin User (password is 'password')
-- IMPORTANT: Replace with a real BCrypt hash!
INSERT INTO app_user (email, password, created_at, updated_at) VALUES ('admin@immortal.com', '$2a$10$3z0.G.E.6.V/i.y.c.8.d.9.e.F.g.H.i.J.k.L.m.N.o.P.q.R.s.T', NOW(), NOW());

-- Assign Admin Role to the Admin User
INSERT INTO app_user_roles (app_user_id, role_id) VALUES (1, 2);
