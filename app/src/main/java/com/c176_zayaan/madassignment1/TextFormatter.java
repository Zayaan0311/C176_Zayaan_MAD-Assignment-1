package com.c176_zayaan.madassignment1;

import android.graphics.Typeface;
import android.text.Spannable;
import android.text.SpannableString;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.style.StyleSpan;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class TextFormatter {

    /**
     * Formats text by converting any substrings enclosed in **bold** markers
     * into bold spannable text.
     *
     * @param text Input string with **bold** markers.
     * @return SpannableString with bold style applied.
     */
    public static SpannableString formatText(String text) {
        if (text == null || text.trim().isEmpty()) {
            return new SpannableString("");
        }

        SpannableString spannableString = new SpannableString(text);
        Pattern boldPattern = Pattern.compile("\\*\\*(.*?)\\*\\*");
        Matcher matcher = boldPattern.matcher(spannableString);

        while (matcher.find()) {
            String boldText = matcher.group(1);
            if (boldText == null) continue;

            String newText = spannableString.toString().replace("**" + boldText + "**", boldText);
            spannableString = new SpannableString(newText);

            int start = newText.indexOf(boldText);
            int end = start + boldText.length();

            spannableString.setSpan(new StyleSpan(Typeface.BOLD), start, end, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);

            matcher = boldPattern.matcher(spannableString);
        }

        return spannableString;
    }

    public static SpannableStringBuilder getBoldSpannableText(String input) {
        SpannableStringBuilder builder = new SpannableStringBuilder();
        Pattern pattern = Pattern.compile("\\*\\*(.*?)\\*\\*");
        Matcher matcher = pattern.matcher(input);

        int lastIndex = 0;
        while (matcher.find()) {
            int start = matcher.start();
            int end = matcher.end();

            builder.append(input.substring(lastIndex, start));

            String boldText = matcher.group(1);
            if (boldText != null) {
                SpannableString spannable = new SpannableString(boldText);
                spannable.setSpan(new StyleSpan(Typeface.BOLD), 0, boldText.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                builder.append(spannable);
            }

            lastIndex = end;
        }

        if (lastIndex < input.length()) {
            builder.append(input.substring(lastIndex));
        }

        return builder;
    }
}
