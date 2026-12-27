-- Only a manager can add users, so the first one has to come with the database.
INSERT INTO users (full_name, email, role)
VALUES ('Fleet Manager', 'manager@fleetkeeper.local', 'MANAGER');
