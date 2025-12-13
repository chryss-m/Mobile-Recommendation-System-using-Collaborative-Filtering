package com.app.reco.reco_be.ticketmaster;

import org.springframework.boot.context.properties.ConfigurationProperties;
import java.util.List;


@ConfigurationProperties(prefix = "ticketmaster")
public class TicketmasterProperties {

    private String baseUrl;
    private String apiKey;
    private List<String> segments;
    private Integer limit = 20;
    private  String lang;



    public String getBaseUrl() { return baseUrl; }
    public void setBaseUrl(String baseUrl) { this.baseUrl = baseUrl; }
    public String getApiKey() { return apiKey; }
    public void setApiKey(String apiKey) { this.apiKey = apiKey; }
    public String getLang() { return lang; }
    public void setLang(String locale) { this.lang = lang; }
    public Integer getLimit() { return limit; }
    public void setLimit(Integer limit) { this.limit = limit; }
    public List<String> getSegments() { return segments; }
    public void setSegments(List<String> segments) { this.segments = segments; }
}
