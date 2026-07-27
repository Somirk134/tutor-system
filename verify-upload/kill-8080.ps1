# Kill listener on 8080 (old backend) - ASCII only
$c = Get-NetTCPConnection -LocalPort 8080 -State Listen -ErrorAction SilentlyContinue | Select-Object -First 1
if ($c) {
  Stop-Process -Id $c.OwningProcess -Force
  Write-Output ('killed pid ' + $c.OwningProcess)
} else {
  Write-Output 'no listener'
}
