// التشغيل: node tests/ios-test.js ios/dm-only.user.js
const fs = require("fs");
const vm = require("vm");
const code = fs.readFileSync(process.argv[2], "utf8");

function run(host, path, cookie) {
  let target = null;
  const style = { id: "", textContent: "" };
  const root = { style: {}, appendChild() {} };
  vm.runInNewContext(code, {
    location: { hostname: host, pathname: path, replace: (u) => (target = u) },
    document: {
      cookie, documentElement: root, head: root,
      getElementById: () => null, createElement: () => style,
      querySelector: () => null,
    },
    window: { addEventListener() {} },
    addEventListener() {},
    scrollTo() {},
    scrollY: 0,
    URLSearchParams,
    setInterval() {},
  });
  return { target, css: style.textContent };
}

const IG = "www.instagram.com", FB = "www.facebook.com", YT = "m.youtube.com";
const cases = [
  [IG, "/", "ds_user_id=1", "/direct/inbox/"],
  [IG, "/reels/", "ds_user_id=1", "/direct/inbox/"],
  [IG, "/direct/t/1/", "ds_user_id=1", null],
  [IG, "/", "csrftoken=x", null],
  [FB, "/", "c_user=1", "/messages/"],
  [FB, "/watch/", "c_user=1", "/messages/"],
  [FB, "/marketplace/item/5/", "c_user=1", null],
  [FB, "/messages/t/1", "c_user=1", null],
  ["m.facebook.com", "/", "c_user=1", "/messages/"],
  [FB, "/", "datr=x", null],
  [YT, "/shorts/abc", "", "/"],
  [YT, "/@chan/shorts", "", "/"],
  [YT, "/feed/subscriptions", "", "/"],
  [YT, "/feed/explore", "", "/"],
  [YT, "/feed/you", "", null],
  [YT, "/watch", "", null],
  [YT, "/", "", null],
];
let failed = 0;
for (const [h, p, c, want] of cases) {
  const got = run(h, p, c).target;
  if (got !== want) { failed++; console.log("FAIL", h, p, c, got); }
}
// قبل تسجيل الدخول لا يضاف أي CSS، وفي يوتيوب يضاف دائما
if (run(IG, "/accounts/login/", "").css !== "") { failed++; console.log("FAIL css before login"); }
if (!run(YT, "/", "").css.includes("ytm-reel-shelf-renderer")) { failed++; console.log("FAIL yt css"); }
const total = cases.length + 2;
console.log(`${total - failed}/${total} passed`);
if (failed) process.exit(1);
