FROM maven:3.8.3-openjdk-17

WORKDIR /crm-backend
COPY . .
RUN mvn clean install -DskipTests

EXPOSE 9090

CMD mvn spring-boot:run