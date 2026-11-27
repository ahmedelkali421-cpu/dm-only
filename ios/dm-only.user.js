// ==UserScript==
// @name         DM Only: رسائل بلا تمرير، ويوتيوب بلا شورتس
// @description  انستغرام: الرسائل فقط. فيسبوك: الرسائل و Marketplace. يوتيوب: بدون شورتس وبدون إعلانات.
// @version      1.0
// @match        *://*.instagram.com/*
// @match        *://*.facebook.com/*
// @match        *://*.youtube.com/*
// @run-at       document-start
// @inject-into  content
// ==/UserScript==

(function () {
  "use strict";

  // نفس قواعد تطبيق Android (Site.java)
  const SITES = {
    instagram: {
      sessionCookie: "ds_user_id",
      home: "/direct/inbox/",
      allowOnly: ["direct", "accounts", "challenge", "auth_platform", "two_factor", "privacy"],
      css: 'a[href="/"],a[href^="/explore"],a[href^="/reels"]{display:none!important}',
    },
    facebook: {
      sessionCookie: "c_user",
      home: "/messages/",
      allowOnly: [
        "messages", "messenger_media", "marketplace", "login", "login.php", "logout.php",
        "checkpoint", "recover", "two_step_verification", "two_factor", "auth_platform",
        "device-based", "privacy", "cookie",
      ],
      css: ":root{--header-height:0px!important}[role=banner]{display:none!important}",
    },
    youtube: {
      sessionCookie: null, // القيود تعمل دائما
      home: "/",
      block: ["shorts", "subscriptions", "trending", "explore", "gaming", "hashtag"],
      css:
        "ytm-reel-shelf-renderer,ytm-shorts-lockup-view-model,ytm-shorts-lockup-view-model-v2," +
        "ytm-rich-section-renderer:has(ytm-reel-shelf-renderer)," +
        "ytm-rich-section-renderer:has(ytm-shorts-lockup-view-model)," +
        'ytm-rich-section-renderer:has(a[href^="/shorts"]),' +
        'ytm-rich-item-renderer:has(a[href^="/shorts"]),' +
        'ytm-video-with-context-renderer:has(a[href^="/shorts"]),' +
        'ytm-compact-video-renderer:has(a[href^="/shorts"]),' +
        "ytm-item-section-renderer:has(ytm-reel-shelf-renderer)," +
        'grid-shelf-view-model:has(a[href^="/shorts"]),' +
        "ytm-pivot-bar-item-renderer:has(.pivot-shorts)," +
        'ytm-pivot-bar-item-renderer:has(a[href^="/shorts"]),' +
        'yt-tab-shape[tab-title="Shorts"],a[href^="/shorts"],a[href$="/shorts"],' +
        // بلا تمرير: لا اقتراحات، لا تعليقات، لا قوائم لا تنتهي، لا "فتح التطبيق"
        'ytm-item-section-renderer[section-identifier="related-items"],' +
        "yt-video-metadata-carousel-view-model,ytm-comment-section-renderer," +
        "ytm-playlist-engagement-panel,ytm-playlist-panel-entry-point," +
        // تحميل المزيد مسموح فقط في السجل وقوائم التشغيل
        "html:not([data-dm-scroll]) ytm-continuation-item-renderer," +
        'html[data-dm-page="results"] ytm-continuation-item-renderer,' +
        "ytm-compact-radio-renderer,ytm-feed-filter-chip-bar-renderer," +
        "ytm-chip-cloud-renderer,ytm-pivot-bar-item-renderer:has(.pivot-subs)," +
        'html[data-dm-page="home"] ytm-browse,' +
        'ytm-button-renderer:has(a[href*="open_app"]),a[href*="open_app"],' +
        "ytm-related-chip-cloud-renderer,yt-chip-cloud-view-model,chip-bar-view-model," +
        ".ytp-autonav-endscreen,.ytp-endscreen-content,.ytm-autonav-bar,.ytp-ce-element," +
        // الإعلانات
        "ytm-promoted-sparkles-web-renderer,ytm-promoted-video-renderer,ytm-companion-ad-renderer," +
        "ad-slot-renderer,ytm-ad-slot-renderer,ytm-rich-item-renderer:has(ad-slot-renderer)," +
        "ytm-rich-item-renderer:has(ytm-ad-slot-renderer),ytm-statement-banner-renderer," +
        "ytm-mealbar-promo-renderer,ytm-paid-content-overlay-renderer,#player-ads," +
        ".ytp-ad-overlay-container{display:none!important}" +
        // التمرير مقفل في كل مكان ما عدا نتائج البحث (8 نتائج فقط)
        "html:not([data-dm-scroll]),html:not([data-dm-scroll]) body" +
        "{overflow:hidden!important;overscroll-behavior:none!important}",
    },
  };

  const host = location.hostname;
  const name = host.includes("instagram") ? "instagram"
    : host.includes("youtube") ? "youtube" : "facebook";
  const site = SITES[name];

  function isActive() {
    if (!site.sessionCookie) return true;
    return document.cookie.split("; ").some((c) => c.startsWith(site.sessionCookie + "="));
  }

  function mustRedirect(path) {
    const parts = path.split("/");
    if (site.allowOnly) return !site.allowOnly.includes(parts[1] || "");
    return parts.some((part) => site.block.includes(part));
  }

  function applyStyle(active) {
    let style = document.getElementById("dm-only");
    if (!style) {
      style = document.createElement("style");
      style.id = "dm-only";
      (document.head || document.documentElement).appendChild(style);
    }
    const css = active ? site.css : "";
    if (style.textContent !== css) style.textContent = css;
  }

  let redirecting = false;

  function check() {
    if (redirecting || !document.documentElement) return;
    // قبل تسجيل الدخول في انستغرام وفيسبوك لا نغير شيئا، حتى يعمل الإكمال التلقائي
    const active = isActive();
    applyStyle(active);
    if (!active || !mustRedirect(location.pathname)) return;
    redirecting = true;
    document.documentElement.style.visibility = "hidden";
    location.replace(site.home);
  }

  // يوتيوب: قفل التمرير، منع التشغيل التلقائي، تخطي الإعلانات، 8 نتائج بحث فقط
  const page = () => location.pathname.split("/")[1] || "home";
  // الصفحات التي يُسمح فيها بالتمرير: البحث، "أنت"، السجل، قوائم التشغيل، الحساب والإعدادات
  const locked = () => !/^\/(results|select_site|playlist|account[^/]*|feed\/(you|account|library|history|playlists))(\/|$)/
    .test(location.pathname);

  function youtubeTick() {
    const current = page();
    const root = document.documentElement;
    if (root.getAttribute("data-dm-page") !== current) root.setAttribute("data-dm-page", current);
    if (locked()) root.removeAttribute("data-dm-scroll");
    else if (!root.hasAttribute("data-dm-scroll")) root.setAttribute("data-dm-scroll", "");
    // قوائم Mix تشغل فيديوهات بلا نهاية
    if (current === "watch") {
      const query = new URLSearchParams(location.search);
      const list = query.get("list");
      if (list && /^(RD|UL|TL)/.test(list) && query.get("v")) {
        location.replace("/watch?v=" + query.get("v"));
        return;
      }
    }
    const video = document.querySelector(".ad-showing video");
    if (video && isFinite(video.duration)) {
      video.muted = true;
      video.currentTime = video.duration;
    }
    const button = document.querySelector(".ytp-ad-skip-button,.ytp-ad-skip-button-modern," +
      ".ytp-skip-ad-button,.ytp-autonav-endscreen-upnext-cancel-button");
    if (button) button.click();
    if (current === "results") {
      document.querySelectorAll("ytm-search ytm-video-with-context-renderer")
        .forEach((item, i) => { item.style.display = i < 8 ? "" : "none"; });
    }
    if (locked() && scrollY) scrollTo(0, 0);
  }

  // انستغرام وفيسبوك: لا ريلز من داخل المحادثات، ولا تمرير في قوائم الفيديو
  function installFeedGuard() {
    // 1. الضغط على رابط ريلز أو منشور لا يفعل شيئا
    addEventListener("click", (event) => {
      if (!isActive()) return;
      const link = event.target && event.target.closest && event.target.closest("a[href]");
      if (!link) return;
      let url;
      try { url = new URL(link.getAttribute("href"), location.href); } catch { return; }
      if (url.hostname === location.hostname && mustRedirect(url.pathname)) {
        event.preventDefault();
        event.stopImmediatePropagation();
      }
    }, true);
    // 2. قفل التمرير في قوائم الفيديو العمودية (عارض الريلز)
    const insideLocked = (el) => {
      for (; el && el.nodeType === 1; el = el.parentElement) if (el.dataset.dmLock) return true;
      return false;
    };
    const stopScroll = (event) => { if (insideLocked(event.target)) event.preventDefault(); };
    addEventListener("touchmove", stopScroll, { capture: true, passive: false });
    addEventListener("wheel", stopScroll, { capture: true, passive: false });
    setInterval(() => {
      if (!isActive()) return;
      document.querySelectorAll("video").forEach((video) => {
        for (let el = video.parentElement; el && el !== document.body; el = el.parentElement) {
          const snap = getComputedStyle(el).scrollSnapType || "";
          if (snap.includes("y") || snap.includes("block") ||
              (snap.includes("mandatory") && el.scrollHeight > el.clientHeight)) {
            if (!el.dataset.dmLock) {
              el.dataset.dmLock = "1";
              el.style.setProperty("overflow", "hidden", "important");
              el.style.setProperty("touch-action", "none", "important");
              el.scrollTop = 0;
            }
            break;
          }
        }
      });
    }, 400);
  }

  check();
  // المواقع تغير الصفحة بدون إعادة تحميل، لذلك نفحص العنوان باستمرار
  setInterval(check, 200);
  if (name !== "youtube") installFeedGuard();
  if (name === "youtube") {
    addEventListener("scroll", () => { if (locked() && (scrollY || scrollX)) scrollTo(0, 0); }, true);
    // نمنع حدث نهاية الفيديو عن يوتيوب حتى لا ينتقل للفيديو التالي (إلا نهاية الإعلان)
    addEventListener("ended", (event) => {
      if (event.target && event.target.tagName === "VIDEO" && !document.querySelector(".ad-showing")) {
        event.stopImmediatePropagation();
      }
    }, true);
    setInterval(youtubeTick, 300);
  }
  window.addEventListener("pageshow", (event) => {
    if (!event.persisted) return;
    redirecting = false;
    document.documentElement.style.visibility = "";
    check();
  });
})();
