/*
 * This is the source code of Telegram for Android v. 7.x.x.
 * It is licensed under GNU GPL v. 2 or later.
 * You should have received a copy of the license in this archive (see LICENSE).
 *
 * Copyright Nikolai Kudashov, 2013-2020.
 */

package org.telegram.messenger;

import android.os.Build;

import com.exteragram.messenger.ExteraConfig;

public class BuildVars {

    public static boolean DEBUG_VERSION = BuildConfig.BUILD_TYPE.equals("debug");
    public static boolean LOGS_ENABLED = ExteraConfig.getLogging();
    public static boolean DEBUG_PRIVATE_VERSION = false;
    public static boolean USE_CLOUD_STRINGS = true;
    public static boolean CHECK_UPDATES = false;
    public static boolean NO_SCOPED_STORAGE = Build.VERSION.SDK_INT <= 29;
    public static boolean PM_BUILD = BuildConfig.IS_PM_BUILD;
    public static boolean IS_LITE_VERSION = BuildConfig.FLAVOR.contains("lite");
    public static int BUILD_VERSION;
    public static String BUILD_VERSION_STRING;

    public static int getExteraAppId() {
        return icu.xperia.music.ApiCredentials.getId();
    }

    public static String getExteraAppHash() {
        return icu.xperia.music.ApiCredentials.getHash();
    }

    // SafetyNet key for Google Identity SDK, set it to empty to disable
    public static String SAFETYNET_KEY = "";
    public static String GITHUB_APP_URL = "https://github.com/exteraSquad/exteraGram/releases/latest";
    public static String RELEASES_URL = "https://t.me/exteraReleases";
    public static String GOOGLE_AUTH_CLIENT_ID = "760348033671-81kmi3pi84p11ub8hp9a1funsv0rn2p9.apps.googleusercontent.com";

    // You can use this flag to disable Google Play Billing (If you're making fork and want it to be in Google Play)
    public static boolean IS_BILLING_UNAVAILABLE = PM_BUILD;

    // works only on official app ids, disable on your forks
    public static boolean SUPPORTS_PASSKEYS = false;
    // the second main tab: News, or Contacts as before them

    public static boolean SUPPORTS_FPNV = false;

    static {
        BUILD_VERSION = BuildConfig.VERSION_CODE;
        BUILD_VERSION_STRING = BuildConfig.VERSION_NAME;
    }

    public static boolean useInvoiceBilling() {
        return true;
    }

    private static boolean hasDirectCurrency() {
        return false;
    }

    public static boolean isBetaApp() {
        return DEBUG_VERSION;
    }

    public static String getSmsHash() {
        return DEBUG_VERSION ? "O2P2z+/jBpJ" : "oLeq9AcOZkT";
    }
}
