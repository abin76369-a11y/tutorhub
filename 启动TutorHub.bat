@echo off
setlocal EnableExtensions
title TutorHub 启动器
set "BASE=%~dp0"

echo ==============================================
echo    TutorHub 家教管家 一键启动
echo ==============================================
echo.

echo [1/5] 检查 MySQL 服务...
sc query MySQL80 | findstr "RUNNING" >nul
if errorlevel 1 (
  echo       MySQL 未运行，正在启动...
  net start MySQL80 >nul 2>&1
  ping -n 6 127.0.0.1 >nul
)
sc query MySQL80 | findstr "RUNNING" >nul
if errorlevel 1 (
  echo [错误] MySQL 启动失败，请右键本脚本“以管理员身份运行”重试
  pause
  exit /b 1
)
echo       MySQL 正常运行

echo [2/5] 启动后端（端口 8082）...
netstat -ano | findstr /c:":8082 " | findstr "LISTENING" >nul
if not errorlevel 1 goto backend_ok
start "TutorHub-Backend" /min cmd /c "cd /d "%BASE%backend" && mvn spring-boot:run"
set /a n=0
:wait_backend
ping -n 2 127.0.0.1 >nul
netstat -ano | findstr /c:":8082 " | findstr "LISTENING" >nul
if not errorlevel 1 goto backend_ok
set /a n+=1
if %n% lss 90 goto wait_backend
echo [错误] 后端启动超时，请查看 TutorHub-Backend 窗口里的报错
pause
exit /b 1
:backend_ok
echo       后端就绪

echo [3/5] 启动前端（端口 5175）...
netstat -ano | findstr /c:":5175 " | findstr "LISTENING" >nul
if not errorlevel 1 goto frontend_ok
start "TutorHub-Frontend" /min cmd /c "cd /d "%BASE%frontend" && npm run dev"
set /a n=0
:wait_frontend
ping -n 2 127.0.0.1 >nul
netstat -ano | findstr /c:":5175 " | findstr "LISTENING" >nul
if not errorlevel 1 goto frontend_ok
set /a n+=1
if %n% lss 60 goto wait_frontend
echo [错误] 前端启动超时，请查看 TutorHub-Frontend 窗口里的报错
pause
exit /b 1
:frontend_ok
echo       前端就绪

echo [4/5] 启动公网通道（Cloudflare 隧道，外网访问用）...
tasklist | findstr /i "cloudflared.exe" >nul
if not errorlevel 1 goto tunnel_ready
if not exist "%BASE%data" mkdir "%BASE%data"
del /q "%BASE%data\tunnel.log" >nul 2>&1
start "TutorHub-Tunnel" /min cmd /c ""%BASE%tools\cloudflared.exe" tunnel --url http://localhost:5175 > "%BASE%data\tunnel.log" 2>&1"
set /a n=0
:wait_tunnel
ping -n 3 127.0.0.1 >nul
findstr /c:"trycloudflare.com" "%BASE%data\tunnel.log" >nul 2>&1
if not errorlevel 1 goto tunnel_ready
set /a n+=1
if %n% lss 15 goto wait_tunnel
echo [警告] 公网通道暂未就绪（本机和局域网访问不受影响），稍后看 data\tunnel.log
goto tunnel_done
:tunnel_ready
rem 提取公网地址（带重试：日志可能尚未写完整行）
set "PUBLIC_URL="
set /a tries=0
:try_extract
if exist "%BASE%data\public-url.txt" del /q "%BASE%data\public-url.txt"
ping -n 4 127.0.0.1 >nul
powershell -NoProfile -Command "$m=Select-String -Path '%BASE%data\tunnel.log' -Pattern 'https://[a-zA-Z0-9.-]+\.trycloudflare\.com' | Select-Object -First 1; if($m){$u=$m.Matches[0].Value; Set-Content -Path '%BASE%data\public-url.txt' -Value $u -Encoding ASCII; try{Set-Clipboard -Value $u}catch{}}"
if exist "%BASE%data\public-url.txt" goto got_url
set /a tries+=1
if %tries% lss 4 goto try_extract
echo [警告] 未能提取公网地址，请查看 data\tunnel.log
goto tunnel_done
:got_url
set /p PUBLIC_URL=<"%BASE%data\public-url.txt"
echo       公网地址已复制到剪贴板
rem 生成公网二维码并弹出（家长扫码直达网站）
if exist "%BASE%data\公网二维码.png" del /q "%BASE%data\公网二维码.png"
if exist "%BASE%tools\qrgen\node_modules\.bin\qrcode.cmd" (
  call "%BASE%tools\qrgen\node_modules\.bin\qrcode.cmd" -o "%BASE%data\公网二维码.png" -w 480 -m 2 "%PUBLIC_URL%" >nul 2>&1
  if exist "%BASE%data\公网二维码.png" (
    echo       公网二维码已生成并打开
    start "" "%BASE%data\公网二维码.png"
  )
)
:tunnel_done

rem 获取局域网 IP
set "LANIP="
for /f %%i in ('powershell -NoProfile -Command "(Get-NetIPAddress -AddressFamily IPv4 | Where-Object {$_.IPAddress -notlike '127.*' -and $_.IPAddress -notlike '169.254.*'} | Select-Object -First 1).IPAddress"') do set "LANIP=%%i"

echo [5/5] 打开浏览器...
echo.
echo ==============================================
echo    启动完成！
echo    本机访问:  http://localhost:5175
if defined LANIP echo    局域网:    http://%LANIP%:5175 （同一WiFi的手机）
if defined PUBLIC_URL (
  echo    公网地址:  %PUBLIC_URL%
  echo               （已复制到剪贴板；二维码图片已弹出，
  echo                 右键图片可直接发到微信家长群）
)
echo.
echo    管理员:    /login  账号 admin  密码 admin123
echo    家长:      用手机号注册后即可浏览
echo ==============================================
echo    注意: 每次重新启动，公网地址和二维码都会更新，
echo          请把最新二维码重新发给家长
echo    注意: 家长访问期间，这台电脑要保持开机不休眠
echo    停止服务: 双击「停止TutorHub.bat」
echo.
start "" http://localhost:5175/login
pause
