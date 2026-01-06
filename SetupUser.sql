USE master;
GO

-- 1. Đảm bảo Login 'student' tồn tại và Reset mật khẩu
IF EXISTS (SELECT * FROM sys.server_principals WHERE name = 'student')
BEGIN
    ALTER LOGIN [student] WITH PASSWORD = N'123456', CHECK_POLICY = OFF, CHECK_EXPIRATION = OFF;
    ALTER LOGIN [student] ENABLE;  -- Đảm bảo tài khoản được BẬT
END
ELSE
BEGIN
    CREATE LOGIN [student] WITH PASSWORD = N'123456', DEFAULT_DATABASE = [QLTV_01], CHECK_EXPIRATION = OFF, CHECK_POLICY = OFF;
END
GO

-- 2. Đảm bảo User 'student' tồn tại trong đúng Database
USE QLTV_01;
GO

IF NOT EXISTS (SELECT * FROM sys.database_principals WHERE name = 'student')
BEGIN
    CREATE USER [student] FOR LOGIN [student];
END
ELSE
BEGIN
    -- Fix lỗi user mồ côi (nếu có)
    ALTER USER [student] WITH LOGIN = [student];
END
GO

-- 3. Cấp quyền
ALTER ROLE [db_owner] ADD MEMBER [student];
GO

PRINT '=== DA RESET TAI KHOAN STUDENT THANH CONG ===';
