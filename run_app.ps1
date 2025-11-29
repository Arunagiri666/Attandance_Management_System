$ErrorActionPreference = "Stop"

$mavenVersion = "3.9.6"
$mavenUrl = "https://archive.apache.org/dist/maven/maven-3/$mavenVersion/binaries/apache-maven-$mavenVersion-bin.zip"
$installDir = "$PSScriptRoot\.mvn_local"
$mavenBin = "$installDir\apache-maven-$mavenVersion\bin\mvn.cmd"

Write-Host "Checking for Maven..."

if (-not (Test-Path $mavenBin)) {
    Write-Host "Maven not found. Downloading Maven $mavenVersion..."
    if (-not (Test-Path $installDir)) {
        New-Item -ItemType Directory -Path $installDir | Out-Null
    }
    
    $zipPath = "$installDir\maven.zip"
    Invoke-WebRequest -Uri $mavenUrl -OutFile $zipPath
    
    Write-Host "Extracting Maven..."
    Expand-Archive -Path $zipPath -DestinationPath $installDir -Force
    
    Remove-Item $zipPath
    Write-Host "Maven installed to $installDir"
}
else {
    Write-Host "Maven found at $installDir"
}

$env:JAVA_HOME = "C:\Users\ARUNAGIRI.V\.jdks\openjdk-20.0.2"
Write-Host "Set JAVA_HOME to $env:JAVA_HOME"

Write-Host "Starting Attendance System..."
& $mavenBin spring-boot:run
