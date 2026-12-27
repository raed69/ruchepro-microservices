<#
  Lance RuchePro : infrastructure Docker, puis les services dans l'ordre.
  Chaque service doit répondre avant le lancement du suivant.

    .\start-all.ps1                                 tout lancer
    .\start-all.ps1 -Service notification-service   relancer un seul service (démo)
#>
param([string]$Service)

$ErrorActionPreference = 'Stop'
$racine = $PSScriptRoot
$logs = Join-Path $racine 'logs'
New-Item -ItemType Directory -Force -Path $logs | Out-Null

# config-service en premier (il donne leur configuration aux autres), gateway en dernier.
$services = @(
    @{ Nom = 'config-service';       Port = 9999 },
    @{ Nom = 'discovery-service';    Port = 8761 },
    @{ Nom = 'auth-service';         Port = 8081 },
    @{ Nom = 'rucher-service';       Port = 8082 },
    @{ Nom = 'visite-service';       Port = 8083 },
    @{ Nom = 'notification-service'; Port = 8084 },
    @{ Nom = 'gateway-service';      Port = 8888 }
)
if ($Service) {
    $services = @($services | Where-Object { $_.Nom -eq $Service })
    if ($services.Count -eq 0) { throw "Service inconnu : $Service" }
}

function Find-Java21 {
    $candidats = @($env:JAVA_HOME)
    $candidats += Get-ChildItem "$env:USERPROFILE\.jdks", 'C:\Program Files\Eclipse Adoptium', 'C:\Program Files\Java' `
        -Directory -Filter '*21*' -ErrorAction SilentlyContinue | ForEach-Object { $_.FullName }
    foreach ($dossier in $candidats) {
        if (-not $dossier) { continue }
        $release = Join-Path $dossier 'release'
        if ((Test-Path $release) -and (Select-String -Path $release -Pattern 'JAVA_VERSION="21' -Quiet)) { return $dossier }
    }
    throw 'JDK 21 introuvable : installez-le ou définissez JAVA_HOME.'
}

function Test-Pret([int]$Port) {
    try {
        return (Invoke-WebRequest "http://localhost:$Port/actuator/health" -UseBasicParsing -TimeoutSec 5).StatusCode -eq 200
    } catch { return $false }
}

# Les services Spring ne lisent pas .env : on transmet ses valeurs en variables d'environnement.
$fichierEnv = Join-Path $racine '.env'
if (Test-Path $fichierEnv) {
    foreach ($ligne in Get-Content $fichierEnv) {
        if ($ligne -match '^\s*([A-Z_]+)\s*=\s*(.*?)\s*$') {
            [Environment]::SetEnvironmentVariable($Matches[1], $Matches[2], 'Process')
        }
    }
}

$env:JAVA_HOME = Find-Java21
$java = Join-Path $env:JAVA_HOME 'bin\java.exe'
Write-Host "Java : $env:JAVA_HOME"

Push-Location $racine
try {
    if (-not $Service) {
        Write-Host 'Infrastructure Docker...'
        docker compose up -d --wait
        if ($LASTEXITCODE -ne 0) { throw 'Docker ne répond pas : lancez Docker Desktop puis recommencez.' }
    }

    $manquants = @($services | Where-Object { -not (Test-Path "$($_.Nom)\target\$($_.Nom)-1.0.0.jar") })
    if ($manquants.Count -gt 0) {
        Write-Host 'Compilation (première fois)...'
        & .\mvnw.cmd -q clean package
        if ($LASTEXITCODE -ne 0) { throw 'La compilation a échoué.' }
    }

    foreach ($s in $services) {
        if (Test-Pret $s.Port) { Write-Host "$($s.Nom) : déjà lancé"; continue }
        $jar = Join-Path $racine "$($s.Nom)\target\$($s.Nom)-1.0.0.jar"
        $p = Start-Process $java -ArgumentList '-Xmx256m', '-jar', "`"$jar`"" -WindowStyle Hidden -PassThru `
            -RedirectStandardOutput "$logs\$($s.Nom).log" -RedirectStandardError "$logs\$($s.Nom).err.log"
        Set-Content "$logs\$($s.Nom).pid" $p.Id

        $limite = (Get-Date).AddSeconds(90)
        while (-not (Test-Pret $s.Port)) {
            if ($p.HasExited) { throw "$($s.Nom) s'est arrêté : voir logs\$($s.Nom).log" }
            if ((Get-Date) -gt $limite) { throw "$($s.Nom) ne répond pas : voir logs\$($s.Nom).log" }
            Start-Sleep -Milliseconds 500
        }
        Write-Host "$($s.Nom) : prêt sur le port $($s.Port)"
    }
} finally { Pop-Location }

# Laisse à la gateway le temps de relire l'annuaire (toutes les 5 secondes).
Start-Sleep -Seconds 8
Write-Host ''
Write-Host 'RuchePro est lancé.'
Write-Host '  Gateway  : http://localhost:8888'
Write-Host '  Eureka   : http://localhost:8761'
Write-Host '  RabbitMQ : http://localhost:15672  (guest / guest)'
Write-Host '  Mailpit  : http://localhost:8025'
