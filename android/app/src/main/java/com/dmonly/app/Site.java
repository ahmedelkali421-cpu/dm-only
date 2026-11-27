package com.dmonly.app;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** قواعد كل موقع: ما هو مسموح، وأين نرجع عند محاولة فتح غيره. */
enum Site {
    // انستغرام وفيسبوك: مسموح فقط ما في القائمة
    INSTAGRAM(List.of("instagram.com"), List.of(),
            "https://www.instagram.com/direct/inbox/", "ds_user_id", true,
            "a[href=\"/\"],a[href^=\"/explore\"],a[href^=\"/reels\"]{display:none!important}",
            "direct", "accounts", "challenge", "auth_platform", "two_factor", "privacy"),

    FACEBOOK(List.of("facebook.com"), List.of(),
            "https://www.facebook.com/messages/", "c_user", true,
            ":root{--header-height:0px!important}[role=banner]{display:none!important}",
            "messages", "messenger_media", "marketplace", "login", "login.php", "logout.php",
            "checkpoint", "recover", "two_step_verification", "two_factor", "auth_platform",
            "device-based", "privacy", "cookie"),

    // يوتيوب: كل شيء مسموح ما عدا ما في القائمة
    YOUTUBE(List.of("youtube.com", "youtu.be"),
            // صفحات تسجيل الدخول في Google تبقى داخل التطبيق
            List.of("accounts.google.com", "accounts.youtube.com", "consent.youtube.com",
                    "consent.google.com", "myaccount.google.com", "myactivity.google.com"),
            "https://m.youtube.com/", null, false,
            "ytm-reel-shelf-renderer,"
                    + "ytm-shorts-lockup-view-model,"
                    + "ytm-shorts-lockup-view-model-v2,"
                    + "ytm-rich-section-renderer:has(ytm-reel-shelf-renderer),"
                    + "ytm-rich-section-renderer:has(ytm-shorts-lockup-view-model),"
                    + "ytm-rich-section-renderer:has(a[href^=\"/shorts\"]),"
                    + "ytm-rich-item-renderer:has(a[href^=\"/shorts\"]),"
                    + "ytm-video-with-context-renderer:has(a[href^=\"/shorts\"]),"
                    + "ytm-compact-video-renderer:has(a[href^=\"/shorts\"]),"
                    + "ytm-item-section-renderer:has(ytm-reel-shelf-renderer),"
                    + "grid-shelf-view-model:has(a[href^=\"/shorts\"]),"
                    + "ytm-pivot-bar-item-renderer:has(.pivot-shorts),"
                    + "ytm-pivot-bar-item-renderer:has(a[href^=\"/shorts\"]),"
                    + "yt-tab-shape[tab-title=\"Shorts\"],"
                    + "a[href^=\"/shorts\"],a[href$=\"/shorts\"],"
                    // بلا تمرير: لا اقتراحات، لا تعليقات، لا قوائم لا تنتهي
                    + "ytm-item-section-renderer[section-identifier=\"related-items\"],"
                    + "yt-video-metadata-carousel-view-model,ytm-comment-section-renderer,"
                    + "ytm-playlist-engagement-panel,ytm-playlist-panel-entry-point,"
                    // تحميل المزيد مسموح فقط في السجل وقوائم التشغيل
                    + "html:not([data-dm-scroll]) ytm-continuation-item-renderer,"
                    + "html[data-dm-page=\"results\"] ytm-continuation-item-renderer,"
                    + "ytm-compact-radio-renderer,ytm-feed-filter-chip-bar-renderer,"
                    + "ytm-chip-cloud-renderer,ytm-pivot-bar-item-renderer:has(.pivot-subs),"
                    + "html[data-dm-page=\"home\"] ytm-rich-grid-renderer,"
                    + "html[data-dm-page=\"home\"] ytm-browse ytm-section-list-renderer,"
                    + "html[data-dm-page=\"home\"] ytm-browse,"
                    // زر "فتح التطبيق" وشرائط التصنيفات
                    + "ytm-button-renderer:has(a[href^=\"intent:\"]),a[href^=\"intent:\"],"
                    + "ytm-button-renderer:has(a[href*=\"open_app\"]),a[href*=\"open_app\"],"
                    + "ytm-related-chip-cloud-renderer,yt-chip-cloud-view-model,chip-bar-view-model,"
                    + ".ytp-autonav-endscreen,.ytp-endscreen-content,.ytm-autonav-bar,"
                    + ".ytp-ce-element{display:none!important}"
                    // التمرير مقفل في كل مكان ما عدا نتائج البحث (8 نتائج) وصفحات الحساب والإعدادات
                    + "html:not([data-dm-scroll]),"
                    + "html:not([data-dm-scroll]) body"
                    + "{overflow:hidden!important;overscroll-behavior:none!important}",
            "shorts", "subscriptions", "trending", "explore", "gaming", "hashtag");

