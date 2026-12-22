package com.example.fatin.foodbasket;

import android.content.Context;
import android.security.NetworkSecurityPolicy;
import android.widget.EditText;
import androidx.test.core.app.ActivityScenario;
import androidx.test.filters.SdkSuppress;
import androidx.test.platform.app.InstrumentationRegistry;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import org.junit.Test;
import org.junit.runner.RunWith;

import static org.junit.Assert.*;

/**
 * Instrumented test, which will execute on an Android device.
 *
 * @see <a href="http://d.android.com/tools/testing">Testing documentation</a>
 */
@RunWith(AndroidJUnit4.class)
public class ExampleInstrumentedTest {
    @Test
    public void useAppContext() throws Exception {
        // Context of the app under test.
        Context appContext = InstrumentationRegistry.getInstrumentation().getTargetContext();

        assertEquals("com.example.fatin.foodbasket", appContext.getPackageName());
    }

    @Test
    @SdkSuppress(minSdkVersion = 24)
    public void debugDraftBridgeAllowsCleartextOnlyOnIpv4Loopback() {
        NetworkSecurityPolicy policy = NetworkSecurityPolicy.getInstance();
        assertTrue(policy.isCleartextTrafficPermitted("127.0.0.1"));
        assertFalse(policy.isCleartextTrafficPermitted("api.openai.com"));
    }

    @Test
    public void postingScreenOpensWithEditableDraftAndManualPickup() {
        try (ActivityScenario<ImageCapture> scenario = ActivityScenario.launch(ImageCapture.class)) {
            scenario.onActivity(activity -> {
                EditText title = activity.findViewById(R.id.listingTitle);
                EditText pickup = activity.findViewById(R.id.buildingName);
                assertEquals("", title.getText().toString());
                assertEquals("", pickup.getText().toString());
                title.setText("Apples");
                pickup.setText("Library");
                assertEquals("Apples", title.getText().toString());
                assertEquals("Library", pickup.getText().toString());
            });
        }
    }
}
