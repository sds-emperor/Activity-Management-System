@echo off
:: 设置代码页为简体中文 (GBK)
chcp 936 >nul

echo 正在启动《环保志愿者活动管理系统》...
cd /d "%~dp0"

:: 启动后端
start "Backend" cmd /k "cd /d "%cd%\backend" && mvn spring-boot:run"

timeout /t 5 >nul

:: 启动前端
if exist "frontend" (
    cd frontend
    echo 正在启动前端服务...
    npm run dev
) else (
    echo 前端目录不存在，跳过前端启动。
)

pause