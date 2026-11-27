package com.pccwglobal.epicor.proxy.util;

import org.springframework.stereotype.Component;

@Component
public class RefNumUtil {

    public String getPRRefNum(Integer prId) {
        return String.format("PR%08d", prId);
    }

    public String getPONum(Integer poNo) {
        return String.format("PO%09d", poNo);
    }
}
