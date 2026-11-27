package com.pccwglobal.epicor.proxy.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PartNumUtilTest {

    PartNumUtil partNumUtil = new PartNumUtil();

    @Test
    void getEpicorPartNum() {
        String expected = "ABC - 123";
        String actual = partNumUtil.getEpicorPartNum("ABC", "123");
        assertEquals(expected, actual);
    }

    @Test
    void getEpicorPartNumNoInsightPartNum() {
        String expected = "ABC";
        String actual = partNumUtil.getEpicorPartNum("ABC", null);
        assertEquals(expected, actual);
    }
}