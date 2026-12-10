import { useEffect, useState } from 'react';
import { api, getToken, setToken } from './api/client';
import LoginPage from './components/LoginPage';
import EmployeeDashboard from './components/EmployeeDashboard';
import AdminDashboard from './components/AdminDashboard';

export default function App() {
  const [user, setUser] = useState(null);
  const [checkingSession, setCheckingSession] = useState(true);

  useEffect(() => {
    async function restoreSession() {
      if (!getToken()) {
        setCheckingSession(false);
        return;
      }
      try {
        const currentUser = await api.getCurrentUser();
        setUser(currentUser);
      } catch {
        setToken(null);
      } finally {
        setCheckingSession(false);
      }
    }
    restoreSession();
  }, []);

  function handleLogout() {
    setToken(null);
    setUser(null);
  }

  if (checkingSession) {
    return <div className="container">Loading...</div>;
  }

  return (
    <div className="app">
      <header className="navbar">
        <div className="navbar-inner">
          <h1>IT Help Desk</h1>
          {user && (
            <div className="user-bar">
              <span>
                {user.name} ({user.userCode})
              </span>
              <span className="role-pill">{user.role}</span>
              <button type="button" className="btn secondary small" onClick={handleLogout}>
                Logout
              </button>
            </div>
          )}
        </div>
      </header>

      <main className="container">
        {!user ? (
          <LoginPage onLoginSuccess={setUser} />
        ) : user.role === 'ADMIN' ? (
          <AdminDashboard />
        ) : (
          <EmployeeDashboard />
        )}
      </main>
    </div>
  );
}
