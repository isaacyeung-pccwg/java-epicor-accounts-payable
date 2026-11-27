package com.pccwglobal.epicor.proxy.vo.insight;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PCActFlow {
    private Integer id;
    private String levelInd;
    private Integer referenceId;
    private Integer sequence;
    private String role;
    private String actionUser;
    private String statusName;
    private BigDecimal amount1;
    private BigDecimal amount2;
    private String filter1;
}
