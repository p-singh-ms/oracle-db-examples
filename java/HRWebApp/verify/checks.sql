-- Shared SQL checks (intended to be run in both Oracle and Postgres)
-- Returns labeled rows for easy diffing.

SELECT 'employees.count' AS check_name, COUNT(*)::text AS check_value
FROM employees;

SELECT 'employees.min_id' AS check_name, MIN(employee_id)::text AS check_value
FROM employees;

SELECT 'employees.max_id' AS check_name, MAX(employee_id)::text AS check_value
FROM employees;

SELECT 'employees.sample_100' AS check_name,
       (employee_id || '|' || first_name || '|' || last_name || '|' || email || '|' || salary)::text AS check_value
FROM employees
WHERE employee_id = 100;

SELECT 'employees.sample_101' AS check_name,
       (employee_id || '|' || first_name || '|' || last_name || '|' || email || '|' || salary)::text AS check_value
FROM employees
WHERE employee_id = 101;

SELECT 'employees.sum_salary' AS check_name, COALESCE(SUM(salary), 0)::text AS check_value
FROM employees;

SELECT 'employees.avg_salary' AS check_name, COALESCE(AVG(salary), 0)::text AS check_value
FROM employees;
