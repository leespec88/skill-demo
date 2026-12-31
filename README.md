# 수영 기록 (swimlog)

수영 강습·자유수영을 기록하고 달력으로 보는 개인용 웹앱.

## 필요 환경
Java 21, Docker. Node는 Gradle이 24 LTS를 내려받는다.

## 실행
```sh
docker compose up -d --wait
./gradlew bootJar
java -jar build/libs/swimlog-0.0.1-SNAPSHOT.jar
```
- Mac: http://localhost:8080
- 휴대폰(같은 Wi-Fi): `http://<Mac IP>:8080` — IP는 `ipconfig getifaddr en0`

**로그인이 없다.** 같은 네트워크의 누구나 기록을 보고 지울 수 있으니 공용 Wi-Fi에서는 실행하지 않는다.

## 개발
```sh
./gradlew bootRun                    # API (8080)
cd frontend && npm install && npm run dev   # 화면 (5173, /api는 8080으로 proxy)
```
`npm run dev`는 로컬에 설치된 Node를 쓴다.

## 테스트
```sh
./gradlew test     # Testcontainers를 쓰므로 Docker 필요
```

## 데이터
Docker volume `swimlog-data`에 저장된다. `docker compose down`은 데이터를 유지하지만 `down -v`는 삭제한다.

## 설정
주간 목표 횟수: `src/main/resources/application.properties`의 `swimlog.weekly-goal`
