#!/bin/zsh
set -eu
cd "${0:A:h}"
source ./env.zsh

frontend_url='http://127.0.0.1:5173'
backend_url='http://127.0.0.1:8080/api/tour-routes'
backend_pid=''
frontend_pid=''

stop_demo() {
    # 仅结束这个窗口创建的服务，保留用户已经打开的服务。
    if [[ -n "$frontend_pid" ]]; then
        kill "$frontend_pid" 2>/dev/null || true
    fi
    if [[ -n "$backend_pid" ]]; then
        kill "$backend_pid" 2>/dev/null || true
    fi
}

trap stop_demo EXIT
trap 'exit 0' INT TERM HUP

port_busy() {
    lsof -nP -iTCP:"$1" -sTCP:LISTEN >/dev/null 2>&1
}

wait_until_ready() {
    local endpoint="$1"
    local service_pid="$2"
    local attempt
    for attempt in {1..30}; do
        if curl --noproxy '*' -fs --max-time 2 "$endpoint" >/dev/null; then
            return 0
        fi
        if ! kill -0 "$service_pid" 2>/dev/null; then
            return 1
        fi
        sleep 0.5
    done
    return 1
}

if port_busy 5173; then
    if ! curl --noproxy '*' -fs --max-time 3 "$frontend_url/" | grep -qi '<title>.*tourpilot'; then
        print -u2 -- '5173 端口正被其他应用使用。请先检查，未关闭任何应用。'
        exit 1
    fi
elif [[ ! -f frontend/node_modules/vite/bin/vite.js ]]; then
    print -u2 -- '尚未安装前端依赖，请按 README 在 frontend 目录运行 npm ci。'
    exit 1
fi

if ! port_busy 8080 && pg_isready -q -h "$PGHOST" -p "$PGPORT"; then
    print -- '正在准备本机 Spring Boot 服务…'
    export DB_USERNAME="${DB_USERNAME:-$(psql -XAtc 'select current_user')}"
    export DB_PASSWORD="${DB_PASSWORD:-}"
    if mvn -o -q -f backend/pom.xml package; then
        java -jar backend/target/tourpilot-backend-0.0.1-SNAPSHOT.jar --server.address=127.0.0.1 &
        backend_pid=$!
        wait_until_ready "$backend_url" "$backend_pid" || true
    fi
fi

if ! curl --noproxy '*' -fs --max-time 3 "$backend_url" | grep -q '^\['; then
    print -u2 -- '团期接口暂不可用。目的地和客流分析仍可演示，请检查 PostgreSQL 和 8080 端口。'
fi

if ! port_busy 5173; then
    node frontend/node_modules/vite/bin/vite.js frontend --host 127.0.0.1 --port 5173 --strictPort &
    frontend_pid=$!
    if ! wait_until_ready "$frontend_url/" "$frontend_pid"; then
        print -u2 -- '前端启动失败，请查看上方错误提示。'
        exit 1
    fi
fi

print -- "天堂旅行团 tourpilot 已就绪：$frontend_url/"
open -a 'Google Chrome' "$frontend_url/" || print -u2 -- '请在 Chrome 中打开上方网址。'
if [[ -n "$frontend_pid" || -n "$backend_pid" ]]; then
    read -r '?演示期间请保留此窗口。按回车结束本次启动的服务。'
fi
