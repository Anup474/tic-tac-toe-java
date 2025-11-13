# Use an OpenJDK base image
FROM eclipse-temurin:25-jdk-alpine
WORKDIR /app
COPY TicTacToeAI.java /app/
RUN javac TicTacToeAI.java
CMD ["java", "TicTacToeAI"]
