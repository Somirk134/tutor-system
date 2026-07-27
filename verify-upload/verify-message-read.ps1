# Regression: message unread flag + mark-read (single / all) across mini endpoints
$ErrorActionPreference = 'Stop'
$base = 'http://localhost:8080/api'
$mysql = 'C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe'

function PostJson($url, $obj, $token) {
  $headers = @{}
  if ($token) { $headers['satoken'] = $token }
  $json = $obj | ConvertTo-Json -Compress -Depth 5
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

# mysql prints a password warning on stderr which Stop-preference treats as error; run via cmd
function RunSql($sql) {
  cmd /c """$mysql"" -uroot -proot tutorlink -e ""$sql"" 2>nul" | Out-Null
}

# STEP1 mock login as student (binds student id=1)
$r1 = PostJson "$base/mini/auth/wx-login" @{ code = 'practice-verify-student' } $null
if ($r1.code -ne 200) { throw "STEP1 login fail: $($r1 | ConvertTo-Json -Compress)" }
$token = $r1.data.token
if (-not ($r1.data.identities -contains 'student')) {
  $r = PostJson "$base/mini/auth/choose-identity" @{ roles = @('student'); currentRole = 'student' } $token
  if ($r.code -ne 200) { throw "STEP1b choose identity fail" }
}
Write-Output "STEP1 PASS student login ok"

# STEP2 messages must expose unread total + per-item unread flag
$r2 = GetJson "$base/mini/student/messages" $token
if ($r2.code -ne 200) { throw "STEP2 messages fail: $($r2 | ConvertTo-Json -Compress)" }
if (-not $r2.data.PSObject.Properties['unread']) { throw "STEP2 unread total missing" }
foreach ($m in $r2.data.messages) {
  if (-not $m.PSObject.Properties['unread']) { throw "STEP2 per-item unread flag missing on id=$($m.id)" }
}
$baseline = [int]$r2.data.unread
# ensure at least one unread to exercise the flow
if ($baseline -eq 0) {
  RunSql "UPDATE message SET is_read=0 WHERE role='student' AND ref_id=1 ORDER BY id DESC LIMIT 1;"
  $r2 = GetJson "$base/mini/student/messages" $token
  $baseline = [int]$r2.data.unread
  if ($baseline -lt 1) { throw "STEP2 could not seed an unread message" }
}
# remember original unread ids to restore demo badges afterwards
$unreadIds = @($r2.data.messages | Where-Object { $_.unread } | ForEach-Object { $_.id })
Write-Output "STEP2 PASS unread exposed, baseline=$baseline ids=[$($unreadIds -join ',')]"

# STEP3 mark ONE message read -> total decreases, that item flips
$target = ($r2.data.messages | Where-Object { $_.unread } | Select-Object -First 1).id
$r3 = PostJson "$base/mini/student/messages/read" @{ id = $target } $token
if ($r3.code -ne 200) { throw "STEP3 read single fail: $($r3 | ConvertTo-Json -Compress)" }
$r3b = GetJson "$base/mini/student/messages" $token
if ([int]$r3b.data.unread -ne ($baseline - 1)) { throw "STEP3 expect unread=$($baseline-1), got $($r3b.data.unread)" }
$flipped = $r3b.data.messages | Where-Object { $_.id -eq $target }
if ($flipped.unread) { throw "STEP3 message id=$target still unread" }
Write-Output "STEP3 PASS single mark-read ok (id=$target)"

# STEP4 mark ALL read -> total 0 and all category badges 0
$r4 = PostJson "$base/mini/student/messages/read" @{} $token
if ($r4.code -ne 200) { throw "STEP4 read all fail: $($r4 | ConvertTo-Json -Compress)" }
$r4b = GetJson "$base/mini/student/messages" $token
if ([int]$r4b.data.unread -ne 0) { throw "STEP4 expect unread=0, got $($r4b.data.unread)" }
foreach ($c in $r4b.data.cats) {
  if ([int]$c.count -ne 0) { throw "STEP4 category badge not cleared: $($c.count)" }
}
Write-Output "STEP4 PASS all mark-read ok, badges cleared"

# STEP5 teacher endpoint also exposes unread (mock teacher binds teacher id=1)
$r5 = PostJson "$base/mini/auth/wx-login" @{ code = 'trend-verify-teacher' } $null
if ($r5.code -ne 200) { throw "STEP5 teacher login fail" }
$tToken = $r5.data.token
$r5b = GetJson "$base/mini/teacher/messages" $tToken
if ($r5b.code -ne 200 -or -not $r5b.data.PSObject.Properties['unread']) { throw "STEP5 teacher unread missing" }
Write-Output "STEP5 PASS teacher messages expose unread=$($r5b.data.unread)"

# STEP6 restore original unread ids so seed demo badges stay intact
if ($unreadIds.Count -gt 0) {
  $idList = $unreadIds -join ','
  RunSql "UPDATE message SET is_read=0 WHERE id IN ($idList);"
}
$r6 = GetJson "$base/mini/student/messages" $token
if ([int]$r6.data.unread -ne $baseline) { throw "STEP6 expect unread restored to $baseline, got $($r6.data.unread)" }
Write-Output "STEP6 PASS unread restored to baseline=$baseline"

Write-Output "ALL 6 STEPS PASS"
