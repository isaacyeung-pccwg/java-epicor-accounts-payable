package com.pccwglobal.epicor.proxy.service;

import com.pccwglobal.epicor.proxy.jdbc.mapper.CostItemMapper;
import com.pccwglobal.epicor.proxy.jdbc.mapper.ISMatchReceiptMapper;
import com.pccwglobal.epicor.proxy.vo.insight.InsightCostItem;
import com.pccwglobal.epicor.proxy.vo.insight.InsightPcReceipts;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.time.DateUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

@Component
public class CostItemServiceImpl implements CostItemService {
    private static final Logger logger = LoggerFactory.getLogger(CostItemServiceImpl.class);

    final CostItemMapper costItemMapper;
    final ISMatchReceiptMapper isMatchReceiptMapper;

    public CostItemServiceImpl(CostItemMapper costItemMapper, ISMatchReceiptMapper isMatchReceiptMapper) {
        this.costItemMapper = costItemMapper;
        this.isMatchReceiptMapper = isMatchReceiptMapper;
    }

    @Override
    public boolean terminateCostItem(Integer costItemId, Date termDate, String updateUser) {
        InsightCostItem costItem = costItemMapper.getCostItemById(costItemId);

        if (costItem == null) {
            logger.error("Cost Item [{}] not found", costItemId);
            return false;
        }

        if (!StringUtils.equalsIgnoreCase(costItem.getItemStatus(), "Active")) {
            logger.error("Cost Item [{}] is not active", costItemId);
            return false;
        }

        if (StringUtils.equalsIgnoreCase(costItem.getItemCode(), "MRC")) {
            termDate = getCostItemActualTermDate(costItemId, termDate);
            if (!adjustCostItemReceipts(costItemId, costItem.getStartDate(), costItem.getEndDate(), termDate, costItem.getQuantity())) {
                logger.error("Cost Item [{}] cannot be adjusted", costItemId);
                return false;
            }
        }

        costItemMapper.terminateCostItem(costItemId, termDate, updateUser);
        return true;
    }

    Date getCostItemActualTermDate(Integer costItemId, Date termDate) {
        Date actualTermDate = isMatchReceiptMapper.getMaxPaidDateToByCIID(costItemId);
        if (actualTermDate != null && actualTermDate.after(termDate)) {
            return actualTermDate;
        }
        return termDate;
    }

    boolean adjustCostItemReceipts(Integer costItemId, Date startDate, Date endDate, Date termDate, BigDecimal maxQuantity) {
        List<InsightPcReceipts> existingReceipts = costItemMapper.getReceiptsByCostItemId(costItemId);
        if (existingReceipts.isEmpty()) {
            logger.error("Receipt records for Cost Item [{}] not found", costItemId);
            throw new RuntimeException("unexpected error, receipt records not found");
        }

        List<InsightPcReceipts> adjustedReceipts = generateAdjustedReceipts(startDate, termDate);

        for (int i=0; i<existingReceipts.size(); i++) {
            if (i >= adjustedReceipts.size()) {
                break;
            }
            if (!DateUtils.isSameDay(existingReceipts.get(i).getDateFrom(), adjustedReceipts.get(i).getDateFrom())) {
                logger.error("Receiving date range out of cost item start/end dates.");
                return false;
            } else {
                adjustedReceipts.get(i).setId(existingReceipts.get(i).getId());
            }
        }

        for (InsightPcReceipts adjustedReceipt : adjustedReceipts) {
            if (adjustedReceipt.getReceiveQty().compareTo(maxQuantity) > 0) {
                adjustedReceipt.setReceiveQty(maxQuantity);
                maxQuantity = BigDecimal.ZERO;
            } else {
                maxQuantity = maxQuantity.subtract(adjustedReceipt.getReceiveQty());
            }
        }

        for (InsightPcReceipts adjustedReceipt : adjustedReceipts) {
            costItemMapper.updateReceiptDateToAndQuantityAndConfirmFlag(adjustedReceipt.getId(), adjustedReceipt.getDateTo(), adjustedReceipt.getReceiveQty());
        }

        costItemMapper.updateReceiptQtyAfterTermDate(costItemId, termDate);

        return true;
    }

    List<InsightPcReceipts> generateAdjustedReceipts(Date startDate, Date endDate) {
        Calendar startDateCal = Calendar.getInstance();
        startDateCal.setTime(startDate);
        Calendar endDateCal = Calendar.getInstance();
        endDateCal.setTime(endDate);
        Calendar receiptStartDate = Calendar.getInstance();
        receiptStartDate.setTime(startDate);

        List<InsightPcReceipts> adjustedReceipts = new ArrayList<>();

        while (!endDateCal.before(receiptStartDate)) {
            Calendar receiptEndDate = Calendar.getInstance();
            receiptEndDate.setTime(receiptStartDate.getTime());
            receiptEndDate.set(Calendar.DAY_OF_MONTH, receiptEndDate.getActualMaximum(Calendar.DAY_OF_MONTH));

            if (receiptEndDate.after(endDateCal)) {
                receiptEndDate.setTime(endDate);
            }

            BigDecimal numberOfDays = BigDecimal.valueOf(receiptEndDate.get(Calendar.DAY_OF_MONTH) - receiptStartDate.get(Calendar.DAY_OF_MONTH) + 1);
            BigDecimal maxNumberOfDays = BigDecimal.valueOf(receiptEndDate.getActualMaximum(Calendar.DAY_OF_MONTH));
            BigDecimal quantity = numberOfDays.divide(maxNumberOfDays, 4, RoundingMode.HALF_UP);

            InsightPcReceipts adjustedReceipt = new InsightPcReceipts();
            adjustedReceipt.setDateFrom(receiptStartDate.getTime());
            adjustedReceipt.setDateTo(receiptEndDate.getTime());
            adjustedReceipt.setReceiveQty(quantity);

            adjustedReceipts.add(adjustedReceipt);

            receiptStartDate.set(Calendar.DAY_OF_MONTH, 1);
            receiptStartDate.add(Calendar.MONTH, 1);
        }

        return adjustedReceipts;
    }
}
