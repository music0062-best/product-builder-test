(function () {
  let result = window.VERA_STATE;
  if (!result || !Array.isArray(result.looks) || result.looks.length === 0) return;

  const I18N = window.VERA_I18N || {};
  const URLS = window.VERA_URLS || { page: '/', api: '/api/recommendations' };
  // Demo profile of the current gender; untouched values are left out of URLs so they follow the gender
  const DEFAULTS = window.VERA_DEFAULTS || {};

  let activeIndex = Number(window.VERA_ACTIVE_INDEX) || 0;
  const savedSet = new Set();
  // Measurements and name take effect only when the form is submitted
  const applied = {
    name: result.profile.name,
    height: result.profile.heightCm,
    weight: result.profile.weightKg
  };
  let requestSeq = 0;

  const heroImage = document.getElementById('hero-look-image');
  const heroKicker = document.getElementById('hero-look-kicker');
  const heroTitle = document.getElementById('hero-look-title');
  const heroSummary = document.getElementById('hero-look-summary');
  const heroTip = document.getElementById('hero-styling-tip');
  const heroFitTag = document.getElementById('hero-fit-tag');
  const heroMatch = document.getElementById('hero-match-badge');
  const heroColors = document.getElementById('hero-recommended-colors');
  const garmentGrid = document.getElementById('garment-grid');
  const garmentSub = document.getElementById('garment-sub');
  const tabs = document.querySelectorAll('.look-tab');
  const cards = document.querySelectorAll('.look-card');
  const langButtons = document.querySelectorAll('[data-lang-btn]');
  const btnBookmark = document.getElementById('btn-bookmark');
  const bookmarkIcon = document.getElementById('bookmark-icon');
  const btnSave = document.getElementById('btn-save-look');
  const btnRegenerate = document.getElementById('btn-regenerate');
  const btnEditProfile = document.getElementById('btn-edit-profile');
  const toastBanner = document.getElementById('toast-banner');
  const toastMessage = document.getElementById('toast-message');
  const measurementForm = document.getElementById('user-measurement-form');
  const inputPhotoFile = document.getElementById('input-photo-file');
  const inputPhotoPreview = document.getElementById('input-photo-preview');
  const inputUserName = document.getElementById('input-user-name');
  const inputHeight = document.getElementById('input-height');
  const inputWeight = document.getElementById('input-weight');
  const summaryUserTitle = document.getElementById('summary-user-title');
  const summaryMeasurementsBadge = document.getElementById('summary-measurements-badge');
  const summaryBodyNote = document.getElementById('summary-body-note');
  const preferencesPanel = document.getElementById('style-preferences');
  const prefBudget = document.getElementById('pref-budget');
  const genderInputs = document.querySelectorAll('input[name="gender"]');

  let toastTimer;
  function showToast(msg) {
    if (!msg) return;
    toastMessage.textContent = msg;
    toastBanner.classList.remove('hidden');
    clearTimeout(toastTimer);
    toastTimer = setTimeout(function () {
      toastBanner.classList.add('hidden');
    }, 2600);
  }

  function fillTemplate(template, values) {
    return String(template || '').replace(/\{(\w+)\}/g, function (match, key) {
      return Object.prototype.hasOwnProperty.call(values, key) ? values[key] : match;
    });
  }

  // API image paths are root-relative; prefix the app's context path
  function assetUrl(path) {
    return URLS.page.replace(/\/$/, '') + path;
  }

  // ---------- Request parameters & URL state ----------

  function buildParams(options) {
    const keepDefaults = !(options && options.dropDefaults);
    const params = new URLSearchParams();
    if (result.gender && result.gender !== 'women') params.set('gender', result.gender);
    // The untouched demo name is omitted so it follows the language and gender
    if (applied.name !== DEFAULTS.name) params.set('name', applied.name);
    if (keepDefaults || applied.height !== DEFAULTS.height) params.set('height', applied.height);
    if (keepDefaults || applied.weight !== DEFAULTS.weight) params.set('weight', applied.weight);

    const fit = document.querySelector('input[name="pref-fit"]:checked');
    const tone = document.querySelector('input[name="pref-tone"]:checked');
    if (fit) params.set('fit', fit.value);
    if (tone) params.set('tone', tone.value);
    document.querySelectorAll('input[name="pref-avoid"]:checked').forEach(function (el) {
      params.append('avoid', el.value);
    });
    if (Number(prefBudget.value) > 0) params.set('budget', prefBudget.value);
    return params;
  }

  // Keep the address bar shareable and reload-safe
  function syncUrl() {
    const params = buildParams();
    params.set('look', activeIndex);
    history.replaceState(null, '', URLS.page + '?' + params.toString());
  }

  function fetchRecommendations() {
    const seq = ++requestSeq;
    return fetch(URLS.api + '?' + buildParams().toString(), { headers: { Accept: 'application/json' } })
      .then(function (res) {
        if (!res.ok) throw new Error('HTTP ' + res.status);
        return res.json();
      })
      .then(function (data) {
        // Ignore responses that were superseded by a newer request
        if (seq !== requestSeq) return null;
        result = data;
        return data;
      });
  }

  // Remember the inputs server-side (cookie-keyed profile) so the next visit starts from them.
  // keepalive lets the save finish even when the page is navigating away (gender switch).
  function saveProfile(params) {
    if (!URLS.profile) return;
    fetch(URLS.profile, {
      method: 'POST',
      body: params || buildParams(),
      headers: csrfHeaders(),
      credentials: 'same-origin',
      keepalive: true
    }).catch(function () { /* best-effort */ });
  }

  // Spring Security rejects POST/DELETE without the CSRF token the page was rendered with
  function csrfHeaders() {
    const token = document.querySelector('meta[name="_csrf"]');
    const header = document.querySelector('meta[name="_csrf_header"]');
    const headers = {};
    if (token && header) headers[header.content] = token.content;
    return headers;
  }

  // ---------- Rendering ----------

  function renderSummary() {
    summaryUserTitle.textContent = result.profile.summaryTitle;
    summaryMeasurementsBadge.textContent = result.profile.heightCm + 'cm · ' + result.profile.weightKg + 'kg';
    summaryBodyNote.textContent = result.profile.bodyAnalysisSummary;
  }

  function el(tag, className, text) {
    const node = document.createElement(tag);
    if (className) node.className = className;
    if (text !== undefined) node.textContent = text;
    return node;
  }

  function createGarmentCard(item) {
    const article = el('article', 'h-full bg-light-surface-container-lowest border border-light-outline-variant rounded-md p-gutter-md flex flex-col gap-gutter-sm');
    article.setAttribute('data-component-id', 'card-elevated');
    article.setAttribute('data-component-type', 'card');
    article.setAttribute('data-component-variant', 'elevated');

    const header = el('header', 'flex items-baseline justify-between gap-gutter-xs');
    const tag = el('span', 'font-mono text-mono-md text-light-tertiary tabular-nums', item.tag);
    tag.setAttribute('data-design-text-token', 'mono-md');
    const price = el('span', 'font-mono text-mono-md text-light-on-surface-variant tabular-nums', item.priceLabel);
    price.setAttribute('data-design-text-token', 'mono-md');
    header.appendChild(tag);
    header.appendChild(price);

    const heading = el('h3', 'font-title text-title-md text-light-on-surface', item.name);
    heading.setAttribute('data-design-text-token', 'title-md');
    const desc = el('p', 'font-body text-body-md text-light-on-surface-variant text-pretty flex-1', item.desc);
    desc.setAttribute('data-design-text-token', 'body-md');

    article.appendChild(header);
    article.appendChild(heading);
    article.appendChild(desc);

    if (item.avoided) {
      article.appendChild(el('p', 'font-label text-label-md text-light-error', I18N.itemAvoided));
    } else if (item.reasons && item.reasons.length) {
      article.appendChild(el('p', 'font-label text-label-md text-light-tertiary',
        item.reasons.map(function (r) { return '✓ ' + r; }).join(' · ')));
    }
    return article;
  }

  function renderLook(index) {
    const look = result.looks[index];
    if (!look) return;
    activeIndex = index;

    heroImage.src = assetUrl(look.image);
    heroImage.alt = look.alt;
    heroKicker.textContent = look.kicker;
    heroTitle.textContent = look.title;
    heroSummary.textContent = look.summary;
    heroTip.textContent = look.tip;
    heroFitTag.textContent = look.fitTag;
    heroMatch.textContent = look.match;
    heroColors.textContent = look.recommendedColors;

    garmentGrid.replaceChildren.apply(garmentGrid, (look.items || []).map(createGarmentCard));
    garmentSub.textContent = look.garmentSummary;
    garmentSub.classList.toggle('text-light-error', look.overBudget);
    garmentSub.classList.toggle('text-light-on-surface-variant', !look.overBudget);

    tabs.forEach(function (tab, i) {
      const isSelected = i === index;
      tab.setAttribute('aria-pressed', isSelected ? 'true' : 'false');
      if (isSelected) {
        tab.classList.add('bg-light-primary', 'text-light-on-primary');
        tab.classList.remove('bg-light-surface-container-lowest', 'border', 'border-light-outline-variant', 'text-light-on-surface', 'hover:bg-light-surface-container');
      } else {
        tab.classList.remove('bg-light-primary', 'text-light-on-primary');
        tab.classList.add('bg-light-surface-container-lowest', 'border', 'border-light-outline-variant', 'text-light-on-surface', 'hover:bg-light-surface-container');
      }
    });

    cards.forEach(function (card, i) {
      const heading = card.querySelector('h3');
      const cardLook = result.looks[i];
      if (cardLook) {
        card.querySelector('.look-card-score').textContent = cardLook.matchPercent;
        card.querySelector('.look-card-best').classList.toggle('hidden', !cardLook.best);
        card.querySelector('.look-card-desc').textContent = cardLook.cardDescription;
      }
      if (i === index) {
        card.classList.add('border-light-primary');
        card.classList.remove('border-light-outline-variant');
        if (heading) {
          heading.classList.add('text-light-primary');
          heading.classList.remove('text-light-on-surface');
        }
      } else {
        card.classList.remove('border-light-primary');
        card.classList.add('border-light-outline-variant');
        if (heading) {
          heading.classList.remove('text-light-primary');
          heading.classList.add('text-light-on-surface');
        }
      }
    });

    const isSaved = savedSet.has(index);
    bookmarkIcon.style.fontVariationSettings = isSaved ? "'FILL' 1" : "'FILL' 0";
  }

  function selectLook(index) {
    renderLook(index);
    syncUrl();
  }

  // ---------- Events ----------

  // Language switch reloads with ?lang= so all server-rendered copy changes; the cookie remembers it
  langButtons.forEach(function (btn) {
    btn.addEventListener('click', function () {
      const target = btn.getAttribute('data-lang-btn');
      if (target === result.lang) return;
      const params = buildParams();
      params.set('look', activeIndex);
      params.set('lang', target);
      window.location.assign(URLS.page + '?' + params.toString());
    });
  });

  // Gender switches the whole catalog, so reload; unchanged demo measurements give way to the other gender's
  genderInputs.forEach(function (input) {
    input.addEventListener('change', function () {
      if (!input.checked || input.value === result.gender) return;
      const params = buildParams({ dropDefaults: true });
      params.delete('gender');
      if (input.value !== 'women') params.set('gender', input.value);
      saveProfile(new URLSearchParams(params));
      params.set('look', activeIndex);
      window.location.assign(URLS.page + '?' + params.toString());
    });
  });

  tabs.forEach(function (tab) {
    tab.addEventListener('click', function () {
      selectLook(Number(tab.getAttribute('data-look-tab')));
    });
  });

  cards.forEach(function (card) {
    card.addEventListener('click', function () {
      selectLook(Number(card.getAttribute('data-look-card')));
    });
    card.addEventListener('keydown', function (e) {
      if (e.key === 'Enter' || e.key === ' ') {
        e.preventDefault();
        selectLook(Number(card.getAttribute('data-look-card')));
      }
    });
  });

  function toggleSave() {
    if (savedSet.has(activeIndex)) {
      savedSet.delete(activeIndex);
      showToast(I18N.toastUnsaved);
    } else {
      savedSet.add(activeIndex);
      showToast(I18N.toastSaved);
    }
    bookmarkIcon.style.fontVariationSettings = savedSet.has(activeIndex) ? "'FILL' 1" : "'FILL' 0";
  }

  btnBookmark.addEventListener('click', toggleSave);
  btnSave.addEventListener('click', function () {
    savedSet.add(activeIndex);
    bookmarkIcon.style.fontVariationSettings = "'FILL' 1";
    showToast(I18N.toastSaved);
  });

  btnRegenerate.addEventListener('click', function () {
    selectLook((activeIndex + 1) % result.looks.length);
    showToast(I18N.toastNextLook);
  });

  inputPhotoFile.addEventListener('change', function (e) {
    const file = e.target.files && e.target.files[0];
    if (!file) return;
    const reader = new FileReader();
    reader.onload = function (ev) {
      inputPhotoPreview.src = ev.target.result;
      showToast(I18N.toastPhotoUpdated);
    };
    reader.readAsDataURL(file);
  });

  // Native min/max validation blocks submit for out-of-range values
  measurementForm.addEventListener('submit', function (e) {
    e.preventDefault();
    applied.name = inputUserName.value.trim();
    applied.height = Number(inputHeight.value) || applied.height;
    applied.weight = Number(inputWeight.value) || applied.weight;
    fetchRecommendations()
      .then(function (data) {
        if (!data) return;
        saveProfile();
        renderSummary();
        selectLook(data.bestIndex);
        showToast(fillTemplate(I18N.toastProfileUpdated, {
          name: data.profile.name,
          height: data.profile.heightCm,
          weight: data.profile.weightKg,
          look: data.bestIndex + 1
        }));
      })
      .catch(function () {
        showToast(I18N.toastError);
      });
  });

  // Preferences re-rank live
  preferencesPanel.addEventListener('change', function () {
    fetchRecommendations()
      .then(function (data) {
        if (!data) return;
        saveProfile();
        renderSummary();
        selectLook(activeIndex);
        showToast(I18N.toastPrefsUpdated);
      })
      .catch(function () {
        showToast(I18N.toastError);
      });
  });

  btnEditProfile.addEventListener('click', function () {
    inputUserName.focus();
    inputUserName.scrollIntoView({ behavior: 'smooth', block: 'center' });
  });
})();
