package com.example.nbatickethub.state;

import com.example.nbatickethub.data.ArenaDataset;
import com.example.nbatickethub.model.*;
import java.util.Locale;

/** Semantic UI filters; original ticket categories and renderer colors stay unchanged. */
public final class SeatFilters {
    private SeatFilters() { }

    public static String area(ArenaLevel level) {
        String name = level.name.toLowerCase(Locale.ROOT);
        if (name.startsWith("courtside")) return "COURTSIDE";
        if (name.startsWith("lower bowl")) return "LOWER";
        if (name.startsWith("upper bowl")) return "UPPER";
        // Club band does not establish lounge access. P/G retain their ticket category.
        return null;
    }

    public static boolean categoryMatches(ArenaDataset data, Section section,
                                          Section.Category ticket, String filter) {
        return filter == null || filter.equals(ticket.name())
                || filter.equals(area(data.levels.get(section.levelId)));
    }

    public static int count(ArenaDataset data, String match, SeatFinder.Request request) {
        int count = 0;
        for (Seat seat : data.seatOrder) {
            Section section = data.sections.get(data.rows.get(seat.rowId).sectionId);
            GameSeat offer = data.inventory.get(match).get(seat.id);
            Section.Category ticket = offer.ticketCategory == null ? section.category : offer.ticketCategory;
            if (offer.baseStatus == SeatStatus.AVAILABLE && offer.price.amountMinor <= request.budget
                    && (request.levelId == null || request.levelId.equals(section.levelId))
                    && (request.sectionId == null || request.sectionId.equals(section.id))
                    && categoryMatches(data, section, ticket, request.category)) count++;
        }
        return count;
    }
}
