/*
 * Xperia Music, based on exteraGram (https://github.com/exteraSquad/exteraGram).
 * Licensed under the GNU GPL v. 3 or later.
 */

package icu.xperia.music;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.text.InputFilter;
import android.text.InputType;
import android.widget.LinearLayout;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.ApplicationLoader;
import org.telegram.messenger.BuildConfig;
import org.telegram.messenger.LocaleController;
import org.telegram.messenger.R;
import org.telegram.messenger.UserConfig;
import org.telegram.messenger.browser.Browser;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.Components.LayoutHelper;
import org.telegram.ui.Components.OutlineEditText;

/** api_id / api_hash entered by the user on the login screen; falls back to the values from the build. */
public final class ApiCredentials {

    private static final String PREFS = "api_credentials";
    private static final String KEY_ID = "api_id";
    private static final String KEY_HASH = "api_hash";

    private ApiCredentials() {
    }

    private static SharedPreferences prefs() {
        return ApplicationLoader.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    private static boolean hasSaved() {
        return ApplicationLoader.applicationContext != null && isValid(prefs().getInt(KEY_ID, 0), prefs().getString(KEY_HASH, ""));
    }

    private static boolean isValid(int id, String hash) {
        return id > 1 && hash != null && hash.matches("[0-9a-f]{32}");
    }

    public static int getId() {
        return hasSaved() ? prefs().getInt(KEY_ID, 0) : BuildConfig.APP_ID;
    }

    public static String getHash() {
        return hasSaved() ? prefs().getString(KEY_HASH, "") : BuildConfig.APP_HASH;
    }

    public static boolean isConfigured() {
        return isValid(getId(), getHash());
    }

    /** Sessions are bound to the api_id they were created with, so it is only editable while logged out. */
    public static boolean canEdit() {
        return UserConfig.getActivatedAccountsCount() == 0;
    }

    public static void showDialog(Activity activity) {
        if (activity == null || activity.isFinishing()) {
            return;
        }
        OutlineEditText idField = new OutlineEditText(activity);
        idField.setHint("api_id");
        idField.getEditText().setInputType(InputType.TYPE_CLASS_NUMBER);
        idField.getEditText().setFilters(new InputFilter[]{new InputFilter.LengthFilter(10)});

        OutlineEditText hashField = new OutlineEditText(activity);
        hashField.setHint("api_hash");
        hashField.getEditText().setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);

        if (hasSaved()) {
            idField.getEditText().setText(String.valueOf(getId()));
            hashField.getEditText().setText(getHash());
        }

        LinearLayout layout = new LinearLayout(activity);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.addView(idField, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, 58, 24, 12, 24, 0));
        layout.addView(hashField, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, 58, 24, 12, 24, 8));

        AlertDialog dialog = new AlertDialog.Builder(activity)
                .setTitle(LocaleController.getString(R.string.ApiCredentialsTitle))
                .setMessage(LocaleController.getString(R.string.ApiCredentialsInfo))
                .setView(layout)
                .setPositiveButton(LocaleController.getString(R.string.Save), (d, which) -> {
                    int id = 0;
                    try {
                        id = Integer.parseInt(idField.getEditText().getText().toString().trim());
                    } catch (NumberFormatException ignore) {
                    }
                    String hash = hashField.getEditText().getText().toString().trim().toLowerCase(java.util.Locale.ROOT);
                    if (id <= 1) {
                        AndroidUtilities.shakeViewSpring(idField);
                        return;
                    }
                    if (!isValid(id, hash)) {
                        AndroidUtilities.shakeViewSpring(hashField);
                        return;
                    }
                    if (!prefs().edit().putInt(KEY_ID, id).putString(KEY_HASH, hash).commit()) {
                        return;
                    }
                    d.dismiss();
                    // The native network layer reads api_id only once, when the process starts.
                    restart(activity);
                })
                .setNegativeButton(LocaleController.getString(R.string.Cancel), (d, which) -> d.dismiss())
                .setNeutralButton(LocaleController.getString(R.string.ApiCredentialsGet), (d, which) ->
                        Browser.openUrl(activity, "https://my.telegram.org/apps"))
                .create();
        dialog.setDismissDialogByButtons(false);
        dialog.show();
    }

    private static void restart(Activity activity) {
        Intent launch = activity.getPackageManager().getLaunchIntentForPackage(activity.getPackageName());
        if (launch == null || launch.getComponent() == null) {
            return;
        }
        Intent intent = Intent.makeRestartActivityTask(launch.getComponent());
        intent.setPackage(activity.getPackageName());
        activity.startActivity(intent);
        Runtime.getRuntime().exit(0);
    }
}
