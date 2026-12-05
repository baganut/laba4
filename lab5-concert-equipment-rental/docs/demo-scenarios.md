# Демонстрационные сценарии (Lab 4)

Все запросы выполняются **через API Gateway** (порт 8080).  
Внутренние эндпоинты (`/internal/...`) клиенту недоступны.

## Подготовка

1. `docker compose up -d rabbitmq`
2. Запустить сервисы (в любом порядке, но лучше Gateway последним):
   - catalog-service (8081)
   - inventory-service (8082)
   - payment-service (8084)
   - booking-service (8083)
   - gateway (8080)

## Сценарий 1. Успешный путь (Happy Path)

### 1.1 Получить каталог

```
GET http://localhost:8080/api/v1/equipment
```

Ожидаем список оборудования (eq-101, eq-201, eq-301).

### 1.2 Создать заказ

```
POST http://localhost:8080/api/v1/bookings
Header: Idempotency-Key: key-success-001
Body:
{
  "customerId": "usr-10",
  "startAt": "2026-12-10T10:00:00Z",
  "endAt": "2026-12-12T22:00:00Z",
  "deliveryAddress": "Москва, ул. Примерная, 10",
  "items": [
    { "equipmentId": "eq-101", "quantity": 2 }
  ]
}
```

**Что происходит:**
1. Gateway → booking-service
2. booking → catalog (синхронно) — получает тариф
3. booking → inventory (синхронно) — создаёт резерв HELD
4. booking → payment (синхронно) — создаёт платёж
5. payment публикует событие `payment.completed` в RabbitMQ
6. booking получает событие и переводит заказ в **CONFIRMED**

В логах booking-service вы увидите всю цепочку + "Заказ ... переведён в CONFIRMED".

### 1.3 Проверить заказ

```
GET http://localhost:8080/api/v1/bookings/{bookingId}
```

Статус должен быть `CONFIRMED`.

---

## Сценарий 2. Сбой платежа + компенсация

Чтобы сымитировать отказ платежа, в коде `BookingService` раскомментируйте строку:

```java
paymentReq.put("forceFail", true);
```

Перезапустите booking-service и повторите создание заказа с **новым** Idempotency-Key.

**Ожидаемое поведение:**
1. Резерв создаётся
2. Платёж создаётся со статусом FAILED
3. payment публикует `payment.failed`
4. booking получает событие → вызывает DELETE /internal/v1/reservations/{id}
5. Заказ переводится в **CANCELLED**

В логах:
- "Платёж провален. Запускаем компенсацию..."
- "Резерв успешно освобождён"
- "Заказ ... переведён в CANCELLED"

---

## Сценарий 3. Идемпотентность

Отправьте один и тот же запрос создания заказа **дважды** с одинаковым `Idempotency-Key`.

Второй ответ должен вернуть тот же `bookingId` и не создавать новый заказ/резерв/платёж.

---

## Что реализовано через реальные сервисы / моки

| Взаимодействие | Тип | Реализация |
|----------------|-----|------------|
| Gateway → catalog / booking | REST | Реальный |
| booking → catalog | REST (sync) | Реальный |
| booking → inventory | REST (sync) | Реальный |
| booking → payment | REST (sync) | Реальный |
| payment → RabbitMQ → booking | Async event | Реальный RabbitMQ |
| logistics / notification | — | Не реализованы (можно добавить позже) |

---

## Полезные логи

Следите за префиксами:
- `[catalog-service]`
- `[inventory-service]`
- `[booking-service]` — сага и компенсации
- `[payment-service]` — публикация событий
- `[gateway]`
