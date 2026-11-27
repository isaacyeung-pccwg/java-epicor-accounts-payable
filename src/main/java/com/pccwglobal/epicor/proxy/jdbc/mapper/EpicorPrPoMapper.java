package com.pccwglobal.epicor.proxy.jdbc.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface EpicorPrPoMapper {
    @Update("UPDATE tblEpicorPRPO SET PONum = #{poNum}, isHandshaked = #{isHandshaked}, UpdatedBy = #{updatedBy}, UpdatedDate = NOW(), HandshakeDate = NOW() WHERE PRID = #{prId}")
    void updateByPrId(String poNum, Boolean isHandshaked, String updatedBy, Integer prId);

    @Update("nsert into tblEpicorPRPO(PRID, IsHandshaked, CreatedBy, CreatedDate) values (#{prId}, 0, #{createdBy}, NOW())")
    void create(@Param("prId") Integer prId, @Param("createdBy") String createdBy);
}
