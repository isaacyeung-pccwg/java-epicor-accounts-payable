package com.pccwglobal.epicor.proxy.epicor.client;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

import com.pccwglobal.epicor.proxy.constant.baq.QueryID;
import com.pccwglobal.epicor.proxy.vo.epicor.EpicorCurrency;
import com.pccwglobal.epicor.proxy.vo.epicor.EpicorCurrencyResponse;
import com.pccwglobal.epicor.proxy.vo.epicor.baq.ExecuteByIDExecutionParams;
import com.pccwglobal.epicor.proxy.vo.epicor.baq.ExecuteByIDRequest;

@Component
public class CurrencySvcClientImpl extends BaseClient implements CurrencySvcClient {
	private final Logger logger = LoggerFactory.getLogger(this.getClass());

	@Override
	public List<EpicorCurrency> getAllBaseCurrency() {
		logger.debug("__________ getAllBaseCurrency __________");

		ExecuteByIDExecutionParams params =
				ExecuteByIDExecutionParams
						.builder()
						.executionParameter(null)
						.build();
		logger.debug("__________ getAllBaseCurrency params OK __________");

		ExecuteByIDRequest request =
				ExecuteByIDRequest
						.builder()
						.queryID(QueryID.BaseCurrency)
						.executionParams(params)
						.build();
		logger.debug("__________ getAllBaseCurrency request OK __________");

		ResponseEntity<EpicorCurrencyResponse> response =
				getRestTemplate()
						.postForEntity(buildUrl(getProps().getUri().getDynamicQuerySvcExecuteByID(), "024"),
								request,
								EpicorCurrencyResponse.class);
		logger.debug("__________ getAllBaseCurrency response OK __________");
		if (response == null)
			logger.debug("__________ getAllBaseCurrency response NULL __________");
		else
			logger.debug("__________ getAllBaseCurrency response NOT NULL __________");

		return response.getBody().getReturnObj().getResults();
	}
}
