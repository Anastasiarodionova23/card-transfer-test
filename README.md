# Card Transfer Tests

[![CI](https://github.com/Anastasiarodionova23/card-transfer-test/actions/workflows/gradle.yml/badge.svg)](https://github.com/Anastasiarodionova23/card-transfer-test/actions/workflows/gradle.yml)

## Описание
Автотесты для функции перевода с карты на карту в приложении app-ibank.

## Тестовые данные
- **Логин**: vasya
- **Пароль**: qwerty123
- **Код верификации**: 12345
- **Карта 1**: 5559 0000 0000 0001
- **Карта 2**: 5559 0000 0000 0002

## Запуск тестов локально

1. Запустить приложение:
```bash
  java -jar ./artifacts/app-ibank-build-for-testers.jar
```
2. Запустить тесты:
``` bash
  ./gradlew clean test
```
## Известные баги
- [BUG] Неверный логин в описании (должен быть vasya, а не vasy)
- [BUG] Приложение позволяет уходить в минус при переводе 
- [BUG] Отсутствует проверка на недостаток средств