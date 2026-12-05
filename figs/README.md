# 乘法器示例波形

## 移位加乘法器

![移位加乘法器的 start/done 波形。E1 启动 3 × 2，E3 输出 6。E4 启动 5 × 1，E5 输出 5。](shift-add-start-done.svg)

SVG 和 Verilog／Chisel 学员源码中的字符波形都由同一份 WaveJSON 生成。[波形定义](shift-add-start-done.json)

`E1` 到 `E6` 标记时钟上升沿。调用方提前摆好 `a`、`b` 并将 `start` 拉高，让乘法器在启动沿锁存输入。算完时，`product` 和 `done` 一起更新。`done` 只高一拍，`product` 保持到下一笔算完。斜线填充和字符图中的 `x` 表示该处的值未指定。

| 上升沿 | 沿上的操作 | 沿后结果 |
| --- | --- | --- |
| `E1` | `start=1`，锁存 `a=3`、`b=2` | `done=0` |
| `E2` | `b` 最低位为 `0`，跳过加法，然后移位 | `done=0` |
| `E3` | `b` 最低位为 `1`，加上 `6`。右移后乘数归零 | `product=6`、`done=1` |
| `E4` | `start=1`，锁存下一笔 `a=5`、`b=1` | `product` 保持 `6`，`done=0` |
| `E5` | 加上 `5`。右移后乘数归零 | `product=5`、`done=1` |
| `E6` | 等待下一笔 | `product` 保持 `5`，`done=0` |

图示采用逐位移位加，启动沿只锁存输入，从下一拍开始每拍处理一位。仓库的 `a * b` 占位实现总是在启动后的下一拍完成。图示从复位释放后开始。计算中遇到同步高有效 `reset` 时，乘法器取消该笔计算并清除 `done`。

## 累加乘法器

![累加乘法器的固定延迟波形。E1 同步复位。E2 采样 3 × 2，E4 输出 6。E5 采样 5 × 1，E7 输出 5。](accum.svg)

图中取 `WIDTH=LATENCY=3`。`reset` 同步高有效，在 `E1` 上升沿生效。释放复位后，模块在 `E2` 采样 `3 × 2`，在 `E4` 沿后输出 `6`。`E5` 采样 `5 × 1`，在 `E7` 沿后输出 `5`。从采样沿算起，包含采样沿在内数到第 `LATENCY` 个上升沿时更新 `product`，两次更新之间保持上一笔结果。[波形定义](accum.json)

## 生成和引用

生成 SVG 需要 Node.js 20 或更新版本。在仓库根目录执行以下命令，先安装 `figs/` 的锁定依赖，再生成 SVG。之后修改 WaveJSON 时只需重新运行 `make -C figs`。

```sh
npm ci --prefix figs
make -C figs
```

更新源码注释时，用 `make -C figs ascii` 打印移位加乘法器的字符波形，或用 `make -C figs ascii-accum` 打印累加乘法器的字符波形。命令默认从 `PATH` 调用 `asciiwave`，也可指定脚本和 Python 解释器。运行脚本的 Python 环境需要 `json5` 和 `jsonschema`。[asciiwave 安装说明](https://github.com/Wren6991/asciiwave)

```sh
make -C figs ascii ASCIIWAVE='python3 /path/to/asciiwave'
```

把输出更新到 Verilog 和 Chisel 的 `ShiftAddMultiplier` 顶部注释，并让 `E1` 至 `E6` 对齐 `clock` 的上升沿。

累加乘法器的字符波形应更新到 Verilog 和 Chisel 的 `AccumMultiplier` 顶部注释，并让 `E1` 至 `E7` 对齐 `clock` 的上升沿。

位于仓库根目录的 Markdown 文档可以这样引用。从其他目录引用时，按文档的位置调整相对路径。

```markdown
![移位加乘法器 start/done 示例波形](figs/shift-add-start-done.svg)
```
