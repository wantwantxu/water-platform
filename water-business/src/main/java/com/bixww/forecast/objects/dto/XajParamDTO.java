package com.bixww.forecast.objects.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "新安江模型参数DTO")
public class XajParamDTO {

    /** 地下水消退系数 (0~1) */
    @Schema(description ="地下水消退系数", name = "地下水消退系数 K")
    private Double K;

    /** 上层蓄水容量 (>0) */
    @Schema(description ="上层蓄水容量", name = "上层蓄水容量 WUM")
    private Double WUM;

    /** 中层蓄水容量 (>0) */
    @Schema(description ="中层蓄水容量", name = "中层蓄水容量 WLM")
    private Double WLM;

    /** 蒸散发折算系数 (0~1) */
    @Schema(description ="蒸散发折算系数", name = "蒸散发折算系数 C")
    private Double C;

    /** 最大可能蓄水容量 (>0) */
    @Schema(description ="最大可能蓄水容量", name = "最大可能蓄水容量 WM")
    private Double WM;

    /** 蒸散发折算系数 B (0~1) */
    @Schema(description ="蒸散发折算系数 B", name = "蒸散发折算系数 B")
    private Double B;

    /** 不透水面积比例 IMP (0~1) */
    @Schema(description ="不透水面积比例", name = "不透水面积比例 IMP")
    private Double IMP;

    /** 张力水容量 (>0) */
    @Schema(description ="张力水容量", name = "张力水容量 SM")
    private Double SM;

    /** 蒸散发非线性指数 EX (>=0) */
    @Schema(description ="蒸散发非线性指数", name = "蒸散发非线性指数 EX")
    private Double EX;

    /** 快速消退系数 KSS (0~1) */
    @Schema(description ="快速消退系数", name = "快速消退系数 KSS")
    private Double KSS;

    /** 次快流消退系数 KKSS (0~1) */
    @Schema(description ="次快流消退系数", name = "次快流消退系数 KKSS")
    private Double KKSS;

    /** 地下径流消退系数 KKG (0~1) */
    @Schema(description ="地下径流消退系数", name = "地下径流消退系数 KKG")
    private Double KKG;

    /** 汇流系数 CR (0~1) */
    @Schema(description ="汇流系数", name = "汇流系数 CR")
    private Double CR;

    /** 汇流滞时 L (>0 小时) */
    @Schema(description ="汇流滞时", name = "汇流滞时 L")
    private Double L;

    /** 产流分配系数 XE (0~1) */
    @Schema(description ="产流分配系数", name = "产流分配系数 XE")
    private Double XE;

    /** 蒸发折算系数 KE (0~1) */
    @Schema(description ="蒸发折算系数", name = "蒸发折算系数 KE")
    private Double KE;

    /** 参数备注 */
    @Schema(description ="参数备注", name = "参数备注")
    private String comments;

    /**
     * 参数完整性与边界校验
     */
    public void validate() {
        // 校验非空
        if (K == null || WUM == null || WLM == null || C == null || WM == null ||
                B == null || IMP == null || SM == null || EX == null ||
                KSS == null || KKSS == null || KKG == null || CR == null ||
                L == null || XE == null || KE == null) {
            throw new IllegalArgumentException("新安江模型参数不完整，存在空值！");
        }

        // 校验范围
        checkRange("K", K, 0.0, 1.0);
        checkPositive("WUM", WUM);
        checkPositive("WLM", WLM);
        checkRange("C", C, 0.0, 1.0);
        checkPositive("WM", WM);
        checkRange("B", B, 0.0, 1.0);
        checkRange("IMP", IMP, 0.0, 1.0);
        checkPositive("SM", SM);
        checkMin("EX", EX, 0.0);
        checkRange("KSS", KSS, 0.0, 1.0);
        checkRange("KKSS", KKSS, 0.0, 1.0);
        checkRange("KKG", KKG, 0.0, 1.0);
        checkRange("CR", CR, 0.0, 1.0);
        checkPositive("L", L);
        checkRange("XE", XE, 0.0, 1.0);
        checkRange("KE", KE, 0.0, 1.0);
    }

    private void checkRange(String name, Double value, double min, double max) {
        if (value < min || value > max) {
            throw new IllegalArgumentException(name + " 超出范围，应在 [" + min + "," + max + "] 之间，实际为 " + value);
        }
    }

    private void checkPositive(String name, Double value) {
        if (value <= 0) {
            throw new IllegalArgumentException(name + " 必须大于 0，实际为 " + value);
        }
    }

    private void checkMin(String name, Double value, double min) {
        if (value < min) {
            throw new IllegalArgumentException(name + " 必须 ≥ " + min + "，实际为 " + value);
        }
    }
}
