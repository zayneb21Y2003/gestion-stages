/**
 * Pip : le petit robot a ecran LED (inspire du design "Pip Login").
 *
 * - Pip.mount(el, expr)  : construit Pip dans un element et renvoie { el, frame(n, etat) }.
 * - Pip.gazeFrom(el, x, y): direction du regard (en points LED) vers un point de l'ecran.
 * - Pip.onFrame(fn)       : ajoute une fonction appelee a chaque image (fn(n), n en secondes).
 * - Tout element [data-pip="humeur"] est monte automatiquement avec un comportement "ambiant" :
 *   idle (suit le pointeur, cligne, s'endort), cross (refus, lumiere rouge), search (cherche), happy.
 */
(function () {
  "use strict";

  // ------------------------------------------------------------------ outils
  var TAU = Math.PI * 2;
  var cl = function (v) { return Math.min(1, Math.max(0, v)); };
  var L = function (a, b, k) { return a + (b - a) * k; };
  var sm = function (t) { return t * t * t * (t * (t * 6 - 15) + 10); };
  var hash = function (i) { var s = Math.sin(i * 127.1 + 311.7) * 43758.5453; return s - Math.floor(s); };
  var now = function () { return performance.now() / 1000; };
  var reduced = window.matchMedia && matchMedia("(prefers-reduced-motion: reduce)").matches;

  // ------------------------------------------------------------------ matrice LED 19 x 14
  var COLS = 19, ROWS = 14, PITCH = 8, DOT = 5.4, RADIUS = 1.8, GLOW_R = 4.2;
  var OX = (164 - (COLS - 1) * PITCH) / 2, OY = (124 - (ROWS - 1) * PITCH) / 2;
  var SCREEN = { w: 164, h: 124, dpr: 2 };
  var UNLIT = "rgba(255,255,255,.04)";
  var LIT = function (v) { return "rgba(246,244,236," + v + ")"; };
  var GLOW = function (v) { return "rgba(220,255,236," + v * 0.8 + ")"; };

  /** Un oeil par expression : 9 lignes de 7 ('#' = allume) */
  var E = {
    idle: ["..###..", ".#####.", "#######", "#######", "#######", "#######", ".#####.", "..###..", "......."],
    blink: [".......", ".......", ".......", ".......", "#######", ".......", ".......", ".......", "......."],
    read: [".......", ".......", ".......", ".#####.", "#######", "#######", ".#####.", ".......", "......."],
    star: ["...#...", "...#...", "..###..", "#######", "..###..", "..#.#..", ".#...#.", ".......", "......."],
    heart: [".......", ".##.##.", "#######", "#######", ".#####.", "..###..", "...#...", ".......", "......."],
    happy: [".......", ".......", "..###..", ".#...#.", "#.....#", ".......", ".......", ".......", "......."],
    sleepy: [".......", ".......", ".......", ".......", ".......", "#######", ".#####.", ".......", "......."],
    shy: [".......", ".......", ".......", ".......", ".#####.", "#######", ".......", ".......", "......."],
    cross: ["#.....#", ".#...#.", "..#.#..", "...#...", "..#.#..", ".#...#.", "#.....#", ".......", "......."],
    off: [".......", ".......", ".......", ".......", ".......", ".......", ".......", ".......", "......."]
  };
  /** L'anneau de chargement : 8 points, une tete brillante qui tourne a 1,6 tour/s */
  var RING = [[3, 1], [5, 2], [6, 4], [5, 6], [3, 7], [1, 6], [0, 4], [1, 2]];
  var EYE_COLS = [2, 10];
  /** Expressions dont les yeux restent centres (le regard ne les deplace pas) */
  var FIXED = ["sleepy", "happy", "heart", "star", "load", "shy", "cross"];

  function bitmap(name, gx, gy, t, mask) {
    var g = new Float32Array(COLS * ROWS);
    EYE_COLS.forEach(function (ex, ei) {
      if (mask && mask[ei]) return;
      if (name === "load") {
        RING.forEach(function (cr, j) {
          var ph = (((j / 8 - t * 1.6) % 1) + 1) % 1;
          g[(3 + cr[1]) * COLS + ex + cr[0]] = 0.25 + 0.75 * Math.pow(1 - ph, 3);
        });
        return;
      }
      var b = E[name] || E.idle;
      for (var r = 0; r < 9; r++)
        for (var c = 0; c < 7; c++)
          if (b[r][c] === "#") {
            var x = ex + c + gx, y = 2 + r + gy;
            if (x >= 0 && x < COLS && y >= 0 && y < ROWS) g[y * COLS + x] = 1;
          }
    });
    return g;
  }

  function rect(c, x, y, w, h, r) {
    c.beginPath();
    if (c.roundRect) c.roundRect(x, y, w, h, r);
    else c.rect(x, y, w, h);
    c.fill();
  }

  /** Fondu point par point de la matrice A vers B (k de 0 a 1) */
  function drawLED(led, glow, A, B, k) {
    [led, glow].forEach(function (c) {
      c.setTransform(SCREEN.dpr, 0, 0, SCREEN.dpr, 0, 0);
      c.clearRect(0, 0, SCREEN.w, SCREEN.h);
    });
    for (var y = 0; y < ROWS; y++)
      for (var x = 0; x < COLS; x++) {
        var i = y * COLS + x,
          kk = sm(cl((k - hash(i) * 0.4) / 0.6)),
          v = L(A[i], B[i], kk),
          px = OX + x * PITCH,
          py = OY + y * PITCH;
        led.fillStyle = UNLIT;
        rect(led, px - DOT / 2, py - DOT / 2, DOT, DOT, RADIUS);
        if (v > 0.01) {
          led.fillStyle = LIT(v);
          rect(led, px - DOT / 2, py - DOT / 2, DOT, DOT, RADIUS);
          glow.fillStyle = GLOW(v);
          glow.beginPath();
          glow.arc(px, py, GLOW_R, 0, TAU);
          glow.fill();
        }
      }
  }

  // ------------------------------------------------------------------ montage d'un Pip
  var RED = {
    glow: "radial-gradient(circle at 36% 32%,#fff1ef 0 16%,#ff7a6e 52%,#e5484d 100%)",
    halo: "radial-gradient(circle,rgba(255,110,100,.55),rgba(255,110,100,0) 70%)",
    ear: "#ff6b61",
    earGreen: "#8ff0c2"
  };
  var W = SCREEN.w * SCREEN.dpr, H = SCREEN.h * SCREEN.dpr;
  var TEMPLATE =
    '<div class="pip-ear pip-ear-left"><i class="pip-ear-slot"></i><b class="pip-ear-light"></b></div>' +
    '<div class="pip-ear pip-ear-right"><i class="pip-ear-slot"></i><b class="pip-ear-light"></b></div>' +
    '<div class="pip-antenna"><div class="pip-stem"></div><div class="pip-halo"></div>' +
    '<div class="pip-ball"></div><div class="pip-glow"></div></div>' +
    '<div class="pip-head"><div class="pip-spec"></div><div class="pip-bezel"></div>' +
    '<div class="pip-screen">' +
    '<canvas class="pip-led-glow" width="' + W + '" height="' + H + '"></canvas>' +
    '<canvas class="pip-led" width="' + W + '" height="' + H + '"></canvas>' +
    '<div class="pip-glass"></div><div class="pip-arc"></div></div></div>';

  function mount(host, expr) {
    host.classList.add("pip");
    host.setAttribute("aria-hidden", "true");
    host.innerHTML = TEMPLATE;
    var q = function (s) { return host.querySelector(s); };
    var led = q(".pip-led").getContext("2d"),
      ledGlow = q(".pip-led-glow").getContext("2d"),
      antenna = q(".pip-antenna"),
      ball = q(".pip-glow"),
      halo = q(".pip-halo"),
      ears = host.querySelectorAll(".pip-ear-light");
    var first = expr || "idle";
    var st = { expr: first, prev: first, at: -9, aty: null, arot: null };

    /**
     * Dessine Pip a l'instant n (secondes).
     * f = { expr, gx, gy, ty, rot, sx, sy, glow (0..1), red (bool), peek (0..1) }
     */
    function frame(n, f) {
      if (f.expr !== st.expr) {
        st.prev = st.expr;
        st.expr = f.expr;
        st.at = n;
      }
      var since = n - st.at;
      var R = function (x) {
        return FIXED.indexOf(x) >= 0 ? [0, 0] : [Math.round(f.gx || 0), Math.round(f.gy || 0)];
      };
      var blink = st.expr === "blink" || st.prev === "blink";
      var k = blink ? cl(since / 0.08) * 1.5 : cl(since / 0.34);
      var rp = R(st.prev), rc = R(st.expr);
      var A = bitmap(st.prev, rp[0], rp[1], n);
      var B = bitmap(st.expr, rc[0], rc[1], n);
      // le coup d'oeil : l'oeil gauche regarde dehors, le droit reste timide
      if (f.peek > 0.01) {
        var P = bitmap("idle", -1, 2, n, [1, 0]),
          S = bitmap("shy", 0, 0, n, [0, 1]);
        for (var i = 0; i < B.length; i++) B[i] = L(B[i], Math.max(P[i], S[i]), f.peek);
      }
      drawLED(led, ledGlow, A, B, k);

      var ty = f.ty || 0, rot = f.rot || 0;
      host.style.transform =
        "translateY(" + ty + "px) rotate(" + rot + "deg) scale(" + (f.sx || 1) + "," + (f.sy || 1) + ")";
      // l'antenne suit le corps avec un leger retard
      st.aty = st.aty === null ? ty : L(st.aty, ty, 0.25);
      st.arot = st.arot === null ? rot : L(st.arot, rot, 0.25);
      var sway = reduced ? 0 : 2.5 * Math.sin((n * TAU) / 2 + 1);
      antenna.style.transform = "rotate(" + (-(rot - st.arot) * 6 - (ty - st.aty) * 0.9 + sway) + "deg)";

      var g = f.glow || 0;
      ball.style.opacity = String(g);
      halo.style.opacity = String(g * 0.9);
      ball.style.background = f.red ? RED.glow : "";
      halo.style.background = f.red ? RED.halo : "";
      ears.forEach(function (b) {
        b.style.opacity = String(g);
        b.style.background = f.red ? RED.ear : RED.earGreen;
      });
    }

    return { el: host, frame: frame };
  }

  // ------------------------------------------------------------------ regard et pointeur
  var pointer = { x: innerWidth / 2, y: innerHeight * 0.3, last: now() };
  addEventListener("pointermove", function (e) {
    pointer.x = e.clientX;
    pointer.y = e.clientY;
    pointer.last = now();
  }, { passive: true });
  addEventListener("keydown", function () { pointer.last = now(); });

  /** [gx, gy, dx] : regard en points LED vers (x, y), et ecart horizontal en px de Pip */
  function gazeFrom(host, x, y) {
    var r = host.getBoundingClientRect(),
      s = r.width / 200 || 1,
      dx = x - (r.left + r.width / 2),
      dy = y - (r.top + r.height * 0.4),
      d = Math.hypot(dx, dy),
      m = (Math.min(1, d / (200 * s)) * 2.4) / Math.max(d, 1);
    return [dx * m, dy * m, dx / s];
  }

  // ------------------------------------------------------------------ boucle commune
  var frames = [];
  function onFrame(fn) { frames.push(fn); }
  function tick(ms) {
    var n = ms / 1000;
    for (var i = 0; i < frames.length; i++) frames[i](n);
    requestAnimationFrame(tick);
  }

  // ------------------------------------------------------------------ Pip "ambiant" ([data-pip])
  function ambient(host) {
    var mood = host.getAttribute("data-pip") || "idle";
    var start = { cross: "cross", happy: "happy", sleepy: "sleepy", search: "idle", idle: "idle" }[mood] || "idle";
    var pip = mount(host, start);
    var nextBlink = now() + 2 + Math.random() * 3, blinkEnd = 0;
    // juste apres la connexion : des coeurs et un petit saut
    var welcome = -9;
    try {
      if (mood === "idle" && sessionStorage.getItem("pip-bienvenue")) {
        sessionStorage.removeItem("pip-bienvenue");
        welcome = now();
      }
    } catch (e) { /* stockage indisponible */ }

    return function (n) {
      // cache (fenetre de confirmation fermee, onglet masque...) : rien a dessiner
      if (host.getClientRects().length === 0) return;
      var t = now();
      var gz = gazeFrom(host, pointer.x, pointer.y);
      var gx = gz[0], gy = gz[1];
      var bob = reduced ? 0 : 2 * Math.sin((n * TAU) / 2);
      var rot = Math.max(-1, Math.min(1, gz[2] / 400)) * 5;
      var expr = "idle", glow = 0, red = false, ty = bob;

      if (t > nextBlink) {
        blinkEnd = t + 0.12;
        nextBlink = t + 2.5 + Math.random() * 4;
      }
      var blinking = t < blinkEnd;
      var wu = t - welcome;

      if (mood === "cross") {
        expr = "cross";
        red = true;
        glow = 0.7 + 0.3 * Math.sin(n * TAU * 0.8);
        var u = n % 4;
        if (!reduced && u < 1.2) rot += 9 * Math.sin(u * TAU * 2.2) * Math.exp(-2.2 * u);
      } else if (mood === "sleepy") {
        // endormi ; il entrouvre un oeil quand le pointeur s'approche
        var dist = Math.hypot(gz[0], gz[1]);
        expr = dist < 2.3 && t - pointer.last < 1.5 ? "idle" : "sleepy";
        ty += reduced ? 0 : 6 + 3 * Math.sin((n * TAU) / 4);
        rot = 0;
      } else if (mood === "happy") {
        expr = blinking ? "blink" : "happy";
      } else if (wu < 2.2) {
        expr = "heart";
        glow = 1 - sm(cl((wu - 1.6) / 0.6));
        if (!reduced) ty -= 30 * Math.sin(Math.PI * cl(wu / 0.5));
      } else if (mood === "search") {
        gx = 2.2 * Math.sin(n * 1.3);
        gy = 0.8 * Math.sin(n * 0.7);
        expr = blinking ? "blink" : "idle";
        rot = 4 * Math.sin(n * 1.3);
      } else if (t - pointer.last > 8) {
        expr = "sleepy";
        ty += reduced ? 0 : 10;
      } else {
        expr = blinking ? "blink" : "idle";
      }
      pip.frame(n, { expr: expr, gx: gx, gy: gy, ty: ty, rot: rot, glow: glow, red: red });
    };
  }

  window.Pip = { mount: mount, gazeFrom: gazeFrom, pointer: pointer, onFrame: onFrame, reduced: reduced };

  function start() {
    document.querySelectorAll("[data-pip]").forEach(function (el) { onFrame(ambient(el)); });
    requestAnimationFrame(tick);
  }
  if (document.readyState === "loading") document.addEventListener("DOMContentLoaded", start);
  else start();
})();
