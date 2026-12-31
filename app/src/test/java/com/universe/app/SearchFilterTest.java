package com.universe.app;

import org.junit.Test;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class SearchFilterTest
{
    private Map<String, String> profile(String key, String name, String userId)
    {
        Map<String, String> profile = new HashMap<>();
        profile.put("key", key);
        profile.put("name", name);
        profile.put("userId", userId);
        return profile;
    }

    @Test
    public void filtersByUserIdIgnoringCase()
    {
        Map<String, String> rakib = profile("u1", "Rakib Hasan", "Rakib_01");
        Map<String, String> nusrat = profile("u2", "Nusrat Jahan", "nusrat.22");
        List<Map<String, String>> result = SearchUtils.filterProfiles(Arrays.asList(rakib, nusrat), "RAKIB", null);
        assertEquals(1, result.size());
        assertEquals("u1", result.get(0).get("key"));
    }

    @Test
    public void filtersByNameIgnoringCase()
    {
        Map<String, String> rakib = profile("u1", "Rakib Hasan", "Rakib_01");
        Map<String, String> nusrat = profile("u2", "Nusrat Jahan", "nusrat.22");
        List<Map<String, String>> result = SearchUtils.filterProfiles(Arrays.asList(rakib, nusrat), "jahan", null);
        assertEquals(1, result.size());
        assertEquals("u2", result.get(0).get("key"));
    }

    @Test
    public void trimsQueryBeforeMatching()
    {
        Map<String, String> rakib = profile("u1", "Rakib Hasan", "Rakib_01");
        List<Map<String, String>> result = SearchUtils.filterProfiles(Arrays.asList(rakib), "  rakib_01  ", null);
        assertEquals(1, result.size());
        assertEquals("u1", result.get(0).get("key"));
    }

    @Test
    public void emptyOrBlankQueryReturnsAllProfiles()
    {
        Map<String, String> rakib = profile("u1", "Rakib Hasan", "Rakib_01");
        Map<String, String> nusrat = profile("u2", "Nusrat Jahan", "nusrat.22");
        List<Map<String, String>> profiles = Arrays.asList(rakib, nusrat);
        assertEquals(2, SearchUtils.filterProfiles(profiles, "", null).size());
        assertEquals(2, SearchUtils.filterProfiles(profiles, "   ", null).size());
        assertEquals(2, SearchUtils.filterProfiles(profiles, null, null).size());
    }

    @Test
    public void excludesCurrentUserProfile()
    {
        Map<String, String> rakib = profile("u1", "Rakib Hasan", "Rakib_01");
        Map<String, String> nusrat = profile("u2", "Nusrat Jahan", "nusrat.22");
        List<Map<String, String>> result = SearchUtils.filterProfiles(Arrays.asList(rakib, nusrat), "", "u1");
        assertEquals(1, result.size());
        assertEquals("u2", result.get(0).get("key"));
        assertTrue(SearchUtils.filterProfiles(Arrays.asList(rakib), "rakib", "u1").isEmpty());
    }

    @Test
    public void returnsNoResultsWhenNothingMatches()
    {
        Map<String, String> rakib = profile("u1", "Rakib Hasan", "Rakib_01");
        assertTrue(SearchUtils.filterProfiles(Arrays.asList(rakib), "missing", null).isEmpty());
    }

    @Test
    public void handlesNullFieldsAndNullInput()
    {
        Map<String, String> blank = new HashMap<>();
        Map<String, String> nullFields = new HashMap<>();
        nullFields.put("key", "u3");
        nullFields.put("name", null);
        nullFields.put("userId", null);
        List<Map<String, String>> profiles = Arrays.asList(null, blank, nullFields);
        assertTrue(SearchUtils.filterProfiles(profiles, "abc", null).isEmpty());
        assertEquals(2, SearchUtils.filterProfiles(profiles, "", null).size());
        assertTrue(SearchUtils.filterProfiles(null, "abc", null).isEmpty());
    }

    @Test
    public void displayLabelPrefersUserIdThenName()
    {
        assertEquals("Rakib_01", SearchUtils.displayLabel(profile("u1", "Rakib Hasan", "Rakib_01")));
        assertEquals("Rakib Hasan", SearchUtils.displayLabel(profile("u1", "Rakib Hasan", "")));
        assertEquals("", SearchUtils.displayLabel(profile("u1", null, null)));
        assertEquals("", SearchUtils.displayLabel(null));
    }
}
