package eu.faircode.email;

/*
    This file is part of FairEmail.

    FairEmail is free software: you can redistribute it and/or modify
    it under the terms of the GNU General Public License as published by
    the Free Software Foundation, either version 3 of the License, or
    (at your option) any later version.

    FairEmail is distributed in the hope that it will be useful,
    but WITHOUT ANY WARRANTY; without even the implied warranty of
    MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
    GNU General Public License for more details.

    You should have received a copy of the GNU General Public License
    along with FairEmail.  If not, see <http://www.gnu.org/licenses/>.
*/

import static android.app.Activity.RESULT_OK;

import android.app.Dialog;
import android.content.Context;
import android.content.DialogInterface;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.widget.SwitchCompat;

import org.json.JSONException;
import org.json.JSONObject;

public class FragmentDialogNewFolderDefaults extends FragmentDialogBase {
    private static final String[] KEYS = {
            "synchronize", "poll", "download", "notify", "unified", "navigation",
            "hide", "hide_seen", "auto_delete", "auto_classify_source", "auto_classify_target"
    };

    private static final int[] TITLES = {
            R.string.title_synchronize_folder, R.string.title_poll_folder, R.string.title_download_folder,
            R.string.title_notify_folder, R.string.title_unified_folder, R.string.title_navigation_folder,
            R.string.title_hide_folder, R.string.title_hide_seen_folder, R.string.title_auto_delete,
            R.string.title_auto_classify_source, R.string.title_auto_classify_target
    };

    // Same as for a folder that was added without defaults
    private static final boolean[] INITIAL = {
            false, true, true, false, false, false, false, false, false, false, false
    };

    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        Context context = getContext();
        View view = LayoutInflater.from(context).inflate(R.layout.dialog_new_folder_defaults, null);
        final SwitchCompat swEnabled = view.findViewById(R.id.swEnabled);
        final LinearLayout llOptions = view.findViewById(R.id.llOptions);
        final EditText etSyncDays = view.findViewById(R.id.etSyncDays);
        final EditText etKeepDays = view.findViewById(R.id.etKeepDays);

        JSONObject jdefaults = null;
        try {
            String defaults = getArguments().getString("defaults");
            if (defaults != null)
                jdefaults = new JSONObject(defaults);
        } catch (JSONException ex) {
            Log.e(ex);
        }

        final CheckBox[] boxes = new CheckBox[KEYS.length];
        for (int i = 0; i < KEYS.length; i++) {
            boxes[i] = new CheckBox(context);
            boxes[i].setText(TITLES[i]);
            boxes[i].setChecked(jdefaults == null ? INITIAL[i] : jdefaults.optBoolean(KEYS[i], INITIAL[i]));
            llOptions.addView(boxes[i], i);
        }
        if (jdefaults != null && jdefaults.has("sync_days"))
            etSyncDays.setText(jdefaults.optString("sync_days"));
        if (jdefaults != null && jdefaults.has("keep_days"))
            etKeepDays.setText(jdefaults.optString("keep_days"));

        swEnabled.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton button, boolean checked) {
                Helper.setViewsEnabled(llOptions, checked);
            }
        });
        swEnabled.setChecked(jdefaults != null);
        Helper.setViewsEnabled(llOptions, jdefaults != null);

        return new AlertDialog.Builder(context)
                .setView(view)
                .setPositiveButton(android.R.string.ok, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        String defaults = null;
                        if (swEnabled.isChecked())
                            try {
                                JSONObject jdefaults = new JSONObject();
                                for (int i = 0; i < KEYS.length; i++)
                                    jdefaults.put(KEYS[i], boxes[i].isChecked());
                                putDays(jdefaults, "sync_days", etSyncDays);
                                putDays(jdefaults, "keep_days", etKeepDays);
                                defaults = jdefaults.toString();
                            } catch (Throwable ex) {
                                Log.e(ex);
                            }

                        getArguments().putString("defaults", defaults);
                        sendResult(RESULT_OK);
                    }
                })
                .setNegativeButton(android.R.string.cancel, null)
                .create();
    }

    private static void putDays(JSONObject jdefaults, String key, EditText et) throws JSONException {
        String days = et.getText().toString().trim();
        if (!TextUtils.isEmpty(days))
            jdefaults.put(key, Integer.parseInt(days));
    }
}
