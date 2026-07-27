# Upload full-chain verification (ASCII only, PS 5.1 safe)
$ErrorActionPreference = 'Stop'
$base = 'http://localhost:8080/api'
$dir = 'E:\code\Maven_java\tutor-system\verify-upload'
New-Item -ItemType Directory -Force -Path $dir | Out-Null

function PostJson($url, $body, $token) {
  $tmp = Join-Path $env:TEMP ('tl-body-' + [Guid]::NewGuid().ToString('N') + '.json')
  [IO.File]::WriteAllBytes($tmp, [Text.Encoding]::UTF8.GetBytes($body))
  $raw = curl.exe -s -X POST -H "Content-Type: application/json" -H "satoken: $token" --data-binary "@$tmp" $url
  Remove-Item $tmp -Force
  return $raw | ConvertFrom-Json
}
function GetJson($url, $token) {
  $raw = curl.exe -s -H "satoken: $token" $url
  return $raw | ConvertFrom-Json
}

# 1x1 png test file
$pngB64 = 'iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAYAAAAfFcSJAAAADUlEQVR42mNk+M9QDwADhgGAWjR9awAAAABJRU5ErkJggg=='
$png = Join-Path $dir 'upload-test.png'
[IO.File]::WriteAllBytes($png, [Convert]::FromBase64String($pngB64))

Write-Output '=== [1] teacher login + choose identity ==='
$login = PostJson "$base/mini/auth/wx-login" '{"code":"upload-verify-teacher"}' ''
$tk = $login.data.token
Write-Output ("teacher token ok: " + [bool]$tk)
$null = PostJson "$base/mini/auth/choose-identity" '{"roles":["teacher"],"currentRole":"teacher"}' $tk

Write-Output '=== [2] upload cover to MinIO ==='
$upRaw = curl.exe -s -X POST -H "satoken: $tk" -F "file=@$png" -F "dir=cover" "$base/mini/common/upload"
$up = $upRaw | ConvertFrom-Json
Write-Output ("upload code: " + $up.code + " url: " + $up.data.url)
if ($up.code -ne 200) { throw 'upload failed' }
$coverUrl = $up.data.url

Write-Output '=== [3] url public accessible ==='
$head = curl.exe -s -o NUL -w "%{http_code}" $coverUrl
Write-Output ("GET cover url http_code: " + $head)

Write-Output '=== [4] publish course with cover ==='
$courseBody = '{"name":"MinIO Cover Verify Course","subject":"Math","grade":"G1","mode":"online","price":"99","intro":"upload verify","cover":"' + $coverUrl + '"}'
$pub = PostJson "$base/mini/teacher/courses" $courseBody $tk
Write-Output ("publish code: " + $pub.code + " courseId: " + $pub.data)

Write-Output '=== [5] teacher course list returns cover ==='
$list = GetJson "$base/mini/teacher/courses" $tk
$mine = $list.data.list | Where-Object { $_.name -eq 'MinIO Cover Verify Course' } | Select-Object -First 1
Write-Output ("list cover match: " + ($mine.cover -eq $coverUrl))

Write-Output '=== [6] admin audit list has cover ==='
$adm = PostJson "$base/admin/auth/login" '{"username":"admin","password":"admin123"}' ''
$atk = $adm.data.token
$audits = GetJson "$base/admin/courses/audits?page=1&pageSize=10&keyword=MinIO" $atk
$audit = $audits.data.list | Select-Object -First 1
Write-Output ("audit cover match: " + ($audit.cover -eq $coverUrl) + " status: " + $audit.status)

Write-Output '=== [7] student login + submit homework attachment ==='
$slogin = PostJson "$base/mini/auth/wx-login" '{"code":"upload-verify-student"}' ''
$stk = $slogin.data.token
$null = PostJson "$base/mini/auth/choose-identity" '{"roles":["student"],"currentRole":"student"}' $stk
$hwUpRaw = curl.exe -s -X POST -H "satoken: $stk" -F "file=@$png" -F "dir=homework" "$base/mini/common/upload"
$hwUp = $hwUpRaw | ConvertFrom-Json
$hwUrl = $hwUp.data.url
Write-Output ("homework upload code: " + $hwUp.code + " url: " + $hwUrl)
$sub = PostJson "$base/mini/student/homework/6/submit" ('{"attachments":["' + $hwUrl + '"]}') $stk
Write-Output ("submit code: " + $sub.code)
$hw = GetJson "$base/mini/student/homework?lessonNo=LS20240525001" $stk
Write-Output ("homework attachments contains url: " + (@($hw.data.attachments) -contains $hwUrl))

Write-Output '=== DONE ==='
