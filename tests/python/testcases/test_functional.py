import time
import uuid

import pytest
import rewards_pb2


def _req(transaction_id: str, customer_id: str, store_code: str, amount: float):
    return rewards_pb2.TransactionRequest(
        transaction_id=transaction_id,
        customer_id=customer_id,
        store_code=store_code,
        amount=amount,
    )


def test_process_transaction_success(grpc_stub, redis_client):
    customer_id = f"cus-fn-{uuid.uuid4().hex[:8]}"
    txn_id = f"txn-fn-{uuid.uuid4().hex[:8]}"
    amount = 100_000
    res = grpc_stub.ProcessTransaction(_req(txn_id, customer_id, "DEFAULT", amount), timeout=2.0)
    assert res.status == "OK"
    assert res.points_earned > 0
    assert res.total_points >= res.points_earned
    assert redis_client.get(f"points:customer:{customer_id}") is not None


def test_idempotency_duplicate_txn(grpc_stub, redis_client):
    customer_id = f"cus-idem-{uuid.uuid4().hex[:8]}"
    txn_id = f"txn-idem-{uuid.uuid4().hex[:8]}"
    amount = 250_000
    first = grpc_stub.ProcessTransaction(_req(txn_id, customer_id, "DEFAULT", amount), timeout=2.0)
    second = grpc_stub.ProcessTransaction(_req(txn_id, customer_id, "DEFAULT", amount), timeout=2.0)
    assert first.status == "OK"
    assert second.status == "DUPLICATE"
    points = int(redis_client.get(f"points:customer:{customer_id}") or "0")
    assert points == first.total_points


def test_async_logging_exists(grpc_stub, redis_client):
    customer_id = f"cus-log-{uuid.uuid4().hex[:8]}"
    txn_id = f"txn-log-{uuid.uuid4().hex[:8]}"
    res = grpc_stub.ProcessTransaction(_req(txn_id, customer_id, "VIP_STORE", 700_000), timeout=2.0)
    assert res.status == "OK"
    time.sleep(0.3)
    keys = redis_client.keys("txn:log:*")
    assert keys, "No async log hash found in Redis"
    found = any(redis_client.hexists(k, txn_id) for k in keys)
    assert found, f"Transaction {txn_id} not found in async logs"


@pytest.mark.parametrize(
    "transaction_id,customer_id,amount",
    [
        ("", "cus-a", 1000),
        ("txn-a", "", 1000),
        ("txn-b", "cus-b", 0),
        ("txn-c", "cus-c", -1),
    ],
)
def test_invalid_input_rejected(grpc_stub, transaction_id, customer_id, amount):
    with pytest.raises(Exception):
        grpc_stub.ProcessTransaction(
            _req(transaction_id, customer_id, "DEFAULT", amount),
            timeout=2.0,
        )
