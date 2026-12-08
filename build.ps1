param(
    [string] $Launcher = (Join-Path $env:APPDATA 'ElyPrismLauncher'),
    [string] $Instance = 'Fabulously Optimized(1)',
    [ValidateSet('none', 'baseline', 'fixed')]
    [string] $Verify = 'none',
    [switch] $FullProfile
)

$ErrorActionPreference = 'Stop'
$minecraft = Join-Path $Launcher "instances/$Instance/minecraft"
$loaderVersion = (Get-Content -Raw -LiteralPath (Join-Path $minecraft '../mmc-pack.json') |
    ConvertFrom-Json).components.Where({ $_.uid -eq 'net.fabricmc.fabric-loader' }).version
$femaleGender = Join-Path $minecraft 'mods/Female-Gender-Mod-fabric-4.3.3+1.21.4.jar'
$client = Join-Path $minecraft ".fabric/remappedJars/minecraft-1.21.4-$loaderVersion/client-intermediary.jar"
$vanilla = Join-Path $Launcher 'libraries/com/mojang/minecraft/1.21.4/minecraft-1.21.4-client.jar'
$build = Join-Path $PSScriptRoot 'build'
$release = Join-Path $PSScriptRoot 'fgm-back-clip-fix-1.0.0+1.21.4.jar'

function Invoke-Jdk([string] $Tool, [string[]] $ToolArgs) {
    & $Tool @ToolArgs
    if ($LASTEXITCODE -ne 0) {
        exit $LASTEXITCODE
    }
}

$libraries = foreach ($component in @("net.fabricmc.fabric-loader/$loaderVersion", 'net.minecraft/1.21.4', 'org.lwjgl3/3.3.3')) {
    $metadata = Get-Content -Raw -LiteralPath (Join-Path $Launcher "meta/$component.json") | ConvertFrom-Json
    foreach ($library in $metadata.libraries) {
        $parts = $library.name -split ':'
        if ($parts.Length -ne 3) { continue }
        $group, $artifact, $version = $parts
        $libraryPath = Join-Path $Launcher "libraries/$($group.Replace('.', '/'))/$artifact/$version/$artifact-$version.jar"
        if (Test-Path -LiteralPath $libraryPath) { $libraryPath }
    }
}
$libraries = $libraries | Select-Object -Unique
$intermediary = Join-Path $Launcher 'libraries/net/fabricmc/intermediary/1.21.4/intermediary-1.21.4.jar'
foreach ($required in @($femaleGender, $client, $vanilla, $intermediary)) {
    if (!(Test-Path -LiteralPath $required -PathType Leaf)) { throw "Missing $required" }
}
$compilePath = ($libraries + $femaleGender + $client) -join [IO.Path]::PathSeparator

if ($Verify -ne 'baseline') {
    $classes = Join-Path $build 'main'
    New-Item -ItemType Directory -Force -Path $classes | Out-Null
    Invoke-Jdk 'javac' @('--release', '21', '-proc:none', '-cp', $compilePath, '-d', $classes,
        (Join-Path $PSScriptRoot 'src/GenderLayerMixin.java'),
        (Join-Path $PSScriptRoot 'src/TorsoBackPlane.java'))
    Invoke-Jdk 'jar' @('--create', '--file', $release, '-C', $classes, 'local',
        '-C', (Join-Path $PSScriptRoot 'src'), 'fabric.mod.json',
        '-C', (Join-Path $PSScriptRoot 'src'), 'fgm_back_clip_fix.mixins.json')
}

if ($Verify -ne 'none') {
    $probe = Join-Path $build 'probe'
    $bootstrap = Join-Path $build 'bootstrap'
    $testRun = Join-Path $build "test-$Verify-$([guid]::NewGuid().ToString('N').Substring(0, 8))"
    New-Item -ItemType Directory -Force -Path $probe, $bootstrap, $testRun | Out-Null
    $gameCache = Join-Path $testRun ".fabric/remappedJars/minecraft-1.21.4-$loaderVersion"
    New-Item -ItemType Directory -Force -Path $gameCache | Out-Null
    Copy-Item -LiteralPath $client -Destination (Join-Path $gameCache 'client-intermediary.jar') -Force
    $probeJar = Join-Path $build 'probe.jar'
    Invoke-Jdk 'javac' @('--release', '21', '-proc:none', '-cp', $compilePath, '-d', $probe,
        (Join-Path $PSScriptRoot 'tests/RenderProbe.java'))
    Invoke-Jdk 'javac' @('--release', '21', '-proc:none', '-cp', $compilePath, '-d', $bootstrap,
        (Join-Path $PSScriptRoot 'tests/KnotProbe.java'))
    Invoke-Jdk 'jar' @('--create', '--file', $probeJar, '-C', $probe, 'local',
        '-C', (Join-Path $PSScriptRoot 'tests'), 'fabric.mod.json')
    $mods = if ($FullProfile) {
        @($probeJar) + (Get-ChildItem -LiteralPath (Join-Path $minecraft 'mods') -File -Filter '*.jar' |
            Where-Object Name -NotLike 'fgm-back-clip-fix-*.jar').FullName
    } else {
        @($femaleGender, $probeJar,
            (Join-Path $minecraft 'mods/So-Big-250-1.21.x.jar'),
            (Join-Path $minecraft 'mods/fabric-api-0.119.4+1.21.4.jar'))
    }
    if ($Verify -eq 'fixed') { $mods += $release }
    foreach ($mod in $mods) {
        if (!(Test-Path -LiteralPath $mod -PathType Leaf)) { throw "Missing $mod" }
    }
    $runtimePath = ($libraries + $vanilla + $intermediary + $bootstrap) -join [IO.Path]::PathSeparator
    Push-Location -LiteralPath $testRun
    try {
        Invoke-Jdk 'java' @('-Djava.awt.headless=true', "-Dfabric.addMods=$($mods -join [IO.Path]::PathSeparator)",
            '-cp', $runtimePath, 'KnotProbe', '--gameDir', $testRun)
    } finally {
        Pop-Location
    }
}

