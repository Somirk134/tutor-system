# Regression: mock-fallback pay chain after WeChat Pay integration
$ErrorActionPreference = 'Stop'
$base = 'http://localhost:8080/api'
# Chinese literals composed from code points (ASCII-safe script)
$daiZhiFu  = -join @([char]0x5F85,[char]0x652F,[char]0x4ED8)   # dai-zhi-fu (pending pay)
$daiQueRen = -join @([char]0x5F85,[char]0x786E,[char]0x8BA4)   # dai-que-ren (pending confirm)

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

# STEP1 mock login (no appid configured -> mock openid)
$r1 = PostJson "$base/mini/auth/wx-login" @{ code = 'pay-verify-parent' } $null
if ($r1.code -ne 200) { throw "STEP1 login fail: $($r1 | ConvertTo-Json -Compress)" }
$token = $r1.data.token
Write-Output "STEP1 PASS login ok, identities=[$($r1.data.identities -join ',')]"

if (-not ($r1.data.identities -contains 'parent')) {
  $r = PostJson "$base/mini/auth/choose-identity" @{ roles = @('parent'); currentRole = 'parent' } $token
  if ($r.code -ne 200) { throw "STEP1b choose identity fail" }
  Write-Output "STEP1b PASS parent identity bound"
}

# STEP2 create order
$r2 = PostJson "$base/mini/parent/orders" @{ courseId = 1; hours = 2 } $token
if ($r2.code -ne 200 -or $r2.data.status -ne $daiZhiFu) { throw "STEP2 create order fail: $($r2 | ConvertTo-Json -Compress)" }
$orderId = $r2.data.id
Write-Output "STEP2 PASS order created id=$orderId orderNo=$($r2.data.orderNo) status=pending-pay"

# STEP3 pay -> expect mock fallback, status becomes pending-confirm
$r3 = PostJson "$base/mini/parent/orders/$orderId/pay" @{} $token
if ($r3.code -ne 200) { throw "STEP3 pay fail: $($r3 | ConvertTo-Json -Compress)" }
if ($r3.data.payType -ne 'mock') { throw "STEP3 expect payType=mock, got $($r3.data.payType)" }
if ($r3.data.order.status -ne $daiQueRen) { throw "STEP3 expect status pending-confirm, got $($r3.data.order.status)" }
Write-Output "STEP3 PASS mock pay ok, payType=mock, status=pending-confirm"

# STEP4 pay-confirm should be idempotent for already-paid order
$r4 = PostJson "$base/mini/parent/orders/$orderId/pay-confirm" @{} $token
if ($r4.code -ne 200 -or $r4.data.status -ne $daiQueRen) { throw "STEP4 pay-confirm fail: $($r4 | ConvertTo-Json -Compress)" }
Write-Output "STEP4 PASS pay-confirm idempotent ok"

# STEP5 notify endpoint must be reachable without login (pay disabled -> controller returns FAIL json, not a login error)
$bodyText = ''
try {
  $resp = Invoke-WebRequest -Uri "$base/mini/pay/notify" -Method Post -Body '{}' -ContentType 'application/json' `
    -Headers @{ 'Wechatpay-Serial'='x'; 'Wechatpay-Nonce'='x'; 'Wechatpay-Signature'='x'; 'Wechatpay-Timestamp'='x' } -UseBasicParsing
  $bodyText = $resp.Content
} catch {
  $stream = $_.Exception.Response.GetResponseStream()
  $reader = New-Object System.IO.StreamReader($stream)
  $bodyText = $reader.ReadToEnd()
}
if ($bodyText -notmatch 'FAIL') { throw "STEP5 notify not reached controller, body: $bodyText" }
Write-Output "STEP5 PASS notify endpoint reachable without login"

Write-Output "ALL 5 STEPS PASS"