    /** سكربت يوتيوب: قفل التمرير، منع التشغيل التلقائي، تخطي الإعلانات، 8 نتائج بحث فقط. */
    static final String YOUTUBE_SCRIPT = "if(!window.__dm){window.__dm=1;"
            // الصفحات التي يُسمح فيها بالتمرير: البحث، "أنت"، السجل، قوائم التشغيل، الحساب والإعدادات
            + "var locked=function(){var p=location.pathname;"
            + "return !/^\\/(results|select_site|playlist|account[^/]*"
            + "|feed\\/(you|account|library|history|playlists))(\\/|$)/.test(p);};"
            + "addEventListener('scroll',function(){if(locked()&&(scrollY||scrollX))scrollTo(0,0);},true);"
            // نمنع حدث نهاية الفيديو عن يوتيوب حتى لا ينتقل للفيديو التالي (إلا نهاية الإعلان)
            + "addEventListener('ended',function(e){if(e.target&&e.target.tagName==='VIDEO'"
            + "&&!document.querySelector('.ad-showing'))e.stopImmediatePropagation();},true);"
            + "setInterval(function(){"
            + "var root=document.documentElement;"
            + "var page=location.pathname.split('/')[1]||'home';"
            + "if(root.getAttribute('data-dm-page')!==page)root.setAttribute('data-dm-page',page);"
            + "if(locked())root.removeAttribute('data-dm-scroll');"
            + "else if(!root.hasAttribute('data-dm-scroll'))root.setAttribute('data-dm-scroll','');"
            // قوائم Mix تشغل فيديوهات بلا نهاية
            + "if(page==='watch'){var q=new URLSearchParams(location.search);var l=q.get('list');"
            + "if(l&&/^(RD|UL|TL)/.test(l)&&q.get('v')){location.replace('/watch?v='+q.get('v'));return;}}"
            + "var v=document.querySelector('.ad-showing video');"
            + "if(v&&isFinite(v.duration)){v.muted=true;v.currentTime=v.duration;}"
            + "var b=document.querySelector('.ytp-ad-skip-button,.ytp-ad-skip-button-modern,"
            + ".ytp-skip-ad-button,.ytp-autonav-endscreen-upnext-cancel-button');if(b)b.click();"
            + "if(page==='results'){document.querySelectorAll('ytm-search ytm-video-with-context-renderer')"
            + ".forEach(function(e,i){e.style.display=i<8?'':'none';});}"
            + "if(locked()&&scrollY)scrollTo(0,0);"
            + "},300);}";

    /**
     * انستغرام وفيسبوك: يمنع فتح الريلز والمنشورات من داخل المحادثات، ويقفل التمرير
     * في أي قائمة فيديوهات عمودية، ويرجع للرسائل إذا تغير العنوان إلى صفحة ممنوعة.
     * %1$s = الصفحات المسموحة، %2$s = صفحة الرسائل
     */
    private static final String FEED_GUARD = "if(!window.__dmFeed){window.__dmFeed=1;"
            + "var allowed=%1$s,inbox='%2$s';"
            + "var bad=function(path){return allowed.indexOf(path.split('/')[1]||'')<0;};"
            // 1. الضغط على رابط ريلز أو منشور لا يفعل شيئا
            + "addEventListener('click',function(e){"
            + "var a=e.target&&e.target.closest&&e.target.closest('a[href]');if(!a)return;"
            + "var u;try{u=new URL(a.getAttribute('href'),location.href);}catch(x){return;}"
            + "if(u.hostname===location.hostname&&bad(u.pathname)){"
            + "e.preventDefault();e.stopImmediatePropagation();}},true);"
            // 2. قفل التمرير في قوائم الفيديو العمودية (عارض الريلز)
            + "var inLocked=function(el){for(;el&&el.nodeType===1;el=el.parentElement){"
            + "if(el.__dmLock)return true;}return false;};"
            + "var locks=[];"
            + "var lock=function(el){if(el.__dmLock)return;el.__dmLock=1;locks.push(el);"
            + "el.style.setProperty('overflow','hidden','important');"
            + "el.style.setProperty('touch-action','none','important');"
            + "el.scrollTop=0;};"
            // شاشة سوداء فوق عارض الريلز، مع زر للرجوع
            + "var cover=null;"
            + "var showCover=function(){if(cover&&cover.isConnected)return;"
            + "cover=document.createElement('div');cover.setAttribute('dir','rtl');"
            + "cover.style.cssText='position:fixed;inset:0;z-index:2147483647;background:#000;"
            + "color:#fff;display:flex;flex-direction:column;align-items:center;"
            + "justify-content:center;gap:24px;font:20px sans-serif';"
            + "var t=document.createElement('div');t.textContent='الريلز ممنوعة';cover.appendChild(t);"
            + "var b=document.createElement('button');b.textContent='رجوع للرسائل';"
            + "b.style.cssText='font:18px sans-serif;padding:12px 28px;border-radius:24px;"
            + "border:0;background:#fff;color:#000';"
            + "b.onclick=function(){history.back();setTimeout(function(){"
            + "if(cover&&cover.isConnected)location.replace(inbox);},800);};"
            + "cover.appendChild(b);document.documentElement.appendChild(cover);};"
            + "var blockReels=function(){locks=locks.filter(function(el){return el.isConnected;});"
            + "document.querySelectorAll('video').forEach(function(v){"
            + "if(inLocked(v)){v.muted=true;if(!v.paused)v.pause();}});"
            + "var open=locks.some(function(el){return el.getClientRects().length>0;});"
            + "if(open)showCover();else if(cover){cover.remove();cover=null;}};"
            + "var scan=function(){document.querySelectorAll('video').forEach(function(v){"
            + "for(var el=v.parentElement;el&&el!==document.body;el=el.parentElement){"
            + "var snap=getComputedStyle(el).scrollSnapType||'';"
            + "if(snap.indexOf('y')>=0||snap.indexOf('block')>=0"
            + "||(snap.indexOf('mandatory')>=0&&el.scrollHeight>el.clientHeight)){lock(el);break;}}});};"
            + "var stop=function(e){if(inLocked(e.target))e.preventDefault();};"
            + "addEventListener('touchmove',stop,{capture:true,passive:false});"
            + "addEventListener('wheel',stop,{capture:true,passive:false});"
            // 3. العنوان: إذا وصلنا لصفحة ممنوعة نرجع للرسائل
            + "setInterval(function(){scan();blockReels();"
            + "if(bad(location.pathname)){location.replace(inbox);}},300);}";

