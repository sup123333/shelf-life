# Shelf Life

Shelf Life — учебный REST API для склада ресторана на Java 21, Spring Boot и PostgreSQL. Приложение регистрирует поставки, учитывает остатки и сроки годности, списывает ингредиенты при заказе и формирует стоп-лист блюд.

## Запуск

Установите Git, JDK 21 и Docker с Docker Compose. Запустите Docker и убедитесь, что команда `java -version` показывает Java 21.

Скачайте проект командой `git clone https://github.com/sup123333/shelf-life.git` и перейдите в его папку командой `cd shelf-life`.

В Windows PowerShell выполните `.\gradlew.bat bootRun`, а в macOS или Linux — `bash ./gradlew bootRun`. Gradle Wrapper загрузит зависимости при первом запуске. Spring Boot поднимет PostgreSQL через Docker Compose, а Flyway создаст таблицы.

## Проверка

После запуска откройте `http://localhost:8080/inventory/batches` в браузере или отправьте туда GET-запрос в Postman. На новой базе ответом будет `200 OK` с пустым списком `[]`.
