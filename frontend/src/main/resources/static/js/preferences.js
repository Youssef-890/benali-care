(function () {
  var KEY_MOTION = 'benali_pref_reduced_motion';
  var KEY_COMPACT = 'benali_pref_compact';
  var KEY_CONTRAST = 'benali_pref_high_contrast';

  function read(key) {
    try {
      return localStorage.getItem(key) === '1';
    } catch (e) {
      return false;
    }
  }

  function apply() {
    var root = document.documentElement;
    root.classList.toggle('lux-pref-reduced-motion', read(KEY_MOTION));
    root.classList.toggle('lux-pref-compact', read(KEY_COMPACT));
    root.classList.toggle('lux-pref-high-contrast', read(KEY_CONTRAST));
  }

  apply();
  document.addEventListener('benali-prefs-changed', apply);
})();
