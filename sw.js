"use strict";
const CACHE = "jardel-play-10";
const ASSETS = ["./", "index.html", "painel.html", "manifest.json", "painel-manifest.json", "icon.svg", "version.json",
  "icons/painel-192.png", "icons/painel-512.png",
  "icons/foco-ia.png", "icons/ju-play.png", "icons/jardel-notes.png", "icons/jardel-fit-casa.png", "icons/farmacognosia.png"];

self.addEventListener("install", e => {
  e.waitUntil(caches.open(CACHE).then(c => c.addAll(ASSETS)).then(() => self.skipWaiting()));
});

self.addEventListener("activate", e => {
  e.waitUntil(
    caches.keys()
      .then(keys => Promise.all(keys.filter(k => k !== CACHE).map(k => caches.delete(k))))
      .then(() => self.clients.claim())
  );
});

self.addEventListener("fetch", e => {
  if (e.request.method !== "GET") return;
  const url = new URL(e.request.url);
  if (url.origin !== location.origin) return; // APKs e sites dos apps: direto da rede
  if (e.request.mode === "navigate") {
    const fallback = url.pathname.endsWith("painel.html") ? "painel.html" : "index.html";
    e.respondWith(fetch(e.request).then(res => {
      const copy = res.clone();
      caches.open(CACHE).then(c => c.put(fallback, copy));
      return res;
    }).catch(() => caches.match(fallback)));
    return;
  }
  e.respondWith(
    caches.match(e.request).then(hit => hit || fetch(e.request).then(res => {
      const copy = res.clone();
      caches.open(CACHE).then(c => c.put(e.request, copy));
      return res;
    }))
  );
});
