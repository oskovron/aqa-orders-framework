package com.example.autotests.interview;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class LoopsTest {

    // Replace every negative number in the array with 0. Change the array itself (return nothing).
    // Example: [3, -1, 0, -7, 5] -> [3, 0, 0, 0, 5]
    static void replaceNegativesWithZero(int[] nums) {
        for (int i = 0; i < nums.length; i++) {
            if (nums[i] < 0) {
                nums[i] = 0;
            }
        }
    }

    // ---------- Tests (don't change) ----------

    @Test
    void negativesBecomeZero() {
        int[] nums = {3, -1, 0, -7, 5};
        replaceNegativesWithZero(nums);
        assertThat(nums).containsExactly(3, 0, 0, 0, 5);
    }

    @Test
    void arrayWithoutNegativesStaysTheSame() {
        int[] nums = {1, 2, 3};
        replaceNegativesWithZero(nums);
        assertThat(nums).containsExactly(1, 2, 3);
    }

    @Test
    void emptyArrayIsFine() {
        int[] nums = {};
        replaceNegativesWithZero(nums);
        assertThat(nums).isEmpty();
    }
}