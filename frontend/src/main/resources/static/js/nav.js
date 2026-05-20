(function () {
  function onReady(fn) {
    if (document.readyState === "loading") document.addEventListener("DOMContentLoaded", fn);
    else fn();
  }

  onReady(function () {
    var toggle = document.querySelector("[data-lux-nav-toggle]");
    var backdrop = document.querySelector("[data-lux-nav-backdrop]");
    function close() {
      document.body.classList.remove("lux-nav-open");
    }
    function open() {
      document.body.classList.add("lux-nav-open");
    }
    if (toggle) {
      toggle.addEventListener("click", function () {
        document.body.classList.toggle("lux-nav-open");
      });
    }
    if (backdrop) {
      backdrop.addEventListener("click", close);
    }
    document.querySelectorAll(".lux-nav__link").forEach(function (a) {
      a.addEventListener("click", function () {
        if (window.matchMedia("(max-width: 991px)").matches) close();
      });
    });
    document.addEventListener("keydown", function (e) {
      if (e.key === "Escape") close();
    });
  });
})();
