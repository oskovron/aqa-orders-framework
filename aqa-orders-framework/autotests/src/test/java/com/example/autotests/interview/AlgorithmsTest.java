package com.example.autotests.interview;

import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;

class AlgorithmsTest {

    // ---------- Problem 1: Two Sum ----------
    // Given an int array and a target, return the indices of the two numbers that add up to target.
    // Exactly one solution exists. You may not use the same element twice.
    // Example: nums = [2, 7, 11, 15], target = 9  ->  [0, 1]  (because 2 + 7 = 9)
    //
    // Time complexity:  ?
    // Space complexity: ?
    static int[] twoSum(int[] nums, int target) {
        for (int i = 0; i < nums.length; i++) {
            for (int j = i + 1; j < nums.length; j++) {
                if (nums[i] + nums[j] == target) {
                    return new int[]{i, j};
                }
            }
        }
        throw new IllegalArgumentException("no pair");
    }

    static int[] twoSumFast(int[] nums, int target) {
        Map<Integer, Integer> seen = new HashMap<>();
        for (int i = 0; i < nums.length; i++) {
            int x = target - nums[i];
            if (!seen.containsKey(x)) {
                seen.put(nums[i], i);
            } else {
                return new int[]{seen.get(x), i};
            }
        }
        throw new IllegalArgumentException("no pair");
    }

    // ---------- Problem 2: Valid Anagram ----------
    // Return true if t uses exactly the same letters as s, the same number of times.
    // Only lowercase English letters.
    // Example: "anagram", "nagaram" -> true;  "rat", "car" -> false
    //
    // Time complexity:  ?
    // Space complexity: ?
    static boolean isAnagram(String s, String t) {
        if (s.length() != t.length()) {
            return false;
        }
        return sortLettersAlphabetically(s).compareTo(sortLettersAlphabetically(t)) == 0;
    }

    static String sortLettersAlphabetically(String word) {
        char[] charArray = word.toCharArray();
        Arrays.sort(charArray);
        return Arrays.toString(charArray);
    }

    // Same task, without sorting: count letters in a table of 26 cells. aab abb
//    static boolean isAnagramFast(String s, String t) {
//        if (s.length() != t.length()) {
//            return false;
//        }
//        int[] counts = new int[26];
//        for (char c : s.toCharArray()) {
//            int charIndexInArray = getCharIndexInArray(c);
//            counts[charIndexInArray]++;
//        }
//
//        for (char c : t.toCharArray()) {
//            int charIndex= getCharIndexInArray(c);
//            counts[charIndex]--;
//        }
//        return Arrays.stream(counts).allMatch(x -> x==0);
//    }

    static int getCharIndexInArray(char c) {
        return c - 'a';
    }

    static boolean isAnagramFast(String s, String t) {
        if (s.length() != t.length()) {
            return false;
        }
        HashMap<Character, Integer> counts = new HashMap<>();

        for (char c : s.toCharArray()) {
            counts.merge(c, 1, Integer::sum);
        }

        for (char c : t.toCharArray()) {
            counts.merge(c, -1, Integer::sum);
        }
        return counts.values().stream().allMatch(v -> v == 0);
    }

    // ---------- Tests (don't change) ----------

    @Test
    void twoSumFindsPairAtStart() {
        assertThat(twoSum(new int[]{2, 7, 11, 15}, 9)).containsExactlyInAnyOrder(0, 1);
    }

    @Test
    void twoSumFindsPairInMiddle() {
        assertThat(twoSum(new int[]{3, 2, 4}, 6)).containsExactlyInAnyOrder(1, 2);
    }

    @Test
    void twoSumHandlesDuplicateValues() {
        assertThat(twoSum(new int[]{3, 3}, 6)).containsExactlyInAnyOrder(0, 1);
    }

    @Test
    void twoSumFindsPairThatAreNotNeighbours() {
        assertThat(twoSum(new int[]{1, 5, 3}, 4)).containsExactlyInAnyOrder(0, 2);
    }

    @Test
    void twoSumFastFindsPairAtStart() {
        assertThat(twoSumFast(new int[]{2, 7, 11, 15}, 9)).containsExactlyInAnyOrder(0, 1);
    }

    @Test
    void twoSumFastFindsPairInMiddle() {
        assertThat(twoSumFast(new int[]{3, 2, 4}, 6)).containsExactlyInAnyOrder(1, 2);
    }

    @Test
    void twoSumFastHandlesDuplicateValues() {
        assertThat(twoSumFast(new int[]{3, 3}, 6)).containsExactlyInAnyOrder(0, 1);
    }

    @Test
    void twoSumFastFindsPairThatAreNotNeighbours() {
        assertThat(twoSumFast(new int[]{1, 5, 3}, 4)).containsExactlyInAnyOrder(0, 2);
    }

    @Test
    void anagramTrue() {
        assertThat(isAnagram("anagram", "nagaram")).isTrue();
    }

    @Test
    void anagramFalseDifferentLetters() {
        assertThat(isAnagram("rat", "car")).isFalse();
    }

    @Test
    void anagramFalseDifferentLength() {
        assertThat(isAnagram("ab", "a")).isFalse();
    }

    @Test
    void anagramTrueForEmptyStrings() {
        assertThat(isAnagram("", "")).isTrue();
    }

    @Test
    void anagramFastTrue() {
        assertThat(isAnagramFast("anagram", "nagaram")).isTrue();
    }

    @Test
    void anagramFastFalseDifferentLetters() {
        assertThat(isAnagramFast("rat", "car")).isFalse();
    }

    @Test
    void anagramFastFalseDifferentLength() {
        assertThat(isAnagramFast("ab", "a")).isFalse();
    }

    @Test
    void anagramFastTrueForEmptyStrings() {
        assertThat(isAnagramFast("", "")).isTrue();
    }

    @Test
    void anagramFastFalseSameLettersDifferentCounts() {
        // same letters a and b, but "aab" has two a's and "abb" has two b's
        assertThat(isAnagramFast("aab", "abb")).isFalse();
    }
}