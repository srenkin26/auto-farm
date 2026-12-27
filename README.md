# Farm Bot (Fabric 1.21.1)

## Структура
    build.gradle, settings.gradle, gradle.properties
    .github/workflows/build.yml      автосборка на GitHub
    src/main/resources/fabric.mod.json
    src/main/java/com/example/farmbot/
        FarmBotClient.java           команда и события
        FarmController.java          фарм, еда, остановка
        AttackTimer.java             случайная пауза

## Сборка на своём ПК
1. Установите JDK 21 и Gradle 8.14.
2. В папке проекта выполните: gradle build
3. Мод: build/libs/farmbot-1.0.0.jar (не файл с -sources).

## Сборка без установки программ
1. Создайте репозиторий на GitHub и загрузите содержимое папки, включая .github.
2. Откройте Actions → build и дождитесь завершения.
3. Скачайте артефакт farmbot-jar.

## Установка
1. Установите Fabric Loader 0.16+ для Minecraft 1.21.1.
2. Положите в папку mods файлы farmbot-1.0.0.jar и Fabric API для 1.21.1.

## Использование
Еду возьмите в левую руку (клавиша F), оружие в правую, наведите прицел на моба, введите /farm.
Чтобы игра не вставала на паузу при сворачивании окна, нажмите F3+P.

## Проверка в игре
- /farm включает, повторный /farm выключает.
- /farm без еды в левой руке сразу сообщает, что еда закончилась.
- При голоде ниже 3 съедается предмет из левой руки, атаки стоят.
- После последней порции фарм выключается.
