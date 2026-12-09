const { chromium } = require('playwright');
(async () => {
  const browser = await chromium.launch();
  const page = await browser.newPage();
  await page.goto('https://www.youtube.com/watch?v=hFTEUmi3oz4', { waitUntil: 'networkidle' });
  const data = await page.evaluate(() => {
    return {
      hasYtcfg: !!window.ytcfg,
      botguardConfig: window.ytcfg ? window.ytcfg.get('BOTGUARD_EXPERIMENT_CONFIG') : null,
      playerVars: window.ytcfg ? window.ytcfg.get('PLAYER_VARS') : null,
      botguardObj: !!window.botguard,
      globalName: window.ytcfg && window.ytcfg.get('BOTGUARD_EXPERIMENT_CONFIG') ? window.ytcfg.get('BOTGUARD_EXPERIMENT_CONFIG').globalName : null
    };
  });
  console.log(JSON.stringify(data, null, 2));
  await browser.close();
})();
