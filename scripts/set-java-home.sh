#!/bin/sh

# Set JAVA_HOME and prepend its bin directory to PATH for the current shell.
#
# IntelliJ and other GUI apps on macOS do not inherit the shell environment,
# so `java` can resolve to the macOS stub that has no JDK behind it.
#
# Usage:
#   . scripts/set-java-home.sh

if [ -z "${JAVA_HOME:-}" ] || [ ! -x "$JAVA_HOME/bin/java" ]; then
  JAVA_HOME=""

  # SDKMAN installations
  for sdkman_dir in "${SDKMAN_DIR:-}" "$HOME/.sdkman" \
    "/opt/homebrew/opt/sdkman-cli/libexec" "/usr/local/opt/sdkman-cli/libexec"; do
    [ -n "$sdkman_dir" ] || continue

    if [ -x "$sdkman_dir/candidates/java/current/bin/java" ]; then
      JAVA_HOME="$sdkman_dir/candidates/java/current"
      break
    fi
  done

  # macOS system JDKs
  if [ -z "$JAVA_HOME" ]; then
    JAVA_HOME="$(/usr/libexec/java_home 2>/dev/null || true)"
  fi
fi

if [ -n "${JAVA_HOME:-}" ]; then
  PATH="$JAVA_HOME/bin:$PATH"
  export JAVA_HOME PATH
fi
