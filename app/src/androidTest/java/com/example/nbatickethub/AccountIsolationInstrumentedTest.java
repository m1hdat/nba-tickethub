package com.example.nbatickethub;

import android.content.Context;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import com.example.nbatickethub.data.*;
import com.example.nbatickethub.data.mock.*;
import com.example.nbatickethub.model.*;
import com.example.nbatickethub.state.UiTheme;
import java.util.*;
import org.junit.*;
import org.junit.runner.RunWith;
import static org.junit.Assert.*;

/** Real SQLite/preferences with synthetic UIDs. Does not claim Google/Firebase login coverage. */
@RunWith(AndroidJUnit4.class)
public class AccountIsolationInstrumentedTest {
    private final Context context = new TestStorageContext(InstrumentationRegistry.getInstrumentation().getTargetContext());
    private final AccountScope a = AccountScope.forUid("test-A-" + UUID.randomUUID());
    private final AccountScope b = AccountScope.forUid("test-B-" + UUID.randomUUID());

    @After public void cleanTestOwners() {
        for (AccountScope owner : Arrays.asList(a, b, AccountScope.offline())) {
            context.getSharedPreferences(owner.preferencesName(), Context.MODE_PRIVATE).edit().clear().commit();
            context.deleteDatabase(owner.databaseName());
        }
    }

    @Test public void accountAThenBThenAReopensOwnedProfileThemeAndTickets() throws Exception {
        AssetSource assets = new AndroidAssetSource(context.getAssets());
        ArenaCatalog catalog = new ArenaCatalogReader().load(assets);
        Game game = RubricDemo.game();
        ArenaDataset base = new MockArenaRepository(assets).load("mock/arena-small.json");
        ArenaDataset data = MockMatchSchedule.inventory(base, game, catalog);
        String seat = data.inventory.get(game.id).values().stream()
                .filter(offer -> offer.baseStatus == SeatStatus.AVAILABLE).findFirst().get().seatId;
        ThemePreferences first = new ThemePreferences(context, a);
        assertNull(first.read().teamId);
        first.save(new UiTheme.Settings("lal", false)); first.saveDisplayName("Account A");
        try (BookingStore store = new BookingStore(context, a)) {
            assertTrue(store.orders().isEmpty()); store.book(data, game, Collections.singleton(seat), "SIM-A");
        }
        ThemePreferences second = new ThemePreferences(context, b);
        assertNull(second.read().teamId); assertTrue(second.read().followHome);
        assertNull(second.favoriteTeamId()); assertNull(second.displayName());
        try (BookingStore store = new BookingStore(context, b)) {
            assertTrue(store.orders().isEmpty());
            assertEquals(SeatStatus.AVAILABLE, store.overlay(data, game).inventory.get(game.id).get(seat).baseStatus);
            // Same simulated seat can independently be booked by another local account.
            store.book(data, game, Collections.singleton(seat), "SIM-B");
        }
        second.save(new UiTheme.Settings("bos", true)); second.saveDisplayName("Account B");
        // Reopen real owners instead of reusing the original preference/database instances.
        ThemePreferences reopened = new ThemePreferences(context, a);
        assertEquals("lal", reopened.read().teamId); assertFalse(reopened.read().followHome);
        assertEquals("lal", reopened.favoriteTeamId()); assertEquals("Account A", reopened.displayName());
        try (BookingStore store = new BookingStore(context, a)) {
            assertEquals(1, store.orders().size()); assertEquals("SIM-A", store.orders().get(0).getString("id"));
            assertEquals(SeatStatus.BOOKED, store.overlay(data, game).inventory.get(game.id).get(seat).baseStatus);
        }
        assertEquals("bos", new ThemePreferences(context, b).favoriteTeamId());
        try (BookingStore store = new BookingStore(context, b)) {
            assertEquals("SIM-B", store.orders().get(0).getString("id"));
        }
    }

    @Test public void newUidNeverImportsUnownedLegacyFilesOrUnsafeUidCharacters() throws Exception {
        ThemePreferences legacy = new ThemePreferences(context, AccountScope.offline());
        legacy.save(new UiTheme.Settings("gsw", false)); legacy.saveDisplayName("Unowned offline profile");
        try (BookingStore legacyStore = new BookingStore(context, AccountScope.offline())) {
            legacyStore.getWritableDatabase().execSQL("INSERT INTO orders(id,snapshot) VALUES('legacy','{\"id\":\"legacy\"}')");
        }
        assertNotEquals(AccountScope.offline().databaseName(), a.databaseName());
        assertNotEquals(AccountScope.offline().preferencesName(), a.preferencesName());
        assertNotEquals(a.databaseName(), b.databaseName());
        AccountScope unusual = AccountScope.forUid("../uid/with:characters");
        assertFalse(unusual.databaseName().contains("/"));
        assertFalse(unusual.databaseName().contains(":"));
        assertTrue(AccountScope.forUid("same").sameOwner(AccountScope.forUid("same")));
        assertNull(new ThemePreferences(context, a).read().teamId);
        assertNull(new ThemePreferences(context, a).displayName());
        try (BookingStore store = new BookingStore(context, a)) { assertTrue(store.orders().isEmpty()); }
        assertEquals("gsw", new ThemePreferences(context, AccountScope.offline()).read().teamId);
        try (BookingStore legacyStore = new BookingStore(context, AccountScope.offline())) {
            assertEquals("legacy", legacyStore.orders().get(0).getString("id"));
        }
    }

    @Test public void logoutInvalidatesCallbacksEvenWhenReturningToSameOwner() {
        AccountScope.Lease old = AccountScope.capture(context);
        assertTrue(old.isCurrent(context));
        AccountScope.invalidateSession();
        assertFalse(old.isCurrent(context));
        assertTrue(AccountScope.capture(context).isCurrent(context));
    }

    private static final class TestStorageContext extends android.content.ContextWrapper {
        private final String prefix = "account-test-" + UUID.randomUUID() + "-";
        TestStorageContext(Context base) { super(base); }
        @Override public Context getApplicationContext() { return this; }
        @Override public android.content.SharedPreferences getSharedPreferences(String name, int mode) {
            return super.getSharedPreferences(prefix + name, mode);
        }
        @Override public android.database.sqlite.SQLiteDatabase openOrCreateDatabase(String name, int mode,
                android.database.sqlite.SQLiteDatabase.CursorFactory factory, android.database.DatabaseErrorHandler handler) {
            return super.openOrCreateDatabase(prefix + name, mode, factory, handler);
        }
        @Override public java.io.File getDatabasePath(String name) { return super.getDatabasePath(prefix + name); }
        @Override public boolean deleteDatabase(String name) { return super.deleteDatabase(prefix + name); }
    }
}
