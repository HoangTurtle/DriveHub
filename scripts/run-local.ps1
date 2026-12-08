[CmdletBinding()]
param(
    [string]$TomcatHome = $env:CATALINA_HOME,
    [string]$JdkHome = $env:JAVA_HOME,
    [int]$Port = 8080,
    [string]$DbConfig,
    [string]$Uploads,
    [string]$Base,
    [switch]$BuildOnly,
    [switch]$Open
)
$ErrorActionPreference = 'Stop'
$project = Split-Path -Parent $PSScriptRoot
if (!$JdkHome -or !(Test-Path -LiteralPath "$JdkHome/bin/javac.exe")) {
    throw 'Hãy truyền -JdkHome trỏ đến Java 25 x64 có javac.exe.'
}
if (!$TomcatHome) { throw 'Hãy truyền -TomcatHome hoặc đặt CATALINA_HOME trỏ đến Apache Tomcat 9.' }
$tomcat = (Resolve-Path -LiteralPath $TomcatHome).Path
if (!(Test-Path -LiteralPath "$tomcat/lib/servlet-api.jar")) { throw 'Không tìm thấy Servlet API của Tomcat 9.' }
if (!$Base) { $Base = Join-Path $project 'build/tomcat-local' }
$Base = [IO.Path]::GetFullPath($Base)
$deploy = Join-Path $Base 'webapps/QuanLyThueXeWeb'
$classes = Join-Path $deploy 'WEB-INF/classes'
if (!$BuildOnly -and (Get-NetTCPConnection -State Listen -LocalPort $Port -ErrorAction SilentlyContinue)) {
    throw "Cổng $Port đang được sử dụng. Chọn -Port khác hoặc dừng Tomcat cũ."
}
New-Item -ItemType Directory -Force $deploy,$classes,"$Base/conf","$Base/logs","$Base/work","$Base/temp" | Out-Null
Copy-Item -Path "$project/src/main/webapp/*" -Destination $deploy -Recurse -Force
Copy-Item "$project/src/main/java/db.properties" $classes -Force
$sources = (Get-ChildItem "$project/src/main/java" -File -Recurse -Filter '*.java').FullName
& "$JdkHome/bin/javac.exe" --release 25 -encoding UTF-8 -cp "$tomcat/lib/servlet-api.jar;$deploy/WEB-INF/lib/*" -d $classes $sources
if ($LASTEXITCODE) { throw "javac lỗi ($LASTEXITCODE)." }
if ($BuildOnly) { Write-Output "Đã biên dịch $($sources.Count) lớp nguồn Java."; return }

Copy-Item -Path "$tomcat/conf/*" -Destination "$Base/conf" -Recurse -Force
@"
<?xml version="1.0" encoding="UTF-8"?>
<Server port="-1" shutdown="SHUTDOWN">
    <Service name="Catalina">
        <Connector address="127.0.0.1" port="$Port" protocol="HTTP/1.1" connectionTimeout="20000" URIEncoding="UTF-8"/>
        <Engine name="Catalina" defaultHost="localhost">
            <Host name="localhost" appBase="webapps" unpackWARs="true" autoDeploy="false" deployOnStartup="true"/>
        </Engine>
    </Service>
</Server>
"@ | Set-Content -Encoding utf8NoBOM "$Base/conf/server.xml"

$desktopAssets = Join-Path (Split-Path -Parent $project) 'QuanLyThueXe/assets'
$vm = @(
    '--enable-native-access=ALL-UNNAMED',
    '-Djava.awt.headless=true',
    '-Duser.timezone=Asia/Ho_Chi_Minh',
    ('"-Djava.library.path={0}\native"' -f $project),
    ('"-Ddrivehub.desktop.assets={0}"' -f $desktopAssets),
    ('"-Dcatalina.home={0}"' -f $tomcat),
    ('"-Dcatalina.base={0}"' -f $Base),
    ('"-Djava.io.tmpdir={0}\temp"' -f $Base),
    ('"-Djava.util.logging.config.file={0}\conf\logging.properties"' -f $Base),
    '-Djava.util.logging.manager=org.apache.juli.ClassLoaderLogManager'
)
if ($DbConfig) { $vm += ('"-Ddrivehub.db={0}"' -f (Resolve-Path -LiteralPath $DbConfig).Path) }
if ($Uploads) { $vm += ('"-Ddrivehub.uploads={0}"' -f [IO.Path]::GetFullPath($Uploads)) }

$vm += @('-cp', ('"{0}\bin\bootstrap.jar;{0}\bin\tomcat-juli.jar"' -f $tomcat),
    'org.apache.catalina.startup.Bootstrap', 'start')
$opts = @{
    FilePath = "$JdkHome/bin/java.exe"
    ArgumentList = $vm
    WorkingDirectory = $Base
    RedirectStandardOutput = "$Base/logs/drivehub.out.log"
    RedirectStandardError = "$Base/logs/drivehub.err.log"
    WindowStyle = 'Hidden'
    PassThru = $true
}
$server = Start-Process @opts
$server.Id | Set-Content "$Base/drivehub.pid"
$url = "http://localhost:$Port/QuanLyThueXeWeb/"
for ($i=0; $i -lt 25; $i++) {
    if ($server.HasExited) { throw "Tomcat đã thoát. Xem $Base/logs." }
    try {
        $response = Invoke-WebRequest -Uri $url -TimeoutSec 2
        if ($response.StatusCode -eq 200) {
            Write-Output "DriveHub $url (PID $($server.Id))"
            if ($Open) { Start-Process $url }
            return
        }
    } catch { Start-Sleep -Milliseconds 750 }
}
throw "Tomcat chưa trả HTTP 200. Xem $Base/logs."
