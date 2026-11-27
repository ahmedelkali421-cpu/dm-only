package com.dmonly.app;

import android.net.Uri;

import java.util.List;
import java.util.Set;

/** منع الإعلانات والتتبع، وتنظيف الروابط الخارجية. */
final class Privacy {

    private Privacy() {
    }

    // شركات الإعلانات والتتبع: نمنع أي طلب إليها
    private static final List<String> BLOCKED_HOSTS = List.of(
            "doubleclick.net", "googlesyndication.com", "googleadservices.com",
            "google-analytics.com", "googletagmanager.com", "googletagservices.com",
            "adservice.google.com", "app-measurement.com", "imasdk.googleapis.com",
            "scorecardresearch.com", "connect.facebook.net", "an.facebook.com");

    // طلبات الإعلانات والتتبع داخل يوتيوب نفسه
    private static final List<String> BLOCKED_YOUTUBE_PATHS = List.of(
            "/api/stats/ads", "/api/stats/atr", "/api/stats/qoe", "/pagead/", "/ptracking",
            "/get_midroll_info", "/youtubei/v1/log_event", "/generate_204", "/csi_204");

    // معلومات تتبع تضاف إلى الروابط
    private static final Set<String> TRACKING_PARAMS = Set.of(
            "fbclid", "igshid", "igsh", "gclid", "dclid", "si", "feature", "mibextid",
            "__cft__[0]", "__tn__");

    static boolean isBlocked(Uri url) {
        String host = url.getHost();
        if (host == null) return false;
        for (String blocked : BLOCKED_HOSTS) {
            if (host.equals(blocked) || host.endsWith("." + blocked)) return true;
        }
        if (host.equals("youtube.com") || host.endsWith(".youtube.com")) {
            String path = url.getPath() == null ? "" : url.getPath();
            for (String blocked : BLOCKED_YOUTUBE_PATHS) {
                if (path.startsWith(blocked)) return true;
            }
        }
        return false;
    }

    /**
     * فيسبوك وانستغرام ويوتيوب يمررون الروابط الخارجية عبرهم ليسجلوا ضغطتك.
     * نستخرج الرابط الحقيقي، أو نرجع null إذا لم يكن الرابط من هذا النوع.
     */
    static Uri unwrap(Uri url) {
        String host = url.getHost() == null ? "" : url.getHost();
        String path = url.getPath() == null ? "" : url.getPath();
        String target = null;
        if ((host.equals("l.facebook.com") || host.equals("lm.facebook.com"))
                && path.equals("/l.php")) {
            target = url.getQueryParameter("u");
        } else if (host.equals("l.instagram.com")) {
            target = url.getQueryParameter("u");
        } else if ((host.equals("youtube.com") || host.endsWith(".youtube.com"))
                && path.equals("/redirect")) {
            target = url.getQueryParameter("q");
        }
        return target == null ? null : Uri.parse(target);
    }

    /** يحذف معلومات التتبع من الرابط. */
    static Uri clean(Uri url) {
        if (url.isOpaque() || url.getQuery() == null) return url;
        Uri.Builder builder = url.buildUpon().clearQuery();
        for (String name : url.getQueryParameterNames()) {
            if (TRACKING_PARAMS.contains(name) || name.startsWith("utm_")) continue;
            for (String value : url.getQueryParameters(name)) {
                builder.appendQueryParameter(name, value);
            }
        }
        return builder.build();
    }
}
