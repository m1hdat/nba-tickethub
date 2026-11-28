package com.example.nbatickethub.data;

import com.example.nbatickethub.ui.arena.TicketTeams;
import org.junit.Test;
import java.nio.file.*;
import static org.junit.Assert.*;

public class TicketTeamsTest {
    private ArenaCatalog catalog() throws Exception {
        Path root=Files.isDirectory(Path.of("src/main/assets"))?Path.of("src/main/assets"):Path.of("app/src/main/assets");
        return new ArenaCatalogReader().load(name->Files.newInputStream(root.resolve(name)));
    }
    @Test public void oldTicketRestoresBothLogosWithoutItsGameInTheSchedule() throws Exception {
        ArenaCatalog c=catalog();String title="Los Angeles Lakers @ Golden State Warriors";
        assertEquals("lal",TicketTeams.find(c.themes,"",title,true).teamId);
        assertEquals("gsw",TicketTeams.find(c.themes,"gsw",title,false).teamId);
        assertEquals("mia",TicketTeams.find(c.themes,"","Heat @ Cavaliers",true).teamId);
        assertEquals("cle",TicketTeams.find(c.themes,"","MIA @ CLE",false).teamId);
    }
    @Test public void snapshotIdWinsAndUnknownIdentityIsNeverGuessed() throws Exception {
        ArenaCatalog c=catalog();assertEquals("bos",TicketTeams.find(c.themes,"bos","Lakers @ Warriors",true).teamId);
        assertNull(TicketTeams.find(c.themes,"","Los Angeles @ Warriors",true));
        assertNull(TicketTeams.find(c.themes,"","Unrecognized ticket",true));
    }
}
