# Тема 19 — Работа с двумя матрицами

Java 21, JavaFX 21, Log4j 2, JavaDoc. Gradle, JUnit и Stream API не применяются.

## Сборка и запуск (Windows, cmd.exe)

1. Установите JDK 21, проверьте `java -version` и `javac -version`. Скачайте JavaFX SDK 21 для Windows с https://gluonhq.com/products/javafx/ и распакуйте в удобную папку (например `C:\javafx-sdk-21`).
2. Скачайте актуальный поддерживаемый Log4j 2 с https://logging.apache.org/log4j/2.x/download.html. Два JAR одной версии (`log4j-api-...jar`, `log4j-core-...jar`) скопируйте в `lib`, переименуйте соответственно `log4j-api.jar` и `log4j-core.jar`.
3. Откройте cmd в каталоге проекта. Укажите реальный путь к папке lib JavaFX, затем выполните:

```bat
set "PATH_TO_FX=C:\javafx-sdk-21\lib"
build.bat
run.bat
```

Эквивалентная команда запуска после сборки:
```bat
java --module-path "%PATH_TO_FX%" --add-modules javafx.controls -jar Matrix19.jar
```
Не перемещайте JAR отдельно от `lib`: манифест содержит относительные пути к Log4j. Скрипт сборки создает `docs/index.html` — полную JavaDoc, включая private-методы. Папка `docs-core` содержит реально сгенерированную документацию математического ядра. Журнал `logs/application.log` создается при запуске GUI; сообщения также выводятся в консоль.

## Формат матриц

Текст UTF-8, одна строка матрицы на строку файла, числа через пробел или табуляцию. Десятичный разделитель — точка. Допускаются отрицательные значения, пустые строки игнорируются. Максимум 100×100 элементов, файл до 1 МБ. Примеры в `examples`.

## Контрольные примеры

Загрузить A.txt, B.txt: A+B = [[6,8],[10,12]], A−B = [[−4,−4],[−4,−4]], A×B = [[19,22],[43,50]], det(A) = det(B) = −2. Загрузить rectangular.txt вместо B: сложение должно показать ошибку, A×B допустимо, det(B) недопустим. invalid.txt, ragged.txt, empty.txt — ошибки загрузки. Отмена выбора файла ничего не меняет.

Выполненная здесь проверка ядра (без внешних библиотек):
```bat
mkdir check-build
javac -encoding UTF-8 -d check-build src\matrix\Matrix.java src\matrix\MatrixOperations.java src\matrix\MatrixFile.java src\matrix\MatrixFormatter.java checks\CoreCheck.java
java -cp check-build CoreCheck
```
Результат 18 проверок сохранен в checks/results.txt. Полный запуск GUI, проверка логирования, генерация полной JavaDoc и сборка конечного JAR требуют установки зависимостей; в среде подготовки они отсутствовали.

## Перед сдачей

Соберите проект, запустите JAR, сделайте реальные скриншоты положительных и отрицательных сценариев, вставьте их в отчет, загрузите исходники в свой репозиторий GitHub и замените указатель ссылки в отчете. Не публикуйте личные данные и журналы. Проверочный класс не использует JUnit и не включается в основной JAR.
