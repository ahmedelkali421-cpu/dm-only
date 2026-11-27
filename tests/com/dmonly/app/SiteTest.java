package com.dmonly.app;

public class SiteTest {
    static int passed, total;

    static void check(boolean got, boolean want, String name) {
        total++;
        if (got == want) passed++;
        else System.out.println("FAIL " + name);
    }

    public static void main(String[] args) {
        Site ig = Site.INSTAGRAM, fb = Site.FACEBOOK;
        String in = "ds_user_id=1", fin = "datr=x; c_user=1";
        for (String p : new String[]{"/", "", "/reels/", "/reel/a/", "/explore/", "/p/a/", "/stories/x/"})
            check(ig.mustRedirect(p, in), true, "ig " + p);
        for (String p : new String[]{"/direct/inbox/", "/direct/t/1/", "/accounts/onetap/"})
            check(ig.mustRedirect(p, in), false, "ig " + p);
        for (String p : new String[]{"/", "/watch/", "/reel/5", "/notifications/", "/home.php"})
            check(fb.mustRedirect(p, fin), true, "fb " + p);
        for (String p : new String[]{"/messages/", "/messages/e2ee/t/1/", "/two_step_verification/a",
                "/marketplace/", "/marketplace/item/123/"})
            check(fb.mustRedirect(p, fin), false, "fb " + p);
        check(fb.mustRedirect("/", null), false, "logged out null");
        check(ig.mustRedirect("/", "csrftoken=1"), false, "logged out");
        check(fb.ownsHost("www.facebook.com"), true, "www");
        check(fb.ownsHost("facebook.com"), true, "bare");
        check(fb.ownsHost("l.facebook.com"), false, "link shim");
        check(fb.ownsHost("evilfacebook.com"), false, "lookalike");
        check(fb.ownsHost("facebook.com.evil.com"), false, "suffix");
        check(fb.ownsHost(null), false, "null host");

        Site yt = Site.YOUTUBE;
        for (String p : new String[]{"/shorts/abc", "/shorts/", "/shorts", "/@chan/shorts",
                "/feed/subscriptions", "/feed/trending", "/feed/explore"})
            check(yt.mustRedirect(p, null), true, "yt " + p);
        for (String p : new String[]{"/", "/watch", "/results", "/@chan/videos", "/feed/you",
                "/feed/history", "/feed/playlists", "/playlist"})
            check(yt.mustRedirect(p, null), false, "yt " + p);
        check(yt.ownsHost("m.youtube.com"), true, "yt host");
        check(yt.ownsHost("youtu.be"), true, "youtu.be");
        check(yt.opensInApp("accounts.google.com"), true, "google login");
        check(yt.opensInApp("example.com"), false, "external");
        check(fb.opensInApp("accounts.google.com"), false, "fb google");
        System.out.println(passed + "/" + total + " passed");
        if (passed != total) System.exit(1);
    }
}
