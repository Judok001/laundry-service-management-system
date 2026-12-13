param([switch] $Demo)

$ErrorActionPreference = 'Stop'
$outputPath = Join-Path $PSScriptRoot 'out'
$driverVersion = '3.5.11'
$driverDirectory = Join-Path $PSScriptRoot 'lib'
$driverPath = Join-Path $driverDirectory "mariadb-java-client-$driverVersion.jar"
$driverHash = '42604178B9E57EC08EE0035079961516F086E455D0141F0B22C6EFF29FB2FFF4'

if (-not $Demo -and -not (Test-Path -LiteralPath $driverPath)) {
    New-Item -ItemType Directory -Force -Path $driverDirectory | Out-Null
    $downloadPath = Join-Path $driverDirectory ([guid]::NewGuid().ToString('N') + '.tmp')
    try {
        Write-Host "Downloading MariaDB Connector/J $driverVersion..."
        $driverUrl = "https://repo.maven.apache.org/maven2/org/mariadb/jdbc/mariadb-java-client/$driverVersion/mariadb-java-client-$driverVersion.jar"
        Invoke-WebRequest -UseBasicParsing -Uri $driverUrl -OutFile $downloadPath -TimeoutSec 30
        if ((Get-FileHash -LiteralPath $downloadPath -Algorithm SHA256).Hash -ne $driverHash) {
            throw 'The downloaded MariaDB driver did not match its expected SHA-256 hash.'
        }
        Move-Item -LiteralPath $downloadPath -Destination $driverPath
    } finally {
        if (Test-Path -LiteralPath $downloadPath) {
            Remove-Item -LiteralPath $downloadPath
        }
    }
}

$sourceFiles = @(
    (Get-ChildItem -LiteralPath (Join-Path $PSScriptRoot 'gui') -Filter '*.java').FullName
    (Join-Path $PSScriptRoot 'laundry/db/LaundryDatabase.java')
)
& javac --release 17 -d $outputPath $sourceFiles
if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }

if ($Demo) {
    & java -cp $outputPath gui.MainDashboard --demo
} else {
    & java -cp "$outputPath;$driverPath" gui.MainDashboard
}
exit $LASTEXITCODE
