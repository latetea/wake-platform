package com.wake.platform;

import com.wake.platform.common.ApiResponse;
import org.junit.jupiter.api.Test;

class WakePlatformApplicationTests {

    @Test
    void apiResponseOkUsesZeroCode() {
        ApiResponse<String> response = ApiResponse.ok("ok");
        org.assertj.core.api.Assertions.assertThat(response.code()).isZero();
        org.assertj.core.api.Assertions.assertThat(response.data()).isEqualTo("ok");
    }
}
