package com.pccwglobal.epicor.proxy.jdbc.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface CompanyMapper {

    @Select("SELECT lpad(CoCode, 3, '0') " +
            "FROM tblRegisteredCo " +
            "LEFT OUTER JOIN tblCo_Entities " +
            "ON SignedCo = tblRegisteredCo.ID " +
            "WHERE ID = #{signedCo}")
    String getEpicorCompany(Integer signedCo);

}
