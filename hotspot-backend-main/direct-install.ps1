# Direct Download and Install Script
# Requires Administrator privileges

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "Direct Download and Install" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# Check Administrator privileges
$isAdmin = ([Security.Principal.WindowsPrincipal] [Security.Principal.WindowsIdentity]::GetCurrent()).IsInRole([Security.Principal.WindowsBuiltInRole]::Administrator)
if (-not $isAdmin) {
    Write-Host "ERROR: This script requires Administrator privileges!" -ForegroundColor Red
    pause
    exit 1
}

# Create download directory
$downloadDir = "C:\Temp\ISP-Downloads"
if (-not (Test-Path $downloadDir)) {
    New-Item -ItemType Directory -Path $downloadDir | Out-Null
}

Write-Host "[OK] Download directory created: $downloadDir" -ForegroundColor Green
Write-Host ""

# 1. Download and Install Java 17
Write-Host "Step 1/3: Downloading and Installing Java 17..." -ForegroundColor Yellow
$javaInstaller = "$downloadDir\temurin-17-jdk.msi"
$javaUrl = "https://github.com/adoptium/temurin17-binaries/releases/download/jdk-17.0.13%2B11/OpenJDK17U-jdk_x64_windows_hotspot_17.0.13_11.msi"

try {
    Write-Host "Downloading Java 17 JDK..." -ForegroundColor Cyan
    Invoke-WebRequest -Uri $javaUrl -OutFile $javaInstaller -UseBasicParsing
    
    Write-Host "Installing Java 17..." -ForegroundColor Cyan
    Start-Process msiexec.exe -ArgumentList "/i `"$javaInstaller`" /quiet /norestart ADDLOCAL=FeatureMain,FeatureEnvironment,FeatureJarFileRunWith,FeatureJavaHome" -Wait
    
    Write-Host "[OK] Java 17 installed successfully" -ForegroundColor Green
} catch {
    Write-Host "[ERROR] Failed to install Java 17: $_" -ForegroundColor Red
}
Write-Host ""

# 2. Download and Install Maven
Write-Host "Step 2/3: Downloading and Installing Maven..." -ForegroundColor Yellow
$mavenZip = "$downloadDir\apache-maven.zip"
$mavenUrl = "https://dlcdn.apache.org/maven/maven-3/3.9.9/binaries/apache-maven-3.9.9-bin.zip"
$mavenInstallDir = "C:\Program Files\Apache\maven"

try {
    Write-Host "Downloading Maven..." -ForegroundColor Cyan
    Invoke-WebRequest -Uri $mavenUrl -OutFile $mavenZip -UseBasicParsing
    
    Write-Host "Extracting Maven..." -ForegroundColor Cyan
    if (-not (Test-Path $mavenInstallDir)) {
        New-Item -ItemType Directory -Path $mavenInstallDir -Force | Out-Null
    }
    Expand-Archive -Path $mavenZip -DestinationPath $mavenInstallDir -Force
    
    # Add to PATH
    $mavenBinPath = "$mavenInstallDir\apache-maven-3.9.9\bin"
    $currentPath = [System.Environment]::GetEnvironmentVariable('Path', 'Machine')
    if ($currentPath -notlike "*$mavenBinPath*") {
        [System.Environment]::SetEnvironmentVariable('Path', "$currentPath;$mavenBinPath", 'Machine')
    }
    
    Write-Host "[OK] Maven installed successfully" -ForegroundColor Green
} catch {
    Write-Host "[ERROR] Failed to install Maven: $_" -ForegroundColor Red
}
Write-Host ""

# 3. Download and Install MySQL
Write-Host "Step 3/3: Downloading and Installing MySQL..." -ForegroundColor Yellow
$mysqlInstaller = "$downloadDir\mysql-installer.msi"
$mysqlUrl = "https://dev.mysql.com/get/Downloads/MySQLInstaller/mysql-installer-community-8.0.40.0.msi"

try {
    Write-Host "Downloading MySQL..." -ForegroundColor Cyan
    Invoke-WebRequest -Uri $mysqlUrl -OutFile $mysqlInstaller -UseBasicParsing
    
    Write-Host "Installing MySQL..." -ForegroundColor Cyan
    Write-Host "NOTE: MySQL installer will open a GUI. Please follow the wizard:" -ForegroundColor Yellow
    Write-Host "  1. Choose 'Server only' or 'Developer Default'" -ForegroundColor Yellow
    Write-Host "  2. Set root password to: root" -ForegroundColor Yellow
    Write-Host "  3. Complete the installation" -ForegroundColor Yellow
    
    Start-Process $mysqlInstaller -Wait
    
    Write-Host "[OK] MySQL installer launched" -ForegroundColor Green
} catch {
    Write-Host "[ERROR] Failed to download MySQL: $_" -ForegroundColor Red
}
Write-Host ""

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "Installation Process Complete!" -ForegroundColor Green
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""
Write-Host "IMPORTANT: Please close ALL PowerShell windows and open a NEW one" -ForegroundColor Yellow
Write-Host "Then verify installation:" -ForegroundColor Yellow
Write-Host "  java -version" -ForegroundColor Cyan
Write-Host "  mvn -version" -ForegroundColor Cyan
Write-Host "  mysql --version" -ForegroundColor Cyan
Write-Host ""
Write-Host "Press any key to exit..." -ForegroundColor Gray
pause
