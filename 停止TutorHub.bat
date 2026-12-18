@echo off
setlocal EnableExtensions
title TutorHub 停止服务

echo 正在停止 TutorHub 全部服务...
echo.

echo [1/3] 停止公网通道...
taskkill /f /t /fi "WINDOWTITLE eq TutorHub-Tunnel*" >nul 2>&1
taskkill /f /im cloudflared.exe >nul 2>&1

echo [2/3] 停止前端和后端...
taskkill /f /t /fi "WINDOWTITLE eq TutorHub-Backend*" >nul 2>&1
taskkill /f /t /fi "WINDOWTITLE eq TutorHub-Frontend*" >nul 2>&1

echo [3/3] 按端口兜底清理...
for /f "tokens=5" %%p in ('netstat -ano ^| findstr /c:":8082 " ^| findstr "LISTENING"') do taskkill /f /pid %%p >nul 2>&1
for /f "tokens=5" %%p in ('netstat -ano ^| findstr /c:":5175 " ^| findstr "LISTENING"') do taskkill /f /pid %%p >nul 2>&1

ping -n 3 127.0.0.1 >nul
echo.
echo 已全部停止（MySQL 是系统服务，保持运行不影响其他程序）。
echo 公网地址已同时失效，家长将无法访问。
pause
