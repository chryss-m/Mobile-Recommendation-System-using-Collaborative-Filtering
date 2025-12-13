package com.app.reco.reco_be.dto;

//record representing user preference attributes for recommendations.
public record PreferenceAttributes(
        double energy,         //will describe user's energy level
        double sociality,      // social interaction level
        double noise,          //noise tolerance
        double outdoor,
        double food,
        double coffee,
        double alcohol,
        double activity

) {}

