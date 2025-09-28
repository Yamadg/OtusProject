#!/bin/bash

# Скрипт для запуска автотестов Wishlist с Maven
# Можно передавать браузер и remote URL как параметры

# ---------------------------
# Параметры по умолчанию
# ---------------------------
BROWSER=${1:-chrome}                     # браузер: chrome или firefox
REMOTE=${2:-false}                        # remote: true/false
REMOTE_URL=${3:-http://localhost:4444/wd/hub} # URL Selenium Grid

# ---------------------------
# Выводим информацию
# ---------------------------
echo "Запуск тестов Wishlist"
echo "Браузер: $BROWSER"
echo "Удаленный запуск: $REMOTE"
echo "Remote URL: $REMOTE_URL"
echo "---------------------------"

# ---------------------------
# Запуск Maven
# ---------------------------
mvn clean test \
    -Dbrowser="$BROWSER" \
    -Dremote="$REMOTE" \
    -Dremote.url="$REMOTE_URL" \
    -Dmaven.test.failure.ignore=false \
    | tee test_results.log

# ---------------------------
# Проверка результатов
# ---------------------------
if [ $? -eq 0 ]; then
    echo "Тесты завершились успешно ✅"
else
    echo "Тесты завершились с ошибками ❌"
fi
