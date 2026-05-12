FROM maven:3.8.3-openjdk-17

WORKDIR /crm-backend
COPY . .
RUN mvn clean install -DskipTests

CMD mvn spring-boot:run