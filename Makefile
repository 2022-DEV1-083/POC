# Makefile pour ERP Healthcare Tunisie

.PHONY: build up down ps logs clean

build:
	./mvnw clean compile

up:
	docker compose up -d

down:
	docker compose down

ps:
	docker compose ps

logs:
	docker compose logs -f

clean:
	./mvnw clean
	docker compose down -v
