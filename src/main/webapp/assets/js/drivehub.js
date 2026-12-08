(() => {
  const root = document.documentElement;
  const shell = document.querySelector('.app-shell');
  const storage = {
    read(key) {
      try { return localStorage.getItem('drivehub.' + key); } catch { return null; }
    },
    write(key, value) {
      try { localStorage.setItem('drivehub.' + key, value); } catch { /* Trình duyệt không cấp quyền lưu. */ }
    }
  };

  if (window.lucide) window.lucide.createIcons({ attrs: { 'aria-hidden': 'true' } });

  function themeButtons() {
    document.querySelectorAll('[data-theme-select]').forEach(button => {
      const selected = button.dataset.themeSelect === root.dataset.theme;
      button.setAttribute('aria-pressed', String(selected));
      button.classList.toggle('btn-outline-primary', selected);
      button.classList.toggle('btn-outline-secondary', !selected);
    });
  }

  const charts = [];
  function applyTheme(theme) {
    root.dataset.theme = theme;
    storage.write('theme', theme);
    if (root.dataset.account) storage.write('theme.' + root.dataset.account, theme);
    themeButtons();
    charts.forEach(({ chart, element }) => {
      chart.options = chartOptions(element);
      chart.update();
    });
  }

  themeButtons();
  document.querySelectorAll('[data-theme-toggle]').forEach(button =>
    button.addEventListener('click', () => applyTheme(root.dataset.theme === 'dark' ? 'light' : 'dark')));
  document.querySelectorAll('[data-theme-select]').forEach(button =>
    button.addEventListener('click', () => applyTheme(button.dataset.themeSelect)));

  if (shell) {
    const mobile = window.matchMedia('(max-width: 900px)');
    const toggles = document.querySelectorAll('[data-sidebar-toggle]');
    const sidebar = document.querySelector('.sidebar');
    shell.classList.toggle('is-collapsed', storage.read('sidebar') === 'collapsed');
    function updateSidebar() {
      const open = mobile.matches ? shell.classList.contains('mobile-open') : !shell.classList.contains('is-collapsed');
      sidebar.inert = mobile.matches && !open;
      toggles.forEach(button => button.setAttribute('aria-expanded', String(open)));
    }
    updateSidebar();
    mobile.addEventListener('change', updateSidebar);
    toggles.forEach(button => button.addEventListener('click', () => {
      if (mobile.matches) shell.classList.toggle('mobile-open');
      else {
        shell.classList.toggle('is-collapsed');
        storage.write('sidebar', shell.classList.contains('is-collapsed') ? 'collapsed' : 'open');
      }
      updateSidebar();
    }));
    document.addEventListener('keydown', event => {
      if (event.key === 'Escape' && shell.classList.contains('mobile-open')) {
        shell.classList.remove('mobile-open');
        updateSidebar();
        toggles[0].focus();
      }
    });
  }

  document.querySelectorAll('[data-password]').forEach(button => {
    const input = document.getElementById(button.dataset.password);
    button.addEventListener('click', () => {
      const show = input.type === 'password';
      input.type = show ? 'text' : 'password';
      button.setAttribute('aria-pressed', String(show));
      button.setAttribute('aria-label', show ? 'Ẩn mật khẩu' : 'Hiện mật khẩu');
      button.title = button.getAttribute('aria-label');
    });
  });
  document.querySelectorAll('[data-confirm]').forEach(form =>
    form.addEventListener('submit', event => {
      if (!window.confirm(form.dataset.confirm)) event.preventDefault();
    }));

  if (window.bootstrap) {
    document.querySelectorAll('[data-open-modal]').forEach(modal => bootstrap.Modal.getOrCreateInstance(modal).show());
    document.querySelectorAll('[data-flash]').forEach(toast =>
      bootstrap.Toast.getOrCreateInstance(toast, { autohide: toast.classList.contains('toast-success'), delay: 5000 }).show());
  }

  const viewSwitch = document.querySelector('[data-view-switch]');
  if (viewSwitch) {
    const buttons = viewSwitch.querySelectorAll('[data-view]');
    function showView(view) {
      buttons.forEach(button => button.setAttribute('aria-pressed', String(button.dataset.view === view)));
      document.querySelectorAll('[data-view-panel]').forEach(panel => { panel.hidden = panel.dataset.viewPanel !== view; });
    }
    showView(storage.read('vehicles') === 'table' ? 'table' : 'grid');
    buttons.forEach(button => button.addEventListener('click', () => {
      showView(button.dataset.view);
      storage.write('vehicles', button.dataset.view);
    }));
  }

  const dates = document.querySelector('[data-rent-dates]');
  if (dates) {
    const start = dates.elements.start;
    const end = dates.elements.end;
    function updateDates() {
      if (!start.value) return;
      const next = new Date(start.value + 'T00:00:00Z');
      next.setUTCDate(next.getUTCDate() + 1);
      end.min = next.toISOString().slice(0, 10);
      if (end.value && end.value < end.min) end.value = end.min;
    }
    start.addEventListener('change', updateDates);
  }
  document.querySelectorAll('[data-photo]').forEach(input => input.addEventListener('change', () => {
    input.setCustomValidity(input.files[0]?.size > 8_000_000 ? 'Ảnh tải lên tối đa 8 MB.' : '');
    if (input.validationMessage) input.reportValidity();
  }));
  document.querySelectorAll('[data-password-form]').forEach(form => {
    const update = () => form.elements.confirm.setCustomValidity(
      form.elements.confirm.value && form.elements.confirm.value !== form.elements.password.value ? 'Hai mật khẩu mới không khớp.' : '');
    form.elements.confirm.addEventListener('input', update);
    form.elements.password.addEventListener('input', update);
  });

  const currency = new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND', maximumFractionDigits: 2 });
  const compact = new Intl.NumberFormat('vi-VN', { notation: 'compact', maximumFractionDigits: 1 });
  const colors = ['#2563eb', '#10b981', '#f59e0b', '#94a3b8'];

  function chartOptions(element) {
    const style = getComputedStyle(root);
    const label = style.getPropertyValue('--muted').trim();
    const border = style.getPropertyValue('--border').trim();
    const donut = element.dataset.chart === 'doughnut';
    const bar = element.dataset.chart === 'bar';
    const money = element.dataset.money === 'true';
    return {
      responsive: true,
      maintainAspectRatio: false,
      animation: false,
      cutout: '71%',
      indexAxis: bar ? 'y' : 'x',
      interaction: { mode: donut ? 'nearest' : 'index', intersect: donut, axis: bar ? 'y' : 'x' },
      plugins: {
        legend: { display: false },
        tooltip: { callbacks: { label: info => money ? currency.format(info.raw) : String(info.raw) } }
      },
      scales: donut ? {} : {
        x: {
          border: { display: false },
          grid: { display: bar, color: border },
          ticks: { color: label, maxRotation: 0, precision: 0, maxTicksLimit: bar ? 7 : 10 }
        },
        y: {
          beginAtZero: true,
          border: { display: false },
          grid: { display: !bar, color: border },
          ticks: { color: label, maxTicksLimit: 5, callback: (value, index, ticks) => {
            if (bar) return ticks[index] ? element.querySelectorAll('[data-point]')[value]?.dataset.point : '';
            return money && value ? compact.format(value) + ' ₫' : value;
          } }
        }
      }
    };
  }

  if (window.Chart) {
    document.querySelectorAll('[data-chart]').forEach(element => {
      const type = element.dataset.chart;
      const points = [...element.querySelectorAll('[data-point]')];
      const values = points.map(point => Number(point.dataset.value));
      const labels = points.map(point => point.dataset.point);
      const money = element.dataset.money === 'true';
      const hasValues = values.some(value => value !== 0);
      if (money) points.forEach((point, index) => {
        point.querySelector('[data-format-value]').textContent = currency.format(values[index]);
      });
      const ring = type === 'doughnut';
      const area = type === 'line';
      const chart = new Chart(element.querySelector('canvas'), {
        type,
        data: {
          labels: ring && !hasValues ? ['Chưa có dữ liệu'] : labels,
          datasets: [{
            data: ring && !hasValues ? [1] : values,
            backgroundColor: ring ? (hasValues ? colors : ['#94a3b8']) : area ? 'rgba(37, 99, 235, .10)' : '#4781f6',
            borderColor: area ? '#3675f5' : 'transparent',
            borderWidth: area ? 2.4 : 0,
            pointRadius: area && values.length <= 12 ? 3 : 0,
            pointHoverRadius: 5,
            pointBackgroundColor: '#3675f5',
            tension: .34,
            fill: area,
            borderRadius: ring ? 2 : 6,
            spacing: ring && hasValues ? 2 : 0,
            maxBarThickness: 26
          }]
        },
        options: chartOptions(element)
      });
      if (ring && !hasValues) {
        chart.options.plugins.tooltip.enabled = false;
        chart.update();
      }
      charts.push({ chart, element });
    });
  }
})();
