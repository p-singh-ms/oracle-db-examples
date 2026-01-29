-- Oracle checks (Oracle-compatible SQL)
set pagesize 0
set feedback off
set verify off
set heading off
set echo off
SELECT 'employees.count' || '|' || TO_CHAR(COUNT(*))
FROM employees;

SELECT 'employees.min_id' || '|' || TO_CHAR(MIN(employee_id))
FROM employees;

SELECT 'employees.max_id' || '|' || TO_CHAR(MAX(employee_id))
FROM employees;

SELECT 'employees.sample_100' || '|' ||
	TO_CHAR(employee_id) || '|' || first_name || '|' || last_name || '|' || email || '|' || TO_CHAR(salary)
FROM employees
WHERE employee_id = 100;

SELECT 'employees.sample_101' || '|' ||
	TO_CHAR(employee_id) || '|' || first_name || '|' || last_name || '|' || email || '|' || TO_CHAR(salary)
FROM employees
WHERE employee_id = 101;

SELECT 'employees.sum_salary' || '|' || TO_CHAR(NVL(SUM(salary), 0))
FROM employees;

SELECT 'employees.avg_salary' || '|' || TO_CHAR(NVL(AVG(salary), 0))
FROM employees;

exit
