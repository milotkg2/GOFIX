#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"

if [[ ! -f .env ]]; then
  cp .env.example .env
  echo "Archivo .env creado desde .env.example"
fi

if [[ "${1:-}" == "--down" ]]; then
  docker compose down
  exit 0
fi

if [[ "${1:-}" == "--quick" ]]; then
  docker compose up -d
else
  docker compose up -d --build
fi

echo ""
echo "GOFIX stack iniciado:"
echo "  App:      http://localhost:4200"
echo "  API:      http://localhost:8080/api/health"
echo "  Swagger:  http://localhost:8080/swagger-ui.html"
echo ""
echo "Admin: admin@gofix.cl / Admin123!"
echo "Cliente demo: cliente1@gofix.cl / Cliente123!"
echo "Logs: docker compose logs -f"
