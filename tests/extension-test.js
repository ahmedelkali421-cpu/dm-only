const fs = require("fs");
const vm = require("vm");
const dir = process.argv[2];
const code = fs.readFileSync(dir + "/content.js", "utf8");
JSON.parse(fs.readFileSync(dir + "/manifest.json", "utf8"));
new vm.Script(fs.readFileSync(dir + "/background.js", "utf8"));

function run(host, path, cookie) {
  let target = null;
  vm.runInNewContext(code, {
    location: { hostname: host, pathname: path, replace: (u) => (target = u) },
    document: { cookie, documentElement: { style: {}, setAttribute() {}, removeAttribute() {} } },
    window: { addEventListener() {} },
    addEventListener() {},
    setInterval() {},
  });
  return target;
}

const IG = "www.instagram.com", FB = "www.facebook.com";
const cases = [
  [IG, "/", "ds_user_id=1", "/direct/inbox/"],
  [IG, "/reels/", "ds_user_id=1", "/direct/inbox/"],
  [IG, "/reel/abc/", "ds_user_id=1", "/direct/inbox/"],
  [IG, "/explore/", "ds_user_id=1", "/direct/inbox/"],
  [IG, "/direct/t/123/", "ds_user_id=1", null],
  [IG, "/accounts/onetap/", "ds_user_id=1", null],
  [IG, "/", "csrftoken=x", null],
  [FB, "/", "c_user=1", "/messages/"],
  [FB, "/watch/", "c_user=1", "/messages/"],
  [FB, "/reel/5", "a=1; c_user=1", "/messages/"],
  [FB, "/messages/e2ee/t/9/", "c_user=1", null],
  [FB, "/two_step_verification/x", "c_user=1", null],
  [FB, "/", "datr=x", null],
];
let failed = 0;
for (const [h, p, c, want] of cases) {
  const got = run(h, p, c);
  if (got !== want) { failed++; console.log("FAIL", h, p, c, got); }
}
console.log(`${cases.length - failed}/${cases.length} passed`);
