# Система за управление на банкови кредити

Курсова работа по Основи на програмирането. Java Swing, JDBC, MS SQL Server.
Използва една таблица dbo.Loans в BankLoansDB. Поддържа SELECT, INSERT,
DELETE и допълнителното UPDATE. Всички данни са учебни и измислени.

## Стартиране във VS Code под Windows

1. Инсталирайте JDK 17 или 21 и Extension Pack for Java във VS Code.
2. Разархивирайте проекта и отворете папката BankLoansProject чрез File > Open Folder.
3. От линка в указанията на преподавателя изтеглете Microsoft JDBC Driver 12.6:
   https://learn.microsoft.com/en-us/sql/connect/jdbc/microsoft-jdbc-driver-for-sql-server?view=sql-server-ver16
4. От архива копирайте JAR файла за Java 11+ (mssql-jdbc-12.6.x.jre11.jar) в lib.
   За Windows Authentication копирайте и съответния x64 файл mssql-jdbc_auth-*.dll
   от auth/x64 в lib. Версията на DLL трябва да съвпада с JAR, а архитектурата с JDK.
5. Базата BankLoansDB трябва да съществува. При нужда изпълнете BankLoansDB.sql в SSMS.
6. За SQL Server Express: в SQL Server Configuration Manager проверете дали TCP/IP
   за SQLEXPRESS е разрешен. Ако го включите, рестартирайте само SQL Server (SQLEXPRESS).
   За връзка по име на инстанция може да е необходим SQL Server Browser.
   Алтернативно използвайте действителния TCP порт на инстанцията в db.properties:
   jdbc:sqlserver://localhost:PORT;databaseName=BankLoansDB;encrypt=true;trustServerCertificate=true;loginTimeout=5;
   Не е нужно да отваряте портове към интернет.
7. Изберете Run and Debug > Bank Loans и натиснете F5.

Настройките по подразбиране са за локалния SQLEXPRESS и Windows Authentication.
Не се изисква парола при тази настройка. Ако използвате SQL Authentication, попълнете
db.properties локално, без да споделяте паролата.

За тест: добавете измислен кредит, редактирайте го и го изтрийте. Обновете таблицата.
