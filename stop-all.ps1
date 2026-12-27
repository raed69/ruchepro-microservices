<#
  Arrête les services lancés par start-all.ps1. Les conteneurs Docker et les données restent.

    .\stop-all.ps1                                 tout arrêter
    .\stop-all.ps1 -Service notification-service   arrêter un seul service (démo)
#>
param([string]$Service = '*')

foreach ($fichier in Get-ChildItem "$PSScriptRoot\logs" -Filter "$Service.pid" -ErrorAction SilentlyContinue) {
    $nom = $fichier.BaseName
    $id = [int](Get-Content $fichier.FullName)
    # Windows réutilise les numéros de processus : on vérifie que c'est bien notre service.
    $processus = Get-CimInstance Win32_Process -Filter "ProcessId = $id"
    if ($processus -and $processus.CommandLine -like "*$nom-1.0.0.jar*") {
        Stop-Process -Id $id -Force
        Write-Host "$nom : arrêté"
    }
    Remove-Item $fichier.FullName
}
