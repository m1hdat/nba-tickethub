package com.example.nbatickethub.data;

import com.example.nbatickethub.model.*;
import java.util.*;
import org.junit.Test;
import static org.junit.Assert.*;

public class VenueInventoryTest {
    private List<GameSeat> offers(ArenaDataset base) {
        return new ArrayList<>(base.inventory.get(base.games.keySet().iterator().next()).values());
    }
    private ArenaDataset update(ArenaDataset base, List<GameSeat> offers) {
        return base.withInventory(new ArrayList<>(base.teams.values()),
                Collections.singletonList(base.games.values().iterator().next()),offers);
    }
    @Test public void offersChangeWithoutMutatingValidatedGeometryOrOldInventory() throws Exception {
        ArenaDataset base=TestAssets.small();List<GameSeat> offers=offers(base);GameSeat old=offers.get(0);
        offers.set(0,new GameSeat(old.gameId,old.seatId,SeatStatus.BOOKED,
                new Money(old.price.amountMinor+777,old.price.currencyCode),old.provenance,old.ticketCategory));
        ArenaDataset updated=update(base,offers);
        assertSame(base.geometry,updated.geometry);assertSame(base.seatOrder,updated.seatOrder);
        assertSame(old,base.inventory.get(old.gameId).get(old.seatId));
        assertEquals(old.price.amountMinor+777,updated.inventory.get(old.gameId).get(old.seatId).price.amountMinor);
        assertEquals(SeatStatus.BOOKED,updated.inventory.get(old.gameId).get(old.seatId).baseStatus);
    }
    @Test public void invalidInventoryStillRejectsUnknownMissingAndDuplicateSeats() throws Exception {
        ArenaDataset base=TestAssets.small();List<GameSeat> offers=offers(base);GameSeat old=offers.get(0);
        offers.set(0,new GameSeat(old.gameId,"unknown-seat",old.baseStatus,old.price,old.provenance));
        assertThrows(IllegalArgumentException.class,()->update(base,offers));
        List<GameSeat> missing=offers(base);missing.remove(0);
        assertThrows(IllegalArgumentException.class,()->update(base,missing));
        List<GameSeat> duplicate=offers(base);duplicate.add(duplicate.get(0));
        assertThrows(IllegalArgumentException.class,()->update(base,duplicate));
    }
    @Test public void newMatchCannotUseAnotherArena() throws Exception {
        ArenaDataset base=TestAssets.small();Game original=base.games.values().iterator().next();
        Game wrong=new Game(original.id,original.homeTeamId,original.awayTeamId,"another-arena",original.displayTime,original.provenance);
        assertThrows(IllegalArgumentException.class,()->base.withInventory(new ArrayList<>(base.teams.values()),Collections.singletonList(wrong),offers(base)));
    }
}
