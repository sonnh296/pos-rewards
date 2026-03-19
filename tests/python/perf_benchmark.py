import asyncio
import os
import statistics
import time
import uuid

import grpc
from grpc_tools import protoc
from pathlib import Path
import sys


ROOT = Path(__file__).resolve().parents[2]
PROTO_FILE = ROOT / "src" / "main" / "proto" / "rewards.proto"
GENERATED_DIR = ROOT / "tests" / "python" / "generated"


def _generate_stubs():
    GENERATED_DIR.mkdir(parents=True, exist_ok=True)
    result = protoc.main(
        [
            "",
            f"-I{PROTO_FILE.parent}",
            f"--python_out={GENERATED_DIR}",
            f"--grpc_python_out={GENERATED_DIR}",
            str(PROTO_FILE),
        ]
    )
    if result != 0:
        raise RuntimeError("Could not generate grpc stubs.")


_generate_stubs()
sys.path.insert(0, str(GENERATED_DIR))
import rewards_pb2  # noqa: E402
import rewards_pb2_grpc  # noqa: E402


TARGET = os.getenv("GRPC_TARGET", "localhost:9090")
TOTAL_REQUESTS = int(os.getenv("PERF_TOTAL_REQUESTS", "3000"))
CONCURRENCY = int(os.getenv("PERF_CONCURRENCY", "200"))


async def _send_one(stub, idx: int):
    customer_id = f"cus-perf-{idx % 300}"
    req = rewards_pb2.TransactionRequest(
        transaction_id=f"txn-perf-{idx}-{uuid.uuid4().hex[:8]}",
        customer_id=customer_id,
        store_code="DEFAULT",
        amount=100_000 + (idx % 1500),
    )
    start = time.perf_counter()
    await stub.ProcessTransaction(req, timeout=3.0)
    latency_ms = (time.perf_counter() - start) * 1000
    return latency_ms


async def main():
    async with grpc.aio.insecure_channel(TARGET) as channel:
        stub = rewards_pb2_grpc.RewardsGatewayStub(channel)
        sem = asyncio.Semaphore(CONCURRENCY)
        latencies = []

        async def guarded(i: int):
            async with sem:
                lat = await _send_one(stub, i)
                latencies.append(lat)

        start = time.perf_counter()
        await asyncio.gather(*(guarded(i) for i in range(TOTAL_REQUESTS)))
        elapsed = time.perf_counter() - start

    latencies.sort()
    p50 = latencies[int(len(latencies) * 0.50)]
    p95 = latencies[int(len(latencies) * 0.95)]
    p99 = latencies[int(len(latencies) * 0.99)]
    tps = TOTAL_REQUESTS / elapsed

    print("=== PERF RESULT ===")
    print(f"Target: {TARGET}")
    print(f"Requests: {TOTAL_REQUESTS}, Concurrency: {CONCURRENCY}")
    print(f"Elapsed: {elapsed:.2f}s, Throughput: {tps:.2f} req/s")
    print(f"Latency ms -> p50: {p50:.2f}, p95: {p95:.2f}, p99: {p99:.2f}, max: {max(latencies):.2f}")
    print(f"Mean latency: {statistics.mean(latencies):.2f} ms")


if __name__ == "__main__":
    asyncio.run(main())
