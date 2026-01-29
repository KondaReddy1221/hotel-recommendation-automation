# Run Maven test 10 times, capture output, exit codes, durations
# Usage: Open PowerShell at project root and run: .\scripts\run-tests-10.ps1

$results = @()
for ($i=1; $i -le 10; $i++) {
    Write-Output "\n=== Run #$i ==="
    $start = Get-Date
    # Run mvn and redirect stdout/stderr to files for inspection
    cmd /c "mvn -DuseLocalFixture=true test > mvn_out_$i.txt 2> mvn_err_$i.txt"
    $rc = $LASTEXITCODE
    $end = Get-Date
    $dur = ($end - $start).TotalSeconds
    $status = if ($rc -eq 0) { 'PASS' } else { 'FAIL' }
    Write-Output "Run $i : $status : ExitCode=$rc : Duration=${dur}s"

    $results += [PSCustomObject]@{
        Run = $i
        Status = $status
        ExitCode = $rc
        Duration = [math]::Round($dur, 3)
        StdOut = "mvn_out_$i.txt"
        StdErr = "mvn_err_$i.txt"
    }
}

# Output summary table
Write-Output "\n=== Summary ==="
$results | Format-Table -AutoSize
$results | ConvertTo-Csv -NoTypeInformation | Out-File run_results.csv
Write-Output "Detailed outputs saved as mvn_out_#.txt and mvn_err_#.txt, summary at run_results.csv"

# Fail-fast check: if any FAIL, return non-zero
if ($results | Where-Object { $_.Status -eq 'FAIL' }) {
    Write-Output "One or more runs failed. See mvn_err_*.txt for details."
    exit 1
} else {
    $avg = ($results | Measure-Object -Property Duration -Average).Average
    Write-Output "All runs passed. Average duration: $([math]::Round($avg,3))s"
    if ($avg -gt 10) {
        Write-Output "WARNING: Average run duration exceeds 10s. Consider reusing browser or further optimizations."
    }
    exit 0
}
