#!/bin/sh
set -eu

# GUI apps on macOS (e.g. IntelliJ) do not inherit the shell environment, so
# make sure JAVA_HOME points at a real JDK before invoking Gradle.
script_dir=$(cd "$(dirname "$0")" && pwd)
. "$script_dir/set-java-home.sh"

if ! java -version >/dev/null 2>&1; then
  echo "error: no Java runtime found. Install JDK 25 or set JAVA_HOME." >&2
  exit 1
fi

staged_files=$(git diff --staged --name-only --diff-filter=ACM)

echo "🧹 Formatting code in staged files…"
./gradlew spotlessApply || exit 1

for file in $staged_files; do
  if test -f "$file"; then
    git add "$file"
  fi
done
