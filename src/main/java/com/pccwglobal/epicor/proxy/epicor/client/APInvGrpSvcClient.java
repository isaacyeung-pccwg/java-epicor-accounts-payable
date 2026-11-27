package com.pccwglobal.epicor.proxy.epicor.client;

import com.pccwglobal.epicor.proxy.vo.epicor.ec.apinvgrp.APInvGrp;
import com.pccwglobal.epicor.proxy.vo.epicor.ec.apinvgrp.APInvGrpSvcListResponse;
import com.pccwglobal.epicor.proxy.vo.epicor.ec.apinvgrp.UnlockGroupRequest;
import com.pccwglobal.epicor.proxy.vo.epicor.ec.apinvgrp.UnlockGroupResponse;

public interface APInvGrpSvcClient {
	UnlockGroupResponse unlockGroup(String company, UnlockGroupRequest request);

	APInvGrpSvcListResponse apInvGrpSvcList(String company);

    APInvGrp getById(String company, String groupId);

    APInvGrp getNewAPInvGrp(String company);

    void createNewAPInvGrp(String company, APInvGrp apInvGrp);

    void unlockAPInvGrp(String company, String groupID);
}
