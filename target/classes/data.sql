-- Update admin_demo user to have ADMIN role
-- This runs after Hibernate schema creation
UPDATE users SET role = 'ADMIN' WHERE username = 'admin_demo';
