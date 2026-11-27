package com.pccwglobal.epicor.proxy.epicor.client;

import com.pccwglobal.epicor.proxy.config.EpicorApiProperties;
import com.pccwglobal.epicor.proxy.util.JsonUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.Map;

public class BaseClient {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    private EpicorApiProperties props;
    private WebClient webClient;
    private RestTemplate restTemplate;
    private JsonUtil jsonUtil;

    public BaseClient() {
    }

    public WebClient getWebClient() {
        return this.webClient;
    }

    @Autowired
    public void setWebClient(@Qualifier("authenticatedWebClient") WebClient webClient) {
        this.webClient = webClient;
    }

    public EpicorApiProperties getProps() {
        return props;
    }

    @Autowired
    public void setProps(EpicorApiProperties props) {
        this.props = props;
    }

    public RestTemplate getRestTemplate() {
        return this.restTemplate;
    }

    @Autowired
    public void setRestTemplate(@Qualifier("oauth2RestTemplate") RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public JsonUtil getJsonUtil() {
        return jsonUtil;
    }

    @Autowired
    public void setJsonUtil(JsonUtil jsonUtil) {
        this.jsonUtil = jsonUtil;
    }

    protected String buildUrl(String uri, Object... vars) {
        return getUriComponentsBuilder(uri).build(vars).toString();
    }

    protected UriComponentsBuilder getUriComponentsBuilder(String uri) {
        return UriComponentsBuilder.fromUriString(getProps().getUrl()).path(uri);
    }
}
