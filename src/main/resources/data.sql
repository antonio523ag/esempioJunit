-- =====================================================================
--  Smart Parking - dati iniziali (H2, eseguito dopo la creazione dello schema JPA)
--  Gli ID sono generati dal DB: le relazioni usano sottoquery sulle chiavi naturali,
--  così le sequenze IDENTITY restano coerenti per gli inserimenti successivi via API.
-- =====================================================================

-- ---------- Ruoli ----------
INSERT INTO roles (name) VALUES ('ROLE_ADMIN');
INSERT INTO roles (name) VALUES ('ROLE_OPERATOR');
INSERT INTO roles (name) VALUES ('ROLE_USER');

-- ---------- Utenti (password BCrypt, in chiaro nel README) ----------
-- admin    / Admin123!
-- operator / Operator123!
-- mario    / User123!
-- luigi    / User123!
INSERT INTO users (username, email, password, enabled, role_id) VALUES
  ('admin',    'admin@smartparking.local',    '$2a$10$O1fRh3P2DWlbYUbA9ftf9.QMTfy3ZwbXCQwjSK6EAbA3PVyUhFDJa', TRUE,
   (SELECT id FROM roles WHERE name = 'ROLE_ADMIN'));
INSERT INTO users (username, email, password, enabled, role_id) VALUES
  ('operator', 'operator@smartparking.local', '$2a$10$0DwG4wFvDrI9NN91she0iO5YdDCTvUbWPjg9GTRvq85oac0VN97fG', TRUE,
   (SELECT id FROM roles WHERE name = 'ROLE_OPERATOR'));
INSERT INTO users (username, email, password, enabled, role_id) VALUES
  ('mario',    'mario.rossi@example.com',     '$2a$10$S03/LuxIu9akiVmhWD7gp.p24mxwy2q0RPFWe8HmTlcwTHwYi8G6O', TRUE,
   (SELECT id FROM roles WHERE name = 'ROLE_USER'));
INSERT INTO users (username, email, password, enabled, role_id) VALUES
  ('luigi',    'luigi.verdi@example.com',     '$2a$10$gNIJoYLo.937rlXhmBypE.MlraED7Z41yuIFFWMMPmVZSsq198RcO', TRUE,
   (SELECT id FROM roles WHERE name = 'ROLE_USER'));

-- ---------- Tariffe orarie (EUR/h) ----------
INSERT INTO tariffs (vehicle_type, hourly_rate) VALUES ('MOTO', 1.50);
INSERT INTO tariffs (vehicle_type, hourly_rate) VALUES ('AUTO', 3.00);
INSERT INTO tariffs (vehicle_type, hourly_rate) VALUES ('FURGONE', 4.50);

-- ---------- 12 posti auto: 3 MOTO, 6 AUTO, 3 FURGONE ----------
-- OCCUPIED: M-01, A-01 (coerenti con le 2 sessioni attive)  -  MAINTENANCE: F-03
INSERT INTO parking_spots (code, vehicle_type, status) VALUES ('M-01', 'MOTO',    'OCCUPIED');
INSERT INTO parking_spots (code, vehicle_type, status) VALUES ('M-02', 'MOTO',    'FREE');
INSERT INTO parking_spots (code, vehicle_type, status) VALUES ('M-03', 'MOTO',    'FREE');
INSERT INTO parking_spots (code, vehicle_type, status) VALUES ('A-01', 'AUTO',    'OCCUPIED');
INSERT INTO parking_spots (code, vehicle_type, status) VALUES ('A-02', 'AUTO',    'FREE');
INSERT INTO parking_spots (code, vehicle_type, status) VALUES ('A-03', 'AUTO',    'FREE');
INSERT INTO parking_spots (code, vehicle_type, status) VALUES ('A-04', 'AUTO',    'FREE');
INSERT INTO parking_spots (code, vehicle_type, status) VALUES ('A-05', 'AUTO',    'FREE');
INSERT INTO parking_spots (code, vehicle_type, status) VALUES ('A-06', 'AUTO',    'FREE');
INSERT INTO parking_spots (code, vehicle_type, status) VALUES ('F-01', 'FURGONE', 'FREE');
INSERT INTO parking_spots (code, vehicle_type, status) VALUES ('F-02', 'FURGONE', 'FREE');
INSERT INTO parking_spots (code, vehicle_type, status) VALUES ('F-03', 'FURGONE', 'MAINTENANCE');

