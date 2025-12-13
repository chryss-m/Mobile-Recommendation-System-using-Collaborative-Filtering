package com.chrysoula.front_thesis.model;

import java.util.HashMap;
import java.util.Map;

//dto for Backend Query -> this object is sent to the backend
public class DTOback {
    public double lat;
    public double lon;
    public double radiusKm;
    public String indoorPolicy;
    public Map<String, Double> attributes = new HashMap<>();
    public String group;
}