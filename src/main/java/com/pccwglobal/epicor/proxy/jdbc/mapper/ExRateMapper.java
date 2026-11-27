package com.pccwglobal.epicor.proxy.jdbc.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.math.BigDecimal;

@Mapper
public interface ExRateMapper {

    @Select("select ExRate_USD from tblBRBudgetLine where BRID = #{budgetId} and Currency = #{currFrom} and ExRate_USD > 0 order by ID desc limit 1\n")
    BigDecimal getUsdExRateByBudgetId(@Param("budgetId") Integer budgetId, @Param("currFrom") String currFrom);

    @Select("SELECT Rate FROM tblExchange WHERE CurrencyFrom = #{currFrom} AND CurrencyTo = 'USD' LIMIT 1")
    BigDecimal getUsdExRate(@Param("currFrom") String currFrom);
}
