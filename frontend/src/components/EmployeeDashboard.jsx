import { useEffect, useState } from 'react';
import { api } from '../api/client';

const PRIORITIES = ['LOW', 'MEDIUM', 'HIGH', 'CRITICAL'];
const STATUSES = ['', 'OPEN', 'IN_PROGRESS', 'RESOLVED', 'CLOSED'];

export default function EmployeeDashboard() {
  const [tickets, setTickets] = useState([]);
  const [statusFilter, setStatusFilter] = useState('');
  const [title, setTitle] = useState('');
  const [description, setDescription] = useState('');
  const [priority, setPriority] = useState('MEDIUM');
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);

  async function loadTickets(selectedStatus = statusFilter) {
    try {
      setError('');
      const data = await api.getMyTickets(selectedStatus);
      setTickets(data.content || []);
    } catch (err) {
      setError(err.message);
    }
  }

  useEffect(() => {
    loadTickets(statusFilter);
  }, [statusFilter]);

  async function handleCreateTicket(e) {
    e.preventDefault();
    setLoading(true);
    setError('');
    try {
      await api.createTicket({
        title: title.trim(),
        description: description.trim(),
        priority,
      });
      setTitle('');
      setDescription('');
      setPriority('MEDIUM');
      await loadTickets(statusFilter);
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  }

  async function handleDelete(id) {
    setError('');
    try {
      await api.deleteTicket(id);
      await loadTickets(statusFilter);
    } catch (err) {
      setError(err.message);
    }
  }

  return (
    <div className="dashboard">
      <section className="card">
        <h3>Raise New Ticket</h3>
        {error && <div className="alert error">{error}</div>}
        <form onSubmit={handleCreateTicket} className="form">
          <div className="form-row">
            <label className="grow">
              Title
              <input
                type="text"
                placeholder="e.g. Laptop Wi-Fi disconnects"
                value={title}
                onChange={(e) => setTitle(e.target.value)}
                required
              />
            </label>
            <label>
              Priority
              <select value={priority} onChange={(e) => setPriority(e.target.value)}>
                {PRIORITIES.map((p) => (
                  <option key={p} value={p}>
                    {p}
                  </option>
                ))}
              </select>
            </label>
          </div>
          <label>
            Description
            <textarea
              rows={3}
              placeholder="Describe the issue..."
              value={description}
              onChange={(e) => setDescription(e.target.value)}
              required
            />
          </label>
          <button type="submit" className="btn primary" disabled={loading}>
            {loading ? 'Submitting...' : 'Submit Ticket'}
          </button>
        </form>
      </section>

      <section className="card">
        <div className="section-header">
          <h3>My Tickets ({tickets.length})</h3>
          <select value={statusFilter} onChange={(e) => setStatusFilter(e.target.value)}>
            {STATUSES.map((s) => (
              <option key={s || 'ALL'} value={s}>
                {s ? s.replace('_', ' ') : 'All Statuses'}
              </option>
            ))}
          </select>
        </div>

        {tickets.length === 0 ? (
          <p className="empty">No tickets found.</p>
        ) : (
          <div className="ticket-list">
            {tickets.map((ticket) => (
              <div key={ticket.id} className="ticket-item">
                <div className="ticket-top">
                  <div>
                    <span className="ticket-id">#{ticket.id}</span>
                    <strong>{ticket.title}</strong>
                  </div>
                  <div className="badges">
                    <span className={`badge priority-${ticket.priority.toLowerCase()}`}>
                      {ticket.priority}
                    </span>
                    <span className={`badge status-${ticket.status.toLowerCase()}`}>
                      {ticket.status}
                    </span>
                  </div>
                </div>
                <p className="ticket-desc">{ticket.description}</p>
                {ticket.resolutionNotes && (
                  <p className="resolution-note">
                    <strong>Resolution:</strong> {ticket.resolutionNotes}
                  </p>
                )}
                <div className="ticket-footer">
                  <span className="muted">
                    Created: {new Date(ticket.createdAt).toLocaleString()}
                  </span>
                  {ticket.status === 'OPEN' && (
                    <button
                      type="button"
                      className="btn danger small"
                      onClick={() => handleDelete(ticket.id)}
                    >
                      Delete
                    </button>
                  )}
                </div>
              </div>
            ))}
          </div>
        )}
      </section>
    </div>
  );
}
