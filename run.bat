@echo off
echo ============================================
echo   FoodieExpress V2 - Build and Run
echo ============================================
cd /d "%~dp0"
set MYSQL_JAR=
for %%f in (lib\mysql-connector*.jar) do set MYSQL_JAR=%%f
if "%MYSQL_JAR%"=="" ( echo [ERROR] No mysql-connector JAR in lib\ folder! & pause & exit /b 1 )
echo Found: %MYSQL_JAR%
if not exist "out" mkdir out
echo Compiling...
javac -cp "%MYSQL_JAR%" -d out src\Main.java src\database\DatabaseConnection.java src\models\User.java src\models\MenuItem.java src\models\Order.java src\models\OrderItem.java src\models\CartItem.java src\models\Coupon.java src\models\Rating.java src\controllers\UserController.java src\controllers\MenuController.java src\controllers\OrderController.java src\gui\UITheme.java src\gui\WrapLayout.java src\gui\AdminLoginDialog.java src\gui\AdminDashboard.java src\gui\LoginFrame.java src\gui\UserDashboard.java
if %ERRORLEVEL% neq 0 ( echo [FAILED] & pause & exit /b 1 )
echo Launching FoodieExpress V2...
java -cp "out;%MYSQL_JAR%" Main
pause
