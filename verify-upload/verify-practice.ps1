# Regression: practice bank (home -> quiz -> submit -> mistake collect -> retrain -> remove)
$ErrorActionPreference = 'Stop'
$base = 'http://localhost:8080/api'
# Chinese literals composed from code points (ASCII-safe script)
$shuXue = -join @([char]0x6570,[char]0x5B66)   # shu-xue (math)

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

# Known answer key of seed questions (id -> right option), incl. expanded math ids 14-17
$answerKey = @{ '1'='B'; '2'='A'; '3'='C'; '4'='C'; '5'='B'; '14'='B'; '15'='A'; '16'='C'; '17'='A' }

# STEP1 mock login as student
$r1 = PostJson "$base/mini/auth/wx-login" @{ code = 'practice-verify-student' } $null
if ($r1.code -ne 200) { throw "STEP1 login fail: $($r1 | ConvertTo-Json -Compress)" }
$token = $r1.data.token
if (-not ($r1.data.identities -contains 'student')) {
  $r = PostJson "$base/mini/auth/choose-identity" @{ roles = @('student'); currentRole = 'student' } $token
  if ($r.code -ne 200) { throw "STEP1b choose identity fail" }
}
Write-Output "STEP1 PASS student login ok"

# STEP2 practice home: subject distribution + baseline mistake count
$r2 = GetJson "$base/mini/student/practice/home" $token
if ($r2.code -ne 200) { throw "STEP2 home fail: $($r2 | ConvertTo-Json -Compress)" }
$math = $r2.data.subjects | Where-Object { $_.label -eq $shuXue }
if (-not $math -or $math.count -ne 9) { throw "STEP2 expect math 9 questions, got $($math.count)" }   # bank expanded to 30 (math=9)
$baseMistakes = [int]$r2.data.mistakeCount
Write-Output "STEP2 PASS home ok, subjects=$($r2.data.subjects.Count) baselineMistakes=$baseMistakes"

# STEP3 draw 3 math questions, answers must not leak
$r3 = GetJson "$base/mini/student/practice/questions?subject=$([uri]::EscapeDataString($shuXue))&count=3" $token
if ($r3.code -ne 200 -or $r3.data.Count -ne 3) { throw "STEP3 questions fail: $($r3 | ConvertTo-Json -Compress)" }
foreach ($q in $r3.data) {
  if ($q.PSObject.Properties['answer']) { throw "STEP3 answer leaked for questionId=$($q.questionId)" }
  foreach ($o in $q.options) {
    if ($o.PSObject.Properties['right'] -or $o.PSObject.Properties['wrong']) { throw "STEP3 option flag leaked" }
  }
}
Write-Output "STEP3 PASS drew 3 math questions, no answer leak"

# STEP4 submit: first one wrong on purpose, rest correct -> expect correct = 2
$answers = @()
$wrongQid = ''
for ($i = 0; $i -lt $r3.data.Count; $i++) {
  $q = $r3.data[$i]
  $right = $answerKey["$($q.questionId)"]
  if ($i -eq 0) {
    $wrongQid = "$($q.questionId)"
    $wrongStem = $q.stem
    $pick = if ($right -eq 'A') { 'B' } else { 'A' }   # deliberately wrong
  } else {
    $pick = $right
  }
  $answers += @{ questionId = $q.questionId; choice = $pick }
}
$r4 = PostJson "$base/mini/student/practice/submit" @{ subject = $shuXue; duration = '1min'; answers = $answers } $token
if ($r4.code -ne 200) { throw "STEP4 submit fail: $($r4 | ConvertTo-Json -Compress)" }
if ($r4.data.total -ne 3 -or $r4.data.correct -ne 2) { throw "STEP4 expect 2/3, got $($r4.data.correct)/$($r4.data.total)" }
$firstResult = $r4.data.results[0]
if ($firstResult.correct) { throw "STEP4 first answer should be wrong" }
if (-not $firstResult.analysis) { throw "STEP4 analysis missing in result" }
Write-Output "STEP4 PASS submitted 2/3, wrong questionId=$wrongQid"

# STEP5 wrong answer must be collected into mistake book
$r5 = GetJson "$base/mini/student/practice/home" $token
if ([int]$r5.data.mistakeCount -ne ($baseMistakes + 1)) { throw "STEP5 expect mistakes=$($baseMistakes+1), got $($r5.data.mistakeCount)" }
if (-not $r5.data.records -or $r5.data.records.Count -lt 1) { throw "STEP5 practice record missing" }
Write-Output "STEP5 PASS mistake collected, mistakes=$($r5.data.mistakeCount), records=$($r5.data.records.Count)"

# STEP6 retrain: answer ONLY the newly collected mistake correctly -> removed from mistake book
$r6 = GetJson "$base/mini/student/practice/questions?mode=mistake&count=50" $token
if ($r6.code -ne 200 -or $r6.data.Count -lt 1) { throw "STEP6 mistake quiz fail: $($r6 | ConvertTo-Json -Compress)" }
$target = $r6.data | Where-Object { $_.stem -eq $wrongStem } | Select-Object -First 1
if (-not $target) { throw "STEP6 collected mistake not found in retrain list" }
$mAnswers = @(@{ mistakeId = $target.mistakeId; choice = $answerKey[$wrongQid] })
$r6s = PostJson "$base/mini/student/practice/submit" @{ subject = $shuXue; name = 'retrain'; duration = '30s'; answers = $mAnswers } $token
if ($r6s.code -ne 200 -or $r6s.data.correct -ne 1) { throw "STEP6 retrain submit fail: $($r6s | ConvertTo-Json -Compress)" }
Write-Output "STEP6 PASS retrain answered correctly"

# STEP7 mistake book back to baseline
$r7 = GetJson "$base/mini/student/practice/home" $token
if ([int]$r7.data.mistakeCount -ne $baseMistakes) { throw "STEP7 expect mistakes back to $baseMistakes, got $($r7.data.mistakeCount)" }
Write-Output "STEP7 PASS mistake removed after correct retrain"

Write-Output "ALL 7 STEPS PASS"
