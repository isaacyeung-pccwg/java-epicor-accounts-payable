package com.pccwglobal.epicor.proxy.util;

import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

@Component
public class PartNumUtil {

    public String getEpicorPartNum(String insightItemCode, String insightPartNum) {
        if (StringUtils.isNotBlank(insightPartNum)) {
            return String.format("%s - %s", insightItemCode, insightPartNum);
        }

        return insightItemCode;
    }
}
