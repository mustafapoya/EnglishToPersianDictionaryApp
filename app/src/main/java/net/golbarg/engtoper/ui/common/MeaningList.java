package net.golbarg.engtoper.ui.common;

import android.content.Context;
import android.graphics.Typeface;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.google.android.material.color.MaterialColors;

import net.golbarg.engtoper.R;
import net.golbarg.engtoper.util.TranslationParser;

import java.util.ArrayList;
import java.util.List;

/** The answer side of a flashcard: the main meaning large, the others in a smaller list under it. */
public final class MeaningList {

    private MeaningList() {
    }

    /**
     * Fills {@code container} with up to {@code max} meanings; subject meanings follow the general ones.
     *
     * @param rtl true when the meanings are Persian
     * @return how many meanings did not fit
     */
    public static int render(LinearLayout container, TranslationParser.Parsed parsed, int max, boolean rtl) {
        List<String> items = new ArrayList<>(parsed.meanings);
        for (TranslationParser.SubjectMeaning subject : parsed.subjects) {
            items.add(subject.meaning + " (" + subject.subject + ")");
        }
        int shown = Math.min(items.size(), max);
        float density = container.getResources().getDisplayMetrics().density;

        container.removeAllViews();
        for (int i = 0; i < shown; i++) {
            boolean main = i == 0;
            if (i == 1) addDivider(container, density);
            String text = items.get(i);
            TextView meaning = new TextView(container.getContext());
            meaning.setText(text);
            meaning.setGravity(Gravity.CENTER);
            meaning.setTextDirection(rtl ? View.TEXT_DIRECTION_RTL : View.TEXT_DIRECTION_LTR);
            meaning.setTextSize(TypedValue.COMPLEX_UNIT_SP, main ? mainTextSize(text) : 18);
            if (main) meaning.setTypeface(Typeface.DEFAULT_BOLD);
            meaning.setTextColor(MaterialColors.getColor(container, main ? R.attr.appTextPrimary : R.attr.appTextSecondary));
            int padding = Math.round((main ? 0 : 5) * density);
            meaning.setPadding(0, padding, 0, padding);
            container.addView(meaning, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        }
        return items.size() - shown;
    }

    /** Some entries are whole explanations rather than a word or two. */
    private static int mainTextSize(String text) {
        if (text.length() <= 24) return 30;
        return text.length() <= 60 ? 24 : 20;
    }

    private static void addDivider(LinearLayout container, float density) {
        Context context = container.getContext();
        View divider = new View(context);
        divider.setBackgroundColor(MaterialColors.getColor(container, R.attr.appCardBorderColor));
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(Math.round(48 * density), Math.round(2 * density));
        params.gravity = Gravity.CENTER_HORIZONTAL;
        params.topMargin = Math.round(16 * density);
        params.bottomMargin = Math.round(11 * density);
        container.addView(divider, params);
    }
}
