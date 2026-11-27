package com.pccwglobal.epicor.proxy.jdbc.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface InterCoServOrderMapper {
    @Update("UPDATE tblInterCoServOrder SET NewReqID = #{prId}, NewReqProcessState = 'DONE' WHERE ID = #{soId}")
    void updateSoNewReqId(Integer prId, Integer soId);
}
