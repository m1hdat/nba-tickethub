package com.example.nbatickethub.ui.arena;

import android.graphics.Bitmap;
import android.graphics.drawable.BitmapDrawable;
import android.os.SystemClock;
import android.widget.ImageView;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import com.example.nbatickethub.R;
import org.junit.Test;
import org.junit.runner.RunWith;
import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public class TeamSceneLoadingInstrumentedTest {
    @Test public void rapidHomeChangesPublishOnlyLastSceneAndMissingTeamStaysNeutral() {
        android.content.Context context=InstrumentationRegistry.getInstrumentation().getTargetContext();
        TeamScene loader=new TeamScene(context);
        ImageView image=new ImageView(context);
        ArenaOpenTrace latest=new ArenaOpenTrace("scene-last");
        try {
            InstrumentationRegistry.getInstrumentation().runOnMainSync(()->{
                loader.bind(image,"cha",new ArenaOpenTrace("scene-old"));
                loader.bind(image,"bos",new ArenaOpenTrace("scene-middle"));
                loader.bind(image,"lal",latest);
                assertNull("Cold scene must initially leave a neutral map",image.getDrawable());
                assertFalse(latest.sceneReady);
            });
            long end=SystemClock.uptimeMillis()+20000;
            while(!latest.sceneReady&&SystemClock.uptimeMillis()<end)SystemClock.sleep(10);
            assertTrue(latest.sceneReady);
            Bitmap expected=android.graphics.BitmapFactory.decodeResource(context.getResources(),R.drawable.team_scene_lal);
            InstrumentationRegistry.getInstrumentation().runOnMainSync(()->{
                assertEquals(R.drawable.team_scene_lal,image.getTag());
                assertTrue(image.getDrawable() instanceof BitmapDrawable);
                assertTrue("Old home scene must not replace the newest result",expected.sameAs(((BitmapDrawable)image.getDrawable()).getBitmap()));
                loader.bind(image,null,new ArenaOpenTrace("scene-neutral"));
                assertNull(image.getDrawable());
            });
        } finally {
            InstrumentationRegistry.getInstrumentation().runOnMainSync(loader::close);
        }
    }
}
