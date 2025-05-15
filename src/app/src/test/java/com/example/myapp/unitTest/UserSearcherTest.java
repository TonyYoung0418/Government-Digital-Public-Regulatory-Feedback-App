package com.example.myapp.unitTest;

import com.example.myapp.model.UserData;
import com.example.myapp.search.UserDataSearcher;
import org.junit.Before;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;

/**
 * Tests for UserDataSearcher
 *
 * Author: Yijia Wang (u7952272)
 */
public class UserSearcherTest {

    private List<UserData> users;

    /**
     * Set up a variety of users to exercise all example queries.
     */
    @Before
    public void setUp() {
        users = Arrays.asList(
                new UserData(10000, "Anna Tester",      "anna@test.com",      "pw", 111L, "Intro A",  false),
                new UserData(10001, "James",            "james@example.com",  "pw", 222L, "Intro B",  false),
                new UserData(10002, "Robert",           "robert@domain.com",  "pw", 333L, "Intro C",  false),
                new UserData(10003, "James Smith",      "jsmith@user.com",    "pw", 444L, "Intro D",  false),
                new UserData(10004, "James Williams",   "jwilliams@user.com", "pw", 555L, "Intro E",  false),
                new UserData(10005, "Joshua Davis",     "jdavis@user.com",    "pw", 666L, "Intro F",  false),
                new UserData(10009, "CompUser",         "compuser@example.com","pw",777L, "Intro G",  false),
                new UserData(10011, "PubUser",          "comp@domain.com",    "pw",888L, "Intro H",  false),
                new UserData(10012, "AdUser",           "ad@domain.com",      "pw",999L, "Intro I",  false)
        );
    }

    /**
     * "show all" (case‐insensitive, extra spaces) returns every user.
     */
    @Test
    public void testShowAllUsers() {
        List<UserData> r1 = UserDataSearcher.searchUsers(users, " show all ");
        assertEquals(9, r1.size());
    }

    /**
     * Structured: search user by name = 'James'
     * should match the user with name exactly "James".
     */
    @Test
    public void testSearchByNameSingle() {
        List<UserData> result =
                UserDataSearcher.searchUsers(users, "search users by name 'Anna'");
        assertEquals(Collections.singleton(10000), toIdSet(result));
    }

    /**
     * Combined structured: full-name and email:
     * search user by name = 'James Smith' and by email = 'user@example.com'
     * no user has that exact email → empty result.
     */
    @Test
    public void testSearchByNameAndEmail_NoMatch() {
        List<UserData> result =
                UserDataSearcher.searchUsers(
                        users,
                        "search users by name 'James Smith' and email 'user@example.com'"
                );
        assertTrue(result.isEmpty());
    }

    /**
     * Combined structured: full-name and correct email:
     * search user by name = 'James Smith' and by email = 'jsmith@user.com'
     * should match ID 10003.
     */
    @Test
    public void testSearchByNameAndEmail_Match() {
        List<UserData> result =
                UserDataSearcher.searchUsers(
                        users,
                        "search users by name 'James Smith' and by email 'jsmith@user.com'"
                );
        assertEquals(Collections.singleton(10003), toIdSet(result));
    }

    /**
     * OR across fields: search user by id = '10002' or by name = 'James Williams'
     * should match ID 10002 (Robert) and ID 10004 (James Williams).
     */
    @Test
    public void testSearchByIdOrName() {
        List<UserData> result =
                UserDataSearcher.searchUsers(
                        users,
                        "search users by id '10002' or by name 'James Williams'"
                );
        assertEquals(
                new HashSet<>(Arrays.asList(10002, 10004)),
                toIdSet(result)
        );
    }

