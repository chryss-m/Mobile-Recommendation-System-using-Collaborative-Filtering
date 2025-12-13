package com.chrysoula.front_thesis.model;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

//user's answers --> backend query (dto back)
//builds a DTO back object from the selected answers and the user's location
public class AnswerMapper {

    public static DTOback map(List<Integer> sel, double lat, double lon) {
        DTOback p = new  DTOback();
        p.lat = lat;
        p.lon = lon;

        //1)group size
        String[] groups = {"solo", "pair", "small", "large"};
        p.group = safePick(groups, idx(sel,0), "solo");

        Map<String, Double> a = new HashMap<>();
        for (String k : new String[]{"energy","sociality","noise","outdoor","food","coffee","alcohol","activity"}) {
            a.put(k, 0.0);
        }

        //2)ROW: energy, sociality, noise, outdoor, food, coffee, alcohol, activity
        double[][] mood = new double[][]{
                {0.2, 0.3, 0.2, 0.3, 0.3, 0.6, 0.2, 0.2}, //1)Calm — chat/relax
                {0.7, 0.5, 0.4, 0.8, 0.2, 0.3, 0.2, 0.8}, //2)Active — walk/beach etc.
                {0.9, 0.9, 0.9, 0.5, 0.2, 0.3, 0.6, 0.5}, //3)Lively — music/event/crowds
                {0.5, 0.7, 0.4, 0.4, 0.3, 0.5, 0.3, 0.3}  //4)Social — friends/low-noise
        };

        int m = idx(sel,1);
        if (m >= 0 && m < mood.length) {
            a.put("energy",   mood[m][0]);
            a.put("sociality",mood[m][1]);
            a.put("noise",    mood[m][2]);
            a.put("outdoor",  mood[m][3]);
            a.put("food",     mood[m][4]);
            a.put("coffee",   mood[m][5]);
            a.put("alcohol",  mood[m][6]);
            a.put("activity", mood[m][7]);
        }


        //3) adjustments for food, coffee, alcohol
        //   0: None        -> -0.2, -0.1, -0.1
        //   1: Coffee/Snack-> +0.1, +0.5,  0.0
        //   2: Full meal   -> +0.6, -0.1,  0.0
        //   3: Drinks      ->  0.0,  0.0, +0.7
        double[][] appetite = new double[][]{
                {-0.2, -0.1, -0.1},
                {+0.1, +0.5,  0.0},
                {+0.6, -0.1,  0.0},
                { 0.0,  0.0, +0.7}
        };

        int ap = idx(sel,2);
        if (ap >= 0 && ap < appetite.length) {
            a.put("food",   to_01(a.get("food")   + appetite[ap][0]));
            a.put("coffee", to_01(a.get("coffee") + appetite[ap][1]));
            a.put("alcohol", to_01(a.get("alcohol")+ appetite[ap][2]));
        }

        p.attributes = a;

        //4)Indoor/outdoor policy
        String[] policies = {"INDOOR_ONLY","PREFER_INDOOR","OUTDOOR_ONLY","PREFER_OUTDOOR","NO_PREF"};
        p.indoorPolicy = safePick(policies, idx(sel,3), "NO_PREF");


        //5)search radius
        double[] radius = {0.8, 1.5, 3.0, 5.0};
        int r = idx(sel,4);
        p.radiusKm = (r >=0 && r < radius.length) ? radius[r] : 2.0;

        return p;
    }

    private static int idx(List<Integer> sel, int i) {

        if (sel == null || i < 0 || i >= sel.size()) {
            return -1;
        }

        Integer v = sel.get(i);
        return v == null ? -1 : v;
    }

    private static double to_01(double v) {
        return Math.max(0.0, Math.min(1.0, v));
    }

    private static String safePick(String[] arr, int i, String def) {
        return (i >= 0 && i < arr.length) ? arr[i] : def;
    }
}
