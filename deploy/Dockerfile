# 后端运行镜像：构建前先在 backend/ 下执行 mvn -DskipTests package
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY backend/target/netcar.jar /app/netcar.jar
EXPOSE 8899
ENV JAVA_OPTS="-Xms256m -Xmx512m"
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar /app/netcar.jar"]
