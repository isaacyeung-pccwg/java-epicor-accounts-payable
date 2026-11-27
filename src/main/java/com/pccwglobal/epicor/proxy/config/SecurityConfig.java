package com.pccwglobal.epicor.proxy.config;

import com.pccwglobal.epicor.proxy.epicor.client.RestTemplateResponseErrorHandler;

import io.netty.handler.logging.LogLevel;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.http.client.reactive.ReactorClientHttpConnector;
import org.springframework.http.converter.FormHttpMessageConverter;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.oauth2.client.*;
import org.springframework.security.oauth2.client.endpoint.OAuth2AccessTokenResponseClient;
import org.springframework.security.oauth2.client.endpoint.OAuth2ClientCredentialsGrantRequest;
import org.springframework.security.oauth2.client.http.OAuth2ErrorResponseErrorHandler;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.oauth2.client.web.reactive.function.client.ServletOAuth2AuthorizedClientExchangeFilterFunction;
import org.springframework.security.oauth2.core.http.converter.OAuth2AccessTokenResponseHttpMessageConverter;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.netty.http.client.HttpClient;
import reactor.netty.transport.logging.AdvancedByteBufFormat;

import java.util.Arrays;

import static com.pccwglobal.epicor.proxy.constant.CommonConstant.HEADER_API_KEY;
import static com.pccwglobal.epicor.proxy.constant.CommonConstant.HEADER_LICENSE;

@Configuration
@EnableConfigurationProperties(EpicorApiProperties.class)
public class SecurityConfig {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Bean("authenticatedWebClient")
    WebClient webClient(WebClient.Builder webClientBuilder, OAuth2AuthorizedClientManager authorizedClientManager, EpicorApiProperties props) {
        ServletOAuth2AuthorizedClientExchangeFilterFunction oauth2Client = new ServletOAuth2AuthorizedClientExchangeFilterFunction(
                authorizedClientManager);
        oauth2Client.setDefaultClientRegistrationId(props.getClientRegistrationId());
        return webClientBuilder
                .clientConnector(new ReactorClientHttpConnector(HttpClient.create().wiretap(
                        "reactor.netty.http.client.HttpClient",
                        LogLevel.INFO, AdvancedByteBufFormat.TEXTUAL)
                ))
                .defaultHeaders(httpHeaders -> {
                    httpHeaders.add(HEADER_API_KEY, props.getKey());
                    httpHeaders.add(HEADER_LICENSE, String.format("{ClaimedLicense: \"%s\"}", props.getLicense().getGuid().getWebService()));
                })
                .baseUrl(props.getUrl())
                .apply(oauth2Client.oauth2Configuration())
                .build();
    }


    @Bean
    RestTemplate oauth2RestTemplate(RestTemplateBuilder restTemplateBuilder,
                                    EpicorApiProperties props,
                                    RestTemplateResponseErrorHandler errorHandler,
                                    OAuth2AuthorizedClientManager authorizedClientManager) {
        OAuth2AuthorizeRequest oAuth2AuthorizeRequest = buildOAuth2AuthorizeRequest(props);
        return restTemplateBuilder
                .defaultHeader(HEADER_API_KEY, props.getKey())
                .defaultHeader(HEADER_LICENSE, String.format("{ClaimedLicense: \"%s\"}", props.getLicense().getGuid().getWebService()))
                .requestFactory(() -> new HttpComponentsClientHttpRequestFactory())
                .errorHandler(errorHandler)
                .interceptors((httpRequest, bytes, execution) -> {
                    OAuth2AuthorizedClient client = authorizedClientManager.authorize(oAuth2AuthorizeRequest);
                    httpRequest.getHeaders().add(HttpHeaders.AUTHORIZATION, "Bearer " + client.getAccessToken().getTokenValue());
                    return execution.execute(httpRequest, bytes);
                })
                .build();
    }

    private OAuth2AuthorizeRequest buildOAuth2AuthorizeRequest(EpicorApiProperties props) {
        return OAuth2AuthorizeRequest
                .withClientRegistrationId(props.getClientRegistrationId())
                .principal(
                        new AnonymousAuthenticationToken("anonymous", "anonymousUser",
                                AuthorityUtils.createAuthorityList(new String[]{"ROLE_ANONYMOUS"})))
                .build();
    }

    @Bean
    OAuth2AuthorizedClientManager authorizedClientManager(ClientRegistrationRepository clientRegistrationRepository,
                                                          OAuth2AuthorizedClientService oAuth2AuthorizedClientService,
                                                          OAuth2AccessTokenResponseClient<OAuth2ClientCredentialsGrantRequest> tokenResponseClient) {
        OAuth2AuthorizedClientProvider authorizedClientProvider = OAuth2AuthorizedClientProviderBuilder.builder()
                .clientCredentials(r -> r.accessTokenResponseClient(tokenResponseClient)).clientCredentials().build();
        AuthorizedClientServiceOAuth2AuthorizedClientManager authorizedClientManager = new AuthorizedClientServiceOAuth2AuthorizedClientManager(
                clientRegistrationRepository, oAuth2AuthorizedClientService);
        authorizedClientManager.setAuthorizedClientProvider(authorizedClientProvider);
        return authorizedClientManager;
    }

    @Bean
    OAuth2AccessTokenResponseClient<OAuth2ClientCredentialsGrantRequest> tokenResponseClient(
            CustomOAuth2ClientCredentialsGrantRequestEntityConverter customOAuth2ClientCredentialsGrantRequestEntityConverter,
            @Qualifier("tokenRestTemplate") RestTemplate tokenRestTemplate) {
        EpicorClientCredentialsTokenResponseClient client = new EpicorClientCredentialsTokenResponseClient();
        client.setRequestEntityConverter(customOAuth2ClientCredentialsGrantRequestEntityConverter);
        client.setRestOperations(tokenRestTemplate);
        return client;
    }

    @Bean
    RestTemplate tokenRestTemplate(OAuth2AccessTokenResponseHttpMessageConverter responseHttpMessageConverter) {
        RestTemplate restTemplate = new RestTemplate(Arrays.asList(new FormHttpMessageConverter(), responseHttpMessageConverter));
        restTemplate.setErrorHandler(new OAuth2ErrorResponseErrorHandler());
        return restTemplate;
    }

    @Bean
    OAuth2AccessTokenResponseHttpMessageConverter responseHttpMessageConverter() {
        return new OAuth2AccessTokenResponseHttpMessageConverter();
    }
    
}
