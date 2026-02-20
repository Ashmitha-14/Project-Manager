import { useState, useEffect } from 'react';
import axios from 'axios';
import './index.css';

const API = 'http://localhost:8080/api/tasks';

export default function App() {
  const [tasks, setTasks] = useState([]);
  const [showModal, setShowModal] = useState(false);
  const [query, setQuery] = useState('');
  const [filter, setFilter] = useState('ALL');
  const [form, setForm] = useState({ title: '', desc: '', status: 'TODO' });

  const loadTasks = async () => {
    try {
      let res;
      if (query) res = await axios.get(`${API}/search?title=${query}`);
      else if (filter !== 'ALL') res = await axios.get(`${API}/status?value=${filter}`);
      else res = await axios.get(`${API}?page=0&size=100`);

      setTasks(res.data.content || res.data);
    } catch (e) {
      console.error(e);
      alert('Fail to load tasks');
    }
  };

  useEffect(() => { loadTasks(); }, [query, filter]);

  const saveTask = async (e) => {
    e.preventDefault();
    if (!form.title) return alert('Title needed');
    try {
      await axios.post(API, { title: form.title, description: form.desc, status: form.status });
      setShowModal(false);
      setForm({ title: '', desc: '', status: 'TODO' });
      loadTasks();
    } catch (e) {
      alert('Fail to save');
    }
  };

  const updateStatus = async (id, status) => {
    const next = status === 'TODO' ? 'IN_PROGRESS' : status === 'IN_PROGRESS' ? 'DONE' : 'TODO';
    try {
      await axios.patch(`${API}/${id}/status?status=${next}`);
      loadTasks();
    } catch (e) { alert('Fail to update'); }
  };

  const delTask = async (id) => {
    if (!confirm('Delete task?')) return;
    try {
      await axios.delete(`${API}/${id}`);
      loadTasks();
    } catch (e) { alert('Fail to delete'); }
  };

  const Col = ({ status, heading }) => {
    const arr = tasks.filter(t => t.status === status);
    return (
      <div className={`col ${status.toLowerCase()}`}>
        <div className="col-header">{heading} ({arr.length})</div>
        {arr.map(t => (
          <div key={t.id} className="task">
            <div className="task-top">
              <span className="task-title">{t.title}</span>
              <div className="task-actions">
                {t.status !== 'DONE' && <button onClick={() => updateStatus(t.id, t.status)}>→</button>}
                <button className="btn-danger" onClick={() => delTask(t.id)}>✗</button>
              </div>
            </div>
            {t.description && <div className="task-desc">{t.description}</div>}
            <div style={{ fontSize: '11px', color: '#999' }}>{new Date(t.createdAt).toLocaleDateString()}</div>
          </div>
        ))}
      </div>
    );
  };

  return (
    <div className="app">
      <div className="header">
        <h1>Tasks</h1>
        <div className="controls">
          <input
            placeholder="Search..."
            value={query}
            onChange={(e) => setQuery(e.target.value)}
          />
          {['ALL', 'TODO', 'IN_PROGRESS', 'DONE'].map(st => (
            <button
              key={st}
              className={filter === st ? 'active' : ''}
              onClick={() => setFilter(st)}>
              {st.replace('_', ' ')}
            </button>
          ))}
          <button className="btn-primary" onClick={() => setShowModal(true)}>+ New</button>
        </div>
      </div>

      <div className="board">
        <Col status="TODO" heading="To Do" />
        <Col status="IN_PROGRESS" heading="In Progress" />
        <Col status="DONE" heading="Done" />
      </div>

      {showModal && (
        <div className="modal-bg">
          <form className="modal" onSubmit={saveTask}>
            <h3>New Task</h3>
            <div className="form-field">
              <label>Title *</label>
              <input value={form.title} onChange={e => setForm({ ...form, title: e.target.value })} autoFocus />
            </div>
            <div className="form-field">
              <label>Description</label>
              <textarea value={form.desc} onChange={e => setForm({ ...form, desc: e.target.value })} rows={2} />
            </div>
            <div className="form-field">
              <label>Status</label>
              <select value={form.status} onChange={e => setForm({ ...form, status: e.target.value })}>
                <option value="TODO">To Do</option>
                <option value="IN_PROGRESS">In Progress</option>
                <option value="DONE">Done</option>
              </select>
            </div>
            <div className="form-actions">
              <button type="button" onClick={() => setShowModal(false)}>Cancel</button>
              <button type="submit" className="btn-primary">Save</button>
            </div>
          </form>
        </div>
      )}
    </div>
  );
}
