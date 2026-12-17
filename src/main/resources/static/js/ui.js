/**
 * Interface commune :
 *  1. Confirmations : tout <form data-confirm="Question ?"> ouvre la fenetre de confirmation (avec Pip)
 *     au lieu du confirm() du navigateur. Options : data-confirm-detail, data-confirm-ok.
 *  2. Notifications : les messages flash (.qs-toast) disparaissent seuls (pause au survol).
 *  3. Tableaux : un champ [data-filtre="#idTableau"] filtre les lignes pendant la saisie.
 */
(function () {
  "use strict";

  // ------------------------------------------------------------ 1. confirmations
  var modalEl = document.getElementById("qsConfirm");
  var enAttente = null;

  document.addEventListener("submit", function (e) {
    var form = e.target;
    if (!(form instanceof HTMLFormElement) || !form.dataset.confirm) return;

    // sans Bootstrap : la confirmation du navigateur
    if (!modalEl || !window.bootstrap) {
      if (!window.confirm(form.dataset.confirm)) e.preventDefault();
      return;
    }
    e.preventDefault();
    enAttente = form;
    modalEl.querySelector("[data-confirm-title]").textContent = form.dataset.confirm;
    modalEl.querySelector("[data-confirm-detail]").textContent =
      form.dataset.confirmDetail || "Cette action est définitive.";
    modalEl.querySelector("[data-confirm-ok]").textContent = form.dataset.confirmOk || "Supprimer";
    bootstrap.Modal.getOrCreateInstance(modalEl).show();
  }, true);

  if (modalEl) {
    modalEl.querySelector("[data-confirm-ok]").addEventListener("click", function () {
      var form = enAttente;
      enAttente = null;
      if (!form) return;
      this.disabled = true;
      // submit() n'emet pas d'evenement "submit" : pas de nouvelle confirmation
      form.submit();
    });
    modalEl.addEventListener("hidden.bs.modal", function () {
      enAttente = null;
      modalEl.querySelector("[data-confirm-ok]").disabled = false;
    });
    // le bouton principal recoit le focus a l'ouverture
    modalEl.addEventListener("shown.bs.modal", function () {
      modalEl.querySelector("[data-confirm-ok]").focus();
    });
  }

  // ------------------------------------------------------------ 2. notifications
  function fermer(toast) {
    if (toast.classList.contains("is-leaving")) return;
    toast.classList.add("is-leaving");
    setTimeout(function () { toast.remove(); }, 300);
  }
  document.querySelectorAll(".qs-toast").forEach(function (toast) {
    var barre = toast.querySelector(".qs-toast-bar");
    if (barre) barre.addEventListener("animationend", function () { fermer(toast); });
    var bouton = toast.querySelector(".qs-toast-close");
    if (bouton) bouton.addEventListener("click", function () { fermer(toast); });
  });

  // ------------------------------------------------------------ 3. filtre des tableaux
  var normaliser = function (s) {
    return (s || "").toLowerCase().normalize("NFD").replace(/[̀-ͯ]/g, "").trim();
  };
  document.querySelectorAll("[data-filtre]").forEach(function (champ) {
    var table = document.querySelector(champ.dataset.filtre);
    if (!table) return;
    var lignes = Array.prototype.slice.call(table.tBodies[0].rows);
    var vide = document.querySelector('[data-filtre-vide="' + champ.dataset.filtre + '"]');
    var compteur = document.querySelector('[data-filtre-compte="' + champ.dataset.filtre + '"]');
    var textes = lignes.map(function (tr) { return normaliser(tr.textContent); });

    champ.addEventListener("input", function () {
      var q = normaliser(champ.value), visibles = 0;
      lignes.forEach(function (tr, i) {
        var ok = !q || textes[i].indexOf(q) >= 0;
        tr.hidden = !ok;
        if (ok) visibles++;
      });
      if (vide) vide.hidden = visibles > 0;
      if (compteur) compteur.textContent = String(visibles);
    });
  });
})();
