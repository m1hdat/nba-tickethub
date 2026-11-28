package com.example.nbatickethub.ui.arena;

import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import com.example.nbatickethub.data.*;
import com.example.nbatickethub.model.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.*;
import org.junit.Test;
import org.junit.runner.RunWith;
import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public class ArenaLoaderCacheInstrumentedTest {
    private <T> T result(java.util.function.Consumer<ArenaPreviewLoader.Callback<T>> action) throws Exception {
        CountDownLatch ready=new CountDownLatch(1);AtomicReference<T> value=new AtomicReference<>();AtomicReference<Exception> failure=new AtomicReference<>();
        InstrumentationRegistry.getInstrumentation().runOnMainSync(()->action.accept((data,error)->{value.set(data);failure.set(error);ready.countDown();}));
        assertTrue(ready.await(90,TimeUnit.SECONDS));if(failure.get()!=null)throw failure.get();return value.get();
    }
    @Test public void sameVenueUsesFreshMatchInventoryAndLatestRequestWins() throws Exception {
        android.content.Context context=InstrumentationRegistry.getInstrumentation().getTargetContext();
        try(ArenaPreviewLoader loader=new ArenaPreviewLoader(new AndroidAssetSource(context.getAssets()),context)) {
            ArenaCatalog catalog=this.<ArenaCatalog>result(callback->loader.catalog(callback));
            ArenaProfile profile=catalog.homeArena("cha");
            java.util.List<Game> games=new java.util.ArrayList<>();
            for(Game game:loader.scheduledGames)if(game.arenaId.equals(profile.id)&&game.seatMapAvailable)games.add(game);
            assertTrue(games.size()>=2);Game first=games.get(0),second=games.get(1);
            ArenaRenderData a=this.<ArenaRenderData>result(callback->loader.arena(profile,first,catalog,callback));
            ArenaRenderData b=this.<ArenaRenderData>result(callback->loader.arena(profile,second,catalog,callback));
            assertSame("Projected quads must be reused",a.scene.seats,b.scene.seats);
            assertEquals(second.id,b.previewGame().id);assertEquals(first.id,a.previewGame().id);
            assertNotSame(a.dataset().inventory,b.dataset().inventory);
            assertFalse(b.dataset().inventory.containsKey(first.id));
            boolean different=false;
            for(Seat seat:a.dataset().seatOrder) {
                GameSeat old=a.dataset().inventory.get(first.id).get(seat.id),fresh=b.dataset().inventory.get(second.id).get(seat.id);
                if(old.price.amountMinor!=fresh.price.amountMinor||old.baseStatus!=fresh.baseStatus)different=true;
            }
            assertTrue("Inventory must be computed for the new match",different);
            CountDownLatch done=new CountDownLatch(1);AtomicInteger stale=new AtomicInteger();AtomicReference<ArenaRenderData> last=new AtomicReference<>();AtomicReference<Exception> error=new AtomicReference<>();
            InstrumentationRegistry.getInstrumentation().runOnMainSync(()->{
                loader.arena(profile,first,catalog,(data,failure)->stale.incrementAndGet());
                loader.arena(profile,second,catalog,(data,failure)->{last.set(data);error.set(failure);done.countDown();});
            });
            assertTrue(done.await(90,TimeUnit.SECONDS));assertNull(error.get());assertEquals(0,stale.get());
            assertEquals(second.id,last.get().previewGame().id);
        }
    }
}
