param(
    [string]$GrpcTarget = "localhost:9090",
    [string]$RedisHost = "localhost",
    [string]$RedisPort = "6379",
    [string]$RedisPassword = ""
)

$ErrorActionPreference = "Stop"

if (-Not (Test-Path ".venv")) {
    python -m venv .venv
}

.\.venv\Scripts\Activate.ps1
python -m pip install --upgrade pip
python -m pip install -r tests/python/requirements.txt

$env:GRPC_TARGET = $GrpcTarget
$env:REDIS_HOST = $RedisHost
$env:REDIS_PORT = $RedisPort
$env:REDIS_PASSWORD = $RedisPassword

python -m pytest tests/python/testcases -q
