# CI/CD — Лабораторная работа №5

## Выбор платформы

**GitHub Actions** — выбран по следующим причинам:

- Репозиторий уже на GitHub → нулевая стоимость настройки и бесплатные минуты для публичных репозиториев.
- Нативная интеграция с GitHub Container Registry (ghcr.io) через `GITHUB_TOKEN` (секреты не нужно создавать вручную).
- Удобная матричная стратегия: один workflow обслуживает несколько сервисов.
- Хорошая поддержка Maven-кэша и Docker layer cache.

Альтернативы (GitLab CI, Jenkins) также подходят, но потребовали бы дополнительной инфраструктуры.

## Структура пайплайнов

```
.github/workflows/
├── ci.yml    # CI: сборка + unit-тесты (на push и PR)
└── cd.yml    # CD: сборка Docker-образов + push в GHCR (на push в main)
```

### CI (`ci.yml`)

Запускается при:
- push в `main` / `master`
- создании / обновлении Pull Request

Для каждого сервиса из матрицы (`catalog`, `inventory`, `booking`, `payment`):

1. Checkout кода
2. Setup JDK 21 + Maven cache
3. `mvn clean compile`
4. `mvn test` (unit-тесты)
5. `mvn package -DskipTests`

### CD (`cd.yml`)

Запускается при:
- push в `main` / `master`
- ручном запуске (`workflow_dispatch`)

Для каждого сервиса:

1. Сборка JAR (`mvn package`)
2. Login в `ghcr.io` с помощью `GITHUB_TOKEN`
3. Сборка Docker-образа из `Dockerfile`
4. Push образа с тегами `latest` и short SHA

Образы публикуются как:
```
ghcr.io/<github-username>/concert-catalog:latest
ghcr.io/<github-username>/concert-inventory:latest
ghcr.io/<github-username>/concert-booking:latest
ghcr.io/<github-username>/concert-payment:latest
```

## Секреты

- Для GHCR используется встроенный `GITHUB_TOKEN` — дополнительные секреты не требуются.
- Если понадобится Docker Hub или другой реестр — добавить секреты в Settings → Secrets and variables → Actions (`DOCKERHUB_USERNAME`, `DOCKERHUB_TOKEN` и т.д.) и **не** коммитить их в репозиторий.

## Как проверить работу

1. Запушьте изменения в `main`.
2. Откройте вкладку **Actions** в репозитории GitHub.
3. Убедитесь, что workflow `CI — Build & Test` и `CD — Build & Push Docker images` прошли успешно (зелёные галочки).
4. В разделе **Packages** репозитория появятся опубликованные образы.

### Пример неуспешного прогона

Если unit-тест падает, job `build-and-test` завершится с ошибкой, PR нельзя будет смержить (при настроенных branch protection rules). Это демонстрирует работу CI.

## Локальная проверка

```bash
# Сборка и тесты одного сервиса
cd services/catalog-service
mvn clean test package

# Сборка Docker-образа локально (после mvn package)
docker build -t concert-catalog:local .
```

## Статус-бейдж (добавить в README)

```markdown
![CI](https://github.com/<username>/<repo>/actions/workflows/ci.yml/badge.svg)
![CD](https://github.com/<username>/<repo>/actions/workflows/cd.yml/badge.svg)
```

Замените `<username>` и `<repo>` на свои.
