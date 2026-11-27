package com.pccwglobal.epicor.proxy.service;

import java.util.Date;

public interface CostItemService {
    boolean terminateCostItem(Integer costItemId, Date termDate, String updateUser);
}
