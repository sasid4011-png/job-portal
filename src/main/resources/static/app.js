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
  $('stats').hidden = !employer;
  $('search').hidden = employer;
  $('mine').hidden = !candidate;
  $('listTitle').textContent = employer ? 'My job posts' : 'Open jobs';

  $('signinLink').hidden = !!session;
  $('headline').textContent = employer ? 'Find the right person for your team.' : 'Find your next job, or your next hire.';
  $('subline').textContent = employer
    ? 'Post openings, review applicants and update their status.'
    : 'Browse openings, apply in a minute and follow every application.';

  const filters = new URLSearchParams(new FormData($('search')));
  let jobs;
  let total;
  if (employer) {
    jobs = await api('/jobs/mine');
    total = jobs.length;
  } else {
    const page = await api('/jobs?size=50&' + filters);
    jobs = page.items;
    total = page.totalItems ?? jobs.length;
  }
  if (employer) {
    const s = await api('/employer/stats');
    const items = [['Open jobs', s.openJobs], ['Applicants', s.applicants], ['Shortlisted', s.byStatus.SHORTLISTED], ['Hired', s.byStatus.HIRED]];
    $('statGrid').replaceChildren(...items.map(([label, n]) => {
      const box = el('div', '', 'stat');
      box.append(el('strong', String(n)), el('span', label));
      return box;
    }));
  }
  $('count').textContent = total + (total === 1 ? ' job' : ' jobs');
  const none = employer ? 'You have not posted a job yet. Use the form to publish one.' : 'No jobs match. Try another title or city.';
  $('jobs').replaceChildren(...(jobs.length ? jobs.map(jobCard) : [el('p', none, 'empty')]));

  if (candidate) {
    const apps = await api('/applications/mine');
    $('apps').replaceChildren(...(apps.length
      ? apps.map(applicationRow)
      : [el('p', 'No applications yet. Pick a job and apply.', 'empty')]));
  }
}

function statusPill(status) {
  return el('span', status, 'status ' + status);
}

function applicationRow(a) {
  const row = el('div', '', 'application');
  const what = el('div');
  what.append(el('strong', a.jobTitle), el('small', a.company));
  const side = el('div', '', 'row tight');
  side.append(statusPill(a.status));
  if (a.status === 'APPLIED') {
    side.append(button('Withdraw', async () => {
      if (!confirm('Withdraw your application for ' + a.jobTitle + '?')) return;
      await api('/applications/' + a.id, 'DELETE');
      await refresh();
      $('msg').textContent = 'Application withdrawn.';
    }, 'soft'));
  }
  row.append(what, side);
  return row;
}

function jobCard(job) {
  const card = el('article', '', 'job');
  const logo = el('div', job.company.charAt(0).toUpperCase(), 'logo');
  logo.setAttribute('aria-hidden', 'true');
  const body = el('div');
  const tags = el('div', '', 'tags');
  tags.append(el('span', job.location, 'tag'));
  if (job.salary != null) tags.append(el('span', '₹' + job.salary.toLocaleString('en-IN') + ' a year', 'tag salary'));
  tags.append(statusPill(job.status));
  body.append(el('h3', job.title), el('div', job.company, 'company'), tags, el('p', job.description, 'description'));
  card.append(logo, body);

  if (session?.role === 'CANDIDATE') {
    const form = el('form', '', 'apply');
    const cover = el('input'); cover.placeholder = 'Short cover letter'; cover.required = true; cover.maxLength = 2000;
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
    body.append(form);
  }

  if (session?.role === 'EMPLOYER') {
    const list = el('div');
    const row = el('div', '', 'row');
    row.append(button('View applicants', () => showApplicants(job.id, list)));
    if (job.status === 'OPEN') {
      row.append(button('Close job', async () => { await api('/jobs/' + job.id, 'DELETE'); await refresh(); }, 'soft'));
    }
    if (job.status === 'OPEN') {
      row.append(button('Edit', () => { editForm(job, body); }, 'soft'));
    }
    body.append(row, list);
  }
  return card;
}

function editForm(job, body) {
  if (body.querySelector('.edit')) return;
  const form = el('form', '', 'edit');
  const field = (name, value, type = 'input') => {
    const f = el(type); f.name = name; f.value = value ?? ''; f.required = name !== 'salary'; f.setAttribute('aria-label', name);
    return f;
  };
  const salary = field('salary', job.salary); salary.type = 'number'; salary.min = 0;
  form.append(field('title', job.title), field('location', job.location), salary,
    field('description', job.description, 'textarea'), el('button', 'Save changes'));
  const cancel = button('Cancel', async () => form.remove(), 'soft');
  form.append(cancel);
  form.onsubmit = (e) => {
    e.preventDefault();
    run(async () => {
      const d = Object.fromEntries(new FormData(form));
      d.salary = d.salary === '' ? null : Number(d.salary);
      await api('/jobs/' + job.id, 'PUT', d);
      await refresh();
      $('msg').textContent = 'Job updated.';
    });
  };
  body.append(form);
}

async function showApplicants(jobId, list) {
  const apps = await api('/jobs/' + jobId + '/applications/received');
  list.replaceChildren(...(apps.length ? apps.map((a) => {
    const item = el('div', '', 'applicant');
    const link = el('a', 'Resume');
    link.href = a.resumeUrl; link.target = '_blank'; link.rel = 'noopener noreferrer';
    const row = el('div', '', 'row');
    for (const [status, label] of [['SHORTLISTED', 'Shortlist'], ['HIRED', 'Hire'], ['REJECTED', 'Reject']]) {
      row.append(button(label, async () => {
        await api('/applications/' + a.id + '/status', 'PATCH', { status });
        await showApplicants(jobId, list);
      }, 'soft'));
    }
    const who = el('p');
    who.append(el('strong', a.candidateName), ' ', statusPill(a.status));
    item.append(who, el('p', a.candidateEmail), el('p', a.coverLetter), link, row);
    return item;
  }) : [el('p', 'No applicants yet.', 'empty')]));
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
for (const b of document.querySelectorAll('[data-demo]')) {
  b.onclick = () => run(async () => setSession(await api('/auth/login', 'POST', { email: b.dataset.demo, password: 'Demo@1234' })));
}
run(refresh);
