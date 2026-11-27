package com.pccwglobal.epicor.proxy.jdbc.mapper;

import com.pccwglobal.epicor.proxy.vo.insight.EpicorLocation;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface LocationMapper {
    @Select("SELECT ID FROM tblEpicorLocation WHERE Location = #{location}")
    Integer getIdByLocation(String location);

    @Select("SELECT * FROM tblEpicorLocation WHERE Location = #{location}")
    @Results({
            @Result(property = "id", column = "ID"),
            @Result(property = "name", column = "Name"),
            @Result(property = "location", column = "Location"),
            @Result(property = "addr1", column = "Addr1"),
            @Result(property = "addr2", column = "Addr2"),
            @Result(property = "addr3", column = "Addr3"),
            @Result(property = "city", column = "City"),
            @Result(property = "state", column = "State"),
            @Result(property = "zip", column = "Zip"),
            @Result(property = "createdBy", column = "CreatedBy"),
            @Result(property = "createdDate", column = "CreatedDate"),
            @Result(property = "updatedBy", column = "UpdatedBy"),
            @Result(property = "updatedDate", column = "UpdatedDate"),
            @Result(property = "revId", column = "RevID"),
            @Result(property = "countryId", column = "CountryID"),
            @Result(property = "activeFlag", column = "ActiveFlag"),
    })
    EpicorLocation getLocationByLocation(String location);
}
