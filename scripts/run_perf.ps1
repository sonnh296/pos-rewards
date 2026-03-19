param(
    [string]$GrpcTarget = "localhost:9090",
    [int]$TotalRequests = 3000,
    [int]$Concurrency = 200
)

$ErrorActionPreference = "Stop"

if (-Not (Test-Path ".venv")) {
    python -m venv .venv
}

.\.venv\Scripts\Activate.ps1
python -m pip install --upgrade pip
python -m pip install -r tests/python/requirements.txt

$env:GRPC_TARGET = $GrpcTarget
$env:PERF_TOTAL_REQUESTS = "$TotalRequests"
$env:PERF_CONCURRENCY = "$Concurrency"

python tests/python/perf_benchmark.py
