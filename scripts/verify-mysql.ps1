param(
    [Parameter(Mandatory = $true)]
    [string]$MySqlBin
)

$ErrorActionPreference = 'Stop'
$serverExe = (Resolve-Path -LiteralPath (Join-Path $MySqlBin 'mysqld.exe')).Path
$clientExe = (Resolve-Path -LiteralPath (Join-Path $MySqlBin 'mysql.exe')).Path
$repo = (Resolve-Path -LiteralPath (Join-Path $PSScriptRoot '..')).Path
$id = [Guid]::NewGuid().ToString('N')
$schema = "library_test_$id"
$testUser = "test_$($id.Substring(0, 24))"
$sandbox = Join-Path $repo ".mysql-test-$id"
$data = Join-Path $sandbox 'data'
$initSql = Join-Path $sandbox 'init.sql'
$queryOutput = Join-Path $sandbox 'query.txt'
$queryError = Join-Path $sandbox 'query-error.txt'
$rootPassword = [Guid]::NewGuid().ToString('N')
$testPassword = [Guid]::NewGuid().ToString('N')
$previousMySqlPassword = $env:MYSQL_PWD
$previousTestUrl = $env:LIBRARY_TEST_JDBC_URL
$previousTestUser = $env:LIBRARY_TEST_DB_USERNAME
$previousTestPassword = $env:LIBRARY_TEST_DB_PASSWORD
$server = $null
$ownsSandbox = $false

function Invoke-MySqlClient([string]$User, [string]$Query, [string]$Database = '') {
    $arguments = @('--no-defaults', '--protocol=TCP', '--host=127.0.0.1', "--port=$port",
        "--user=$User", '--connect-timeout=2', '--batch', '--raw', '--skip-column-names', "--execute=`"$Query`"")
    if ($Database) {
        $arguments += "--database=$Database"
    }
    $client = Start-Process -FilePath $clientExe -ArgumentList $arguments -WindowStyle Hidden -Wait -PassThru `
        -RedirectStandardOutput $queryOutput -RedirectStandardError $queryError
    if ($client.ExitCode -eq 0) {
        Get-Content -LiteralPath $queryOutput
    }
}

Push-Location -LiteralPath $repo
try {
    New-Item -ItemType Directory -Path $sandbox | Out-Null
    $ownsSandbox = $true
    $initialized = Start-Process -FilePath $serverExe -ArgumentList @(
        '--no-defaults', '--initialize-insecure', "--datadir=`"$data`"", "--log-error=`"$sandbox\initialize.log`""
    ) -WindowStyle Hidden -Wait -PassThru
    if ($initialized.ExitCode -ne 0) {
        throw "MySQL initialization failed with exit code $($initialized.ExitCode). Check the MySQL installation and write access to the checkout."
    }

    @"
ALTER USER 'root'@'localhost' IDENTIFIED BY '$rootPassword';
CREATE DATABASE $schema CHARACTER SET utf8mb4;
CREATE USER '$testUser'@'127.0.0.1' IDENTIFIED BY '$testPassword';
GRANT ALL PRIVILEGES ON $schema.* TO '$testUser'@'127.0.0.1';
"@ | Set-Content -LiteralPath $initSql -Encoding Ascii

    $listener = [System.Net.Sockets.TcpListener]::new([System.Net.IPAddress]::Loopback, 0)
    try {
        $listener.Start()
        $port = $listener.LocalEndpoint.Port
    } finally {
        $listener.Stop()
    }
    $server = Start-Process -FilePath $serverExe -ArgumentList @(
        '--no-defaults', '--persisted-globals-load=OFF', '--bind-address=127.0.0.1',
        "--port=$port", '--mysqlx=OFF', '--skip-log-bin',
        "--datadir=`"$data`"", "--init-file=`"$initSql`"", "--log-error=`"$sandbox\server.log`""
    ) -WindowStyle Hidden -PassThru

    $env:MYSQL_PWD = $testPassword
    $deadline = [DateTime]::UtcNow.AddSeconds(45)
    $identity = $null
    do {
        if ($server.HasExited) {
            throw "Disposable MySQL exited during startup with exit code $($server.ExitCode)."
        }
        $identity = Invoke-MySqlClient -User $testUser -Database $schema -Query (
            'SELECT DATABASE(), @@datadir, COUNT(*), VERSION() FROM information_schema.tables WHERE table_schema = DATABASE()'
        )
        if (-not $identity) {
            Start-Sleep -Milliseconds 300
        }
    } until ($identity -or [DateTime]::UtcNow -ge $deadline)

    $actualSchema, $actualData, $tableCount, $serverVersion = $identity -split "`t"
    $ownedData = $actualData -and ([IO.Path]::GetFullPath($actualData).TrimEnd('\','/') -eq $data)
    if ($actualSchema -ne $schema -or -not $ownedData -or $tableCount -ne '0' -or $serverVersion -notmatch '^8\.') {
        throw 'Could not verify the disposable MySQL 8 instance, data directory, and empty schema. Maven did not run.'
    }
    Remove-Item -LiteralPath $initSql -Force
    $env:MYSQL_PWD = $previousMySqlPassword
    $env:LIBRARY_TEST_JDBC_URL = "jdbc:mysql://127.0.0.1:$port/$schema"
    $env:LIBRARY_TEST_DB_USERNAME = $testUser
    $env:LIBRARY_TEST_DB_PASSWORD = $testPassword
    Write-Host "Verified disposable MySQL $serverVersion on loopback with an empty schema and a private data directory."

    & .\mvnw.cmd clean verify
    if ($LASTEXITCODE -ne 0) {
        throw "Maven clean verify failed with exit code $LASTEXITCODE. See target/surefire-reports."
    }
} finally {
    try {
        if ($server -and -not $server.HasExited) {
            if ($ownedData) {
                $env:MYSQL_PWD = $rootPassword
                Invoke-MySqlClient -User 'root' -Query 'SHUTDOWN' | Out-Null
            }
            if (-not $server.WaitForExit(5000)) {
                Stop-Process -InputObject $server -Force
                $server.WaitForExit()
            }
        }
    } finally {
        $env:MYSQL_PWD = $previousMySqlPassword
        $env:LIBRARY_TEST_JDBC_URL = $previousTestUrl
        $env:LIBRARY_TEST_DB_USERNAME = $previousTestUser
        $env:LIBRARY_TEST_DB_PASSWORD = $previousTestPassword
        try {
            if ($ownsSandbox -and (Test-Path -LiteralPath $sandbox)) {
                $resolvedSandbox = (Resolve-Path -LiteralPath $sandbox).Path
                if ($resolvedSandbox -ne (Join-Path $repo ".mysql-test-$id")) {
                    throw 'Unexpected MySQL scratch path.'
                }
                Remove-Item -LiteralPath $resolvedSandbox -Recurse -Force
            }
        } finally {
            Pop-Location
        }
    }
}
