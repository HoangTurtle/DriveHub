(() => {
  const root = document.documentElement;
  const account = root.dataset.account;
  try {
    const theme = (account && localStorage.getItem('drivehub.theme.' + account)) || localStorage.getItem('drivehub.theme');
    root.dataset.theme = theme === 'dark' ? 'dark' : 'light';
  } catch {
    root.dataset.theme = 'light';
  }
})();
