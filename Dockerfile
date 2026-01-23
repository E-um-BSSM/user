# 1️⃣ Build Stage
FROM eclipse-temurin:21-jdk-jammy AS build
WORKDIR /workspace/app

# Gradle Wrapper 및 공통 설정 먼저 복사
COPY common-build/gradlew .
COPY common-build/gradle gradle
COPY build.gradle ./
COPY common-build/ common-build/

# ✅ [매우 중요] 모든 서브 모듈의 build.gradle 파일들만 먼저 복사
# Gradle은 settings.gradle에 정의된 모듈의 폴더와 build.gradle이 없으면 에러를 냅니다.
# 소스 코드(.java)를 복사하기 전에 이 작업을 하면, 의존성 다운로드 단계가 캐싱됩니다.
COPY services/user/build.gradle services/user/
# 만약 user 서비스가 다른 모듈(예: item, gateway 등)의 build.gradle을 참조한다면 그것들도 추가해야 합니다.

# 라이브러리 미리 다운로드 (Source 코드가 없어도 의존성만 미리 해결)
RUN chmod +x gradlew
RUN ./gradlew :services:user:dependencies --no-daemon || true

# 2️⃣ 실제 소스 코드 복사 (이후 단계는 코드 수정 시에만 다시 실행됨)
COPY services/user/src services/user/src

# 빌드 및 JAR 생성 (테스트 제외)
RUN ./gradlew :services:user:bootJar --no-daemon -x test

# 3️⃣ Package Stage (Runtime Stage)
# 실행 시에는 JDK가 아닌 가벼운 JRE만 사용해서 이미지 용량을 줄입니다.
FROM eclipse-temurin:21-jre-jammy
WORKDIR /app

# 빌드 단계에서 생성된 JAR 파일만 복사
# (build.gradle에 설정한 jar 파일명에 맞춰 경로 확인 필요)
COPY --from=build /workspace/app/services/user/build/libs/*.jar app.jar

EXPOSE 8080
# 컨테이너 실행 시 환경 변수가 정상적으로 주입되도록 최적화된 옵션으로 실행
ENTRYPOINT ["java", "-jar", "-Dspring.profiles.active=prod", "app.jar"]