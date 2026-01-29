-- Seed data for HRWebApp (Postgres 15+)

INSERT INTO employees (employee_id, first_name, last_name, email, phone_number, job_id, salary) VALUES
  (100, 'Steven', 'King', 'SKING@example.com', '515.123.4567', 'AD_PRES', 24000.00),
  (101, 'Neena', 'Kochhar', 'NKOCHHAR@example.com', '515.123.4568', 'AD_VP', 17000.00),
  (102, 'Lex', 'De Haan', 'LDEHAAN@example.com', '515.123.4569', 'AD_VP', 17000.00),
  (103, 'Alexander', 'Hunold', 'AHUNOLD@example.com', '590.423.4567', 'IT_PROG', 9000.00),
  (104, 'Bruce', 'Ernst', 'BERNST@example.com', '590.423.4568', 'IT_PROG', 6000.00),
  (105, 'David', 'Austin', 'DAUSTIN@example.com', '590.423.4569', 'IT_PROG', 4800.00),
  (106, 'Valli', 'Pataballa', 'VPATABAL@example.com', '590.423.4560', 'IT_PROG', 4800.00),
  (107, 'Diana', 'Lorentz', 'DLORENTZ@example.com', '590.423.5567', 'IT_PROG', 4200.00),
  (108, 'Nancy', 'Greenberg', 'NGREENBE@example.com', '515.124.4569', 'FI_MGR', 12000.00),
  (109, 'Daniel', 'Faviet', 'DFAVIET@example.com', '515.124.4169', 'FI_ACCOUNT', 9000.00);
