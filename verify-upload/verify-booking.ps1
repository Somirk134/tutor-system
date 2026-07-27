# Regression: student booking chain (slots -> create booking -> slot occupied)
$ErrorActionPreference = 'Stop'
$base = 'http://localhost:8080/api'
# Chinese literals composed from code points (ASCII-safe script)
$daiZhiFu = -join @([char]0x5F85,[char]0x652F,[char]0x4ED8)   # dai-zhi-fu (pending pay)

function PostJson($url, $obj, $token) {
  $headers = @{}
  if ($token) { $headers['satoken'] = $token }
  $json = $obj | ConvertTo-Json -Compress
  $bytes = [System.Text.Encoding]::UTF8.GetBytes($json)
  # PS 5.1 decodes responses without charset as ISO-8859-1; force UTF-8 from raw bytes
  $resp = Invoke-WebRequest -Uri $url -Method Post -Body $bytes -ContentType 'application/json' -Headers $headers -UseBasicParsing
  $text = [System.Text.Encoding]::UTF8.GetString($resp.RawContentStream.ToArray())
  return $text | ConvertFrom-Json
}

function GetJson($url, $token) {
  $headers = @{}
  if ($token) { $headers['satoken'] = $token }
  $resp = Invoke-WebRequest -Uri $url -Method Get -Headers $headers -UseBasicParsing
  $text = [System.Text.Encoding]::UTF8.GetString($resp.RawContentStream.ToArray())
  return $text | ConvertFrom-Json
}

# STEP1 mock login as student
$r1 = PostJson "$base/mini/auth/wx-login" @{ code = 'booking-verify-student' } $null
if ($r1.code -ne 200) { throw "STEP1 login fail: $($r1 | ConvertTo-Json -Compress)" }
$token = $r1.data.token
if (-not ($r1.data.identities -contains 'student')) {
  $r = PostJson "$base/mini/auth/choose-identity" @{ roles = @('student'); currentRole = 'student' } $token
  if ($r.code -ne 200) { throw "STEP1b choose identity fail" }
}
Write-Output "STEP1 PASS student login ok"

# STEP2 query bookable slots for tomorrow
$date = (Get-Date).AddDays(1).ToString('yyyy-MM-dd')
$r2 = GetJson "$base/mini/student/booking/slots?courseId=1&date=$date" $token
if ($r2.code -ne 200) { throw "STEP2 slots fail: $($r2 | ConvertTo-Json -Compress)" }
if ($r2.data.slots.Count -ne 7) { throw "STEP2 expect 7 slots, got $($r2.data.slots.Count)" }
$free = $r2.data.slots | Where-Object { -not $_.disabled } | Select-Object -First 1
if (-not $free) { throw "STEP2 no free slot tomorrow" }
Write-Output "STEP2 PASS slots ok, first free slot = $($free.time)"

# STEP3 create booking -> pending-pay order
$r3 = PostJson "$base/mini/student/booking" @{ courseId = 1; date = $date; time = $free.time } $token
if ($r3.code -ne 200 -or $r3.data.status -ne $daiZhiFu) { throw "STEP3 booking fail: $($r3 | ConvertTo-Json -Compress)" }
$orderId = $r3.data.orderId
Write-Output "STEP3 PASS booking created orderId=$orderId classTime=$($r3.data.classTime) parentNotified=$($r3.data.parentNotified)"

# STEP4 booking same slot again must be rejected
$r4 = PostJson "$base/mini/student/booking" @{ courseId = 1; date = $date; time = $free.time } $token
if ($r4.code -eq 200) { throw "STEP4 duplicate booking unexpectedly accepted" }
Write-Output "STEP4 PASS duplicate booking rejected: $($r4.message)"

# STEP5 slot list now shows that slot disabled
$r5 = GetJson "$base/mini/student/booking/slots?courseId=1&date=$date" $token
$slot = $r5.data.slots | Where-Object { $_.time -eq $free.time }
if (-not $slot.disabled) { throw "STEP5 slot $($free.time) should be disabled after booking" }
Write-Output "STEP5 PASS slot $($free.time) now disabled"

Write-Output "ALL 5 STEPS PASS"
