package com.example;

import java.math.BigDecimal;
import java.util.regex.Pattern;
import java.util.List;
import java.util.ArrayList;

/**
 * 第 1 周的金额校验练习。输入是抽取后的金额字符串，单位为元。
 * 这里只接受无符号、整元或至多两位小数，允许规范的千分位。
 * 不解析整张报价单，不做业务审批。使用 JDK 17 及以上版本。
 */
public final class AmountCheck {
    private static final Pattern PRICE = Pattern.compile(
        "(?:[0-9]+|[1-9][0-9]{0,2}(?:,[0-9]{3})+)(?:\\.[0-9]{1,2})?"
    );
    record Result(String state, Long fen) {}
    static long toFen(String text) {
        String value = text.strip();
        if (!PRICE.matcher(value).matches()) {
            throw new IllegalArgumentException("unsupported amount");
        }
        return new BigDecimal(value.replace(",", ""))
            .movePointRight(2).longValueExact();
    }
    static Result check(String... fields) {
        List<Long> values = new ArrayList<>();
        for (String item : fields) {
            if (item == null || item.isBlank()) continue;
            try {
                long value = toFen(item);
                if (!values.contains(value)) values.add(value);
            } catch (IllegalArgumentException | ArithmeticException ex) {
                return new Result("UNREADABLE", null);
            }
        }
        if (values.isEmpty()) return new Result("MISSING", null);
        if (values.size() > 1) return new Result("CONFLICT", null);
        return new Result("OK", values.get(0));
    }
    static void verify(String label, String state, Long fen, String... raw) {
        Result actual = check(raw);
        if (!actual.equals(new Result(state, fen))) {
            throw new AssertionError(label + " " + actual);
        }
        System.out.println(label + " " + actual);
    }
    public static void main(String[] args) {
        if (args.length > 0) {
            System.out.println(check(args));
            return;
        }
        verify("D01", "OK", 4800000L, "48000.00");
        verify("D04", "OK", 5000001L, "50000.01");
        verify("D08", "UNREADABLE", null, "4?000.00");
        verify("D22", "MISSING", null, " ");
        verify("D31", "CONFLICT", null, "60000.00", "63500.00");
        verify("ZERO", "OK", 0L, "0");
        verify("GROUPED", "OK", 5000000L, "50,000.00", "50000");
        verify("BAD_GROUP", "UNREADABLE", null, "50,00.00");
        verify("NEG", "UNREADABLE", null, "-1");
        verify("SCALE", "UNREADABLE", null, "0.001");
        verify("OVERFLOW", "UNREADABLE", null, "99999999999999999999");
        System.out.println("11 checks passed");
    }
}
