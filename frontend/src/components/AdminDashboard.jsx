import { useEffect, useState } from 'react';
import { api } from '../api/client';

const STATUSES = ['', 'OPEN', 'IN_PROGRESS', 'RESOLVED', 'CLOSED'];

export default function AdminDashboard() {
  const [tickets, setTickets] = useState([]);
  const [summary, setSummary] = useState(null);
  const [statusFilter, setStatusFilter] = useState('');
  const [notesById, setNotesById] = useState({});
  const [error, setError] = useState('');

  async function loadData(selectedStatus = statusFilter) {
    try {
      setError('');
      const [ticketsData, summaryData] = await Promise.all([
        api.getAllTickets(selectedStatus),
        api.getTicketSummary(),
      ]);
      setTickets(ticketsData.content || []);
      setSummary(summaryData);
    } catch (err) {
      setError(err.message);
    }
  }

  useEffect(() => {
    loadData(statusFilter);
  }, [statusFilter]);

  async function handleStatusChange(id, nextStatus) {
    setError('');
    try {
      const notes = (notesById[id] || '').trim();
      if (nextStatus === 'RESOLVED') {
        await api.resolveTicket(id, notes);
      } else {
        await api.updateTicketStatus(id, nextStatus, notes);
      }
      await loadData(statusFilter);
    } catch (err) {
      setError(err.message);
    }
  }

  return (
    <div className="dashboard">
      {summary && (
        <section className="summary-grid">
          <div className="stat-card">
            <span className="stat-value">{summary.total}</span>
            <span className="stat-label">Total</span>
          </div>
          <div className="stat-card">
            <span className="stat-value">{summary.open}</span>
            <span className="stat-label">Open</span>
          </div>
          <div className="stat-card">
            <span className="stat-value">{summary.inProgress}</span>
            <span className="stat-label">In Progress</span>
          </div>
          <div className="stat-card">
            <span className="stat-value">{summary.resolved}</span>
            <span className="stat-label">Resolved</span>
          </div>
          <div className="stat-card">
            <span className="stat-value">{summary.closed}</span>
            <span className="stat-label">Closed</span>
          </div>
        </section>
      )}

      <section className="card">
        <div className="section-header">
          <h3>All Support Tickets ({tickets.length})</h3>
          <select value={statusFilter} onChange={(e) => setStatusFilter(e.target.value)}>
            {STATUSES.map((s) => (
              <option key={s || 'ALL'} value={s}>
                {s ? s.replace('_', ' ') : 'All Statuses'}
              </option>
            ))}
          </select>
        </div>

        {error && <div className="alert error">{error}</div>}

        {tickets.length === 0 ? (
          <p className="empty">No tickets match this filter.</p>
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

                <p className="muted">
                  Raised by: <strong>{ticket.raisedBy?.name}</strong> ({ticket.raisedBy?.userCode})
                  {ticket.resolvedBy && (
                    <>
                      {' '}
                      &nbsp;|&nbsp; Resolved by: <strong>{ticket.resolvedBy.name}</strong>
                    </>
                  )}
                </p>

                {ticket.resolutionNotes && (
                  <p className="resolution-note">
                    <strong>Notes:</strong> {ticket.resolutionNotes}
                  </p>
                )}

                {ticket.status !== 'CLOSED' && (
                  <div className="admin-actions">
                    <input
                      type="text"
                      placeholder="Optional resolution notes..."
                      value={notesById[ticket.id] || ''}
                      onChange={(e) =>
                        setNotesById((prev) => ({ ...prev, [ticket.id]: e.target.value }))
                      }
                    />
                    {ticket.status === 'OPEN' && (
                      <button
                        type="button"
                        className="btn secondary small"
                        onClick={() => handleStatusChange(ticket.id, 'IN_PROGRESS')}
                      >
                        In Progress
                      </button>
                    )}
                    {(ticket.status === 'OPEN' || ticket.status === 'IN_PROGRESS') && (
                      <button
                        type="button"
                        className="btn primary small"
                        onClick={() => handleStatusChange(ticket.id, 'RESOLVED')}
                      >
                        Resolve
                      </button>
                    )}
                    {ticket.status === 'RESOLVED' && (
                      <button
                        type="button"
                        className="btn secondary small"
                        onClick={() => handleStatusChange(ticket.id, 'CLOSED')}
                      >
                        Close
                      </button>
                    )}
                  </div>
                )}
              </div>
            ))}
          </div>
        )}
      </section>
    </div>
  );
}
