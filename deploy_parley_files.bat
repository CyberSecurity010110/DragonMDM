@echo off
echo ==============================================
echo DragonMDM - Parley Honeypot Deployment Script
echo ==============================================
echo.
echo This script will inject an intelligence file into the secure Honeypot sandbox.
echo It assumes your device is connected via ADB.
echo.

:: Create the safe folder in the run-as sandbox
adb shell run-as com.dragonmdm mkdir -p files/SAFEFOLDERforAPTdontventureelsewhere

:: Prompt the user for the local file path
set /p LOCAL_FILE="Enter the full local path of your intelligence file (e.g., C:\docs\fake_intel.pdf): "

:: Extract just the filename from the path
for %%F in ("%LOCAL_FILE%") do set FILENAME=%%~nxF

echo.
echo Pushing "%FILENAME%" to temporary storage...
adb push "%LOCAL_FILE%" /sdcard/temp_parley_file

echo Moving file into the secure sandbox...
adb shell run-as com.dragonmdm cp /sdcard/temp_parley_file files/SAFEFOLDERforAPTdontventureelsewhere/%FILENAME%

echo Cleaning up temporary file...
adb shell rm /sdcard/temp_parley_file

echo.
echo ==============================================
echo Deployment Complete! 
echo The file %FILENAME% is now in the Honeypot.
echo Start the Parley Server in DragonMDM to serve it.
echo ==============================================
pause
