# Homework review flow verification - ASCII only
$ErrorActionPreference = 'Stop'
[Console]::OutputEncoding = [Text.Encoding]::UTF8
$base = 'http://localhost:8080/api'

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

Write-Output '=== [1] teacher login ==='
$login = PostJson "$base/mini/auth/wx-login" '{"code":"upload-verify-teacher"}' ''
$tk = $login.data.token
Write-Output ("teacher token ok: " + [bool]$tk)

Write-Output '=== [2] teacher homework list ==='
$hwList = GetJson "$base/mini/teacher/homeworks" $tk
Write-Output ("code: " + $hwList.code + " stats: pending=" + $hwList.data.stats.pending + " reviewed=" + $hwList.data.stats.reviewed + " waiting=" + $hwList.data.stats.waiting)
$target = $hwList.data.list | Where-Object { $_.status -eq '待批改' } | Select-Object -First 1
if (-not $target) { Write-Output 'NO pending homework found, abort'; exit 1 }
Write-Output ("target id: " + $target.id + " lessonNo: " + $target.lessonNo + " student: " + $target.student)

Write-Output '=== [3] review homework ==='
$remarkText = '完成认真，附件清晰，注意第3题的计算步骤。'
$rev = PostJson ("$base/mini/teacher/homeworks/" + $target.id + "/review") ('{"remark":"' + $remarkText + '"}') $tk
Write-Output ("review code: " + $rev.code + " msg: " + $rev.message)

Write-Output '=== [4] list filter reviewed ==='
$statusQ = [Uri]::EscapeDataString('已批改')
$after = GetJson ("$base/mini/teacher/homeworks?status=" + $statusQ) $tk
$mine = $after.data.list | Where-Object { $_.id -eq $target.id } | Select-Object -First 1
Write-Output ("reviewed contains target: " + [bool]$mine + " remark match: " + ($mine.remark -eq $remarkText))

Write-Output '=== [5] student sees review result ==='
$slogin = PostJson "$base/mini/auth/wx-login" '{"code":"upload-verify-student"}' ''
$stk = $slogin.data.token
$hw = GetJson ("$base/mini/student/homework?lessonNo=" + $target.lessonNo) $stk
Write-Output ("reviewStatus: " + $hw.data.reviewStatus + " remark match: " + ($hw.data.remark -eq $remarkText))

Write-Output '=== [6] student message pushed ==='
$msgs = GetJson "$base/mini/student/messages" $stk
$raw = $msgs.data | ConvertTo-Json -Depth 6
Write-Output ("message contains review notice: " + ($raw -match '作业批改'))

Write-Output '=== DONE ==='
