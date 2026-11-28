package com.example.nbatickethub.data;

import com.example.nbatickethub.model.ArenaTheme;
import com.example.nbatickethub.state.UiTheme;
import com.example.nbatickethub.data.mock.RubricDemo;
import com.example.nbatickethub.data.mock.MockMatchSchedule;
import com.example.nbatickethub.geometry.ArenaSceneCompiler;
import java.nio.file.*;
import org.junit.Test;
import static org.junit.Assert.*;

public class UiThemeTest {
    private ArenaCatalog catalog() throws Exception {
        Path root = Paths.get("src/main/assets");
        if (!Files.isDirectory(root)) root = Paths.get("app/src/main/assets");
        final Path assets = root;
        return new ArenaCatalogReader().load(name -> Files.newInputStream(assets.resolve(name)));
    }
    private void check(UiTheme theme) {
        assertTrue(ArenaTheme.contrast(theme.accent, UiTheme.SURFACE) >= 3);
        assertTrue(ArenaTheme.contrast(theme.accent, UiTheme.RAISED) >= 3);
        assertTrue(ArenaTheme.contrast(theme.accent, theme.onAccent) >= 4.5);
        assertTrue(ArenaTheme.contrast(theme.accentText, UiTheme.RAISED) >= 4.5);
        assertTrue(ArenaTheme.contrast(UiTheme.TEXT, theme.hero) >= 4.5);
        assertTrue(ArenaTheme.contrast(UiTheme.MUTED, UiTheme.SURFACE) >= 4.5);
    }
    @Test public void allThirtyTeamsAndMidnightMeetContrastOnActualSurfaces() throws Exception {
        ArenaCatalog catalog = catalog(); assertEquals(30, catalog.themes.size());
        check(UiTheme.resolve(catalog, new UiTheme.Settings(null, true), null, false));
        for (ArenaTheme team : catalog.themes) {
            int primary = team.primaryColor, secondary = team.secondaryColor;
            UiTheme palette = UiTheme.resolve(catalog, new UiTheme.Settings(team.teamId, false), null, false);
            assertEquals(team.teamId, palette.teamId); check(palette);
            assertEquals(primary, team.primaryColor); assertEquals(secondary, team.secondaryColor);
        }
    }
    @Test public void resolverFollowsHomeOnlyInBookingAndInvalidIdsFallBack() throws Exception {
        ArenaCatalog catalog = catalog();
        assertEquals("lal", UiTheme.resolve(catalog, new UiTheme.Settings("lal", true), "nyk", false).teamId);
        assertEquals("nyk", UiTheme.resolve(catalog, new UiTheme.Settings("lal", true), "nyk", true).teamId);
        assertEquals("lal", UiTheme.resolve(catalog, new UiTheme.Settings("lal", false), "nyk", true).teamId);
        assertNull(UiTheme.resolve(catalog, new UiTheme.Settings("invalid", false), null, false).teamId);
        assertNull(UiTheme.resolve(catalog, new UiTheme.Settings("lal", true), "invalid", true).teamId);
    }
    @Test public void rubricFixtureProjectsExactlyTwoHundredUniqueInteractiveQuads() throws Exception {
        ArenaCatalog catalog = catalog();
        ArenaDataset data = MockMatchSchedule.inventory(TestAssets.small(), RubricDemo.game(), catalog);
        com.example.nbatickethub.geometry.ArenaScene scene = new ArenaSceneCompiler().compile(RubricDemo.profile(catalog), data);
        assertEquals(200, scene.seats.size()); assertEquals(200, data.seats.size());
        java.util.Set<com.example.nbatickethub.model.PositionKind> kinds = new java.util.HashSet<>();
        java.util.Set<com.example.nbatickethub.model.SeatStatus> statuses = new java.util.HashSet<>();
        com.example.nbatickethub.geometry.SeatHitTester hit = new com.example.nbatickethub.geometry.SeatHitTester(scene);
        for (com.example.nbatickethub.model.Seat seat : data.seatOrder) {
            kinds.add(seat.kind); statuses.add(data.inventory.get(RubricDemo.MATCH_ID).get(seat.id).baseStatus);
            com.example.nbatickethub.model.SeatGeometry quad = scene.seats.get(seat.geometryIndex);
            assertEquals(seat.geometryIndex, hit.find(quad.bounds.centerX(), quad.bounds.centerY()));
        }
        assertEquals(2, kinds.size()); assertEquals(3, statuses.size());
    }
}
