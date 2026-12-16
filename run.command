#!/bin/sh
# Local development client. Uses the dependencies pinned at build time.
set -eu
cd "$(dirname "$0")"
if [ ! -f target/test-classes/com/prifguide/Launch.class ] || [ ! -d target/lib ]; then
    mvn package
fi
if [ -n "${JAVA_HOME:-}" ]; then
    java_bin="$JAVA_HOME/bin/java"
elif [ -x /Applications/RuneLite.app/Contents/Resources/jre/bin/java ]; then
    java_bin=/Applications/RuneLite.app/Contents/Resources/jre/bin/java
else
    java_bin=java
fi
set -- -ea -cp 'target/classes:target/test-classes:target/lib/*' com.prifguide.Launch "$@"
if [ "$(uname -s)" = Darwin ]; then
    set -- --add-opens=java.desktop/com.apple.eawt=ALL-UNNAMED "$@"
fi
exec "$java_bin" "$@"
