package multiplier

import chisel3._

// 移位加乘法器
// 每周期根据乘数最低位决定是否累加，随后被乘数左移、乘数右移，乘数为 0 即可提前结束（讲义任务三）。
// 空闲时在 start=1 的上升沿锁存输入。最早在下一上升沿写入 product，并将 done 拉高一拍。
// 调用方发出一拍 start 后等待 done，看到 done 后可在下一个上升沿启动下一笔。
// product 保持到下一笔完成。同步高有效 reset 取消当前计算并清除 done。
//
// 逐位移位加示例，x 表示未指定（figs/shift-add-start-done.json）：
//                  E1      E2      E3      E4      E5      E6
//          ┐       ┌───┐   ┌───┐   ┌───┐   ┌───┐   ┌───┐   ┌───┐
// clock  : └───────┘   └───┘   └───┘   └───┘   └───┘   └───┘   └───
//          ┐   ┌───────┐               ┌───────┐
// start  : └───┘       └───────────────┘       └───────────────────
//          xxxx╱      ╲xxxxxxxxxxxxxxxx╱      ╲xxxxxxxxxxxxxxxxxxxx
// a      : xxxx╲  3   ╱xxxxxxxxxxxxxxxx╲  5   ╱xxxxxxxxxxxxxxxxxxxx
//          xxxx╱      ╲xxxxxxxxxxxxxxxx╱      ╲xxxxxxxxxxxxxxxxxxxx
// b      : xxxx╲  2   ╱xxxxxxxxxxxxxxxx╲  1   ╱xxxxxxxxxxxxxxxxxxxx
//          ┐                       ┌───────┐       ┌───────┐
// done   : └───────────────────────┘       └───────┘       └───────
//          xxxxxxxxxxxxxxxxxxxxxxxx╱              ╲╱              ╲
// product: xxxxxxxxxxxxxxxxxxxxxxxx╲      6       ╱╲      5       ╱
// E1 启动 3 × 2，E3 完成；E4 启动 5 × 1，E5 完成。
class ShiftAddMultiplier(w: Int) extends Module with RequireSyncReset {
  val io = FlatIO(new StartDonePorts(w))

  // ==================== 缺省实现开始 ====================
  // 以下为直接使用 * 的缺省范例实现，可全部移除并重写。
  // 请保留上述接口，并遵守本实现的时序与复位约定。
  val busy = RegInit(false.B)
  val done = RegInit(false.B)
  val pending = Reg(UInt((2 * w).W))
  val result = Reg(UInt((2 * w).W))
  done := false.B
  when(!reset.asBool) {
    when(busy) {
      result := pending
      busy := false.B
      done := true.B
    }.elsewhen(io.start) {
      pending := io.a * io.b
      busy := true.B
    }
  }
  io.done := done
  io.product := result
  // ==================== 缺省实现结束 ====================
}
