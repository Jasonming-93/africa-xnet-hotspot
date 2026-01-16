# ISP Development Environment Auto-Installer
# Requires Administrator privileges

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "ISP Development Environment Installer" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# Check Administrator privileges
$isAdmin = ([Security.Principal.WindowsPrincipal] [Security.Principal.WindowsIdentity]::GetCurrent()).IsInRole([Security.Principal.WindowsBuiltInRole]::Administrator)
if (-not $isAdmin) {
    Write-Host "ERROR: This script requires Administrator privileges!" -ForegroundColor Red
    Write-Host "Please right-click PowerShell and select 'Run as Administrator'" -ForegroundColor Yellow
    pause
    exit 1
}

Write-Host "[OK] Administrator check passed" -ForegroundColor Green
Write-Host ""

# 1. Install Chocolatey
Write-Host "Step 1/4: Installing Chocolatey package manager..." -ForegroundColor Yellow
try {
    $chocoVersion = choco --version 2>$null
    if ($chocoVersion) {
        Write-Host "[OK] Chocolatey already installed (version: $chocoVersion)" -ForegroundColor Green
    }
} catch {
    Write-Host "Installing Chocolatey..." -ForegroundColor Cyan
    Set-ExecutionPolicy Bypass -Scope Process -Force
    [System.Net.ServicePointManager]::SecurityProtocol = [System.Net.ServicePointManager]::SecurityProtocol -bor 3072
    iex ((New-Object System.Net.WebClient).DownloadString('https://community.chocolatey.org/install.ps1'))
    
    # Refresh environment variables
    $env:Path = [System.Environment]::GetEnvironmentVariable("Path","Machine") + ";" + [System.Environment]::GetEnvironmentVariable("Path","User")
    
    Write-Host "[OK] Chocolatey installed successfully" -ForegroundColor Green
}
Write-Host ""

# 2. Install Java 17
Write-Host "Step 2/4: Installing Java 17 JDK..." -ForegroundColor Yellow
try {
    $javaVersion = java -version 2>&1 | Select-String "version"
    if ($javaVersion -match "17\.") {
        Write-Host "[OK] Java 17 already installed" -ForegroundColor Green
    } else {
        throw "Need to install Java 17"
    }
} catch {
    Write-Host "Installing Temurin JDK 17 via Chocolatey..." -ForegroundColor Cyan
    choco install temurin17 -y
    
    # Refresh environment variables
    $env:Path = [System.Environment]::GetEnvironmentVariable("Path","Machine") + ";" + [System.Environment]::GetEnvironmentVariable("Path","User")
    
    Write-Host "[OK] Java 17 installed successfully" -ForegroundColor Green
}
Write-Host ""

# 3. Install Maven
Write-Host "Step 3/4: Installing Apache Maven..." -ForegroundColor Yellow
try {
    $mvnVersion = mvn -version 2>$null
    if ($mvnVersion) {
        Write-Host "[OK] Maven already installed" -ForegroundColor Green
    }
} catch {
    Write-Host "Installing Maven via Chocolatey..." -ForegroundColor Cyan
    choco install maven -y
    
    # Refresh environment variables
    $env:Path = [System.Environment]::GetEnvironmentVariable("Path","Machine") + ";" + [System.Environment]::GetEnvironmentVariable("Path","User")
    
    Write-Host "[OK] Maven installed successfully" -ForegroundColor Green
}
Write-Host ""

# 4. Install MySQL
Write-Host "Step 4/4: Installing MySQL..." -ForegroundColor Yellow
try {
    $mysqlVersion = mysql --version 2>$null
    if ($mysqlVersion) {
        Write-Host "[OK] MySQL already installed" -ForegroundColor Green
    }
} catch {
    Write-Host "Installing MySQL via Chocolatey..." -ForegroundColor Cyan
    choco install mysql -y
    
    # Refresh environment variables
    $env:Path = [System.Environment]::GetEnvironmentVariable("Path","Machine") + ";" + [System.Environment]::GetEnvironmentVariable("Path","User")
    
    Write-Host "[OK] MySQL installed successfully" -ForegroundColor Green
    Write-Host ""
    Write-Host "IMPORTANT:" -ForegroundColor Yellow
    Write-Host "1. MySQL root password has been auto-generated" -ForegroundColor Yellow
    Write-Host "2. To reset password, run:" -ForegroundColor Yellow
    Write-Host "   mysqladmin -u root password 'root'" -ForegroundColor Cyan
}
Write-Host ""

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "Installation Complete!" -ForegroundColor Green
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""
Write-Host "Please close this window and verify in a NEW PowerShell:" -ForegroundColor Yellow
Write-Host "  java -version" -ForegroundColor Cyan
Write-Host "  mvn -version" -ForegroundColor Cyan
Write-Host "  mysql --version" -ForegroundColor Cyan
Write-Host ""
Write-Host "Press any key to exit..." -ForegroundColor Gray
pause
