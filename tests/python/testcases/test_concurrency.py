import threading
import uuid
from concurrent.futures import ThreadPoolExecutor

import rewards_pb2


def _req(transaction_id: str, customer_id: str, store_code: str, amount: float):
    return rewards_pb2.TransactionRequest(
        transaction_id=transaction_id,
        customer_id=customer_id,
        store_code=store_code,
        amount=amount,
    )


def test_same_customer_parallel_no_double_spend(grpc_stub, redis_client):
    customer_id = f"cus-lock-{uuid.uuid4().hex[:8]}"
    txn_ids = [f"txn-lock-{i}-{uuid.uuid4().hex[:5]}" for i in range(40)]
    amount = 50_000
    responses = []
    lock = threading.Lock()

    def call(txn_id: str):
        res = grpc_stub.ProcessTransaction(_req(txn_id, customer_id, "DEFAULT", amount), timeout=3.0)
        with lock:
            responses.append(res)

    with ThreadPoolExecutor(max_workers=20) as ex:
        list(ex.map(call, txn_ids))

    ok_count = sum(1 for r in responses if r.status == "OK")
    assert ok_count == len(txn_ids)
    points = int(redis_client.get(f"points:customer:{customer_id}") or "0")
    assert points == max(r.total_points for r in responses)


def test_multi_customer_parallel_throughput(grpc_stub):
    tasks = []
    for i in range(100):
        customer_id = f"cus-multi-{i % 25}-{uuid.uuid4().hex[:4]}"
        txn_id = f"txn-multi-{i}-{uuid.uuid4().hex[:4]}"
        tasks.append((txn_id, customer_id, 120_000 + i))

    def call(item):
        txn_id, customer_id, amount = item
        return grpc_stub.ProcessTransaction(_req(txn_id, customer_id, "DEFAULT", amount), timeout=3.0)

    with ThreadPoolExecutor(max_workers=40) as ex:
        results = list(ex.map(call, tasks))

    assert len(results) == len(tasks)
    assert all(r.status == "OK" for r in results)
