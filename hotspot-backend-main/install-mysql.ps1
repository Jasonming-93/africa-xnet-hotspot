# Install MySQL and Setup Local Database
# Run as Administrator

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "MySQL Installation and Setup" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# Check Administrator
$isAdmin = ([Security.Principal.WindowsPrincipal] [Security.Principal.WindowsIdentity]::GetCurrent()).IsInRole([Security.Principal.WindowsBuiltInRole]::Administrator)
if (-not $isAdmin) {
    Write-Host "ERROR: Requires Administrator!" -ForegroundColor Red
    pause
    exit 1
}

$downloadDir = "C:\Temp\ISP-Downloads"
if (-not (Test-Path $downloadDir)) {
    New-Item -ItemType Directory -Path $downloadDir | Out-Null
}

# Download MySQL Installer
Write-Host "Downloading MySQL Installer..." -ForegroundColor Yellow
$mysqlInstaller = "$downloadDir\mysql-installer.msi"

if (-not (Test-Path $mysqlInstaller)) {
    Write-Host "Downloading from MySQL official site..." -ForegroundColor Cyan
    try {
        Invoke-WebRequest -Uri "https://dev.mysql.com/get/Downloads/MySQLInstaller/mysql-installer-community-8.0.40.0.msi" -OutFile $mysqlInstaller -UseBasicParsing
        Write-Host "[OK] Download complete" -ForegroundColor Green
    }
    catch {
        Write-Host "[ERROR] Download failed: $_" -ForegroundColor Red
        Write-Host "Please download manually from: https://dev.mysql.com/downloads/installer/" -ForegroundColor Yellow
        pause
        exit 1
    }
}
else {
    Write-Host "[OK] MySQL installer already downloaded" -ForegroundColor Green
}

Write-Host ""
Write-Host "Launching MySQL Installer..." -ForegroundColor Yellow
Write-Host ""
Write-Host "IMPORTANT: Please follow these steps in the installer:" -ForegroundColor Yellow
Write-Host "  1. Choose Setup Type: 'Server only' (recommended)" -ForegroundColor Cyan
Write-Host "  2. Click 'Next' through installation" -ForegroundColor Cyan
Write-Host "  3. Type and Networking: Keep defaults (Port 3306)" -ForegroundColor Cyan
Write-Host "  4. Authentication Method: Use Strong Password Encryption" -ForegroundColor Cyan
Write-Host "  5. Accounts and Roles:" -ForegroundColor Cyan
Write-Host "     - Root Password: root" -ForegroundColor Yellow
Write-Host "  6. Windows Service: Check 'Start MySQL Server at System Startup'" -ForegroundColor Cyan
Write-Host "  7. Click 'Execute' to apply configuration" -ForegroundColor Cyan
Write-Host "  8. Click 'Finish'" -ForegroundColor Cyan
Write-Host ""
Write-Host "Press any key to launch installer..." -ForegroundColor Gray
pause

Start-Process $mysqlInstaller -Wait

Write-Host ""
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "MySQL Installation Complete!" -ForegroundColor Green
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""
Write-Host "Press any key to continue with database setup..." -ForegroundColor Gray
pause
