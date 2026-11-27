package com.pccwglobal.epicor.proxy.config;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.context.annotation.Configuration;

@Configuration
@MapperScan("com.pccwglobal.epicor.proxy.jdbc.mapper")
public class MapperConfig {

}
