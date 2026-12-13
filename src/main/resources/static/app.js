const $ = (id) => document.getElementById(id);
let session = null;
try { session = JSON.parse(sessionStorage.getItem('session')); } catch (e) { session = null; }

async function api(path, method = 'GET', body) {
  const headers = {};
  if (body) headers['Content-Type'] = 'application/json';
  if (session) headers.Authorization = 'Bearer ' + session.token;
  const res = await fetch('/api' + path, { method, headers, body: body && JSON.stringify(body) });
  const data = res.status === 204 ? null : await res.json().catch(() => null);
  if (res.status === 401 && session) { setSession(null); throw new Error('Session ended. Please log in again.'); }
  if (!res.ok) throw new Error(data?.detail || 'Request failed (' + res.status + ')');
  return data;
}

// Text is always set with textContent, so user input is never run as HTML.
function el(tag, text, cls) {
  const node = document.createElement(tag);
  if (text) node.textContent = text;
  if (cls) node.className = cls;
  return node;
}

function button(label, onClick, cls) {
  const b = el('button', label, cls);
  b.type = 'button';
  b.onclick = () => run(onClick);
  return b;
}

async function run(task) {
  $('msg').textContent = '';
  try { await task(); } catch (e) { $('msg').textContent = e.message; }
}

function setSession(value) {
  session = value;
  try { sessionStorage.setItem('session', JSON.stringify(value)); } catch (e) { /* storage blocked */ }
  run(refresh);
}

async function refresh() {
  const employer = session?.role === 'EMPLOYER';
  const candidate = session?.role === 'CANDIDATE';
  $('auth').hidden = !!session;
  $('logout').hidden = !session;
  $('who').textContent = session ? session.name + ' (' + session.role.toLowerCase() + ')' : '';
  $('post').hidden = !employer;
  $('search').hidden = employer;
  $('mine').hidden = !candidate;
  $('listTitle').textContent = employer ? 'My job posts' : 'Open jobs';

  const filters = new URLSearchParams(new FormData($('search')));
  const jobs = employer ? await api('/jobs/mine') : (await api('/jobs?size=50&' + filters)).items;
  $('jobs').replaceChildren(...(jobs.length ? jobs.map(jobCard) : [el('p', 'No jobs found.')]));

  if (candidate) {
    const apps = await api('/applications/mine');
    $('apps').replaceChildren(...(apps.length
      ? apps.map((a) => el('p', a.jobTitle + ' at ' + a.company + ': ' + a.status))
      : [el('p', 'You have not applied yet.')]));
  }
}

function jobCard(job) {
  const card = el('article');
  const salary = job.salary == null ? '' : ' · ₹' + job.salary.toLocaleString('en-IN');
  card.append(el('h3', job.title),
    el('div', job.company + ' · ' + job.location + salary + ' · ' + job.status, 'meta'),
    el('p', job.description));

  if (session?.role === 'CANDIDATE') {
    const form = el('form');
    const cover = el('input'); cover.placeholder = 'Short cover letter'; cover.required = true;
    const resume = el('input'); resume.type = 'url'; resume.placeholder = 'Resume link (https://…)'; resume.required = true;
    form.append(cover, resume, el('button', 'Apply'));
    form.onsubmit = (e) => {
      e.preventDefault();
      run(async () => {
        await api('/jobs/' + job.id + '/applications', 'POST', { coverLetter: cover.value, resumeUrl: resume.value });
        await refresh();
        $('msg').textContent = 'Application sent.';
      });
    };
    card.append(form);
  }

  if (session?.role === 'EMPLOYER') {
    const list = el('div');
    const row = el('div', '', 'row');
    row.append(button('View applicants', () => showApplicants(job.id, list)));
    if (job.status === 'OPEN') {
      row.append(button('Close job', async () => { await api('/jobs/' + job.id, 'DELETE'); await refresh(); }, 'ghost'));
    }
    card.append(row, list);
  }
  return card;
}

async function showApplicants(jobId, list) {
  const apps = await api('/jobs/' + jobId + '/applications/received');
  list.replaceChildren(...(apps.length ? apps.map((a) => {
    const item = el('div');
    const link = el('a', 'Resume');
    link.href = a.resumeUrl; link.target = '_blank'; link.rel = 'noopener noreferrer';
    const row = el('div', '', 'row');
    for (const status of ['SHORTLISTED', 'HIRED', 'REJECTED']) {
      row.append(button(status.toLowerCase(), async () => {
        await api('/applications/' + a.id + '/status', 'PATCH', { status });
        await showApplicants(jobId, list);
      }, 'ghost'));
    }
    item.append(el('p', a.candidateName + ' (' + a.candidateEmail + '): ' + a.status), el('p', a.coverLetter), link, row);
    return item;
  }) : [el('p', 'No applicants yet.')]));
}

function onSubmit(id, handler) {
  $(id).onsubmit = (e) => {
    e.preventDefault();
    run(() => handler(Object.fromEntries(new FormData(e.target)), e.target));
  };
}

onSubmit('login', async (data) => setSession(await api('/auth/login', 'POST', data)));
onSubmit('register', async (data) => setSession(await api('/auth/register', 'POST', data)));
onSubmit('search', refresh);
onSubmit('newJob', async (data, form) => {
  data.salary = data.salary ? Number(data.salary) : null;
  await api('/jobs', 'POST', data);
  form.reset();
  await refresh();
  $('msg').textContent = 'Job published.';
});
$('logout').onclick = () => {
  for (const id of ['login', 'register', 'search']) $(id).reset();
  setSession(null);
};
run(refresh);
