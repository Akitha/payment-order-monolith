# PostgreSQL Docker Instance

This project includes a standalone Docker Compose file for PostgreSQL.

## Files

- `docker-compose.postgres.yml`

## Start PostgreSQL

```zsh
docker compose -f docker-compose.postgres.yml up -d
```

## Check status

```zsh
docker compose -f docker-compose.postgres.yml ps
```

## View logs

```zsh
docker compose -f docker-compose.postgres.yml logs -f postgres
```

## Stop PostgreSQL

```zsh
docker compose -f docker-compose.postgres.yml down
```

## Stop and remove data volume

```zsh
docker compose -f docker-compose.postgres.yml down -v
```

## Connection details (matches `application.properties`)

- Host: `localhost`
- Port: `5432`
- Database: `payment_order_db`
- Username: `postgres`
- Password: `postgres`

