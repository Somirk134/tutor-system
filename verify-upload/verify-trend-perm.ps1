# Regression: teacher trend charts (income / course-data) + admin module permission (SaRouter)
$ErrorActionPreference = 'Stop'
$base = 'http://localhost:8080/api'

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

# STEP1 mini mock login as teacher (binds demo teacher id=1, Li laoshi)
$r1 = PostJson "$base/mini/auth/wx-login" @{ code = 'trend-verify-teacher' } $null
if ($r1.code -ne 200) { throw "STEP1 login fail: $($r1 | ConvertTo-Json -Compress)" }
$tToken = $r1.data.token
if (-not ($r1.data.identities -contains 'teacher')) {
  $r = PostJson "$base/mini/auth/choose-identity" @{ roles = @('teacher'); currentRole = 'teacher' } $tToken
  if ($r.code -ne 200) { throw "STEP1b choose identity fail" }
}
Write-Output "STEP1 PASS teacher login ok"

# STEP2 income trend: 9 buckets, only finished order id=11 (150.00 @2024-05-21) counted
$r2 = GetJson "$base/mini/teacher/income" $tToken
if ($r2.code -ne 200) { throw "STEP2 income fail: $($r2 | ConvertTo-Json -Compress)" }
$t2 = $r2.data.trend
if (-not $t2) { throw "STEP2 trend missing" }
if ($t2.labels.Count -ne 9 -or $t2.values.Count -ne 9) { throw "STEP2 expect 9 points, got labels=$($t2.labels.Count) values=$($t2.values.Count)" }
$sum2 = [decimal](($t2.values | Measure-Object -Sum).Sum)
if ($sum2 -ne 150) { throw "STEP2 expect trend sum 150, got $sum2" }
# last bucket starts at end-2 days (labels are bucket start dates); order 05-21 falls into it
if ($t2.labels[-1] -ne '05-19') { throw "STEP2 expect last bucket 05-19, got $($t2.labels[-1])" }
if ([decimal]$t2.values[-1] -ne 150) { throw "STEP2 expect last bucket value 150, got $($t2.values[-1])" }
Write-Output "STEP2 PASS income trend 9 points, sum=150, last bucket 05-19=150"

# STEP3 course-data trend: deals real buckets, views=deals*8, consults=deals*2
$r3 = GetJson "$base/mini/teacher/course-data" $tToken
if ($r3.code -ne 200) { throw "STEP3 course-data fail: $($r3 | ConvertTo-Json -Compress)" }
$t3 = $r3.data.trend
if (-not $t3) { throw "STEP3 trend missing" }
foreach ($k in @('labels','deals','views','consults')) {
  if ($t3.$k.Count -ne 9) { throw "STEP3 $k expect 9 points, got $($t3.$k.Count)" }
}
$sumDeals = [int](($t3.deals | Measure-Object -Sum).Sum)
if ($sumDeals -ne 1) { throw "STEP3 expect deals sum 1, got $sumDeals" }
for ($i = 0; $i -lt 9; $i++) {
  if ([int]$t3.views[$i] -ne ([int]$t3.deals[$i] * 8)) { throw "STEP3 views[$i] != deals*8" }
  if ([int]$t3.consults[$i] -ne ([int]$t3.deals[$i] * 2)) { throw "STEP3 consults[$i] != deals*2" }
}
Write-Output "STEP3 PASS course-data trend consistent (deals=1, views=8, consults=2)"

# STEP4 super admin: full access across modules
$r4 = PostJson "$base/admin/auth/login" @{ username = 'admin'; password = 'admin123' } $null
if ($r4.code -ne 200) { throw "STEP4 admin login fail: $($r4 | ConvertTo-Json -Compress)" }
$aToken = $r4.data.token
$r4a = GetJson "$base/admin/users/students?page=1&size=1" $aToken
if ($r4a.code -ne 200) { throw "STEP4 admin users expect 200, got $($r4a.code)" }
$r4b = GetJson "$base/admin/finance/withdrawals?page=1&size=1" $aToken
if ($r4b.code -ne 200) { throw "STEP4 admin finance expect 200, got $($r4b.code)" }
Write-Output "STEP4 PASS super admin can access users + finance"

# STEP5 finance role: finance module allowed
$r5 = PostJson "$base/admin/auth/login" @{ username = 'finance01'; password = 'admin123' } $null
if ($r5.code -ne 200) { throw "STEP5 finance01 login fail: $($r5 | ConvertTo-Json -Compress)" }
$fToken = $r5.data.token
$permsJoined = ($r5.data.perms -join ',')
if ($permsJoined -ne 'dashboard,finance') { throw "STEP5 expect perms dashboard,finance got $permsJoined" }
$r5a = GetJson "$base/admin/finance/withdrawals?page=1&size=1" $fToken
if ($r5a.code -ne 200) { throw "STEP5 finance01 finance expect 200, got $($r5a.code)" }
Write-Output "STEP5 PASS finance01 can access finance module"

# STEP6 finance role: user module must be rejected with 403
$r6 = GetJson "$base/admin/users/students?page=1&size=1" $fToken
if ($r6.code -ne 403) { throw "STEP6 expect 403 for finance01 on users, got $($r6.code)" }
$r6b = GetJson "$base/admin/system/roles" $fToken
if ($r6b.code -ne 403) { throw "STEP6 expect 403 for finance01 on system, got $($r6b.code)" }
Write-Output "STEP6 PASS finance01 rejected on users/system with 403"

Write-Output "ALL 6 STEPS PASS"
