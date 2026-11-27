// أي صفحة غير موجودة في القائمة المسموحة تتحول مباشرة إلى الرسائل.
const SITES = {
  instagram: {
    // كوكي موجود فقط عندما تكون مسجلا الدخول
    sessionCookie: "ds_user_id",
    inbox: "/direct/inbox/",
    allowed: ["direct", "call", "accounts", "challenge", "auth_platform", "two_factor", "privacy"],
  },
  facebook: {
    sessionCookie: "c_user",
    inbox: "/messages/",
    allowed: [
      "messages", "messenger_media", "call", "groupcall", "videocall",
      "login", "login.php", "logout.php", "checkpoint", "recover",
      "two_step_verification", "two_factor", "auth_platform", "device-based",
      "privacy", "cookie",
    ],
  },
};

const siteName = location.hostname.includes("instagram") ? "instagram" : "facebook";
const site = SITES[siteName];

function isLoggedIn() {
  return document.cookie.split("; ").some((c) => c.startsWith(site.sessionCookie + "="));
}

function isAllowed(pathname) {
  const firstPart = pathname.split("/")[1];
  return site.allowed.includes(firstPart);
}

let redirecting = false;

function check() {
  if (redirecting) return;
  const root = document.documentElement;

  // قبل تسجيل الدخول لا نلمس شيئا، حتى تعمل شاشة الدخول المحفوظ والإكمال التلقائي كما هي
  if (!isLoggedIn()) {
    root.removeAttribute("data-dm-only");
    return;
  }

  if (isAllowed(location.pathname)) {
    root.setAttribute("data-dm-only", siteName);
    return;
  }

  redirecting = true;
  root.style.visibility = "hidden"; // حتى لا تظهر المنشورات ولو للحظة
  location.replace(site.inbox);
}

// 1. الضغط على رابط ريلز أو منشور داخل المحادثة لا يفعل شيئا
addEventListener("click", (event) => {
  if (!isLoggedIn()) return;
  const link = event.target && event.target.closest && event.target.closest("a[href]");
  if (!link) return;
  let url;
  try { url = new URL(link.getAttribute("href"), location.href); } catch { return; }
  if (url.hostname === location.hostname && !isAllowed(url.pathname)) {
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
  if (!isLoggedIn()) return;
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

check();
// الموقعان يغيران الصفحة بدون إعادة تحميل، لذلك نفحص العنوان باستمرار
setInterval(check, 200);
window.addEventListener("popstate", check);
// الرجوع من ذاكرة المتصفح
window.addEventListener("pageshow", (event) => {
  if (!event.persisted) return;
  redirecting = false;
  document.documentElement.style.visibility = "";
  check();
});
