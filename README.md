# untext — Text Extraction Service

Spring Boot сервис, принимающий файл по HTTP и возвращающий извлечённый плоский текст. Делегирует извлечение Apache Tika Server по REST.

## Стек

- Java 21, Spring Boot 3.5.14, Maven
- Apache Tika Server `3.3.1.0-full` (OCR через Tesseract)
- Декларативный HTTP-клиент: `@HttpExchange` + `HttpServiceProxyFactory` поверх `RestClient`
- Мониторинг: Micrometer + Prometheus, трейсинг Zipkin (Brave), JSON-логи в stdout

## Сборка и запуск

### Docker Compose (рекомендуется)

```bash
docker compose up --build
```

Поднимает `text-extractor` (порт 8080) и `tika` (порт 9998).

### Локально (без Docker)

Требуется запущенный Tika Server на `localhost:9998`:

```bash
docker run -p 9998:9998 apache/tika:3.3.1.0-full
```

Затем:

```bash
./mvnw spring-boot:run -Dspring-boot.run.jvmArguments="-DTIKA_BASE_URL=http://localhost:9998"
```

## API

### POST /api/v1/extract

Извлечь текст из файла.

**Запрос:**
```
Content-Type: multipart/form-data
file: <бинарный файл>
```

**Ответ 200:**
```json
{
  "filename": "doc.pdf",
  "contentType": "application/pdf",
  "text": "...плоский текст...",
  "charCount": 1234
}
```

**Ответы об ошибках:**

| Статус | Причина                    |
|--------|----------------------------|
| 400    | Файл пустой или отсутствует |
| 413    | Превышен максимальный размер файла |
| 502    | Tika недоступна            |
| 504    | Таймаут запроса к Tika     |

### Пример curl

```bash
curl -F "file=@/path/to/document.pdf" http://localhost:8080/api/v1/extract
```

```bash
curl -F "file=@report.docx" http://localhost:8080/api/v1/extract | jq .
```

## Actuator endpoints

```bash
curl http://localhost:8080/actuator/health
curl http://localhost:8080/actuator/prometheus
```

## Тесты

### Unit-тесты (без Docker)

```bash
./mvnw test -Dtest="TikaExtractionServiceTest,ExtractControllerTest"
```

### Интеграционные тесты (требуется Docker)

Testcontainers автоматически поднимает контейнер `apache/tika:3.3.1.0-full`:

```bash
./mvnw test -Dtest="ExtractionIntegrationTest"
```

### Все тесты

```bash
./mvnw test
```

## Конфигурация через ENV

| Переменная              | По умолчанию                          | Описание                       |
|-------------------------|---------------------------------------|-------------------------------|
| `SERVER_PORT`           | `8080`                                | Порт сервиса                  |
| `TIKA_BASE_URL`         | `http://tika:9998`                    | URL Tika Server               |
| `TIKA_CONNECT_TIMEOUT`  | `5s`                                  | Таймаут подключения к Tika    |
| `TIKA_READ_TIMEOUT`     | `60s`                                 | Таймаут чтения ответа Tika    |
| `MAX_FILE_SIZE`         | `50MB`                                | Макс. размер файла            |
| `MAX_REQUEST_SIZE`      | `50MB`                                | Макс. размер запроса          |
| `LOG_LEVEL`             | `INFO`                                | Уровень логирования           |
| `TRACING_SAMPLE_RATE`   | `1.0`                                 | Частота семплирования трейсов |
| `ZIPKIN_ENDPOINT`       | `http://zipkin:9411/api/v2/spans`     | Endpoint Zipkin               |

## Мониторинг

В `docker-compose.yml` есть закомментированные блоки для Zipkin, Prometheus, Grafana, Loki, Alloy — раскомментировать при необходимости.

Кастомные метрики:
- `tika.extract.duration` — таймер вызова Tika
- `tika.extract.errors` — счётчик ошибок с тегом `reason`
