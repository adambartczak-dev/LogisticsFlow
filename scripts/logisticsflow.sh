#!/usr/bin/env bash

set -euo pipefail

ROOT_DIR="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")/.." && pwd)"

cd "$ROOT_DIR"

KEYCLOAK_URL="http://localhost:8080/realms/logisticsflow/.well-known/openid-configuration"
BACKEND_URL="http://127.0.0.1:8081/api/warehouses"
FRONTEND_URL="http://127.0.0.1:4200/login"

fail() {
    printf 'Error: %s\n' "$*" >&2
    exit 1
}

require_command() {
    command -v "$1" >/dev/null 2>&1 \
        || fail "Missing command: $1"
}

require_env_file() {
    [[ -f .env ]] \
        || fail "Create .env using .env.example first."
}

check_runtime() {

    local javac_version node_runtime
    local tool

    for tool in java javac node npm curl; do
        require_command "$tool"
    done

    javac_version="$(javac -version 2>&1)"

    [[ "$javac_version" =~ ^javac\ 25(\.|$) ]] \
        || fail "JDK 25 is required."

    node_runtime="$(node -p 'process.platform + ":" + process.versions.node.split(".")[0]')"

    [[ "$node_runtime" == "linux:24" ]] \
        || fail "Linux Node.js 24 is required."

    java -version
    javac -version
    node --version
    npm --version
}

check_docker() {

    require_command docker

    docker info >/dev/null \
        || fail "Docker Engine is unavailable."

    docker compose version
}

http_status() {

    curl -sS \
        --max-time 5 \
        --output /dev/null \
        --write-out '%{http_code}' \
        "$1" 2>/dev/null || true
}

wait_for_http() {

    local url="$1"
    local expected="$2"
    local attempt status

    for ((attempt=1; attempt<=60; attempt++)); do

        status="$(http_status "$url")"

        if [[ "$status" == "$expected" ]]; then

            printf 'Ready: %s (%s)\n' "$url" "$status"

            return 0

        fi

        sleep 3

    done

    printf 'Unavailable: %s\n' "$url" >&2

    return 1
}

report_http() {

    local name="$1"
    local url="$2"
    local expected="$3"
    local actual

    actual="$(http_status "$url")"

    if [[ "$actual" == "$expected" ]]; then

        printf '%s: OK (HTTP %s)\n' "$name" "$actual"

    else

        printf '%s: NOT READY (HTTP %s, expected %s)\n' \
            "$name" "${actual:-000}" "$expected"

        return 1

    fi
}

usage() {

    cat <<'HELP'
Usage: bash scripts/logisticsflow.sh COMMAND

  doctor    Check local tools and Docker
  infra     Start PostgreSQL and Keycloak
  build     Install frontend dependencies and build both applications
  test      Run backend and frontend tests (without Selenium E2E)
  backend   Start backend in the foreground
  frontend  Start Angular in the foreground
  status    Check containers and HTTP endpoints
  stop      Stop infrastructure without deleting data
  help      Show this help
HELP

}

(( $# <= 1 )) || fail "Expected one command."

case "${1:-help}" in

    doctor)

        check_runtime
        check_docker
        require_env_file

        ;;

    infra)

        require_env_file
        check_docker
        require_command curl

        docker compose up -d --wait --wait-timeout 180

        wait_for_http "$KEYCLOAK_URL" 200

        ;;

    build)

        check_runtime

        (
            cd backend
            bash ./mvnw -B -ntp -DskipTests package
        )

        (
            cd frontend
            npm ci
            npm run build
        )

        ;;

    test)

        check_runtime
        check_docker

        (
            cd backend
            bash ./mvnw -B -ntp clean test
        )

        (
            cd frontend
            npm ci
            npm test -- --watch=false
        )

        ;;

    backend)

        require_env_file
        require_command java

        cd backend

        JAR="target/logisticsflow-0.0.1-SNAPSHOT.jar"

        [[ -f "$JAR" ]] || fail "Run build first."

        exec java -jar "$JAR"

        ;;

    frontend)

        require_command npm

        cd frontend

        [[ -d node_modules ]] || fail "Run build first."

        exec npm start -- --host 127.0.0.1 --port 4200

        ;;

    status)

        require_env_file
        check_docker
        require_command curl

        docker compose ps

        result=0

        report_http Keycloak "$KEYCLOAK_URL" 200 || result=1
        report_http Backend "$BACKEND_URL" 401 || result=1
        report_http Frontend "$FRONTEND_URL" 200 || result=1

        exit "$result"

        ;;

    stop)

        require_env_file
        check_docker

        docker compose stop

        ;;

    help|-h|--help)

        usage

        ;;

    *)

        usage >&2

        fail "Unknown command: $1"

        ;;

esac