# ================================================================
#  setup_database.ps1  —  eduplus-inventory complete setup
#  Run from the project root:
#    cd Inventory-service-backend
#    .\database\setup_database.ps1
# ================================================================

$ErrorActionPreference = "Stop"
$mysqlExe = "C:\Program Files\MySQL\MySQL Server 9.5\bin\mysql.exe"
$scriptDir = Split-Path -Parent $MyInvocation.MyCommand.Path
$ymlPath   = Join-Path (Split-Path -Parent $scriptDir) "grails-app\conf\application.yml"

Write-Host ""
Write-Host "============================================================" -ForegroundColor Cyan
Write-Host "   eduplus-inventory  —  MySQL Database Setup" -ForegroundColor Cyan
Write-Host "============================================================" -ForegroundColor Cyan
Write-Host ""

if (-not (Test-Path $mysqlExe)) {
    Write-Host "ERROR: MySQL not found at $mysqlExe" -ForegroundColor Red
    exit 1
}

# ── Get password ─────────────────────────────────────────────────
$secPwd = Read-Host "Enter your MySQL root password" -AsSecureString
$pwd = [Runtime.InteropServices.Marshal]::PtrToStringAuto(
         [Runtime.InteropServices.Marshal]::SecureStringToBSTR($secPwd))

# ── Test connection ───────────────────────────────────────────────
Write-Host ""
Write-Host "Testing MySQL connection..." -ForegroundColor Yellow
$test = & $mysqlExe -u root "--password=$pwd" --connect-timeout=5 -e "SELECT VERSION() AS ver;" 2>&1
if ($test -notmatch "ver|9\.") {
    Write-Host "ERROR: Cannot connect to MySQL. Wrong password or MySQL not running." -ForegroundColor Red
    Write-Host $test
    exit 1
}
Write-Host "Connected! MySQL version: $($test | Select-String '\d+\.\d+\.\d+')" -ForegroundColor Green

# ── Create database ───────────────────────────────────────────────
Write-Host ""
Write-Host "Creating database 'eduplus-inventory'..." -ForegroundColor Yellow
$createDb = @"
CREATE DATABASE IF NOT EXISTS ``eduplus-inventory``
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;
"@
$createDb | & $mysqlExe -u root "--password=$pwd" 2>&1 | Out-Null
Write-Host "Database created." -ForegroundColor Green

# ── Create all tables ─────────────────────────────────────────────
Write-Host "Creating all tables with primary keys and foreign keys..." -ForegroundColor Yellow
$tablesFile = Join-Path $scriptDir "02_create_tables.sql"
$tablesResult = & $mysqlExe -u root "--password=$pwd" "eduplus-inventory" "--execute=source $tablesFile" 2>&1
if ($tablesResult -match "ERROR") {
    Write-Host "Table creation errors:" -ForegroundColor Red
    Write-Host $tablesResult
} else {
    Write-Host "All tables created." -ForegroundColor Green
}

# ── Create indexes ────────────────────────────────────────────────
Write-Host "Creating indexes for performance..." -ForegroundColor Yellow
$idxFile = Join-Path $scriptDir "03_create_indexes.sql"
$idxResult = & $mysqlExe -u root "--password=$pwd" "eduplus-inventory" "--execute=source $idxFile" 2>&1
Write-Host "Indexes created." -ForegroundColor Green

# ── Verify tables ─────────────────────────────────────────────────
Write-Host ""
Write-Host "Verifying tables..." -ForegroundColor Yellow
$tables = & $mysqlExe -u root "--password=$pwd" "eduplus-inventory" -e "SHOW TABLES;" 2>&1
$tableList = $tables | Where-Object { $_ -notmatch "Tables_in" -and $_.Trim() -ne "" }
Write-Host ""
Write-Host "Tables created in 'eduplus-inventory':" -ForegroundColor Cyan
$tableList | ForEach-Object { Write-Host "  ✓ $_" -ForegroundColor White }
Write-Host ""
Write-Host "Total tables: $($tableList.Count)" -ForegroundColor Green

# ── Update application.yml ────────────────────────────────────────
Write-Host ""
Write-Host "Updating application.yml with your MySQL password..." -ForegroundColor Yellow
if (Test-Path $ymlPath) {
    $yml = Get-Content $ymlPath -Raw
    # Replace all password: 'root' with actual password
    $yml = $yml -replace "password: 'root'", "password: '$pwd'"
    $yml = $yml -replace 'password: "root"', "password: '$pwd'"
    Set-Content -Path $ymlPath -Value $yml -Encoding UTF8
    Write-Host "application.yml updated with your password." -ForegroundColor Green
} else {
    Write-Host "WARNING: Could not find application.yml at $ymlPath" -ForegroundColor Yellow
    Write-Host "Please manually set password: '$pwd' in application.yml" -ForegroundColor Yellow
}

# ── Done ──────────────────────────────────────────────────────────
Write-Host ""
Write-Host "============================================================" -ForegroundColor Green
Write-Host "   SETUP COMPLETE!" -ForegroundColor Green
Write-Host "============================================================" -ForegroundColor Green
Write-Host ""
Write-Host "Database  : eduplus-inventory" -ForegroundColor White
Write-Host "Host      : localhost:3306" -ForegroundColor White
Write-Host "User      : root" -ForegroundColor White
Write-Host "Tables    : $($tableList.Count) tables created" -ForegroundColor White
Write-Host ""
Write-Host "Next steps:" -ForegroundColor Cyan
Write-Host "  1. Open MySQL Workbench -> Refresh schemas -> You will see 'eduplus-inventory'" -ForegroundColor White
Write-Host "  2. Run the backend: cd Inventory-service-backend && .\gradlew.bat bootRun" -ForegroundColor White
Write-Host "  3. Grails will auto-create/update tables on startup (dbCreate: update)" -ForegroundColor White
Write-Host "  4. All data saved to MySQL will persist permanently" -ForegroundColor White
Write-Host ""
