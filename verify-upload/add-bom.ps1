# Rewrite verify-review.ps1 with UTF-8 BOM so PS 5.1 parses Chinese correctly
$p = 'e:\code\Maven_java\tutor-system\verify-upload\verify-review.ps1'
$t = [IO.File]::ReadAllText($p, [Text.Encoding]::UTF8)
[IO.File]::WriteAllText($p, $t, (New-Object Text.UTF8Encoding($true)))
Write-Output 'BOM written'
