package com.pccwglobal.epicor.proxy.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityConfigurerAdapter;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import com.pccwglobal.epicor.proxy.filter.RequestFilter;

@Configuration
public class CustomWebSecurityConfigurerAdapter extends WebSecurityConfigurerAdapter {
	
	private final RequestFilter requestFilter;
	
    public CustomWebSecurityConfigurerAdapter(RequestFilter requestFilter) {
        this.requestFilter = requestFilter;
    }

    @Override
    protected void configure(HttpSecurity http) throws Exception {
        http.csrf().disable();
        http
            .authorizeRequests()
            .antMatchers("/**").permitAll()
            .and()
            .addFilterBefore(requestFilter, UsernamePasswordAuthenticationFilter.class);;
    }
}
