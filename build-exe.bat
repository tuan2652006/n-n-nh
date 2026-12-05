@echo off
cd /d "%~dp0"
call mvn -B clean compile javafx:jlink || goto :error
if exist dist rmdir /s /q dist
jpackage --type app-image --name NenAnh --dest dist --runtime-image target\runtime --module nenanh/vn.nenanh.Main || goto :error
echo.
echo XONG: dist\NenAnh\NenAnh.exe
if not defined CI pause
exit /b 0
:error
echo BUILD LOI - xem thong bao phia tren
if not defined CI pause
exit /b 1
