package com.pccwglobal.epicor.proxy.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Data
@ConfigurationProperties("epicor.api")
public class EpicorApiProperties {
    private String url;
    private String key;
    private Uri uri;
    private String id;
    private String secret;
    private String clientRegistrationId;
    private License license;

    @Data
    public static class License {
        private GUID guid;
        @Data
        public static class GUID {
            private String defaultUser;
            private String webService;
        }
    }

    @Data
    public static class Uri {
        private String createPO;
        private String getPOByID;
        private String getVendorByID;
        private String updatePO;
        private String getPODetailsByID;
        private String poSvcCloseOrder;
        private String poSvcPORels;
        private String createAPInvoiceHeader;
        private String updateAPInvoiceHeader;
        private String updateMaster;
        private String getAPInvoiceHeader;
        private String assignLegalNumber;
        private String voidLegalNumber;
        private String createAPInvoiceDetail;
        private String updateAPInvoiceDetail;
        private String createAPInvoiceExpTGLC;
        private String getAPInvoiceExpTGLC;
        private String getAPInvoiceByID;
        private String getCompany;
        private String getLegalNumberOpts;
        private String apInvoiceSvcAssignLegalNumber;
        private String apInvGrpSvc;
        private String unlockGroup;
        private String apInvGrpSvcList;
        private String apInvGrpSvcGetByID;
        private String apInvGrpSvcGetNewAPInv;
        private String apInvGrpSvcCreateNewAPInv;
        private String apInvGrpSvcUnlockGroup;
        private String apInvoiceSvcAPInvExpTGLCs;
        private String apInvoiceSvcGetByID;
        private String apInvoiceSvcGetList;
        private String apInvoiceSvcGetAPInvHedTransferList;
        private String apInvoiceSvcTransferAPInvoices;
        private String apInvoiceSvcUpdateMaster;
        private String dynamicQuerySvcExecuteByID;
    }
}
