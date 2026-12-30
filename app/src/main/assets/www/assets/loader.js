/* NihonJin phase-2 lazy chunk loader.
 *
 * Load order in index.html:  loader.js  THEN  app.min.js/app.js (both defer).
 * This file MUST run first: it installs empty stub globals that app.js
 * captures by reference at load time (const U=window.UNITS, DICT=window.DICT,
 * const KBDATA=window.KB, const V2=window.V2). Chunks are therefore merged
 * IN PLACE into those same objects/arrays -- never reassigned -- except
 * KSTORY_DATA / MOCK_TESTS / LISTEN_TESTS, which feature code re-reads from
 * window.* on every view render.
 *
 * Public API:
 *   NJ.ensure(['lessons:N5','dict:N5'])   -> Promise (cached, deduped)
 *   NJ.ensureFor(viewName, data)          -> Promise (router gate, shows UI)
 *   NJ.chunksFor(viewName, data)          -> string[] (pure, testable)
 *   NJ.prefetch(['index'])                -> fire-and-forget, no UI
 *   NJ.loaded                             -> Set of loaded chunk names
 *   NJ_DATA                               -> registry {index, counts, ...}
 *
 * Chunk names: index | lessons:N5..N1 | dict:N5..N1 | dict:all |
 *   kanji:N5..N1 | kanji:all | stories:N5..N1 | mocks:N5..N1 |
 *   v2:N5..N1 | v2:common | listen
 */
