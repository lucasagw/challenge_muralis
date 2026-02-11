FROM eclipse-temurin:21-jre-alpine

# 2. Define diretório de trabalho dentro do container
WORKDIR /app

# 3. Cria grupo e usuário 'spring' para não rodar como root (Segurança)
RUN addgroup -S spring && adduser -S spring -G spring

# 4. Copia o JAR gerado pelo Maven para dentro da imagem
# IMPORTANTE: O nome do arquivo .jar pode variar. O *.jar pega qualquer um.
COPY target/*.jar app.jar

# 5. Define permissão para o usuário 'spring'
RUN chown spring:spring app.jar

# 6. Troca para o usuário seguro
USER spring:spring

# 7. Configurações de Memória da JVM otimizadas para Container
ENV JAVA_OPTS="-XX:+UseContainerSupport -XX:MaxRAMPercentage=75.0"

# 8. Expõe a porta
EXPOSE 8080
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]