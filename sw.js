// Offline support: cache the whole game on first visit, then serve it from the cache.
const CACHE = 'sword-adventure-v10';
const FILES = ['./', './index.html', './manifest.webmanifest', './icons/icon-192.png', './icons/icon-512.png', './icons/icon-maskable-512.png', './icons/apple-touch-icon.png', './icons/favicon-64.png', './lib/peerjs.min.js', ...['title', 'meadow', 'dunes', 'keep', 'volcano', 'frost', 'caverns', 'sky', 'citadel', 'wyvern', 'golem', 'ending', ...['title', 'meadow', 'dunes', 'keep', 'volcano', 'frost', 'caverns', 'sky', 'citadel', 'miniboss', 'boss', 'ending', 'coast', 'bog', 'jungle', 'void'].map(n => 'm_' + n)].map(n => `./music/${n}.js`)];
self.addEventListener('install', e => { e.waitUntil(caches.open(CACHE).then(c => c.addAll(FILES)).then(() => self.skipWaiting())); });
self.addEventListener('activate', e => { e.waitUntil(caches.keys().then(ks => Promise.all(ks.filter(k => k !== CACHE).map(k => caches.delete(k)))).then(() => self.clients.claim())); });
self.addEventListener('fetch', e => {
  if (e.request.method !== 'GET') return;
  e.respondWith(caches.match(e.request, { ignoreSearch: true }).then(hit => hit || fetch(e.request).then(res => {
    if (res.ok && new URL(e.request.url).origin === location.origin) { const copy = res.clone(); caches.open(CACHE).then(c => c.put(e.request, copy)); }
    return res;
  }).catch(() => caches.match('./index.html'))));
});
