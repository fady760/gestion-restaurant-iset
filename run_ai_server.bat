@echo off
title UniMeal AI Prediction Server - RU Nabeul
echo ========================================================
echo   UniMeal - Serveur de Prediction IA (FastAPI)
echo   Restaurant Universitaire de Nabeul, Tunisie
echo ========================================================
echo.
cd /d "%~dp0ai_model"
python main.py
pause
