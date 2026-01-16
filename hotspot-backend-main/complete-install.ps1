# Complete Maven and MySQL Installation
# Run as Administrator

Write-Host "Completing Maven and MySQL Installation..." -ForegroundColor Cyan
Write-Host ""

# Check Administrator
$isAdmin = ([Security.Principal.WindowsPrincipal] [Security.Principal.WindowsIdentity]::GetCurrent()).IsInRole([Security.Principal.WindowsBuiltInRole]::Administrator)
if (-not $isAdmin) {
    Write-Host "ERROR: Requires Administrator!" -ForegroundColor Red
    pause
    exit 1
}

# 1. Install Maven
Write-Host "Step 1/2: Installing Maven..." -ForegroundColor Yellow
$mavenZip = "C:\Temp\ISP-Downloads\apache-maven.zip"
$mavenDir = "C:\Program Files\Apache\maven"

if (Test-Path $mavenZip) {
    Write-Host "Extracting Maven..." -ForegroundColor Cyan
    if (-not (Test-Path $mavenDir)) {
        New-Item -ItemType Directory -Path $mavenDir -Force | Out-Null
    }
    Expand-Archive -Path $mavenZip -DestinationPath $mavenDir -Force
    
    # Add to PATH
    $mavenBin = "$mavenDir\apache-maven-3.9.9\bin"
    $machinePath = [System.Environment]::GetEnvironmentVariable('Path', 'Machine')
    if ($machinePath -notlike "*$mavenBin*") {
        [System.Environment]::SetEnvironmentVariable('Path', "$machinePath;$mavenBin", 'Machine')
        Write-Host "[OK] Maven installed and added to PATH" -ForegroundColor Green
    }
    else {
        Write-Host "[OK] Maven already in PATH" -ForegroundColor Green
    }
}
else {
    Write-Host "[SKIP] Maven zip not found, downloading..." -ForegroundColor Yellow
    Invoke-WebRequest -Uri "https://archive.apache.org/dist/maven/maven-3/3.9.9/binaries/apache-maven-3.9.9-bin.zip" -OutFile $mavenZip -UseBasicParsing
    Expand-Archive -Path $mavenZip -DestinationPath $mavenDir -Force
    $mavenBin = "$mavenDir\apache-maven-3.9.9\bin"
    $machinePath = [System.Environment]::GetEnvironmentVariable('Path', 'Machine')
    [System.Environment]::SetEnvironmentVariable('Path', "$machinePath;$mavenBin", 'Machine')
    Write-Host "[OK] Maven installed" -ForegroundColor Green
}
Write-Host ""

# 2. Download MySQL Installer
Write-Host "Step 2/2: Downloading MySQL Installer..." -ForegroundColor Yellow
$mysqlInstaller = "C:\Temp\ISP-Downloads\mysql-installer.msi"

if (-not (Test-Path $mysqlInstaller)) {
    Write-Host "Downloading MySQL..." -ForegroundColor Cyan
    Invoke-WebRequest -Uri "https://dev.mysql.com/get/Downloads/MySQLInstaller/mysql-installer-community-8.0.40.0.msi" -OutFile $mysqlInstaller -UseBasicParsing
}

Write-Host "Launching MySQL Installer..." -ForegroundColor Cyan
Write-Host ""
Write-Host "IMPORTANT: In the MySQL installer:" -ForegroundColor Yellow
Write-Host "  1. Choose 'Server only'" -ForegroundColor Yellow
Write-Host "  2. Set root password to: root" -ForegroundColor Yellow
Write-Host "  3. Complete the installation" -ForegroundColor Yellow
Write-Host ""

Start-Process $mysqlInstaller -Wait

Write-Host ""
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "Installation Complete!" -ForegroundColor Green
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""
Write-Host "Please CLOSE ALL PowerShell windows and open a NEW one" -ForegroundColor Yellow
Write-Host "Then verify:" -ForegroundColor Yellow
Write-Host "  java -version" -ForegroundColor Cyan
Write-Host "  mvn -version" -ForegroundColor Cyan
Write-Host "  mysql --version" -ForegroundColor Cyan
Write-Host ""
pause
