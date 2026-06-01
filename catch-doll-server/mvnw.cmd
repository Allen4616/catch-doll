#!/bin/sh
# Maven Wrapper启动脚本

APP_NAME="Maven Wrapper"
APP_BASE_NAME=$(basename "$0")

CLASSPATH=$MAVEN_PROJECTBASEDIR/.mvn/wrapper/maven-wrapper.jar

# 确定Java命令
if [ -n "$JAVA_HOME" ] ; then
    JAVACMD="$JAVA_HOME/bin/java"
else
    JAVACMD="java"
fi

# 下载Maven Wrapper JAR
MAVEN-wrapper_VERSION=3.2.0
MAVEN_OPTS="$(concat_lines "$MAVEN_PROJECTBASEDIR/.mvn/jvm.config") $MAVEN_OPTS"
MAVEN_WRAPPER_JAR="$MAVEN_PROJECTBASEDIR/.mvn/wrapper/maven-wrapper.jar"

if [ ! -f "$MAVEN_WRAPPER_JAR" ]; then
    echo "下载Maven Wrapper..."
    curl -sL "https://repo.maven.apache.org/maven2/org/apache/maven/wrapper/maven-wrapper/3.2.0/maven-wrapper-3.2.0.jar" -o "$MAVEN_WRAPPER_JAR"
fi

exec "$JAVACMD" $MAVEN_OPTS -classpath "$CLASSPATH" org.apache.maven.wrapper.MavenWrapperMain "$@"