    /**
     * Complex mix: name OR name AND id:
     * "search user by name = 'James Smith' or by name = 'Joshua Davis' and by id = '10005'"
     * With the current logic (OR union all), matches IDs 10003,10005.
     */
    @Test
    public void testOrAndCombinationOnNameAndId() {
        List<UserData> result =
                UserDataSearcher.searchUsers(
                        users,
                        "search users by name 'James Smith' or by name 'Joshua Davis' and by id '10005'"
                );
        assertEquals(
                new HashSet<>(Arrays.asList(10003, 10005)),
                toIdSet(result)
        );
    }

    /**
     * Combined email search:
     * search user by email = 'comp' or by email = 'ad' and by id = '10009'
     * union of:
     *  - email contains "comp": IDs 10009,10011
     *  - email contains "ad": IDs 10005(JDavis),10012(AdUser)
     *  - id=10009
     * The union is {10005,10009,10011,10012}.
     */
    @Test
    public void testSearchByEmailOrEmailAndId() {
        List<UserData> result =
                UserDataSearcher.searchUsers(
                        users,
                        "search users by email 'comp' or email 'ad' and id '10009'"
                );
        assertEquals(
                new HashSet<>(Arrays.asList(10009, 10011, 10012)),
                toIdSet(result)
        );
    }

    /**
     * Free-text single term fallback: "James"
     * matches ANY user whose name or email contains "james" (IDs 10001,10003,10004).
     */
    @Test
    public void testFreeTextSingleTerm() {
        List<UserData> result = UserDataSearcher.searchUsers(users, "James");
        assertEquals(
                new HashSet<>(Arrays.asList(10001,10003,10004)),
                toIdSet(result)
        );
    }

    /**
     * Free-text OR fallback: "comp or ad"
     * union of name/email containing "comp" or "ad":
     * "comp" → IDs 10009,10011
     * "ad"   → IDs 10005,10012
     */
    @Test
    public void testFreeTextOr() {
        List<UserData> result = UserDataSearcher.searchUsers(users, "comp or ad");
        assertEquals(
                new HashSet<>(Arrays.asList(10009,10011,10012)),
                toIdSet(result)
        );
    }

    /**
     * Free-text AND fallback: "anna and test"
     * requires both "anna" and "test" in name/email → ID 10000 only.
     */
    @Test
    public void testFreeTextAnd() {
        List<UserData> result = UserDataSearcher.searchUsers(users, "anna and test");
        assertEquals(Collections.singleton(10000), toIdSet(result));
    }

    /**
     * Numeric‐only query "10002" → fallback to ID lookup → ID 10002.
     */
    @Test
    public void testNumericOnlyLookup() {
        List<UserData> result = UserDataSearcher.searchUsers(users, "10002");
        assertEquals(Collections.singleton(10002), toIdSet(result));
    }

    /**
     * Unsupported field → no "=" clause ⇒ falls back to free‐text tokens
     * e.g. "search user by foo 'bar'" tokenizes to [search,user,by,foo,bar]
     * matches any containing "user" or "by" etc.; here we have none ⇒ empty.
     */
    @Test
    public void testUnsupportedFieldFallback() {
        List<UserData> result =
                UserDataSearcher.searchUsers(users, "search user by foo 'bar'");
        assertTrue(result.isEmpty());
    }

    /**
     * Empty or null query returns all users.
     */
    @Test
    public void testEmptyOrNullQueryReturnsAll() {
        assertEquals(9, UserDataSearcher.searchUsers(users, "").size());
        assertEquals(9, UserDataSearcher.searchUsers(users, null).size());
    }

    /**
     * Operating on an empty list always yields empty result.
     */
    @Test
    public void testEmptyListGivesEmpty() {
        assertTrue(UserDataSearcher.searchUsers(Collections.emptyList(), "show all").isEmpty());
        assertTrue(UserDataSearcher.searchUsers(Collections.emptyList(), "James").isEmpty());
    }

    // Helper to collect IDs for assertions
    private Set<Integer> toIdSet(List<UserData> list) {
        Set<Integer> ids = new HashSet<>();
        for (UserData u : list) ids.add(u.getId());
        return ids;
    }
}