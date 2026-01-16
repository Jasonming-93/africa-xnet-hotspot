# Setup Local Database After MySQL Installation
# Run this after MySQL is installed

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "Setting Up Local Databases" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# Test MySQL connection
Write-Host "Testing MySQL connection..." -ForegroundColor Yellow
try {
    $mysqlTest = mysql --version 2>&1
    if ($LASTEXITCODE -eq 0) {
        Write-Host "[OK] MySQL is installed: $mysqlTest" -ForegroundColor Green
    }
    else {
        throw "MySQL not found"
    }
}
catch {
    Write-Host "[ERROR] MySQL not found in PATH" -ForegroundColor Red
    Write-Host "Please close all PowerShell windows and open a new one" -ForegroundColor Yellow
    pause
    exit 1
}

Write-Host ""
Write-Host "Creating databases and users..." -ForegroundColor Yellow
Write-Host "You will be prompted for MySQL root password (should be: root)" -ForegroundColor Cyan
Write-Host ""

# Create SQL script
$sqlScript = @"
-- Create databases
CREATE DATABASE IF NOT EXISTS hotspot CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS radius CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- Create users and grant privileges
CREATE USER IF NOT EXISTS 'hotspot'@'localhost' IDENTIFIED BY 'ETNet@2024!';
GRANT ALL PRIVILEGES ON hotspot.* TO 'hotspot'@'localhost';

CREATE USER IF NOT EXISTS 'radius'@'localhost' IDENTIFIED BY 'ETNet@2024!';
GRANT ALL PRIVILEGES ON radius.* TO 'radius'@'localhost';

FLUSH PRIVILEGES;

-- Show created databases
SHOW DATABASES;

-- Show users
SELECT User, Host FROM mysql.user WHERE User IN ('hotspot', 'radius');
"@

$sqlFile = "C:\Temp\ISP-Downloads\init-database.sql"
$sqlScript | Out-File -FilePath $sqlFile -Encoding UTF8

Write-Host "Executing SQL script..." -ForegroundColor Cyan
mysql -u root -p < $sqlFile

if ($LASTEXITCODE -eq 0) {
    Write-Host ""
    Write-Host "[OK] Databases created successfully!" -ForegroundColor Green
    Write-Host ""
    Write-Host "Created:" -ForegroundColor Cyan
    Write-Host "  - Database: hotspot" -ForegroundColor White
    Write-Host "  - Database: radius" -ForegroundColor White
    Write-Host "  - User: hotspot@localhost (password: ETNet@2024!)" -ForegroundColor White
    Write-Host "  - User: radius@localhost (password: ETNet@2024!)" -ForegroundColor White
}
else {
    Write-Host "[ERROR] Failed to create databases" -ForegroundColor Red
    pause
    exit 1
}

Write-Host ""
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "Database Setup Complete!" -ForegroundColor Green
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""
Write-Host "Next steps:" -ForegroundColor Yellow
Write-Host "1. Update application configuration files" -ForegroundColor White
Write-Host "2. Restart backend services" -ForegroundColor White
Write-Host ""
pause
