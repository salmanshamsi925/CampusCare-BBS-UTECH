FROM eclipse-temurin:17-jdk
WORKDIR /app
COPY . .
RUN bash build.sh
ENV PORT=8080
EXPOSE 8080
CMD ["java", "-cp", "bin:lib/*", "com.campuscare.web.WebServer"]
