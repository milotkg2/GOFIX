#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"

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
echo "  MailHog:  http://localhost:8025"
echo ""
echo "Admin: admin@gofix.cl / Admin123!"
echo "Logs: docker compose logs -f"