-- ---------- Abbonamento attivo: mario, targa AB123CD, valido da 30 giorni fa a +335 giorni ----------
INSERT INTO subscriptions (user_id, license_plate, valid_from, valid_until, active) VALUES
  ((SELECT id FROM users WHERE username = 'mario'), 'AB123CD',
   DATEADD('DAY', -30, CURRENT_DATE), DATEADD('DAY', 335, CURRENT_DATE), TRUE);

-- ---------- 2 sessioni ATTIVE (orari relativi all'avvio) ----------
-- mario, AB123CD (abbonato) in A-01 da 2 ore
INSERT INTO parking_sessions (license_plate, vehicle_type, entry_time, exit_time, total_cost, status, spot_id, user_id) VALUES
  ('AB123CD', 'AUTO', DATEADD('MINUTE', -120, LOCALTIMESTAMP), NULL, NULL, 'ACTIVE',
   (SELECT id FROM parking_spots WHERE code = 'A-01'), (SELECT id FROM users WHERE username = 'mario'));
-- luigi, EF456GH in M-01 da 3h20m
INSERT INTO parking_sessions (license_plate, vehicle_type, entry_time, exit_time, total_cost, status, spot_id, user_id) VALUES
  ('EF456GH', 'MOTO', DATEADD('MINUTE', -200, LOCALTIMESTAMP), NULL, NULL, 'ACTIVE',
   (SELECT id FROM parking_spots WHERE code = 'M-01'), (SELECT id FROM users WHERE username = 'luigi'));

-- ---------- 3 sessioni COMPLETATE (storico, entro gli ultimi 30 giorni) ----------
-- luigi, GH789IL AUTO in A-02: 5 giorni fa 09:00 -> 11:30 = 2h30 -> 3h x 3.00 = 9.00
INSERT INTO parking_sessions (license_plate, vehicle_type, entry_time, exit_time, total_cost, status, spot_id, user_id) VALUES
  ('GH789IL', 'AUTO',
   DATEADD('MINUTE', 540, CAST(DATEADD('DAY', -5, CURRENT_DATE) AS TIMESTAMP)),
   DATEADD('MINUTE', 690, CAST(DATEADD('DAY', -5, CURRENT_DATE) AS TIMESTAMP)),
   9.00, 'COMPLETED',
   (SELECT id FROM parking_spots WHERE code = 'A-02'), (SELECT id FROM users WHERE username = 'luigi'));
-- luigi, EF456GH MOTO in M-02: 3 giorni fa 14:00 -> 15:10 = 1h10 -> 2h x 1.50 = 3.00
INSERT INTO parking_sessions (license_plate, vehicle_type, entry_time, exit_time, total_cost, status, spot_id, user_id) VALUES
  ('EF456GH', 'MOTO',
   DATEADD('MINUTE', 840, CAST(DATEADD('DAY', -3, CURRENT_DATE) AS TIMESTAMP)),
   DATEADD('MINUTE', 910, CAST(DATEADD('DAY', -3, CURRENT_DATE) AS TIMESTAMP)),
   3.00, 'COMPLETED',
   (SELECT id FROM parking_spots WHERE code = 'M-02'), (SELECT id FROM users WHERE username = 'luigi'));
-- ingresso manuale dell'operatore, XY987ZW FURGONE in F-01, a cavallo della mezzanotte:
-- 2 giorni fa 22:15 -> ieri 01:00 = 2h45 -> 3h x 4.50 = 13.50
INSERT INTO parking_sessions (license_plate, vehicle_type, entry_time, exit_time, total_cost, status, spot_id, user_id) VALUES
  ('XY987ZW', 'FURGONE',
   DATEADD('MINUTE', 1335, CAST(DATEADD('DAY', -2, CURRENT_DATE) AS TIMESTAMP)),
   DATEADD('MINUTE', 1500, CAST(DATEADD('DAY', -2, CURRENT_DATE) AS TIMESTAMP)),
   13.50, 'COMPLETED',
   (SELECT id FROM parking_spots WHERE code = 'F-01'), (SELECT id FROM users WHERE username = 'operator'));
