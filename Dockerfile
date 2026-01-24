# 1️⃣ Build Stage
FROM eclipse-temurin:21-jdk-jammy AS build
WORKDIR /workspace/app

# Gradle Wrapper 및 공통 설정 먼저 복사
COPY common-build/gradlew .
COPY common-build/gradle gradle
COPY build.gradle ./
COPY settings.gradle ./
COPY common-build/ common-build/

# 라이브러리 미리 다운로드 (Source 코드가 없어도 의존성만 미리 해결)
RUN chmod +x gradlew
RUN ./gradlew dependencies --no-daemon || true

# 2️⃣ 실제 소스 코드 복사 (이후 단계는 코드 수정 시에만 다시 실행됨)
COPY src ./src

# 빌드 및 JAR 생성 (테스트 제외)
RUN ./gradlew bootJar --no-daemon -x test

# 3️⃣ Package Stage (Runtime Stage)
# 실행 시에는 JDK가 아닌 가벼운 JRE만 사용해서 이미지 용량을 줄입니다.
FROM eclipse-temurin:21-jre-jammy
WORKDIR /app

# 빌드 단계에서 생성된 JAR 파일만 복사
# (build.gradle에 설정한 jar 파일명에 맞춰 경로 확인 필요)
COPY --from=build /workspace/app/build/libs/*.jar app.jar

EXPOSE 8080
# 컨테이너 실행 시 환경 변수가 정상적으로 주입되도록 최적화된 옵션으로 실행
ENTRYPOINT ["java", "-jar", "-Dspring.profiles.active=prod", "app.jar"]