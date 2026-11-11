#!/bin/zsh
set -euo pipefail

project_directory="${0:A:h:h}"
source "$project_directory/env.zsh"

print -- "检查 363 毕设环境"

java_properties="$(java -XshowSettings:properties -version 2>&1)"
java_major="$(print -r -- "$java_properties" | awk '/java.specification.version =/ { print $3 }')"
if [[ "$java_major" != "25" ]]; then
    print -u2 -- "Java 版本不符：检测到 $java_major，需要 Java 25。请检查本机环境文件中的 JAVA_HOME。"
    exit 1
fi
java --version

node_version="$(node --version)"
if [[ "$node_version" != v24.* ]]; then
    print -u2 -- "Node.js 版本不符：检测到 $node_version，本项目环境使用 Node.js 24。请检查 PATH。"
    exit 1
fi
print -- "Node.js: $node_version"
print -- "npm: $(npm --version)"

maven_details="$(mvn -B -ntp -version 2>&1)" || {
    print -u2 -r -- "$maven_details"
    exit 1
}
if [[ "$maven_details" != *"Java version: 25."* ]]; then
    print -u2 -- "Maven 没有使用 Java 25。请检查 Maven 配置和 JAVA_HOME。"
    exit 1
fi
print -r -- "$maven_details" | awk '/Apache Maven/ || /^Java version:/'

if ! pg_isready -q -h "$PGHOST" -p "$PGPORT"; then
    print -u2 -- "PostgreSQL 未就绪：$PGHOST:$PGPORT。请运行 brew services start postgresql@18。"
    exit 1
fi

database_details="$(psql -X -v ON_ERROR_STOP=1 -At -c "SELECT current_setting('server_version_num'), current_database();")"
server_version="${database_details%%|*}"
database_name="${database_details#*|}"
if [[ "$server_version" != 18[0-9][0-9][0-9][0-9] || "$database_name" != "travel_agency_363" ]]; then
    print -u2 -- "数据库不符：$database_details。需要 PostgreSQL 18 和 travel_agency_363 数据库。"
    exit 1
fi
print -- "PostgreSQL 18: $PGHOST:$PGPORT/$database_name"
print -- "环境检查通过。Spring Boot 和 Vue 的应用启动需在业务项目建立后检查。"
