package com.app.reco.reco_be;

import com.app.reco.reco_be.util.DistanceUtil;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;


class DistanceUtilTest {

    @Test
    void haversine_test1_zero() {
        double lat = 37.98;
        double lon = 23.72;

        double d = DistanceUtil.haversineKm(lat, lon, lat, lon);

        assertThat(d).isEqualTo(0.0);
    }

    @Test
    void haversine_test2() {
        double d = DistanceUtil.haversineKm(
                37.9838, 23.7275,
                40.6401, 22.9444
        );

        System.out.println("Distance: " + d + " km");

        assertThat(d).isBetween(300.0, 450.0);
    }

    @Test
    void distanceFactorExp_test1() {
        double f = DistanceUtil.distanceFactorExp(0.0, 3.0);

        assertThat(f).isEqualTo(1.0);
    }

    @Test
    void distanceFactorExp_test2() {
        double f1 = DistanceUtil.distanceFactorExp(5.0, 0.0);
        double f2 = DistanceUtil.distanceFactorExp(5.0, -1.0);

        assertThat(f1).isEqualTo(0.0);
        assertThat(f2).isEqualTo(0.0);
    }

    @Test
    void distanceFactorExp_test3() {
        double kKm = 3.0;

        double fNear  = DistanceUtil.distanceFactorExp(1.0, kKm);
        double fFar   = DistanceUtil.distanceFactorExp(10.0, kKm);

        System.out.println("distanceFactorExp near: " + fNear + ", far: " + fFar);

        assertThat(fNear).isGreaterThan(fFar);
        assertThat(fNear).isBetween(0.0, 1.0);
        assertThat(fFar).isBetween(0.0, 1.0);
    }
}
