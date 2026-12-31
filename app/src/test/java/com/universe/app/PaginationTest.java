package com.universe.app;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class PaginationTest
{
    @Test
    public void firstPageEndIsPageSize()
    {
        assertEquals(20, SearchUtils.nextPageEnd(0, 45, 20));
    }

    @Test
    public void laterPagesContinueFromShownCount()
    {
        assertEquals(40, SearchUtils.nextPageEnd(20, 45, 20));
        assertEquals(45, SearchUtils.nextPageEnd(40, 45, 20));
        assertEquals(45, SearchUtils.nextPageEnd(45, 45, 20));
    }

    @Test
    public void lastPageStopsAtTotal()
    {
        assertEquals(7, SearchUtils.nextPageEnd(0, 7, 20));
        assertEquals(7, SearchUtils.nextPageEnd(20, 7, 20));
    }

    @Test
    public void emptyListHasNoPage()
    {
        assertEquals(0, SearchUtils.nextPageEnd(0, 0, 20));
    }

    @Test
    public void negativeShownCountStartsFromZero()
    {
        assertEquals(20, SearchUtils.nextPageEnd(-5, 30, 20));
        assertEquals(0, SearchUtils.nextPageEnd(-5, 0, 20));
    }

    @Test
    public void zeroOrNegativePageSizeShowsNothingNew()
    {
        assertEquals(5, SearchUtils.nextPageEnd(5, 20, 0));
        assertEquals(5, SearchUtils.nextPageEnd(5, 20, -1));
    }

    @Test
    public void hasMoreMatchesRemainingItems()
    {
        assertTrue(SearchUtils.hasMore(0, 45));
        assertTrue(SearchUtils.hasMore(40, 45));
        assertFalse(SearchUtils.hasMore(45, 45));
        assertFalse(SearchUtils.hasMore(0, 0));
    }

    @Test
    public void pagesCoverEveryItemOnce()
    {
        int total = 45;
        int pageSize = 20;
        int shown = 0;
        int pages = 0;
        while (SearchUtils.hasMore(shown, total))
        {
            int next = SearchUtils.nextPageEnd(shown, total, pageSize);
            assertTrue(next > shown);
            shown = next;
            pages++;
        }
        assertEquals(45, shown);
        assertEquals(3, pages);
    }
}
