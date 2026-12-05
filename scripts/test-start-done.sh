#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."

tmp=$(mktemp -d)
trap 'rm -rf -- "$tmp"' EXIT

cat > "$tmp/mul_config.svh" <<'SV'
`define MUL_MODULE VariableLatencyMultiplier
`define MUL_WIDTH 8
`define MUL_LATENCY 1
`define MUL_CLOCKED 1
`define MUL_FIXED_CYCLE 0
`define MUL_PIPELINED 0
`define MUL_HANDSHAKE 0
`define MUL_SIGNED 0
`define MUL_IF_START_DONE
`define MUL_PARAMS
SV

if ! "${VERILATOR:-verilator}" --binary --timing --assert --top-module StartDoneTest \
    -I"$tmp" --Mdir "$tmp/obj_dir" sim/rtl/Multiplier.sv sim/tests/StartDoneTest.sv \
    > "$tmp/build.log" 2>&1; then
    cat "$tmp/build.log" >&2
    exit 1
fi
"$tmp/obj_dir/VStartDoneTest"
