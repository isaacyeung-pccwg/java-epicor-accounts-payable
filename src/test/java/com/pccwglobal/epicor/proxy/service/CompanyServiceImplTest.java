package com.pccwglobal.epicor.proxy.service;

import com.pccwglobal.epicor.proxy.epicor.client.CompanySvcClient;
import com.pccwglobal.epicor.proxy.vo.epicor.EpicorCompany;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.eq;

@ExtendWith(MockitoExtension.class)
public class CompanyServiceImplTest {
    @Mock
    private CompanySvcClient companySvcClient;

    @InjectMocks
    private CompanyServiceImpl companyService = new CompanyServiceImpl();

    @Test
    void findCompany() {
        String company = "010";
        EpicorCompany expectedEpicorCompany = new EpicorCompany();
        expectedEpicorCompany.setCompany(company);
        Mockito.when(companySvcClient.findCompany(eq(company))).thenReturn(expectedEpicorCompany);

        EpicorCompany actualEpicorCompany = companyService.findCompany(company);
        assertEquals(expectedEpicorCompany, actualEpicorCompany);
    }

}
