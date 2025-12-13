package com.app.reco.reco_be.geoapify;

import org.springframework.boot.context.properties.ConfigurationProperties;
import java.util.List;

@ConfigurationProperties(prefix = "geoapify")
public class GeoapifyProperties {

    private String baseUrl;
    private String apiKey;
    private List<String> categories;
    private Integer limit=20;
    private String lang;

    public String getBaseUrl() { return baseUrl; }
    public void setBaseUrl(String baseUrl) { this.baseUrl = baseUrl; }

    public String getApiKey() { return apiKey; }
    public void setApiKey(String apiKey) { this.apiKey = apiKey; }

    public List<String> getCategories() { return categories; }
    public void setCategories(List<String> categories) { this.categories = categories; }

    public Integer getLimit() { return limit; }
    public void setLimit(Integer limit) { this.limit = limit; }

    public String getLang() { return lang; }
    public void setLang(String lang) { this.lang = lang; }
}
