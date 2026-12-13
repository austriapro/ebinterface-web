#
# The MIT License (MIT)
#
# Copyright (c) 2015-2026 AUSTRIAPRO
#

FROM tomcat:10.1-jre25-temurin

ENV JAVA_OPTS="$JAVA_OPTS -Djava.security.egd=file:/dev/urandom" 

RUN rm -rf /usr/local/tomcat/webapps/*
COPY ebinterface-web/target/ebinterface-web.war /usr/local/tomcat/webapps/ROOT.war
