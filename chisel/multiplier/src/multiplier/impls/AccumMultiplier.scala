package multiplier

import chisel3._
import chisel3.util._

// 累加乘法器
// 状态机每周期用同一个加法器累加一个部分积，共 WIDTH 个周期（讲义任务二）。LATENCY 固定为 WIDTH。
// 接口约定：固定多周期：复位后第 1, L+1, 2L+1... 个上升沿采样 a/b，第 L, 2L, 3L... 个上升沿之后 product 有效（L=LATENCY）；采样之间不会送入新输入。
//
// 固定延迟示例（WIDTH=LATENCY=3，figs/accum.json）
//              E1      E2      E3      E4      E5      E6      E7
//          ┐   ┌───┐   ┌───┐   ┌───┐   ┌───┐   ┌───┐   ┌───┐   ┌───┐
// clock  : └───┘   └───┘   └───┘   └───┘   └───┘   └───┘   └───┘   └───────
//          ┌───────┐
// reset  : ┘       └───────────────────────────────────────────────────────
//          xxxxxxxx╱                      ╲╱                              ╲
// a      : xxxxxxxx╲          3           ╱╲              5               ╱
//          xxxxxxxx╱                      ╲╱                              ╲
// b      : xxxxxxxx╲          2           ╱╲              1               ╱
//          xxxxxxxxxxxxxxxxxxxxxxxxxxxx╱                      ╲╱          ╲
// product: xxxxxxxxxxxxxxxxxxxxxxxxxxxx╲          6           ╱╲    5     ╱
// E1 同步复位。E2 采样 3 × 2，E4 输出 6。
// E5 采样 5 × 1，E7 输出 5。
class AccumMultiplier(w: Int, latency: Int) extends Module with RequireSyncReset {
  val io = FlatIO(new UnsignedPorts(w))

  // ==================== 缺省实现开始 ====================
  // 以下为直接使用 * 的缺省范例实现，可全部移除并重写。
  // 请保留上述接口，并遵守本实现的时序与复位约定。
  val phase = RegInit(0.U(log2Ceil(latency + 1).W))
  val pending = Reg(UInt((2 * w).W))
  val result = Reg(UInt((2 * w).W))
  when(phase === 0.U) { pending := io.a * io.b }
  when(phase === (latency - 1).U) {
    result := (if (latency == 1) io.a * io.b else pending)
    phase := 0.U
  }.otherwise { phase := phase + 1.U }
  io.product := result
  // ==================== 缺省实现结束 ====================
}
