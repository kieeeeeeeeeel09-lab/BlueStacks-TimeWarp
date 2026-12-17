# BlueStacks TimeWarp - Windows 10 diagnostic
# Read-only: does not change BlueStacks, Windows, clocks, or security settings.
$ErrorActionPreference = "SilentlyContinue"
$lines = New-Object System.Collections.Generic.List[string]
$lines.Add("BlueStacks TimeWarp diagnostic")
$lines.Add("Generated: $(Get-Date -Format o)")
$lines.Add("OS: $([System.Environment]::OSVersion.VersionString)")
$lines.Add("")

$lines.Add("=== BlueStacks processes ===")
$procs = Get-CimInstance Win32_Process | Where-Object {
    $_.Name -match 'BlueStacks|HD-Player|Bstk|BlueStacksHelper|HD-Agent|HD-Adb'
}
if ($procs) {
    foreach ($p in $procs) {
        $lines.Add(("Name={0} PID={1} ParentPID={2} Path={3}" -f $p.Name,$p.ProcessId,$p.ParentProcessId,$p.ExecutablePath))
    }
} else { $lines.Add("No BlueStacks process currently detected.") }

$lines.Add("")
$lines.Add("=== BlueStacks install folders ===")
$candidates = @(
    "$env:ProgramFiles\BlueStacks_nxt",
    "$env:ProgramFiles\BlueStacks",
    "${env:ProgramFiles(x86)}\BlueStacks",
    "$env:ProgramData\BlueStacks_nxt",
    "$env:ProgramData\BlueStacks"
)
foreach ($path in $candidates) {
    if (Test-Path $path) { $lines.Add($path) }
}

$lines.Add("")
$lines.Add("=== ADB executable candidates ===")
$adbCandidates = @(
    "$env:ProgramFiles\BlueStacks_nxt\HD-Adb.exe",
    "$env:ProgramFiles\BlueStacks\HD-Adb.exe",
    "${env:ProgramFiles(x86)}\BlueStacks\HD-Adb.exe"
)
foreach ($adb in $adbCandidates) {
    if (Test-Path $adb) {
        $lines.Add($adb)
        $lines.Add((& $adb devices -l 2>&1 | Out-String).Trim())
    }
}

$lines.Add("")
$lines.Add("=== Hypervisor boot setting ===")
$lines.Add((& bcdedit /enum '{current}' 2>&1 | Select-String 'hypervisorlaunchtype' | Out-String).Trim())
$lines.Add("")
$lines.Add("=== Virtualization and CPU ===")
$cpu = Get-CimInstance Win32_Processor | Select-Object -First 1
$lines.Add("CPU: $($cpu.Name)")
$lines.Add("VirtualizationFirmwareEnabled: $($cpu.VirtualizationFirmwareEnabled)")
$lines.Add("SecondLevelAddressTranslationExtensions: $($cpu.SecondLevelAddressTranslationExtensions)")
$lines.Add("")
$lines.Add("=== Relevant services ===")
Get-Service | Where-Object { $_.Name -match 'BlueStacks|Bstk|HD' -or $_.DisplayName -match 'BlueStacks' } | ForEach-Object {
    $lines.Add(("$($_.Name) Status=$($_.Status) StartType=$($_.StartType)"))
}
$lines.Add("")
$lines.Add("=== Notes ===")
$lines.Add("This report is diagnostic only. It does not prove that global 10x time scaling is supported.")
$lines.Add("Review the report before sharing; it may contain local installation paths and process details.")

$out = Join-Path ([Environment]::GetFolderPath('Desktop')) "BlueStacks-TimeWarp-Diagnostic.txt"
$lines | Set-Content -Path $out -Encoding UTF8
Write-Host "Diagnostic saved to: $out" -ForegroundColor Green
Write-Host "No system settings were changed."
