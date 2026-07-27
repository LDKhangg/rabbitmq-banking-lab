#!/usr/bin/env bash
set -euo pipefail

curl --fail --user guest:guest http://localhost:15672/api/overview
