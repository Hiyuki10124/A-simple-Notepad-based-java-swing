[CmdletBinding()]
param([switch]$Test, [switch]$Run, [switch]$GuiTest)

$ErrorActionPreference = 'Stop'
Push-Location $PSScriptRoot
try {
    $classes = Join-Path 'build' ('jdk21-' + [guid]::NewGuid().ToString('N'))
    $sources = (Get-ChildItem -Recurse -File com.withwind -Filter '*.java').FullName
    javac --release 21 -encoding UTF-8 -d $classes $sources
    if ($LASTEXITCODE) { throw 'Compilation failed' }
    $package = 'com/withwind/Stars'
    Copy-Item "com.withwind/$package/YYDS.jpg" "$classes/$package/"
    New-Item -ItemType Directory -Path dist -Force | Out-Null
    jar --create --file dist/Stars.jar --main-class com.withwind.Stars.ClientStars -C $classes .
    if ($LASTEXITCODE) { throw 'Packaging failed' }
    Write-Host 'Built dist/Stars.jar'

    if ($Test -or $GuiTest) {
        $tests = (Get-ChildItem tests -Filter '*.java').FullName
        javac --release 21 -encoding UTF-8 -cp dist/Stars.jar -d $classes $tests
        if ($LASTEXITCODE) { throw 'Test compilation failed' }
        $cp = 'dist/Stars.jar' + [IO.Path]::PathSeparator + $classes
        java '-Djava.awt.headless=true' -cp $cp com.withwind.Stars.EditorTest
        if ($LASTEXITCODE) { throw 'Editor tests failed' }
        if ($GuiTest) {
            java -cp $cp com.withwind.Stars.WindowTest
            if ($LASTEXITCODE) { throw 'Window test failed' }
        }
    }
    if ($Run) {
        java -jar dist/Stars.jar
        if ($LASTEXITCODE) { throw 'Stars exited with an error' }
    }
} finally {
    if ($classes -and (Test-Path -LiteralPath $classes)) {
        $target = (Resolve-Path -LiteralPath $classes).Path
        $expected = [IO.Path]::GetFullPath((Join-Path $PSScriptRoot $classes))
        if ($target -eq $expected -and (Split-Path $target -Leaf) -match '^jdk21-[a-f0-9]{32}$') {
            Remove-Item -LiteralPath $target -Recurse -Force
        }
    }
    Pop-Location
}
