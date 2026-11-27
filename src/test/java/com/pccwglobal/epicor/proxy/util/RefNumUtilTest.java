package com.pccwglobal.epicor.proxy.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RefNumUtilTest {

    RefNumUtil refNumUtil = new RefNumUtil();

    @Test
    void getPRRefNum() {
        String expected = "PR00123456";
        String actual = refNumUtil.getPRRefNum(123456);
        assertEquals(expected, actual);
    }

    @Test
    void getPONum() {
        String expected = "PO000123456";
        String actual = refNumUtil.getPONum(123456);
        assertEquals(expected, actual);
    }
}