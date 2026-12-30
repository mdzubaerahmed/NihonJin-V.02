/* NihonJin phase-2 service worker — workstream I replacement template.
 * Drop-in replacement for packaging/sw.js: same vint241 /
 * ["./", "index.html", "manifest.webmanifest", "assets/app.css", "assets/loader.js", "assets/app.js", "data/index.json"] placeholders, so build_phase2.py stamps it unchanged.
 *
 * Changes vs packaging template (offline dictionary guarantee):
 *  1. Dictionary chunks (data/dict-N*.json) get their OWN cache
 *     'nj-dict-v1' — NOT versioned with the app — and activate() no longer
 *     deletes it. Previously dict chunks lived in nj-runtime-<version>,
 *     which activate() purged on every deploy, silently losing the offline
 *     dictionary until the user re-downloaded it online.
 *  2. Dict route is cache-first (exact ?v= URL), then network+store, then
 *     any-version cache fallback (ignoreSearch) when offline — a slightly
 *     stale dictionary beats no dictionary on the street. No SWR network
 *     fetch on every dict load.
 *  3. activate() also preserves the Transformers.js model cache
 *     ('transformers-cache' / 'nihonjin-offline-mt-v1') if the user opted
 *     into OMT — previously every deploy deleted the downloaded model.
 *  4. Message {type:'NJ_CACHE_DICT', urls:[...]} lets the page explicitly
 *     store dict chunks (dict_translate_patch.js NJOfflineDict.download
 *     normally uses Cache Storage directly; this is the fallback path).
 *  5. Everything else identical: shell precache cache-first (app bundle
 *     contains the MT rule engine, so engine+shell are offline after first
 *     load), other data/audio SWR, navigations network->cached index,
 *     range requests and cross-origin (CDN/OMT/provider APIs) pass through.
 *     Provider API calls (user's own key) are never cached or intercepted.
 *
 * Cache versioning: bump DICT_CACHE suffix ONLY if dict chunk format
 * changes incompatibly; chunk URLs already carry ?v=<app version>, and the
 * page prunes old ?v= entries after a fresh download. Shell/runtime caches
 * remain versioned per deploy and old ones are purged.
 */
'use strict';
var VERSION = 'vint241';
var SHELL_CACHE = 'nj-shell-' + VERSION;
var RUNTIME_CACHE = 'nj-runtime-' + VERSION;
var DICT_CACHE = 'nj-dict-v1';
var KEEP_CACHES = [SHELL_CACHE, RUNTIME_CACHE, DICT_CACHE,
  'transformers-cache', 'nihonjin-offline-mt-v1'];
var PRECACHE = ["./?v=vint241", "index.html?v=vint241", "manifest.webmanifest", "assets/app.css?v=vint241", "assets/loader.js?v=vint241", "assets/app.js?v=vint241", "data/index.json?v=vint241", "img/intro-poster.webp", "intro.mp4"];

self.addEventListener('install', function (e) {
  e.waitUntil(
    caches.open(SHELL_CACHE)
      .then(function (c) { return Promise.all(PRECACHE.map(function(u){return fetch(new Request(u,{cache:'reload'})).then(function(r){if(!r.ok)throw new Error(u);return c.put(u,r);});})); })
      .then(function () { return self.skipWaiting(); })
  );
});

self.addEventListener('activate', function (e) {
  e.waitUntil(
    caches.keys().then(function (keys) {
      return Promise.all(keys.map(function (k) {
        if (KEEP_CACHES.indexOf(k) === -1 && k.indexOf('nj-dict-') !== 0) {
          return caches.delete(k);
        }
      }));
    }).then(function () { return self.clients.claim(); })
  );
});

self.addEventListener('message', function (e) {
  var d = e.data || {};
  if (d.type === 'NJ_CACHE_DICT' && Array.isArray(d.urls)) {
    e.waitUntil(caches.open(DICT_CACHE).then(function (c) { return c.addAll(d.urls); }));
  }
});

