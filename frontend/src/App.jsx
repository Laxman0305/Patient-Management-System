import { useCallback, useEffect, useState } from 'react';

const RAW_API = (import.meta.env.VITE_API_URL?.trim() || 'http://localhost:8080').replace(/\/+$/, '');
const API_BASE = /^https?:\/\//i.test(RAW_API) ? RAW_API : `https://${RAW_API}`;
const API = API_BASE.endsWith('/patients') ? API_BASE : `${API_BASE}/patients`;
const OPTIONS = {
  gender: ['Male', 'Female', 'Other'],
  ward: ['General', 'ICU', 'Emergency', 'Maternity', 'Pediatric'],
  department: ['Cardiology', 'Neurology', 'Orthopedics', 'Pediatrics', 'General Medicine'],
  doctor: ['Dr. Rao', 'Dr. Sharma', 'Dr. Iyer', 'Dr. Khan', 'Dr. Thomas'],
  status: ['Admitted', 'Discharged'],
};
const LABELS = { name: 'Name', age: 'Age', gender: 'Gender', ward: 'Ward', department: 'Department', doctor: 'Doctor', admissionDate: 'Admission date', status: 'Status' };
const EMPTY = { name: '', age: '', gender: '', ward: '', department: '', doctor: '', admissionDate: '', status: 'Admitted' };
const today = () => new Date().toLocaleDateString('en-CA');

function validate(f) {
  const e = {};
  Object.keys(EMPTY).forEach(k => { if (String(f[k]).trim() === '') e[k] = `${LABELS[k]} is required`; });
  if (!e.name && !/^[A-Za-z]+( +[A-Za-z]+)*$/.test(f.name.trim())) e.name = 'Name must contain letters only';
  if (!e.age && !(/^\d+$/.test(f.age) && Number(f.age) <= 120)) e.age = 'Age must be a whole number from 0 to 120';
  if (!e.admissionDate && f.admissionDate > today()) e.admissionDate = 'Admission date cannot be in the future';
  return e;
}

async function request(url, method = 'GET', body) {
  const res = await fetch(url, { method, headers: { 'Content-Type': 'application/json' }, body: body && JSON.stringify(body) });
  const data = await res.json();
  if (!res.ok) throw Object.assign(new Error(data.message || 'Request failed'), {});
  return data.data;
}

export default function App() {
  const [patients, setPatients] = useState([]);
  const [filters, setFilters] = useState({ name: '', ward: '', department: '', doctor: '' });
  const [form, setForm] = useState(null);
  const [errors, setErrors] = useState({});
  const [message, setMessage] = useState('');

  const load = useCallback(async signal => {
    try {
      const res = await fetch(`${API}?${new URLSearchParams(filters)}`, { signal });
      if (!res.ok) throw new Error();
      setPatients((await res.json()).data);
    } catch (err) {
      if (err.name !== 'AbortError') setMessage(`Could not load patients. Check that the backend is reachable at ${API_BASE}.`);
    }
  }, [filters]);

  useEffect(() => {
    const c = new AbortController();
    load(c.signal);
    return () => c.abort();
  }, [load]);

  const open = p => { setForm(p); setErrors({}); setMessage(''); };
  const run = async (action, done) => {
    try { await action(); setMessage(done); await load(); }
    catch (err) { setMessage(err.message); }
  };
  const save = e => {
    e.preventDefault();
    const found = validate(form);
    setErrors(found);
    if (Object.keys(found).length) return;
    run(async () => {
      await request(form.id ? `${API}/${form.id}` : API, form.id ? 'PUT' : 'POST', { ...form, age: Number(form.age) });
      setForm(null);
    }, 'Patient saved');
  };
  const remove = p => window.confirm(`Delete ${p.name}? This cannot be undone.`) &&
    run(() => request(`${API}/${p.id}`, 'DELETE'), 'Patient deleted');

  const select = (key, value, onChange, blank) => (
    <select aria-label={LABELS[key]} value={value} onChange={e => onChange(e.target.value)}>
      <option value="">{blank}</option>
      {OPTIONS[key].map(o => <option key={o}>{o}</option>)}
    </select>
  );
  const change = (k, v) => setForm({ ...form, [k]: v });

  return (
    <main>
      <header>
        <h1>Patient admissions</h1>
        <button className="primary" onClick={() => open(EMPTY)}>Add patient</button>
      </header>
      {message && <p className="message" role="status">{message}</p>}

      {form && (
        <form onSubmit={save} noValidate>
          <h2>{form.id ? 'Edit patient' : 'Add patient'}</h2>
          {Object.keys(EMPTY).map(k => (
            <label key={k}>{LABELS[k]}
              {OPTIONS[k]
                ? select(k, form[k], v => change(k, v), 'Select')
                : <input type={k === 'age' ? 'number' : k === 'admissionDate' ? 'date' : 'text'}
                    max={k === 'admissionDate' ? today() : undefined}
                    value={form[k]} onChange={e => change(k, e.target.value)} />}
              {errors[k] && <small>{errors[k]}</small>}
            </label>
          ))}
          <div className="actions">
            <button className="primary">Save patient</button>
            <button type="button" onClick={() => setForm(null)}>Cancel</button>
          </div>
        </form>
      )}

      <section className="filters">
        <input placeholder="Search by name" aria-label="Search by name" value={filters.name}
          onChange={e => setFilters({ ...filters, name: e.target.value })} />
        {['ward', 'department', 'doctor'].map(k =>
          <span key={k}>{select(k, filters[k], v => setFilters({ ...filters, [k]: v }), `All ${k}s`)}</span>)}
      </section>

      {patients.length === 0 ? <p>No patients to show.</p> : (
        <table>
          <thead><tr>{Object.values(LABELS).map(l => <th key={l}>{l}</th>)}<th>Actions</th></tr></thead>
          <tbody>
            {patients.map(p => (
              <tr key={p.id}>
                {Object.keys(LABELS).map(k => <td key={k} data-label={LABELS[k]}>{p[k]}</td>)}
                <td className="actions">
                  <button onClick={() => open(p)}>Edit</button>
                  {p.status === 'Admitted' &&
                    <button onClick={() => run(() => request(`${API}/${p.id}/discharge`, 'PATCH'), 'Patient discharged')}>Discharge</button>}
                  <button className="danger" onClick={() => remove(p)}>Delete</button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      )}
    </main>
  );
}
