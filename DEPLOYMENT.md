# Deploy with Docker Compose on AWS EC2

## Prepare the EC2 instance

Install Docker Engine and the Docker Compose plugin. In the instance security
group, allow inbound TCP traffic to port `9000` only from the clients that need
the API. Do not expose PostgreSQL (`5432`), Eureka (`9761`), or the internal
service ports publicly.

## Configure and start the services

From the project directory on EC2:

```bash
cp .env.example .env
```

Edit `.env` before starting. Set a strong, unique `POSTGRES_PASSWORD` and
`JWT_SECRET`; use the same JWT secret for the User and Complaint services. Keep
`.env` private and do not commit it.

Start the application:

```bash
docker compose up -d --build
docker compose ps
docker compose logs -f api-gateway
```

The public API is available at `http://<EC2-PUBLIC-IP>:9000`. The services
communicate over the private Compose network and register with Eureka using
container IP addresses.

PostgreSQL uses a Docker named volume, so `docker compose down` preserves the
database. Back up that volume or use a managed database for production; never
publish the PostgreSQL port to the internet.

## Image registry

The Compose file tags images under `sannidhiharshith` by default. To use another
registry, set `IMAGE_PREFIX` in `.env` to the registry path and set `IMAGE_TAG`
to the release tag. Build and push with:

```bash
docker compose build
docker compose push
```
