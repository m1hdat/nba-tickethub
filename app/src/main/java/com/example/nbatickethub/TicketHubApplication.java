package com.example.nbatickethub;

import android.app.Application;
import android.app.LocaleManager;
import android.os.Build;
import android.os.LocaleList;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.os.LocaleListCompat;
import java.util.Locale;

/** One English UI, including system date pickers, without changing Vietnam schedule time. */
public final class TicketHubApplication extends Application {
    @Override public void onCreate() {
        super.onCreate();
        Locale.setDefault(Locale.US);
        if (Build.VERSION.SDK_INT >= 33) {
            LocaleManager manager = getSystemService(LocaleManager.class);
            if (!manager.getApplicationLocales().equals(LocaleList.forLanguageTags("en-US")))
                manager.setApplicationLocales(LocaleList.forLanguageTags("en-US"));
        } else AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags("en-US"));
    }
}
