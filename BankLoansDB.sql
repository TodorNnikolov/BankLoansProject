-- Курсова работа: Система за управление на банкови кредити
-- MS SQL Server
-- Създаване на база данни, без изтриване на съществуващи данни.
IF DB_ID(N'BankLoansDB') IS NULL
    CREATE DATABASE BankLoansDB;
GO

USE BankLoansDB;
GO

-- Единствена таблица в базата данни.
IF OBJECT_ID(N'dbo.Loans', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.Loans (
        LoanID INT IDENTITY(1,1) PRIMARY KEY,
        ClientName NVARCHAR(100) NOT NULL,
        LoanType NVARCHAR(50) NOT NULL,
        Amount DECIMAL(18,2) NOT NULL CHECK (Amount > 0),
        InterestRate DECIMAL(5,2) NOT NULL CHECK (InterestRate BETWEEN 0 AND 100),
        TermMonths INT NOT NULL CHECK (TermMonths > 0),
        Status NVARCHAR(30) NOT NULL
    );

    -- Изцяло измислени тестови данни. Сумите са в EUR.
    INSERT INTO dbo.Loans
        (ClientName, LoanType, Amount, InterestRate, TermMonths, Status)
    VALUES
        (N'Клиент 001', N'Потребителски', 12000.00, 6.50, 60, N'Активен'),
        (N'Клиент 002', N'Ипотечен', 150000.00, 3.10, 300, N'Активен'),
        (N'Клиент 003', N'Инвестиционен', 250000.00, 4.20, 120, N'В процес'),
        (N'Клиент 004', N'Оборотен', 50000.00, 5.00, 36, N'Активен'),
        (N'Клиент 005', N'Потребителски', 5000.00, 7.20, 24, N'Погасен'),
        (N'Клиент 006', N'Ипотечен', 95000.00, 3.40, 240, N'Отказан');
END;
GO

-- Проверка на резултата.
SELECT LoanID, ClientName, LoanType, Amount, InterestRate, TermMonths, Status
FROM dbo.Loans
ORDER BY LoanID;
GO
