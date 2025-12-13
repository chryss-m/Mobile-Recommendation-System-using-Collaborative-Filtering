package com.chrysoula.front_thesis.model;

import androidx.annotation.Nullable;
import com.google.gson.annotations.SerializedName;
import java.time.OffsetDateTime;
import java.util.List;

//represents a recommendation item returned by the backend
public class RecommendationItem {
    public String id;
    public ResultType type;
    public String name;
    public double lat;
    public double lon;
    public long distance_m;
    public List<String> tags;
    public double score;
    public OffsetDateTime valid_until;
    public String source;
    public Meta meta;
    public String address;

    //for events
    @SerializedName("starts_at") @Nullable
    public OffsetDateTime starts_at;
    @SerializedName("ends_at")   @Nullable public OffsetDateTime ends_at;

    //extra info
    public static class Meta {
        @Nullable public Double rating;
        @SerializedName("opening_hours") @Nullable public String opening_hours;
    }
}
