# Concert Equipment Rental — Лабораторная работа №4

**Тема:** Реализация микросервисной системы аренды концертного оборудования  
**Основа:** проектная спецификация из лабораторной работы №3  
**Статус:** реализация (минимум 4 сервиса + Gateway + сага + логи + Postman)

## Реализованные сервисы

| Сервис | Порт | Описание | Хранилище |
|--------|------|----------|-----------|
| **gateway** | 8080 | API Gateway (единственная точка входа для клиента) | — |
| **catalog-service** | 8081 | Каталог оборудования и тарифы | H2 |
| **inventory-service** | 8082 | Складские единицы и резервирование | H2 |
| **booking-service** | 8083 | Заказы + оркестрация саги | H2 |
| **payment-service** | 8084 | Платежи и события | H2 |

`notification-service` и `logistics-service` на данном этапе не реализованы как отдельные процессы (их роль частично покрыта событиями и логами). При необходимости их легко добавить по тому же шаблону.

## Что реализовано

- ≥ 4 бизнес-сервиса
- Собственное H2-хранилище у каждого сервиса
- Синхронные REST-взаимодействия (booking → catalog, booking → inventory, booking → payment)
- Асинхронные взаимодействия через RabbitMQ (события `payment.completed` / `payment.failed` → booking)
- Сквозной сценарий с сагой и компенсациями
- `Idempotency-Key` на создании заказа и платежа
- Единая модель ошибок (Problem Details / RFC 7807)
- Логирование (SLF4J + Logback) во **всех** сервисах
- Клиент ходит **только** через Gateway (порт 8080)
- Нет пользовательского интерфейса — только Postman

## Стек

- Java 21
- Spring Boot 3.3.x
- Spring Web, Spring Data JPA, Spring AMQP
- Spring Cloud Gateway
- H2 (in-memory)
- RabbitMQ
- Lombok
- Maven

## Быстрый старт

### 1. Требования

- JDK 21+
- Maven 3.9+
- Docker (для RabbitMQ)

### 2. Запуск RabbitMQ

```bash
docker compose up -d rabbitmq
```

### 3. Сборка и запуск сервисов

В отдельных терминалах (или через IDE):

```bash
# Gateway
cd services/gateway && mvn spring-boot:run

# Catalog
cd services/catalog-service && mvn spring-boot:run

# Inventory
cd services/inventory-service && mvn spring-boot:run

# Booking
cd services/booking-service && mvn spring-boot:run

# Payment
cd services/payment-service && mvn spring-boot:run
```

Либо собрать всё сразу:

```bash
mvn clean package -DskipTests
```

(каждый сервис — отдельный Spring Boot модуль)

### 4. Проверка через Postman

Импортируйте коллекцию из `postman/Concert-Equipment-Rental.postman_collection.json`.

Основные сценарии описаны в `docs/demo-scenarios.md`.

## Структура репозитория

```text
concert-equipment-rental/          ← это содержимое Lab 3 + Lab 4
├── README.md                      ← этот файл (обновлён под Lab 4)
├── docker-compose.yml
├── services/
│   ├── gateway/
│   ├── catalog-service/
│   ├── inventory-service/
│   ├── booking-service/
│   └── payment-service/
├── postman/
│   └── Concert-Equipment-Rental.postman_collection.json
├── docs/
│   ├── demo-scenarios.md
│   ├── architecture.png           (из Lab 3)
│   └── ...
├── api/                           (OpenAPI из Lab 3)
└── mocks/                         (пока пусто, можно добавить WireMock)
```

## Как дозаполнить / продолжить работу

1. **Добавить остальные сервисы** (`logistics-service`, `notification-service`) по аналогии с существующими.
2. **Улучшить идемпотентность** — вынести `Idempotency-Key` в отдельную таблицу с TTL.
3. **Добавить outbox-паттерн** в payment/booking для надёжной публикации событий.
4. **Подключить Testcontainers** для интеграционных тестов.
5. **Добавить unit- и интеграционные тесты** (требование Lab 4).
6. **Настроить docker-compose** так, чтобы поднимались все сервисы одной командой.
7. **Расширить OpenAPI** и подключить springdoc-openapi для UI документации (только для разработчиков, не для клиента).

## Логи

Во всех сервисах используется SLF4J + Logback.  
Ключевые места логируются на уровне INFO / WARN / ERROR:

- Входящие запросы
- Синхронные вызовы других сервисов
- Публикация и получение событий
- Изменение статусов саги
- Компенсирующие действия

Ищите в консоли строки вида:

```
[booking-service] Создан заказ bkg-... со статусом PENDING_RESERVATION
[payment-service] Опубликовано событие payment.completed для bookingId=...
[booking-service] Компенсация: освобождение резерва ...
```

## Автор

Студент: Калита Богдан  
Лабораторные работы №4  
Микросервисная архитектура
