#!/bin/sh
# Gradle wrapper launcher (placeholder; run `gradle wrapper` locally to generate real jar)
DIR=$(cd "$(dirname "$0")" && pwd)
APP_HOME="$DIR"
exec java -Xmx64m -Xms64m -classpath "$APP_HOME/gradle/wrapper/gradle-wrapper.jar" org.gradle.wrapper.GradleWrapperMain "$@"