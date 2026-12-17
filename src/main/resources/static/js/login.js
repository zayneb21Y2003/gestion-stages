/**
 * Page de connexion : Pip reagit au vrai formulaire Spring Security.
 *  - lit l'email pendant la saisie (yeux "read" qui suivent le texte) ;
 *  - yeux en croix, "non" de la tete et lumiere rouge si l'email n'a pas de domaine ;
 *  - se cache derriere ses mains tant que le mot de passe a le focus (et jette un oeil pendant la saisie) ;
 *  - yeux en etoile au survol du bouton, anneau de chargement a l'envoi ;
 *  - s'endort apres 6 s sans activite ; croix au retour d'un echec de connexion, sourire apres une deconnexion.
 */
(function () {
  "use strict";
  var P = window.Pip;
  if (!P) return;

  var TAU = Math.PI * 2;
  var cl = function (v) { return Math.min(1, Math.max(0, v)); };
  var L = function (a, b, k) { return a + (b - a) * k; };
  var sm = function (t) { return t * t * t * (t * (t * 6 - 15) + 10); };
  var now = function () { return performance.now() / 1000; };
  var $ = function (id) { return document.getElementById(id); };

  var scene = $("loginScene"), fit = $("loginFit"), form = $("loginForm"),
    email = $("username"), pass = $("password"),
    fe = $("fieldEmail"), fp = $("fieldPassword"),
    hintEmail = $("hintEmail"), hintPassword = $("hintPassword"),
    btn = $("loginButton"), hands = [$("handLeft"), $("handRight")];
  if (!scene || !form) return;

  var pip = P.mount($("pip"), "idle");
  var EMAIL_OK = /^[^@\s]+@[^@\s]+\.[^@\s]+$/;
  /** Mains : au repos sur le bord de la carte, ou devant l'ecran (px de la scene) */
  var REST = [[448, 172], [592, 172]], COVER = [[484, 104], [548, 104]];

  var S = {
    err: -9,           // debut de la derniere reaction d'erreur
    errField: null,    // champ en rouge : "email" ou "password"
    tap: -9,           // envoi du formulaire
    typing: -9,        // derniere touche
    last: now(),       // derniere activite
    happy: -9,         // fin du sourire (apres deconnexion)
    over: false,       // pointeur sur le bouton
    peek: 0,
    nextBlink: now() + 2,
    blinkEnd: 0
  };

  // Un echec de connexion recharge la page avec ?error : Pip croise les yeux
  try { sessionStorage.removeItem("pip-bienvenue"); } catch (e) { /* ignore */ }
  if ($("marqueurErreur")) {
    S.err = now() + 0.3;
    S.errField = "password";
    hintPassword.textContent = "Identifiants incorrects";
  }
  if ($("marqueurDeconnexion")) S.happy = now() + 2;

  // ------------------------------------------------------------ ajustement a la fenetre
  function resize() {
    var k = Math.min(1, (innerWidth - 24) / 680, (innerHeight - 70) / 600);
    fit.style.width = 680 * k + "px";
    fit.style.height = 570 * k + "px";
    scene.style.transform = "scale(" + k + ")";
  }
  resize();
  addEventListener("resize", resize);

  // ------------------------------------------------------------ evenements du formulaire
  function erreur(champ, message) {
    S.err = now();
    S.errField = champ;
    (champ === "email" ? hintEmail : hintPassword).textContent = message;
  }
  function emailInvalide() {
    var v = email.value.trim();
    return v !== "" && !EMAIL_OK.test(v);
  }
  email.addEventListener("blur", function () {
    if (emailInvalide()) erreur("email", "Ajoutez le domaine");
  });
  [email, pass].forEach(function (el) {
    el.addEventListener("input", function () {
      S.typing = S.last = now();
      // corriger le champ en erreur le remet au neutre
      if ((S.errField === "email" && el === email) || S.errField === "password") S.errField = null;
    });
    el.addEventListener("focus", function () { S.last = now(); });
  });
  btn.addEventListener("pointerenter", function () { S.over = true; });
  btn.addEventListener("pointerleave", function () { S.over = false; });

  form.addEventListener("submit", function (e) {
    e.preventDefault();
    if (S.tap > 0) return;
    if (email.value.trim() === "" || emailInvalide()) {
      erreur("email", email.value.trim() === "" ? "Email requis" : "Ajoutez le domaine");
      email.focus();
      return;
    }
    if (pass.value === "") {
      erreur("password", "Mot de passe requis");
      pass.focus();
      return;
    }
    S.tap = now();
    btn.classList.add("is-loading");
    btn.setAttribute("aria-busy", "true");
    try { sessionStorage.setItem("pip-bienvenue", "1"); } catch (err) { /* ignore */ }
    // le temps de voir l'anneau de chargement, puis l'envoi reel (submit() ne relance pas cet evenement)
    setTimeout(function () { form.submit(); }, P.reduced ? 0 : 650);
  });

  // ------------------------------------------------------------ chaque image
  P.onFrame(function (n) {
    var t = now();
    var focus = document.activeElement === email ? "fe" : document.activeElement === pass ? "fp" : null;
    var gz = P.gazeFrom(pip.el, P.pointer.x, P.pointer.y);
    var gx = gz[0], gy = gz[1];
    var active = Math.max(S.last, P.pointer.last);
    var reading = focus === "fe" && t - S.typing < 1.2;
    if (reading) {
      gx = -2 + Math.min(1, email.value.length / 16) * 3.2;
      gy = 2;
    }
    var eu = t - S.err, tu = t - S.tap, cover = focus === "fp";
    if (t > S.nextBlink) {
      S.blinkEnd = t + 0.12;
      S.nextBlink = t + 2.5 + Math.random() * 4;
    }

    var expr =
      eu >= 0 && eu < 1.8 ? "cross"
      : S.tap > 0 ? "load"
      : t < S.happy ? "happy"
      : cover ? "shy"
      : reading ? "read"
      : S.over ? "star"
      : t - active > 6 ? "sleepy"
      : t < S.blinkEnd ? "blink"
      : "idle";

    // le corps
    var calm = P.reduced ? 0 : 1;
    var ty = calm * 2 * Math.sin((n * TAU) / 2),
      rot = Math.max(-1, Math.min(1, gz[2] / 400)) * 5;
    if (S.over || S.tap > 0) ty -= 12;
    if (S.tap > 0) rot += calm * 3 * Math.sin(tu * TAU * 1.4);
    if (expr === "sleepy") ty += 24 * sm(cl((t - active - 6) / 0.6));
    if (cover) ty += 8;
    if (t - S.typing < 0.12) ty -= calm * 3 * Math.sin((Math.PI * (t - S.typing)) / 0.12);
    if (eu >= 0 && eu < 1.3) rot += calm * 9 * Math.sin(eu * TAU * 2.2) * Math.exp(-2.2 * eu);

    // la lumiere : verte au survol et a l'envoi, rouge en cas d'erreur
    var red = eu >= 0 && eu < 1.8;
    var glow = red ? 1 : S.tap > 0 ? 0.6 + 0.4 * Math.sin(tu * TAU * 2.4) : S.over ? 1 : 0;

    // le coup d'oeil pendant la saisie du mot de passe
    var peekWanted = cover && t - S.typing < 0.6 ? 1 : 0;
    S.peek = L(S.peek, peekWanted, 0.15);

    pip.frame(n, { expr: expr, gx: gx, gy: gy, ty: ty, rot: rot, glow: glow, red: red, peek: cover ? S.peek : 0 });

    // les mains
    hands.forEach(function (h, i) {
      var k = cover ? (i === 1 ? 1 - S.peek * 0.55 : 1) : 0;
      h.style.transform =
        "translate(" + L(REST[i][0], COVER[i][0], k) + "px," + (L(REST[i][1], COVER[i][1], k) + ty * k) + "px)" +
        " rotate(" + (i ? -1 : 1) * -14 * k + "deg) scale(" + (1 + 0.35 * k) + ")";
    });

    // les champs : rouge et secousse sur le champ en erreur
    fe.classList.toggle("is-error", S.errField === "email");
    fp.classList.toggle("is-error", S.errField === "password");
    hintEmail.classList.toggle("is-visible", S.errField === "email");
    hintPassword.classList.toggle("is-visible", S.errField === "password");
    var sh = eu >= 0 && eu < 0.6 ? calm * 7 * Math.sin(eu * TAU * 6) * Math.exp(-5 * eu) : 0;
    fe.style.transform = S.errField === "email" ? "translateX(" + sh + "px)" : "";
    fp.style.transform = S.errField === "password" ? "translateX(" + sh + "px)" : "";
  });
})();
