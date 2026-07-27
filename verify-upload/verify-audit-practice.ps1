# Regression: teacher-audit status sync to miniapp + question bank expand + practice records API
$ErrorActionPreference = 'Stop'
$base = 'http://localhost:8080/api'
$mysql = 'C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe'

# Chinese literals built from code points to keep this file pure ASCII
$ST_PENDING = -join [char[]]@(0x5F85, 0x5BA1, 0x6838)                             # dai-shen-he
$ST_PASSED  = -join [char[]]@(0x5DF2, 0x901A, 0x8FC7)                             # yi-tong-guo
$MSG_TITLE  = -join [char[]]@(0x6559, 0x5E08, 0x8BA4, 0x8BC1, 0x901A, 0x8FC7)     # jiao-shi-ren-zheng-tong-guo
$SUBJ_YUWEN = -join [char[]]@(0x8BED, 0x6587)                                     # yu-wen
$TEST_PHONE = '19900990099'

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
function SqlValue($sql) {
  $out = cmd /c """$mysql"" -uroot -proot -N tutorlink -e ""$sql"" 2>nul"
  return ($out | Select-Object -First 1)
}

function CleanupTestData() {
  $tid = SqlValue "SELECT id FROM teacher WHERE phone='$TEST_PHONE' LIMIT 1;"
  if ($tid) {
    RunSql "DELETE FROM message WHERE role='teacher' AND ref_id=$tid;"
    RunSql "DELETE FROM wx_user_identity WHERE role='teacher' AND ref_id=$tid;"
    RunSql "DELETE FROM teacher WHERE id=$tid;"
  }
  RunSql "DELETE FROM teacher_audit WHERE phone='$TEST_PHONE';"
}

# make re-runs idempotent
CleanupTestData

# STEP1 question bank expanded: practice home shows 5 subjects totaling 30 questions
$r1 = PostJson "$base/mini/auth/wx-login" @{ code = 'practice-verify-student' } $null
if ($r1.code -ne 200) { throw "STEP1 student login fail: $($r1 | ConvertTo-Json -Compress)" }
$sToken = $r1.data.token
if (-not ($r1.data.identities -contains 'student')) {
  $r = PostJson "$base/mini/auth/choose-identity" @{ roles = @('student'); currentRole = 'student' } $sToken
  if ($r.code -ne 200) { throw "STEP1b choose identity fail" }
}
$r1b = GetJson "$base/mini/student/practice/home" $sToken
if ($r1b.code -ne 200) { throw "STEP1 practice home fail: $($r1b | ConvertTo-Json -Compress)" }
$subjects = @($r1b.data.subjects)
if ($subjects.Count -ne 5) { throw "STEP1 expect 5 subjects, got $($subjects.Count)" }
$sum = ($subjects | Measure-Object -Property count -Sum).Sum
if ([int]$sum -ne 30) { throw "STEP1 expect 30 questions total, got $sum" }
$yuwen = $subjects | Where-Object { $_.label -eq $SUBJ_YUWEN }
if (-not $yuwen -or [int]$yuwen.count -ne 3) { throw "STEP1 yuwen subject missing or count != 3" }
Write-Output "STEP1 PASS bank expanded: 5 subjects, 30 questions, yuwen=3"

# STEP2 practice records API: records/total/summary with consistent accuracy
$r2 = GetJson "$base/mini/student/practice/records?page=1&pageSize=20" $sToken
if ($r2.code -ne 200) { throw "STEP2 records fail: $($r2 | ConvertTo-Json -Compress)" }
foreach ($k in @('records', 'total', 'summary')) {
  if (-not $r2.data.PSObject.Properties[$k]) { throw "STEP2 field '$k' missing" }
}
$sm = $r2.data.summary
foreach ($k in @('count', 'questionCount', 'correctCount', 'accuracy')) {
  if (-not $sm.PSObject.Properties[$k]) { throw "STEP2 summary field '$k' missing" }
}
if ([int]$sm.questionCount -gt 0) {
  $expect = [math]::Round([int]$sm.correctCount * 100.0 / [int]$sm.questionCount)
  if ([int]$sm.accuracy -ne $expect) { throw "STEP2 accuracy expect $expect, got $($sm.accuracy)" }
}
if ([int]$r2.data.total -ne [int]$sm.count) { throw "STEP2 total $($r2.data.total) != summary.count $($sm.count)" }
Write-Output "STEP2 PASS records ok: count=$($sm.count) accuracy=$($sm.accuracy)%"

# STEP3 fresh wx user submits teacher apply -> pending
$r3 = PostJson "$base/mini/auth/wx-login" @{ code = 'audit-verify-user' } $null
if ($r3.code -ne 200) { throw "STEP3 new user login fail" }
$uToken = $r3.data.token
$apply = @{ name = 'AuditVerify'; phone = $TEST_PHONE; school = 'Test University'; education = 'Master'; major = 'Math' }
$r3b = PostJson "$base/mini/common/teacher-apply" $apply $uToken
if ($r3b.code -ne 200) { throw "STEP3 submit fail: $($r3b | ConvertTo-Json -Compress)" }
if ($r3b.data.status -ne $ST_PENDING) { throw "STEP3 expect pending status, got $($r3b.data.status)" }
$auditId = $r3b.data.auditId
Write-Output "STEP3 PASS apply submitted, auditId=$auditId"

# STEP4 duplicate submit blocked while pending
$r4 = PostJson "$base/mini/common/teacher-apply" $apply $uToken
if ($r4.code -eq 200) { throw "STEP4 duplicate submit should be blocked" }
$r4b = GetJson "$base/mini/common/teacher-apply/progress" $uToken
if ($r4b.data.status -ne $ST_PENDING) { throw "STEP4 progress expect pending, got $($r4b.data.status)" }
Write-Output "STEP4 PASS duplicate blocked, progress=pending"

# STEP5 admin approves -> audit passed
$r5 = PostJson "$base/admin/auth/login" @{ username = 'admin'; password = 'admin123' } $null
if ($r5.code -ne 200) { throw "STEP5 admin login fail" }
$aToken = $r5.data.token
$r5b = PostJson "$base/admin/users/teacher-audits/$auditId/approve" @{} $aToken
if ($r5b.code -ne 200) { throw "STEP5 approve fail: $($r5b | ConvertTo-Json -Compress)" }
Write-Output "STEP5 PASS admin approved auditId=$auditId"

# STEP6 applicant sees passed status + auto teacher identity binding
$r6 = GetJson "$base/mini/common/teacher-apply/progress" $uToken
if ($r6.data.status -ne $ST_PASSED) { throw "STEP6 progress expect passed, got $($r6.data.status)" }
$r6b = PostJson "$base/mini/auth/wx-login" @{ code = 'audit-verify-user' } $null
if (-not ($r6b.data.identities -contains 'teacher')) { throw "STEP6 teacher identity not bound: [$($r6b.data.identities -join ',')]" }
Write-Output "STEP6 PASS progress=passed, teacher identity bound"

# STEP7 approval message pushed to applicant's teacher inbox
$r7 = GetJson "$base/mini/teacher/messages" $r6b.data.token
if ($r7.code -ne 200) { throw "STEP7 teacher messages fail: $($r7 | ConvertTo-Json -Compress)" }
$hit = $r7.data.messages | Where-Object { $_.title -eq $MSG_TITLE }
if (-not $hit) { throw "STEP7 approval message not found" }
if (-not $hit.unread) { throw "STEP7 approval message should be unread" }
Write-Output "STEP7 PASS approval message delivered (unread)"

# STEP8 cleanup test data, seed rows untouched
CleanupTestData
$left = SqlValue "SELECT COUNT(*) FROM teacher_audit WHERE phone='$TEST_PHONE';"
if ([int]$left -ne 0) { throw "STEP8 cleanup failed, audit rows left=$left" }
Write-Output "STEP8 PASS test data cleaned"

Write-Output "ALL 8 STEPS PASS"
