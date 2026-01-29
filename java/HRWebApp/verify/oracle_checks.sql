-- Oracle wrapper for shared checks
set pagesize 0
set feedback off
set verify off
set heading off
set echo off
set colsep '|'

@verify/checks.sql

exit
