package com.pccwglobal.epicor.proxy.epicor.client;

import java.util.List;

import com.pccwglobal.epicor.proxy.vo.epicor.EpicorCurrency;

public interface CurrencySvcClient {
	List<EpicorCurrency> getAllBaseCurrency();
}
