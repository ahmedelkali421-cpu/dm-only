// منع إشعارات المتصفح من الموقعين
function blockNotifications() {
  const patterns = [
    "https://www.instagram.com/*",
    "https://www.facebook.com/*",
    "https://web.facebook.com/*",
  ];
  for (const primaryPattern of patterns) {
    chrome.contentSettings.notifications.set({ primaryPattern, setting: "block" });
  }
}

chrome.runtime.onInstalled.addListener(blockNotifications);
chrome.runtime.onStartup.addListener(blockNotifications);