    /** السكربت الذي يُحقن في الصفحة بعد تسجيل الدخول. */
    String pageScript() {
        if (this == YOUTUBE) return YOUTUBE_SCRIPT;
        StringBuilder list = new StringBuilder("[");
        for (String path : paths) {
            if (list.length() > 1) list.append(',');
            list.append('\'').append(path).append('\'');
        }
        list.append(']');
        String inboxPath = inbox.substring(inbox.indexOf('/', "https://".length()));
        return String.format(FEED_GUARD, list, inboxPath);
    }

    final String inbox;
    final String css;
    private final List<String> domains;
    private final List<String> inAppHosts;
    private final String sessionCookie;
    private final boolean allowListOnly;
    private final Set<String> paths;

    Site(List<String> domains, List<String> inAppHosts, String inbox, String sessionCookie,
         boolean allowListOnly, String css, String... paths) {
        this.domains = domains;
        this.inAppHosts = inAppHosts;
        this.inbox = inbox;
        this.sessionCookie = sessionCookie;
        this.allowListOnly = allowListOnly;
        this.css = css;
        this.paths = new HashSet<>(Arrays.asList(paths));
    }

    boolean ownsHost(String host) {
        if (host == null) return false;
        for (String domain : domains) {
            // l.facebook.com و l.instagram.com تستخدم للروابط الخارجية
            if (host.equals("l." + domain) || host.equals("lm." + domain)) return false;
            if (host.equals(domain) || host.endsWith("." + domain)) return true;
        }
        return false;
    }

    /** صفحات من مواقع أخرى تفتح داخل التطبيق، مثل تسجيل الدخول في Google. */
    boolean opensInApp(String host) {
        return ownsHost(host) || inAppHosts.contains(host);
    }

    /** هل يجب تطبيق القيود الآن؟ انستغرام وفيسبوك: فقط بعد تسجيل الدخول. */
    boolean isActive(String cookies) {
        if (sessionCookie == null) return true;
        if (cookies == null) return false;
        for (String cookie : cookies.split(";")) {
            if (cookie.trim().startsWith(sessionCookie + "=")) return true;
        }
        return false;
    }

    /** قبل تسجيل الدخول كل صفحات انستغرام وفيسبوك مسموحة حتى تعمل شاشة الدخول كما هي. */
    boolean mustRedirect(String path, String cookies) {
        if (!isActive(cookies)) return false;
        String[] parts = (path == null ? "" : path).split("/");
        if (allowListOnly) {
            String first = parts.length > 1 ? parts[1] : "";
            return !paths.contains(first);
        }
        // يوتيوب: نمنع أي جزء ممنوع، مثل /shorts/... و /@قناة/shorts
        for (String part : parts) {
            if (paths.contains(part)) return true;
        }
        return false;
    }
}
