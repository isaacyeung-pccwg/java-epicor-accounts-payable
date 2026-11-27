package com.pccwglobal.epicor.proxy.util;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class JsonUtil {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    public String objectToJson(Object obj) {
        try {
            return new ObjectMapper().writeValueAsString(obj);
        } catch (JsonProcessingException e) {
            logger.warn("failed to convert to json");
        }

        return "";
    }

    public <T> T jsonToObject(String json, Class<T> objectType) {
        try {
            return new ObjectMapper().readValue(json, objectType);
        } catch (JsonProcessingException e) {
            logger.error("readValue failed", e);
            logger.warn("failed to parse json [{}]", json);
        }

        return null;
    }
}
