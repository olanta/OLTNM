package app.oltnm

import app.oltnm.ui.screens.search.SearchTab
import app.oltnm.ui.screens.search.searchTabForQuery
import org.junit.Assert.assertEquals
import org.junit.Test

class SearchTabTest {
    @Test
    fun freeTextOpensPosts() {
        assertEquals(SearchTab.Posts, searchTabForQuery("oltnm android"))
        assertEquals(SearchTab.Posts, searchTabForQuery("from:someone release notes"))
    }

    @Test
    fun mentionOpensAccounts() {
        assertEquals(SearchTab.Accounts, searchTabForQuery("@oltnm"))
        assertEquals(SearchTab.Accounts, searchTabForQuery("  @user@example.social  "))
    }

    @Test
    fun hashtagOpensHashtags() {
        assertEquals(SearchTab.Hashtags, searchTabForQuery("#android"))
    }
}
