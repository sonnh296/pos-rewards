# Turbo-POS Rewards Engine

Spring Boot + gRPC gateway cho bài toán tính điểm POS latency thấp theo requirement:
- Java 21 + Virtual Threads
- gRPC/Protobuf cho giao tiếp POS
- Redis + Redisson lock theo `customer_id`
- Caffeine cache cho reward rules
- Async logging transaction vào Redis Hash
- JVM tuning bằng ZGC

## 1) Kiến trúc xử lý nhanh

1. POS gọi `ProcessTransaction` qua gRPC.
2. Request được chạy trong Virtual Thread.
3. Service lấy distributed lock theo `customer_id` để chống race condition.
4. Check idempotency bằng key `txn:processed:{transactionId}` trên Redis.
5. Reward engine lấy rules từ Caffeine cache và tính điểm in-memory.
6. Cộng dồn điểm vào `points:customer:{customerId}` trên Redis.
7. Log bất đồng bộ vào Redis hash `txn:log:{yyyy-MM-dd}`.

## 2) Yêu cầu môi trường

- Java 21
- Maven 3.9+
- Redis 7+ (local hoặc remote)
- (Tuỳ chọn) `grpcurl` để test endpoint

## 3) Cấu hình cần thiết

App dùng các biến môi trường sau:

- `REDIS_HOST` (default: `localhost`)
- `REDIS_PORT` (default: `6379`)
- `REDIS_PASSWORD` (default: rỗng)
- `GRPC_PORT` (default: `9090`)

File config chính: `src/main/resources/application.yml`

## 4) Chạy local

### 4.1 Chạy Redis local nhanh bằng Docker

```bash
docker run --name rewards-redis -p 6379:6379 -d redis:7-alpine
```

### 4.2 Build và chạy app

```bash
mvn clean package
java -XX:+UseZGC -jar target/rewards-engine-0.0.1-SNAPSHOT.jar
```

Hoặc set env trước khi chạy:

```bash
set REDIS_HOST=localhost
set REDIS_PORT=6379
set GRPC_PORT=9090
java -XX:+UseZGC -jar target/rewards-engine-0.0.1-SNAPSHOT.jar
```

## 5) Chạy bằng Dockerfile

Build image:

```bash
docker build -t turbo-pos-rewards:latest .
```

Run container:

```bash
docker run --rm -p 9090:9090 ^
  -e REDIS_HOST=host.docker.internal ^
  -e REDIS_PORT=6379 ^
  turbo-pos-rewards:latest
```

> Nếu Redis chạy ở server khác, đổi `REDIS_HOST` tương ứng.

## 6) Test gRPC nhanh với grpcurl

Command mẫu:

```bash
grpcurl -plaintext -d "{\"transactionId\":\"txn-1001\",\"customerId\":\"cus-001\",\"storeCode\":\"VIP_STORE\",\"amount\":750000}" localhost:9090 rewards.RewardsGateway/ProcessTransaction
```

Kết quả sẽ trả:
- `pointsEarned`: điểm vừa nhận
- `totalPoints`: tổng điểm hiện tại của khách
- `status`: `OK` hoặc `DUPLICATE`

## 7) Cấu trúc source chính

- `src/main/proto/rewards.proto`: contract gRPC
- `src/main/java/com/turbopos/rewards/grpc/RewardsGrpcService.java`: gRPC handler
- `src/main/java/com/turbopos/rewards/service/RewardProcessingService.java`: lock + idempotency + xử lý chính
- `src/main/java/com/turbopos/rewards/service/RewardRuleService.java`: cache rule với Caffeine
- `src/main/java/com/turbopos/rewards/service/AsyncTransactionLogger.java`: async log Redis hash
- `Dockerfile`: đóng gói app chạy Java 21 + ZGC

## 8) Lưu ý production

- Redis nên bật persistence phù hợp với nhu cầu đối soát.
- Nên bổ sung TLS/auth cho Redis và gRPC nếu chạy internet/public network.
- Cần monitor lock timeout rate và p99 latency để tuning wait/lease time.

## 9) Python test suite (functional + non-functional)

Mục tiêu: kiểm tra nhanh độ đúng nghiệp vụ, consistency, và benchmark hiệu năng.

### 9.1 Cài dependency test

```bash
python -m venv .venv
.\.venv\Scripts\activate
pip install -r tests/python/requirements.txt
```

### 9.2 Chạy test cases

```bash
.\scripts\run_python_tests.ps1 -GrpcTarget localhost:9090 -RedisHost localhost -RedisPort 6379
```

Test bao gồm:
- Functional success
- Idempotency (duplicate transaction không cộng điểm lần 2)
- Async log tồn tại trong Redis hash
- Validation input lỗi
- Concurrency cùng `customer_id` (kiểm tra race/double-spending)
- Concurrency nhiều `customer_id` (kiểm tra parallel throughput)

### 9.3 Chạy benchmark hiệu năng

```bash
.\scripts\run_perf.ps1 -GrpcTarget localhost:9090 -TotalRequests 5000 -Concurrency 300
```

Kết quả in ra:
- Throughput (req/s)
- p50/p95/p99 latency
- max/mean latency

### 9.4 Tiêu chí pass non-functional (gợi ý ban đầu)

- `p99 < 50ms` cho tải thường.
- Tỷ lệ lỗi < `0.1%` ở mức concurrency mục tiêu.
- Không phát hiện double-spending trong test race (same customer).
- Ổn định sau nhiều lần chạy benchmark liên tiếp (không tăng lỗi theo thời gian).

## 10) Better option cho performance test

Python là lựa chọn tốt để làm integration + logic stress test. Tuy nhiên, để load test gRPC production-grade, tốt hơn nên dùng:

- `ghz`: công cụ chuyên benchmark gRPC (nhanh, dễ script, report đẹp)
- `k6` (grpc module): phù hợp CI/CD và dashboard metrics
- `Grafana + Prometheus + Micrometer`: theo dõi p99, CPU, GC pause, lock timeout trong runtime thật

Khuyến nghị thực tế: giữ Python suite cho regression/consistency, thêm `ghz` hoặc `k6` cho load test chuẩn release.
