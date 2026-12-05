module StartDoneTest;
    bit clock = 0;
    bit reset, in_valid, out_ready;
    bit [7:0] a, b;
    wire in_ready, out_valid;
    wire [15:0] product;

    Multiplier adapter (
        .clock(clock), .reset(reset),
        .io_in_valid(in_valid), .io_in_ready(in_ready),
        .io_in_bits_a(a), .io_in_bits_b(b), .io_in_bits_aSigned(1'b0), .io_in_bits_bSigned(1'b0),
        .io_out_valid(out_valid), .io_out_ready(out_ready), .io_out_bits(product));

    task automatic tick();
        #1 clock = 1;
        #1 clock = 0;
    endtask

    task automatic check_ports(input bit ready, valid, input logic [15:0] value, input string phase);
        #1;
        if (in_ready !== ready || out_valid !== valid || (valid && product !== value))
            $fatal(1, "%s: expected ready=%b valid=%b product=%0d, got %b %b %0d",
                   phase, ready, valid, value, in_ready, out_valid, product);
    endtask

    initial begin
        reset = 1;
        tick();
        reset = 0;

        // Launch 3 * 2. The fixture completes two clocks after start.
        in_valid = 1;
        a = 3;
        b = 2;
        check_ports(1, 0, 0, "idle");
        tick();

        // A waiting request can change the input ports as soon as the first is accepted.
        a = 5;
        b = 1;
        check_ports(0, 0, 0, "first request running");
        tick();
        check_ports(0, 0, 0, "variable latency");
        tick();
        check_ports(0, 1, 6, "completion with output stalled");
        tick();
        check_ports(0, 1, 6, "result held after done fell");
        tick();

        out_ready = 1;
        check_ports(1, 1, 6, "consume held result and start second request");
        tick();
        in_valid = 0;
        check_ports(0, 0, 0, "second request running");
        tick();
        check_ports(1, 1, 5, "one-cycle completion and immediate restart allowed");

        a = 7;
        b = 2;
        in_valid = 1;
        tick();
        in_valid = 0;
        check_ports(0, 0, 0, "third request running");
        reset = 1;
        check_ports(0, 0, 0, "reset while computing");
        tick();
        reset = 0;
        repeat (3) begin
            check_ports(1, 0, 0, "canceled request has no result");
            tick();
        end

        in_valid = 1;
        a = 9;
        b = 1;
        out_ready = 0;
        tick();
        in_valid = 0;
        tick();
        tick();
        check_ports(0, 1, 9, "result pending before reset");
        reset = 1;
        check_ports(0, 0, 0, "reset while result is pending");
        tick();
        reset = 0;
        check_ports(1, 0, 0, "canceled result stays discarded");

        out_ready = 1;
        in_valid = 1;
        a = 11;
        tick();
        in_valid = 0;
        tick();
        check_ports(1, 1, 11, "new result after reset");
        tick();
        check_ports(1, 0, 0, "no duplicate completion");
        $display("PASS: start/done adapter");
        $finish;
    end
endmodule

// Exercise multiple legal done timings without exposing a solution to the student exercise.
module VariableLatencyMultiplier (
    input logic clock, reset,
    input logic [7:0] a, b,
    input logic start,
    output logic done,
    output logic [15:0] product
);
    logic [1:0] cycles_left;
    logic [15:0] pending;
    always @(posedge clock) begin
        done <= 0;
        if (reset) begin
            cycles_left <= 0;
        end else if (cycles_left != 0) begin
            assert (!start) else $fatal(1, "start asserted during an operation");
            cycles_left <= cycles_left - 1'b1;
            if (cycles_left == 1) begin
                product <= pending;
                done <= 1;
            end
        end else if (start) begin
            pending <= a * b;
            cycles_left <= b == 2 ? 2'd2 : 2'd1;
        end
    end
endmodule
