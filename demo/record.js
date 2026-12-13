// Drives the running application in a real browser and records it.
const { chromium } = require('playwright');

const BASE = (process.env.BASE_URL || 'http://localhost:8080').replace(/\/$/, '');
const size = { width: 1280, height: 720 };
const title = 'Spring Boot Developer ' + String(Date.now()).slice(-4);

(async () => {
  const browser = await chromium.launch();
  const context = await browser.newContext({ viewport: size, recordVideo: { dir: 'video', size } });
  const page = await context.newPage();
  page.setDefaultTimeout(90000);
  const pause = (ms = 2000) => page.waitForTimeout(ms);

  async function caption(text, ms = 3500) {
    await page.evaluate((t) => {
      let bar = document.getElementById('cap');
      if (!bar) {
        bar = document.createElement('div');
        bar.id = 'cap';
        bar.style.cssText = 'position:fixed;left:0;right:0;bottom:0;z-index:99999;padding:14px 24px;'
          + 'background:#111c;color:#fff;font:600 20px system-ui,sans-serif;text-align:center';
        document.body.appendChild(bar);
      }
      bar.textContent = t;
    }, text);
    await pause(ms);
  }
  const type = (locator, text) => locator.pressSequentially(text, { delay: 35 });
  const top = () => page.evaluate(() => window.scrollTo({ top: 0, behavior: 'smooth' }));

  async function login(email) {
    await top();
    await type(page.locator('#login [name=email]'), email);
    await type(page.locator('#login [name=password]'), 'Demo@1234');
    await page.click('#login button');
    await page.locator('#logout').waitFor();
    await pause();
  }
  async function logout() {
    await top();
    await page.click('#logout');
    await page.locator('#login').waitFor();
  }

  await page.goto(BASE + '/');
  await page.locator('#jobs article').first().waitFor();
  await caption('Job Portal: a Java and Spring Boot backend with employer and candidate roles', 5000);
  await caption('Anyone can browse open jobs without logging in');

  await caption('Log in as an employer. The server returns a JWT that carries the role', 2500);
  await login('employer@demo.com');
  await caption('Employer posts a new job');
  await type(page.locator('#newJob [name=title]'), title);
  await type(page.locator('#newJob [name=location]'), 'Hyderabad');
  await type(page.locator('#newJob [name=salary]'), '800000');
  await type(page.locator('#newJob [name=description]'), 'Design REST APIs and database schemas.');
  await page.click('#newJob button');
  await page.getByText('Job published.').waitFor();
  await pause(3000);
  await logout();

  await caption('Log in as a candidate', 2000);
  await login('candidate@demo.com');
  await caption('Search jobs by title or company', 2000);
  await type(page.locator('#search [name=q]'), title);
  await page.click('#search button');
  const card = page.locator('#jobs article', { hasText: title });
  await page.waitForFunction(() => document.querySelectorAll('#jobs article').length === 1);
  const apply = async () => {
    await card.scrollIntoViewIfNeeded();
    await type(card.getByPlaceholder('Short cover letter'), 'I build REST APIs with Spring Boot.');
    await type(card.getByPlaceholder(/Resume link/), 'https://example.com/resume.pdf');
    await card.getByRole('button', { name: 'Apply' }).click();
  };
  await caption('Candidate applies with a cover letter and resume link', 2000);
  await apply();
  await page.getByText('Application sent.').waitFor();
  await top();
  await pause(3000);
  await caption('Applying twice is blocked by the service and a unique database constraint', 2000);
  await apply();
  await page.getByText('You have already applied to this job').waitFor();
  await top();
  await pause(3500);
  await logout();

  await caption('Only the employer who owns the job can see its applicants', 2000);
  await login('employer@demo.com');
  const owned = page.locator('#jobs article', { hasText: title });
  await owned.getByRole('button', { name: 'View applicants' }).click();
  await owned.getByText('candidate@demo.com').waitFor();
  await owned.scrollIntoViewIfNeeded();
  await pause(2500);
  await caption('The employer shortlists the candidate', 1500);
  await owned.getByRole('button', { name: 'Shortlist' }).click();
  await owned.getByText('SHORTLISTED', { exact: true }).waitFor();
  await owned.scrollIntoViewIfNeeded();
  await pause(3500);
  await logout();

  await caption('The candidate sees the updated status', 2000);
  await login('candidate@demo.com');
  await page.locator('#apps').getByText(title).scrollIntoViewIfNeeded();
  await pause(4000);
  await logout();

  const status = await page.evaluate(async () => (await fetch('/api/jobs', {
    method: 'POST', headers: { 'Content-Type': 'application/json' }, body: '{}',
  })).status);
  if (status !== 401) throw new Error('Expected 401, got ' + status);
  await caption('Posting a job without a token is rejected with HTTP ' + status + ' Unauthorized', 4500);

  await page.goto(BASE + '/swagger-ui.html');
  await page.locator('.opblock').first().waitFor();
  await caption('API documentation is generated with Swagger UI', 4000);
  await page.mouse.wheel(0, 600);
  await pause(3500);
  await caption('Source code, database design and docs: github.com/sasid4011-png/job-portal', 5000);

  await context.close();
  await page.video().saveAs('demo.webm');
  await browser.close();
})().catch((e) => { console.error(e); process.exit(1); });