function isShell(url) {
  return /\/(index\.html|manifest\.webmanifest)$/.test(url.pathname) ||
    /\/assets\//.test(url.pathname) ||
    /\/img\/(logo|bg|icon-)/.test(url.pathname) ||
    /\/data\/index\.json$/.test(url.pathname);
}
function isDict(url) {
  return /\/data\/dict-N[1-5]\.json$/.test(url.pathname);
}

self.addEventListener('fetch', function (e) {
  var req = e.request;
  if (req.method !== 'GET') return; /* HEAD ping + provider POSTs: network */
  var url = new URL(req.url);
  if (url.origin !== self.location.origin) return; /* CDN MT / AI provider: network, never cached */
  if (req.headers.has('range')) return; /* audio/video seeking: network */

  if (req.mode === 'navigate') {
    e.respondWith(
      fetch(new Request(req,{cache:'no-cache'})).catch(function () {
        return caches.match('index.html', { ignoreSearch: true });
      })
    );
    return;
  }

  if (isDict(url)) {
    e.respondWith(
      caches.open(DICT_CACHE).then(function (cache) {
        return cache.match(req).then(function (exact) {
          if (exact) return exact; /* current version: instant, offline-safe */
          return fetch(req).then(function (res) {
            if (res.ok) cache.put(req, res.clone());
            return res;
          }).catch(function () {
            /* offline + version bump: serve previous dict rather than fail */
            return cache.match(req, { ignoreSearch: true }).then(function (any) {
              if (any) return any;
              throw new Error('offline dictionary not downloaded');
            });
          });
        });
      })
    );
    return;
  }

  if (isShell(url)) {
    /* Network-first: a new deploy must never be masked by the old shell
       cache. Cache is only the offline fallback. */
    e.respondWith(
      fetch(new Request(req, { cache: 'no-cache' })).then(function (res) {
        if (res.ok) { var copy = res.clone();
          caches.open(SHELL_CACHE).then(function (c) { c.put(req, copy); }); }
        return res;
      }).catch(function () {
        return caches.match(req).then(function (hit) {
          return hit || caches.match(req, { ignoreSearch: true });
        });
      })
    );
    return;
  }

  /* data/*.json (non-dict), audio/*.mp3, intro.mp4, img/* : SWR */
  e.respondWith(
    caches.open(RUNTIME_CACHE).then(function (cache) {
      return cache.match(req, { ignoreSearch: true }).then(function (hit) {
        var network = fetch(req).then(function (res) {
          if (res.ok) cache.put(req, res.clone());
          return res;
        }).catch(function () { return hit; });
        return hit || network;
      });
    })
  );
});

/* Release addition: binary media may be committed base64-encoded (*.b64)
 * because the publishing connector only accepts UTF-8 files. When the real
 * file 404s, fetch and decode the .b64 sibling and cache the result. */
function njB64Response(req, url) {
  return fetch(url.pathname + '.b64').then(function (res) {
    if (!res.ok) return res;
    return res.text().then(function (b64) {
      var bin = atob(b64.trim());
      var bytes = new Uint8Array(bin.length);
      for (var i = 0; i < bin.length; i++) bytes[i] = bin.charCodeAt(i);
      var mime = /\.opus$/.test(url.pathname) ? 'audio/ogg'
        : /\.webp$/.test(url.pathname) ? 'image/webp'
        : /\.png$/.test(url.pathname) ? 'image/png'
        : /\.mp4$/.test(url.pathname) ? 'video/mp4' : 'image/jpeg';
      var out = new Response(bytes, { headers: { 'Content-Type': mime } });
      caches.open(RUNTIME_CACHE).then(function (c) { c.put(req, out.clone()); });
      return out;
    });
  });
}
self.addEventListener('fetch', function (e) {
  var req = e.request;
  if (req.method !== 'GET') return;
  var url = new URL(req.url);
  if (url.origin !== self.location.origin) return;
  if (!/\.(opus|png|jpg|jpeg|mp4|webp)$/.test(url.pathname)) return;
  e.respondWith(
    caches.match(req, { ignoreSearch: true }).then(function (hit) {
      if (hit) return hit;
      return fetch(req).then(function (res) {
        if (res.ok) return res;
        return njB64Response(req, url);
      }).catch(function () { return njB64Response(req, url); });
    })
  );
});
