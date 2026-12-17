# BlueStacks TimeWarp — Windows investigation

The original Android APK is a per-process Xposed experiment and is **not** a whole-emulator speed controller.

This Windows-side phase is intentionally diagnostic. BlueStacks does not expose a documented global guest-time multiplier in its ordinary performance settings. A process-priority or FPS change is not equivalent to changing the guest clock.

## Windows 10 diagnostic

1. Start the BlueStacks instance you normally use.
2. Download `windows/diagnose-bluestacks.ps1` from this repository.
3. Open PowerShell (normal user; administrator is not required).
4. Run:

   ```powershell
   powershell -NoProfile -ExecutionPolicy Bypass -File "$HOME\Downloads\diagnose-bluestacks.ps1"
   ```

   If you saved it somewhere else, replace the path with the actual file path.
5. The report will be saved to your Desktop as `BlueStacks-TimeWarp-Diagnostic.txt`.
6. Review it for private paths/process information before sharing its contents.

The script is read-only. It does not alter Windows settings, BlueStacks files, process priorities, clocks, or security settings.

## Goal and limitations

The requested goal is global 1x–10x time and gameplay acceleration across the entire BlueStacks VM. This is not currently claimed as implemented. A genuine implementation requires a supported way to alter the VM's virtual clock and/or scheduler without destabilizing the emulator. Even guest-clock acceleration alone cannot force server-authoritative games or every game engine to advance 10x.

The diagnostic report is used to identify the actual BlueStacks installation, processes, ADB endpoint/device, and virtualization mode before choosing a technically valid next step.
