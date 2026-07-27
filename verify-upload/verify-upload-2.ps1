# Continue verification: steps 5-7 only (no duplicate publish). ASCII only.
$ErrorActionPreference = 'Stop'
[Console]::OutputEncoding = [Text.Encoding]::UTF8
$base = 'http://localhost:8080/api'
$coverUrl = 'http://localhost:9000/tutorlink/cover/2026-07/2f71235f66c041839f325a6ec4d49390.png'
$png = 'E:\code\Maven_java\tutor-system\verify-upload\upload-test.png'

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

Write-Output '=== [5] teacher course list returns cover ==='
$login = PostJson "$base/mini/auth/wx-login" '{"code":"upload-verify-teacher"}' ''
$tk = $login.data.token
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
$acc = curl.exe -s -o NUL -w "%{http_code}" $hwUrl
Write-Output ("GET homework url http_code: " + $acc)

Write-Output '=== DONE ==='