(function (root) {
  'use strict';
  var LEVELS = ['N5', 'N4', 'N3', 'N2', 'N1'];
  var VERSION = root.NJ_VERSION || 'dev';
  /* Base path: directory of index.html. Works under a sub-path (GitHub
   * Pages project site) and WebViewAssetLoader https://appassets.../ . */
  var BASE = (function () {
    try {
      var p = root.location.pathname;
      return p.slice(0, p.lastIndexOf('/') + 1);
    } catch (e) { return './'; }
  })();

  /* ---- stub globals (identity matters, see header) ---- */
  root.UNITS = root.UNITS || { N1: [], N2: [], N3: [], N4: [], N5: [] };
  root.DICT = root.DICT || { vocab: [], kanji: [] };
  root.KB = root.KB || [];
  root.V2 = root.V2 || { sentences: [], cloze: [], kcomp: {}, confused: [], colloc: [] };
  root.EN_PACK_DEFAULT = root.EN_PACK_DEFAULT || { units: {} };
  root.LISTEN_TESTS = root.LISTEN_TESTS || { tests: [], reading: null };
  root.KSTORY_DATA = root.KSTORY_DATA || [];
  root.MOCK_TESTS = root.MOCK_TESTS || { meta: null, levels: {} };

  var NJ_DATA = root.NJ_DATA = { index: null, counts: null, loadedAt: {} };
  var loaded = new Set();
  var inflight = new Map(); /* chunk -> Promise */
  var order = { vocab: new Map(), kanji: new Map(), kb: new Map(), stories: new Map(), sentences: new Map(), cloze: new Map() };

  function lang() {
    try { return localStorage.getItem('nj3-lang') === 'en' ? 'en' : 'bn'; }
    catch (e) { return 'bn'; }
  }
  var TXT = {
    bn: { loading: 'লোড হচ্ছে…', err: 'ডেটা লোড করা যায়নি। ইন্টারনেট সংযোগ পরীক্ষা করে আবার চেষ্টা করুন।', retry: 'আবার চেষ্টা করুন', home: 'হোমে যান' },
    en: { loading: 'Loading…', err: 'Could not load data. Check your connection and try again.', retry: 'Retry', home: 'Go home' }
  };

  /* ---- chunk name -> URL ---- */
  function urlFor(chunk) {
    var parts = chunk.split(':'), kind = parts[0], lv = parts[1];
    var file = {
      'index': 'data/index.json',
      'lessons': 'data/lessons-' + lv + '.json',
      'dict': 'data/dict-' + lv + '.json',
      'kanji': 'data/kanji-' + lv + '.json',
      'stories': 'data/kanji-stories-' + lv + '.json',
      'mocks': 'data/mocks-' + lv + '.json',
      'v2': lv === 'common' ? 'data/v2-common.json' : 'data/v2-' + lv + '.json',
      'listen': 'data/listen.json',
      'practice': 'data/practice-' + lv + '.json'
    }[kind];
    if (!file) throw new Error('NJ: unknown chunk ' + chunk);
    return BASE + file + '?v=' + encodeURIComponent(VERSION);
  }

  /* Expand aliases (dict:all -> 5 level chunks, fetched in parallel). */
  function expand(chunks) {
    var out = [];
    (chunks || []).forEach(function (c) {
      if (c === 'dict:all') LEVELS.forEach(function (lv) { out.push('dict:' + lv); });
      else if (c === 'kanji:all') LEVELS.forEach(function (lv) { out.push('kanji:' + lv); });
      else if (c === 'v2:all') { LEVELS.forEach(function (lv) { out.push('v2:' + lv); }); out.push('v2:common'); }
      else if (c) out.push(c);
    });
    return out.filter(function (c, i) { return out.indexOf(c) === i; });
  }

  /* Re-sort a merged array back to original source-file order. WORDS/RJMAP
   * are first-wins maps, so merge order must not depend on which level the
   * user opened first. Builder stamps a parallel `order` array per chunk. */
  function resort(arr, orderMap, keyFn) {
    arr.sort(function (a, b) {
      var ia = orderMap.get(keyFn(a)), ib = orderMap.get(keyFn(b));
      return (ia == null ? 1e9 : ia) - (ib == null ? 1e9 : ib);
    });
  }
  function stamp(orderMap, items, orders, keyFn) {
    if (!orders) return;
    items.forEach(function (it, i) { orderMap.set(keyFn(it), orders[i]); });
  }
  var vocabKey = function (v) { return v.l + '|' + v.w + '|' + v.r; };
  var kanjiKey = function (k) { return k.l + '|' + k.c; };

  function rebuildDictIndexes() {
    if (typeof root.__NJ_REBUILD_WORDS === 'function') root.__NJ_REBUILD_WORDS();
    if (typeof root.__NJ_REBUILD_RJMAP === 'function') root.__NJ_REBUILD_RJMAP();
    /* app.js dict view caches window.__MTIDX forever (line ~1759) and the
     * MT engine caches by dict-object identity; both must be invalidated
     * after vocab grows, or sentence translation keeps the partial index. */
    try { delete root.__MTIDX; } catch (e) { root.__MTIDX = null; }
    if (root.MTNew && root.MTNew.setDictionary) {
      try { root.MTNew.setDictionary(root.DICT); } catch (e) { /* non-fatal */ }
    }
  }

  /* ---- merge one fetched chunk into the stub globals (in place) ---- */
  function merge(chunk, d) {
    var parts = chunk.split(':'), kind = parts[0], lv = parts[1];
    if (kind === 'index') {
      NJ_DATA.index = d; NJ_DATA.counts = d.counts || null;
      /* Placeholder units so lessons/units grids render titles+counts
       * before the level chunk arrives. lessons:Nx replaces them. */
      LEVELS.forEach(function (l) {
        var cur = root.UNITS[l] || (root.UNITS[l] = []);
        var haveFull = cur.some(function (u) { return u && !u._stub; });
        if (haveFull) return;
        cur.length = 0;
        ((d.lessons || {})[l] || []).forEach(function (u) {
          cur.push({ n: u.n, title: u.title, html: '', qs: [], sents: [], _stub: true, _qc: u.qc, _sc: u.sc });
        });
      });
    } else if (kind === 'lessons') {
      var arr = root.UNITS[lv] || (root.UNITS[lv] = []);
      arr.length = 0;
      (d.units || []).forEach(function (u) { arr.push(u); });
      if (d.studyMap) { root.STUDY_MAP = root.STUDY_MAP || {}; root.STUDY_MAP[lv] = d.studyMap; }
      if (d.en) {
        Object.assign(root.EN_PACK_DEFAULT.units, d.en);
        if (typeof root.__NJ_MERGE_EN === 'function') root.__NJ_MERGE_EN(d.en);
      }
    } else if (kind === 'dict') {
      stamp(order.vocab, d.vocab || [], d.vocabOrder, vocabKey);
      stamp(order.kanji, d.kanji || [], d.kanjiOrder, kanjiKey);
      (d.vocab || []).forEach(function (v) { root.DICT.vocab.push(v); });
      (d.kanji || []).forEach(function (k) { root.DICT.kanji.push(k); });
      resort(root.DICT.vocab, order.vocab, vocabKey);
      resort(root.DICT.kanji, order.kanji, kanjiKey);
      rebuildDictIndexes();
    } else if (kind === 'kanji') {
      stamp(order.kb, d.kb || [], d.order, kanjiKey);
      (d.kb || []).forEach(function (k) { root.KB.push(k); });
      resort(root.KB, order.kb, kanjiKey);
    } else if (kind === 'stories') {
      stamp(order.stories, d.stories || [], d.order, kanjiKey);
      (d.stories || []).forEach(function (s) { root.KSTORY_DATA.push(s); });
      resort(root.KSTORY_DATA, order.stories, kanjiKey);
    } else if (kind === 'mocks') {
      if (d.meta) root.MOCK_TESTS.meta = d.meta;
      root.MOCK_TESTS.levels[lv] = { tests: d.tests || [] };
    } else if (kind === 'v2' && lv === 'common') {
      root.V2.kcomp = d.kcomp || {};
      root.V2.colloc.length = 0;
      (d.colloc || []).forEach(function (c) { root.V2.colloc.push(c); });
      root.V2.confused.length = 0;
      (d.confused || []).forEach(function (c) { root.V2.confused.push(c); });
      if (typeof root.__NJ_REBUILD_V2 === 'function') root.__NJ_REBUILD_V2();
    } else if (kind === 'v2') {
      stamp(order.sentences, d.sentences || [], d.sentencesOrder, function (s) { return s.jp; });
      stamp(order.cloze, d.cloze || [], d.clozeOrder, function (c) { return c.prompt; });
      (d.sentences || []).forEach(function (s) { root.V2.sentences.push(s); });
      (d.cloze || []).forEach(function (c) { root.V2.cloze.push(c); });
      resort(root.V2.sentences, order.sentences, function (s) { return s.jp; });
      resort(root.V2.cloze, order.cloze, function (c) { return c.prompt; });
      if (typeof root.__NJ_REBUILD_V2 === 'function') root.__NJ_REBUILD_V2();
    } else if (kind === 'practice') {
      root.PRACTICE_POOL = root.PRACTICE_POOL || {}; root.PRACTICE_POOL[lv] = d.lessons || [];
    } else if (kind === 'listen') {
      root.LISTEN_TESTS.tests = d.tests || [];
      root.LISTEN_TESTS.reading = d.reading || null;
    }
    NJ_DATA.loadedAt[chunk] = Date.now();
  }

  function fetchChunk(chunk) {
    if (loaded.has(chunk)) return Promise.resolve(chunk);
    if (inflight.has(chunk)) return inflight.get(chunk);
    var p = fetch(urlFor(chunk), { credentials: 'same-origin' })
      .then(function (r) {
        if (!r.ok) throw new Error('NJ: ' + chunk + ' HTTP ' + r.status);
        return r.json();
      })
      .then(function (d) { merge(chunk, d); loaded.add(chunk); inflight.delete(chunk); return chunk; })
      .catch(function (e) { inflight.delete(chunk); throw e; });
    inflight.set(chunk, p);
    return p;
  }

  function ensure(chunks) {
    return Promise.all(expand(chunks).map(fetchChunk)).then(function () { return true; });
  }

  /* ---- view -> chunks map (single source of truth; see INTEGRATION.md) ---- */
  function chunksFor(name, data) {
    data = data || {};
    var lv = LEVELS.indexOf(data.lv) >= 0 ? data.lv : 'N5';
    switch (name) {
      /* no data: home/lessons/quiz pickers render from S + TXT only */
      case 'home': case 'lessons': case 'quiz': case 'qtype': case 'letters':
      case 'profile': case 'progress': case 'about': case 'donate': case 'addq':
      case 'wordlist': case 'kanjistory': case 'listenmissing': case 'guide':
        return name === 'lessons' ? ['index'] : [];
      case 'units': return ['index'];
      case 'unit': return ['lessons:' + lv, 'dict:' + lv]; /* dict:lv feeds annotate() furigana */
      case 'study_lesson': return ['lessons:' + lv, 'dict:' + lv];
      case 'session':
        if (data.mock) return ['lessons:' + lv, 'practice:' + lv];
        if (data.type === 'words' || data.type === 'kanji') return ['dict:' + lv];
        if (data.type === 'sent') return ['lessons:' + lv];
        return []; /* hira/kata: KANA table is in app.js */
      case 'dict': return ['dict:all']; /* search + MT span all levels */
      case 'graph': return ['index', 'dict:all'];
      case 'wordlistlv': case 'serial': case 'serial_lv': case 'serial_cat': case 'serial_quiz':
        return ['dict:' + lv];
      case 'kanjib': return ['kanji:all'];
      case 'kstories2': return ['stories:' + lv];
      case 'kanjidetail': return ['kanji:all', 'v2:common', 'dict:all'];
      case 'sentlab': return ['lessons:' + lv, 'dict:' + lv, 'v2:' + lv];
      case 'cloze': return ['v2:' + lv];
      case 'confuse': case 'family': return ['v2:common', 'dict:all'];
      case 'mock': return []; /* level picker only */
      case 'mocksec': return ['mocks:' + lv, 'practice:' + lv]; /* mock_full.js list; section picker fallback needs mocksession chunks */
      case 'mocksession': return ['dict:all', 'lessons:' + lv]; /* distractors drawn cross-level */
      case 'fullmock': return ['mocks:' + lv];
      case 'listen': case 'readcheck': return ['listen'];
      case 'ai': return ['index', 'dict:all', 'v2:common'];
      default: return [];
    }
  }

  /* ---- loading / error UI (BN/EN, preserves petals/bg underneath) ---- */
  var overlay = null, showTimer = null;
  function ensureOverlay() {
    if (overlay || typeof document === 'undefined') return overlay;
    var st = document.createElement('style');
    st.textContent = '#njLoad{position:fixed;inset:0;z-index:950;display:flex;align-items:center;justify-content:center;background:rgba(0,0,0,.45)}' +
      '#njLoad .njCard{background:var(--card,#18181e);color:var(--fg,#f4f4f6);border:1px solid var(--line,#2c2c33);border-radius:18px;padding:22px 26px;text-align:center;max-width:min(88vw,360px);box-shadow:0 18px 50px var(--shadow,rgba(0,0,0,.6))}' +
      '#njLoad .njSpin{width:34px;height:34px;margin:0 auto 12px;border-radius:50%;border:3px solid var(--line,#2c2c33);border-top-color:#ec7196;animation:njSpin .8s linear infinite}' +
      '@keyframes njSpin{to{transform:rotate(360deg)}}' +
      '#njLoad button{margin:10px 5px 0}';
    document.head.appendChild(st);
    overlay = document.createElement('div');
    overlay.id = 'njLoad'; overlay.hidden = true;
    overlay.innerHTML = '<div class="njCard" role="status" aria-live="polite"></div>';
    document.body.appendChild(overlay);
    return overlay;
  }
  function showLoading() {
    if (!ensureOverlay()) return;
    var t = TXT[lang()];
    overlay.querySelector('.njCard').innerHTML =
      '<div class="njSpin"></div><div>' + t.loading + '</div>';
    /* Only flash the overlay for slow loads; cached chunks resolve first. */
    clearTimeout(showTimer);
    showTimer = setTimeout(function () { overlay.hidden = false; }, 150);
  }
  function hideLoading() {
    clearTimeout(showTimer);
    if (overlay) overlay.hidden = true;
  }
  function showError(onRetry, onCancel) {
    if (!ensureOverlay()) { onCancel(); return; }
    var t = TXT[lang()];
    clearTimeout(showTimer);
    overlay.hidden = false;
    overlay.querySelector('.njCard').innerHTML =
      '<div>' + t.err + '</div>' +
      '<button class="btn3d" id="njRetry">' + t.retry + '</button>' +
      '<button class="btn3d" id="njCancel">' + t.home + '</button>';
    overlay.querySelector('#njRetry').onclick = function () { hideLoading(); onRetry(); };
    overlay.querySelector('#njCancel').onclick = function () { hideLoading(); onCancel(); };
  }

  /* Router gate: resolves when the view's chunks are merged; on failure
   * shows BN/EN error + retry; rejects with {njCancel:true} if user bails. */
  function ensureFor(name, data) {
    var chunks = chunksFor(name, data);
    if (!chunks.length || expand(chunks).every(function (c) { return loaded.has(c); })) {
      return Promise.resolve(true);
    }
    return new Promise(function (resolve, reject) {
      (function attempt() {
        showLoading();
        ensure(chunks).then(function () { hideLoading(); resolve(true); })
          .catch(function () {
            showError(attempt, function () { reject({ njCancel: true }); });
          });
      })();
    });
  }

  function prefetch(chunks) {
    try {
      var c = navigator.connection;
      if (c && (c.saveData || /2g/.test(c.effectiveType || ''))) return;
    } catch (e) { /* ignore */ }
    ensure(chunks).catch(function () { /* prefetch is best-effort */ });
  }

  root.NJ = {
    version: VERSION, base: BASE, loaded: loaded,
    ensure: ensure, ensureFor: ensureFor, chunksFor: chunksFor,
    prefetch: prefetch, _expand: expand, _urlFor: urlFor, _merge: merge
  };

  /* Warm the tiny index after first paint so Lessons opens instantly. */
  if (typeof document !== 'undefined' && root.addEventListener) {
    root.addEventListener('load', function () {
      var idle = root.requestIdleCallback || function (f) { setTimeout(f, 1200); };
      idle(function () { prefetch(['index']); });
    });
  }
})(typeof window !== 'undefined' ? window : globalThis);
