package com.pccwglobal.epicor.proxy.epicor.client;

import com.pccwglobal.epicor.proxy.constant.baq.ParamID;
import com.pccwglobal.epicor.proxy.constant.baq.QueryID;
import com.pccwglobal.epicor.proxy.vo.epicor.baq.ExecuteByIDExecutionParameter;
import com.pccwglobal.epicor.proxy.vo.epicor.baq.ExecuteByIDExecutionParams;
import com.pccwglobal.epicor.proxy.vo.epicor.baq.ExecuteByIDRequest;
import com.pccwglobal.epicor.proxy.vo.epicor.ec.gldata.ExportGLDataResponse;
import com.pccwglobal.epicor.proxy.vo.epicor.ec.gldata.ExportGLDataResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

@Component
public class GLDataClientImpl extends BaseClient implements GLDataClient {
    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Override
    public List<ExportGLDataResult> exportGLData(Integer year, Integer period, Boolean isHKD) {
        ExecuteByIDExecutionParams params =
                ExecuteByIDExecutionParams
                        .builder()
                        .executionParameter(Arrays.asList(
                                ExecuteByIDExecutionParameter
                                        .builder()
                                        .parameterID(ParamID.YEAR)
                                        .parameterValue(Integer.toString(year))
                                        .build(),
                                ExecuteByIDExecutionParameter
                                        .builder()
                                        .parameterID(ParamID.PERIOD)
                                        .parameterValue(Integer.toString(period))
                                        .build(),
                                ExecuteByIDExecutionParameter
                                        .builder()
                                        .parameterID(ParamID.ISHKD)
                                        .parameterValue(Boolean.toString(isHKD))
                                        .build()
                        ))
                        .build();

        ExecuteByIDRequest request =
                ExecuteByIDRequest
                        .builder()
                        .queryID(QueryID.ExportGLDataFromFCCRows)
                        .executionParams(params)
                        .build();

        ResponseEntity<ExportGLDataResponse> response =
                getRestTemplate()
                        .postForEntity(buildUrl(getProps().getUri().getDynamicQuerySvcExecuteByID(), "024"),
                                request,
                                ExportGLDataResponse.class);

        return response.getBody().getReturnObj().getResults();
    }
}
