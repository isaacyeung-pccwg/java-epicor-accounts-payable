package com.pccwglobal.epicor.proxy.web.controller.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;

@Data
public class PrIdsRequest {
    @JsonProperty("pr_ids")
    List<Integer> prIds;
}
