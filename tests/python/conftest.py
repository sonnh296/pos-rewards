import os
import sys
from pathlib import Path

import grpc
import pytest
import redis
from grpc_tools import protoc


ROOT = Path(__file__).resolve().parents[2]
PROTO_FILE = ROOT / "src" / "main" / "proto" / "rewards.proto"
GENERATED_DIR = ROOT / "tests" / "python" / "generated"


def _generate_proto_stubs() -> None:
    GENERATED_DIR.mkdir(parents=True, exist_ok=True)
    pb2 = GENERATED_DIR / "rewards_pb2.py"
    pb2_grpc = GENERATED_DIR / "rewards_pb2_grpc.py"
    if pb2.exists() and pb2_grpc.exists():
        return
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
        raise RuntimeError("Failed to generate Python gRPC stubs from rewards.proto")


_generate_proto_stubs()
sys.path.insert(0, str(GENERATED_DIR))

import rewards_pb2  # noqa: E402
import rewards_pb2_grpc  # noqa: E402


@pytest.fixture(scope="session")
def grpc_target() -> str:
    return os.getenv("GRPC_TARGET", "localhost:9090")


@pytest.fixture(scope="session")
def redis_client() -> redis.Redis:
    host = os.getenv("REDIS_HOST", "localhost")
    port = int(os.getenv("REDIS_PORT", "6379"))
    password = os.getenv("REDIS_PASSWORD") or None
    client = redis.Redis(host=host, port=port, password=password, decode_responses=True)
    client.ping()
    return client


@pytest.fixture()
def grpc_stub(grpc_target: str):
    channel = grpc.insecure_channel(grpc_target)
    stub = rewards_pb2_grpc.RewardsGatewayStub(channel)
    try:
        yield stub
    finally:
        channel.close()

