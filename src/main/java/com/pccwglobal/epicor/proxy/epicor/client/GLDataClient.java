package com.pccwglobal.epicor.proxy.epicor.client;

import com.pccwglobal.epicor.proxy.vo.epicor.ec.gldata.ExportGLDataResult;

import java.util.List;

public interface GLDataClient {
    List<ExportGLDataResult> exportGLData(Integer year, Integer period, Boolean isHKD);
}
